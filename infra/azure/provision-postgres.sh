#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Serveur PostgreSQL de l'environnement de RECETTE — Alterneo
#
# Crée UN serveur Azure Database for PostgreSQL Flexible Server, conforme à
# l'ADR-002 : un seul serveur partagé, une base et un compte par microservice.
# Les bases elles-mêmes ne sont PAS créées ici : c'est le rôle de
# infra/postgres/init-azure.sh.
#
# POURQUOI UN SCRIPT SÉPARÉ DE provision.sh
#   provision.sh est pensé pour rester à 0 €. Ce serveur, lui, est la SEULE
#   ressource facturée du projet. Le séparer rend ce coût visible et permet
#   de supprimer la base sans toucher au reste.
#
# COÛT — à connaître avant de lancer
#   · serveur ALLUMÉ   ~17 €/mois   (calcul B1ms + 32 Gio de stockage)
#   · serveur ARRÊTÉ   ~3 €/mois    (stockage seul ; le calcul cesse d'être
#                                    facturé dès l'arrêt)
#   La règle du projet : le serveur reste ARRÊTÉ par défaut, et on le démarre
#   avant une séance ou une démonstration. Le workflow
#   .github/workflows/postgres-recette.yml le rendort chaque nuit.
#
#   Pour tout supprimer après la soutenance :
#       az postgres flexible-server delete -g alterneo-recette -n <serveur> --yes
#
# POURQUOI EUROPE DE L'OUEST ET NON FRANCE CENTRE
#   L'environnement Container Apps est en France Centre, et on aurait voulu y
#   mettre la base. Azure a refusé : toute création en Burstable y échoue en
#   « SkuNotAvailable », y compris en forçant une zone, alors que
#   « az postgres flexible-server list-skus -l francecentral » annonce bien
#   Standard_B1ms. C'est donc une restriction propre à la souscription, pas à
#   la région — et une souscription Azure for Students ne permet pas de
#   demander une levée de quota.
#
#   Conséquence assumée : une dizaine de millisecondes de latence en plus par
#   requête, et un peu de trafic sortant facturé entre régions. Négligeable
#   pour une recette. À mentionner en rubrique 5.4 du dossier.
#
#   Si la restriction tombe un jour :  LOCATION=francecentral ./provision-postgres.sh
#
# ACCÈS RÉSEAU — décision assumée, voir l'ADR « accès réseau de la base »
#   Le serveur est en ACCÈS PUBLIC, protégé par un pare-feu à deux règles :
#   « tous les services Azure » (pour l'application conteneur) et ton poste
#   (pour l'administration).
#
#   On aurait préféré un accès privé. Ce n'est pas possible ici : la
#   documentation Azure indique que les IP sortantes d'un environnement
#   Container Apps peuvent changer, et qu'une passerelle NAT — seule façon
#   d'obtenir une IP sortante fixe — n'est prise en charge que sur un
#   environnement à profils de charge de travail intégré à un réseau
#   virtuel. Cette intégration ne s'ajoute pas après coup : il faudrait
#   recréer l'environnement, donc CHANGER L'URL PUBLIQUE, celle qui figure
#   déjà dans le dossier de spécification.
#
#   Risque accepté : la règle « services Azure » ouvre le serveur à toute
#   ressource hébergée dans Azure, pas seulement aux nôtres.
#   Contreparties : TLS obligatoire, aucun compte privilégié pour les
#   services, un mot de passe propre à la recette, et des comptes cloisonnés
#   par base.
#
# PRÉREQUIS
#   · az login déjà fait
#   · deux variables d'environnement, JAMAIS écrites dans un fichier versionné :
#
#       export PGADMIN_PASSWORD="$(openssl rand -base64 24)"
#       export SERVICE_DB_PASSWORD="$(openssl rand -base64 24)"
#
#     Note-les dans ton gestionnaire de mots de passe AVANT de lancer.
#
# REJOUABLE : relancer le script ne crée pas de doublon.
# ---------------------------------------------------------------------------
set -euo pipefail

# --- Paramètres ------------------------------------------------------------
SUBSCRIPTION_ID="${SUBSCRIPTION_ID:-b840c326-4a73-48d8-8c85-d6153df45ddd}"
RESOURCE_GROUP="${RESOURCE_GROUP:-alterneo-recette}"

# Surchargeables, parce qu'on a dû en changer une fois et qu'on en rechangera.
LOCATION="${LOCATION:-westeurope}"
ZONE="${ZONE:-}"                  # vide = Azure choisit. Forcer « 1 », « 2 »
                                  # ou « 3 » peut contourner un manque de
                                  # capacité dans une zone donnée.

# Le nom d'un serveur PostgreSQL est GLOBALEMENT unique dans tout Azure.
SERVEUR_PG="${SERVEUR_PG:-alterneo-recette-pg}"

# Azure refuse admin, administrator, root, guest, public, azure_superuser,
# azure_pg_admin, et tout nom commençant par pg_.
PGADMIN_USER="${PGADMIN_USER:-alterneo_admin}"

VERSION_PG="${VERSION_PG:-16}"
TAILLE_STOCKAGE="32"              # Gio — plancher. ATTENTION : le stockage
                                  # s'augmente mais ne se réduit JAMAIS.
SKU="${SKU:-Standard_B1ms}"

: "${PGADMIN_PASSWORD:?Manquant — genere-le avec openssl rand -base64 24 et exporte-le}"

echo "== Souscription =="
az account set --subscription "$SUBSCRIPTION_ID"

echo "== Fournisseur Microsoft.DBforPostgreSQL =="
# Sur une souscription qui n'a jamais hébergé de base, ce fournisseur n'est
# pas enregistré et la création échoue avec « provider not registered ».
az provider register --namespace Microsoft.DBforPostgreSQL --wait --only-show-errors

echo "== Serveur PostgreSQL =="
if az postgres flexible-server show -n "$SERVEUR_PG" -g "$RESOURCE_GROUP" &>/dev/null; then
  echo "  déjà présent : $SERVEUR_PG"
else
  echo "  création de $SERVEUR_PG dans $LOCATION — compter une dizaine de minutes."

  # La haute disponibilité n'est PAS paramétrable ici : elle n'existe pas sur
  # le palier Burstable. Passer --high-availability Disabled fait échouer la
  # commande en « unrecognized arguments » sur les versions récentes de l'outil.

  # --public-access 0.0.0.0 ne signifie pas « ouvert à tout internet » : c'est
  # la convention de l'interface en ligne de commande pour créer la règle
  # « autoriser les services et ressources Azure à accéder à ce serveur ».
  args=(
    --resource-group "$RESOURCE_GROUP"
    --name "$SERVEUR_PG"
    --location "$LOCATION"
    --tier Burstable
    --sku-name "$SKU"
    --storage-size "$TAILLE_STOCKAGE"
    --storage-auto-grow Disabled
    --version "$VERSION_PG"
    --admin-user "$PGADMIN_USER"
    --admin-password "$PGADMIN_PASSWORD"
    --backup-retention 7
    --geo-redundant-backup Disabled
    --public-access 0.0.0.0
    --yes
  )
  [ -n "$ZONE" ] && args+=(--zone "$ZONE")

  if ! az postgres flexible-server create "${args[@]}" -o table; then
    echo
    echo "  !! La création a échoué."
    echo "     Si le message est « SkuNotAvailable », le palier est refusé à ta"
    echo "     souscription dans cette région — même si list-skus l'annonce."
    echo "     Essaie, dans cet ordre :"
    echo "         ZONE=1 $0     puis ZONE=2, ZONE=3"
    echo "         LOCATION=francecentral $0"
    echo "         LOCATION=northeurope $0"
    exit 1
  fi
fi

echo "== Règle de pare-feu pour ton poste =="
# Nécessaire pour lancer init-azure.sh et pour toute session psql depuis ton
# poste. À rejouer si ton fournisseur d'accès te change d'adresse IP.
#
# Attention aux noms d'options : ici --server-name désigne le SERVEUR et
# --name désigne la RÈGLE. L'inverse de « flexible-server create ».
MON_IP="$(curl -fsS https://api.ipify.org || true)"
if [ -z "$MON_IP" ]; then
  echo "  !! impossible de déterminer ton IP publique — règle non créée."
  echo "     Ajoute-la à la main :"
  echo "     az postgres flexible-server firewall-rule create -g $RESOURCE_GROUP \\"
  echo "       --server-name $SERVEUR_PG --name poste-admin \\"
  echo "       --start-ip-address <ton-ip> --end-ip-address <ton-ip>"
else
  echo "  adresse détectée, création de la règle poste-admin"
  az postgres flexible-server firewall-rule create \
    --resource-group "$RESOURCE_GROUP" \
    --server-name "$SERVEUR_PG" \
    --name poste-admin \
    --start-ip-address "$MON_IP" \
    --end-ip-address "$MON_IP" \
    -o none
fi

echo "== Chiffrement du transport =="
# require_secure_transport est à ON par défaut ; on le vérifie plutôt que de
# le supposer, parce que la chaîne de connexion des services en dépend.
TLS=$(az postgres flexible-server parameter show \
        --resource-group "$RESOURCE_GROUP" --server-name "$SERVEUR_PG" \
        --name require_secure_transport --query value -o tsv)
echo "  require_secure_transport = $TLS"
if [ "$TLS" != "on" ]; then
  echo "  !! TLS non obligatoire — correction"
  az postgres flexible-server parameter set \
    --resource-group "$RESOURCE_GROUP" --server-name "$SERVEUR_PG" \
    --name require_secure_transport --value on -o none
fi

HOTE=$(az postgres flexible-server show -n "$SERVEUR_PG" -g "$RESOURCE_GROUP" \
        --query fullyQualifiedDomainName -o tsv)

echo
echo "== Terminé =="
echo "Serveur : $HOTE  ($LOCATION)"
echo
echo "Étape suivante — créer les cinq bases et les cinq comptes :"
echo
echo "    export SERVEUR_PG=$SERVEUR_PG"
echo "    export PGADMIN_PASSWORD='...'       # celui que tu viens d'utiliser"
echo "    export SERVICE_DB_PASSWORD='...'    # celui des comptes de service"
echo "    ./infra/postgres/init-azure.sh"
echo
echo "Puis ARRÊTE le serveur pour ne plus payer que le stockage :"
echo
echo "    az postgres flexible-server stop -g $RESOURCE_GROUP -n $SERVEUR_PG"
