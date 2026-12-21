#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Création des bases et des comptes de service sur AZURE — ADR-002
#
# Équivalent, pour l'environnement de recette, de infra/postgres/init.sh.
#
# POURQUOI DEUX SCRIPTS PLUTÔT QU'UN
#   init.sh est exécuté PAR l'image postgres au tout premier démarrage du
#   conteneur, via /docker-entrypoint-initdb.d/. Il tourne donc à l'intérieur
#   du serveur, en tant que superutilisateur, en sh POSIX.
#   Sur Azure il n'existe aucun point d'entrée de ce genre : le serveur est
#   managé. On se connecte depuis l'extérieur, et le compte d'administration
#   d'Azure N'EST PAS superutilisateur. Les ordres SQL ne peuvent donc pas
#   être les mêmes — voir le commentaire de creer_base().
#
# IDEMPOTENT : relancer ce script ne casse rien. Il crée ce qui manque et
# remet à jour le mot de passe des comptes existants.
#
# PRÉREQUIS
#   · le serveur créé par infra/azure/provision-postgres.sh
#   · ton IP autorisée dans le pare-feu (faite par ce même script)
#   · psql, OU Docker — le script bascule tout seul sur l'image
#     postgres:16-alpine si psql n'est pas installé sur ton poste
#   · trois variables d'environnement :
#
#       export SERVEUR_PG=alterneo-recette-pg
#       export PGADMIN_PASSWORD='...'       # mot de passe d'administration
#       export SERVICE_DB_PASSWORD='...'    # mot de passe des comptes de service
#
#     SERVICE_DB_PASSWORD doit être DIFFÉRENT de celui du .env local : un
#     secret de développement qui circule sur cinq postes n'a rien à faire
#     sur une base accessible depuis internet.
# ---------------------------------------------------------------------------
set -euo pipefail

RESOURCE_GROUP="${RESOURCE_GROUP:-alterneo-recette}"
SERVEUR_PG="${SERVEUR_PG:-alterneo-recette-pg}"
PGADMIN_USER="${PGADMIN_USER:-alterneo_admin}"

: "${PGADMIN_PASSWORD:?Manquant — le mot de passe administrateur du serveur}"
: "${SERVICE_DB_PASSWORD:?Manquant — le mot de passe des comptes de service}"

HOTE="${SERVEUR_PG}.postgres.database.azure.com"

# --- Comment on parle à la base -------------------------------------------
# psql local s'il existe, sinon la même image que le docker-compose : on
# garde ainsi la version 16 des deux côtés, sans rien installer sur le poste.
if command -v psql >/dev/null 2>&1; then
  psql_admin () {
    PGPASSWORD="$PGADMIN_PASSWORD" psql \
      "host=$HOTE port=5432 dbname=postgres user=$PGADMIN_USER sslmode=require" \
      -v ON_ERROR_STOP=1 -q "$@"
  }
  echo "== psql local =="
elif command -v docker >/dev/null 2>&1; then
  psql_admin () {
    docker run --rm -i -e PGPASSWORD="$PGADMIN_PASSWORD" postgres:16-alpine psql \
      "host=$HOTE port=5432 dbname=postgres user=$PGADMIN_USER sslmode=require" \
      -v ON_ERROR_STOP=1 -q "$@"
  }
  echo "== psql via l'image postgres:16-alpine =="
else
  echo "Ni psql ni docker sur ce poste. Installe l'un des deux :" >&2
  echo "    brew install libpq && brew link --force libpq" >&2
  exit 1
fi

echo "== Connexion à $HOTE =="
psql_admin -tAc "SELECT 'serveur joignable, version ' || current_setting('server_version')"

# creer_base <nom_de_base> <nom_de_compte>
creer_base () {
  base="$1"; compte="$2"
  echo "  -> base $base, compte $compte"

  # Le mot de passe est passé en VARIABLE psql (-v) et cité par :'mdp'.
  # psql applique alors lui-même l'échappement SQL : un caractère spécial
  # produit par openssl rand -base64 ne peut pas casser l'ordre ni y injecter
  # quoi que ce soit.
  if [ -z "$(psql_admin -tAc "SELECT 1 FROM pg_roles WHERE rolname = '$compte'")" ]; then
    psql_admin -v mdp="$SERVICE_DB_PASSWORD" \
      -c "CREATE ROLE $compte WITH LOGIN PASSWORD :'mdp'"
  else
    psql_admin -v mdp="$SERVICE_DB_PASSWORD" \
      -c "ALTER ROLE $compte WITH LOGIN PASSWORD :'mdp'"
  fi

  # Sur Azure, alterneo_admin n'est pas superutilisateur : pour donner une
  # base à un rôle, il doit être MEMBRE de ce rôle. Depuis PostgreSQL 16, le
  # créateur d'un rôle en reçoit l'option ADMIN, ce qui l'autorise à se
  # l'octroyer. Sans cette ligne, le CREATE DATABASE ... OWNER échoue en
  # « must be member of role ».
  psql_admin -c "GRANT $compte TO $PGADMIN_USER"

  # On rend le compte PROPRIÉTAIRE de sa base, au lieu du ALTER SCHEMA public
  # OWNER TO de init.sh. Depuis PostgreSQL 15, le schéma « public » appartient
  # au rôle spécial pg_database_owner, qui désigne le propriétaire de la base
  # courante : être propriétaire de la base suffit donc à pouvoir créer des
  # tables dans public. C'est plus simple, et surtout faisable sans être
  # superutilisateur — ce que le compte Azure n'est pas.
  if [ -z "$(psql_admin -tAc "SELECT 1 FROM pg_database WHERE datname = '$base'")" ]; then
    psql_admin -c "CREATE DATABASE $base OWNER $compte"
  else
    psql_admin -c "ALTER DATABASE $base OWNER TO $compte"
  fi

  # Cloisonnement : aucun autre compte de service ne doit pouvoir se
  # connecter à cette base, même en lecture.
  psql_admin -c "REVOKE CONNECT ON DATABASE $base FROM PUBLIC"
  psql_admin -c "GRANT CONNECT ON DATABASE $base TO $compte"
}

echo "== Création des bases Alterneo (ADR-002) =="

creer_base apprentis_db     apprentis       # Apprentis et alternance    (Sprint 1)
creer_base keycloak_db      keycloak        # Keycloak (recette et production)
creer_base projets_db       projets         # Projets                    (Sprint 2)
creer_base ressources_db    ressources      # Ressources et architecture (Sprint 3)
creer_base appreciations_db appreciations   # Appréciations              (Sprint 3)

# L'interface en ligne de commande d'Azure crée une base « flexibleserverdb »
# dont personne ne se sert. On la retire pour que la liste reflète l'ADR-002.
if [ -n "$(psql_admin -tAc "SELECT 1 FROM pg_database WHERE datname = 'flexibleserverdb'")" ]; then
  echo "  -> suppression de flexibleserverdb (créée par az, inutilisée)"
  psql_admin -c "DROP DATABASE flexibleserverdb"
fi

echo
echo "== Bases en place =="
psql_admin -c "\l alterneo* apprentis_db keycloak_db projets_db ressources_db appreciations_db" || \
  psql_admin -tAc "SELECT datname, pg_catalog.pg_get_userbyid(datdba) AS proprietaire FROM pg_database WHERE datistemplate = false ORDER BY 1"

echo
echo "Les bases Réunions et Notifications ne sont pas ici : ces deux services"
echo "utilisent MongoDB (ADR-002)."
echo
echo "N'oublie pas d'ARRÊTER le serveur quand tu as fini :"
echo
echo "    az postgres flexible-server stop -g $RESOURCE_GROUP -n $SERVEUR_PG"
