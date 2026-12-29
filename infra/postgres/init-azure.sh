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
#   être les mêmes — voir les commentaires dans genere_sql().
#
# POURQUOI LE SQL PASSE PAR L'ENTRÉE STANDARD ET NON PAR -c
#   psql n'interpole PAS ses variables (:'mdp') dans une commande passée par
#   -c : cette option attend du SQL que le serveur comprend seul. L'option -v
#   et la syntaxe :'variable' ne fonctionnent que sur l'entrée standard ou un
#   fichier. Une première version de ce script utilisait -c et échouait en
#   « syntax error at or near ":" ».
#
#   L'intérêt de :'mdp' plutôt qu'une substitution par le shell : psql applique
#   lui-même l'échappement SQL. Un caractère spécial produit par
#   « openssl rand -base64 » ne peut ni casser l'ordre ni y injecter quoi que
#   ce soit.
#
# IDEMPOTENT : relancer ce script ne casse rien. Il crée ce qui manque et
# remet à jour le mot de passe des comptes existants.
#
# PRÉREQUIS
#   · le serveur créé par infra/azure/provision-postgres.sh
#   · ton IP autorisée dans le pare-feu (faite par ce même script)
#   · psql, OU Docker EN COURS D'EXÉCUTION — le script bascule tout seul sur
#     l'image postgres:16-alpine si psql n'est pas installé
#   · trois variables d'environnement :
#
#       export SERVEUR_PG=alterneo-recette-pg
#       export PGADMIN_PASSWORD='...'       # mot de passe administrateur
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
CONNEXION="host=$HOTE port=5432 dbname=postgres user=$PGADMIN_USER sslmode=require"

# --- Comment on parle à la base -------------------------------------------
# psql local s'il existe, sinon la même image que le docker-compose : on garde
# ainsi la version 16 des deux côtés, sans rien installer sur le poste.
#
# Le test sur Docker interroge le DÉMON (docker info) et pas seulement la
# présence de la commande : Docker Desktop installé mais éteint est le cas le
# plus fréquent, et il produisait un message d'erreur incompréhensible.
if command -v psql >/dev/null 2>&1; then
  echo "== psql local =="
  psql_admin () {
    PGPASSWORD="$PGADMIN_PASSWORD" psql "$CONNEXION" \
      -v ON_ERROR_STOP=1 -v mdp="$SERVICE_DB_PASSWORD" -q "$@"
  }
elif command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
  echo "== psql via l'image postgres:16-alpine =="
  psql_admin () {
    docker run --rm -i -e PGPASSWORD="$PGADMIN_PASSWORD" postgres:16-alpine \
      psql "$CONNEXION" -v ON_ERROR_STOP=1 -v mdp="$SERVICE_DB_PASSWORD" -q "$@"
  }
elif command -v docker >/dev/null 2>&1; then
  echo "Docker est installé mais son démon ne répond pas. Démarre-le :" >&2
  echo "    open -a Docker      # puis attends une trentaine de secondes" >&2
  echo "Ou installe psql :  brew install libpq && brew link --force libpq" >&2
  exit 1
else
  echo "Ni psql ni Docker sur ce poste. Installe l'un des deux :" >&2
  echo "    brew install libpq && brew link --force libpq" >&2
  exit 1
fi

# --- Le SQL ----------------------------------------------------------------
# \gexec exécute le texte renvoyé par la requête qui le précède. C'est la
# façon idiomatique de conditionner un CREATE en SQL : la requête ne renvoie
# aucune ligne quand l'objet existe déjà, et \gexec n'exécute alors rien.
# Indispensable pour CREATE DATABASE, qui ne peut figurer ni dans un bloc DO
# ni dans une transaction.
genere_sql () {
  for paire in \
      "apprentis_db:apprentis" \
      "keycloak_db:keycloak" \
      "projets_db:projets" \
      "ressources_db:ressources" \
      "appreciations_db:appreciations"
  do
    base="${paire%%:*}"
    compte="${paire##*:}"
    cat <<SQL

\echo '  -> base $base, compte $compte'

SELECT format('%s ROLE %I LOGIN PASSWORD %L',
              CASE WHEN EXISTS (SELECT 1 FROM pg_roles WHERE rolname = '$compte')
                   THEN 'ALTER' ELSE 'CREATE' END,
              '$compte', :'mdp')
\gexec

-- Sur Azure, le compte d'administration n'est pas superutilisateur : pour
-- donner une base à un rôle, il doit être MEMBRE de ce rôle. Depuis
-- PostgreSQL 16, le créateur d'un rôle en reçoit l'option ADMIN, ce qui
-- l'autorise à se l'octroyer. Sans cette ligne, CREATE DATABASE ... OWNER
-- échoue en « must be member of role ».
GRANT $compte TO $PGADMIN_USER;

-- On rend le compte PROPRIÉTAIRE de sa base, au lieu du
-- « ALTER SCHEMA public OWNER TO » de init.sh. Depuis PostgreSQL 15, le
-- schéma public appartient au rôle pg_database_owner, qui désigne le
-- propriétaire de la base courante : être propriétaire de la base suffit
-- donc à pouvoir y créer des tables. C'est plus simple, et surtout faisable
-- sans être superutilisateur — ce que le compte Azure n'est pas.
SELECT format('CREATE DATABASE %I OWNER %I', '$base', '$compte')
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = '$base')
\gexec

ALTER DATABASE $base OWNER TO $compte;

-- Cloisonnement : aucun autre compte de service ne doit pouvoir se connecter
-- à cette base, même en lecture.
REVOKE CONNECT ON DATABASE $base FROM PUBLIC;
GRANT CONNECT ON DATABASE $base TO $compte;
SQL
  done

  cat <<'SQL'

-- L'interface en ligne de commande d'Azure crée une base « flexibleserverdb »
-- dont personne ne se sert. On la retire pour que la liste reflète l'ADR-002.
DROP DATABASE IF EXISTS flexibleserverdb;

\echo ''
\echo 'Bases en place :'
SELECT datname AS base, pg_catalog.pg_get_userbyid(datdba) AS proprietaire
FROM pg_database
WHERE datname IN ('apprentis_db','keycloak_db','projets_db',
                  'ressources_db','appreciations_db')
ORDER BY 1;
SQL
}

echo "== Connexion à $HOTE =="
genere_sql | psql_admin

echo
echo "Les bases Réunions et Notifications ne sont pas ici : ces deux services"
echo "utilisent MongoDB (ADR-002)."
echo
echo "N'oublie pas d'ARRÊTER le serveur quand tu as fini :"
echo
echo "    az postgres flexible-server stop -g $RESOURCE_GROUP -n $SERVEUR_PG"
