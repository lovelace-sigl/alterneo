# ---------------------------------------------------------------------------
# Service Apprentis et alternance — image multi-étapes
#
# ATTENTION au contexte de construction : ce Dockerfile a besoin du pom
# parent, qui est à la RACINE du dépôt. Il se construit donc depuis la
# racine, pas depuis ce dossier :
#
#   docker build -f services/apprentis/Dockerfile -t alterneo/apprentis .
#
# C'est ce que fait docker-compose.yml (context: . / dockerfile: ...).
# ---------------------------------------------------------------------------

# --- Étape 1 : compilation -------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Les poms d'abord, seuls : tant qu'ils ne changent pas, Docker réutilise
# le cache des dépendances et la construction reste rapide.
COPY pom.xml .
COPY services/apprentis/pom.xml services/apprentis/
# -f sur le pom du module, et NON « -pl … -am » depuis la racine.
# Avec -pl, Maven construit le réacteur à partir du pom parent et lit
# donc le pom de CHAQUE module déclaré — y compris ceux que ce
# contexte de construction ne contient pas. Déclarer un nouveau
# service cassait alors l'image de tous les autres.
# Avec -f, Maven ne charge que ce module et résout son parent par
# relativePath : aucun module voisin n'est nécessaire.
RUN mvn -q -f services/apprentis/pom.xml dependency:go-offline

# Puis le code source.
COPY services/apprentis/src services/apprentis/src
# Les tests ne sont pas rejoués ici : la chaîne d'intégration continue les a
# déjà exécutés sur la pull request. Construire l'image deux fois plus vite.
RUN mvn -q -f services/apprentis/pom.xml package -DskipTests

# --- Étape 2 : exécution ---------------------------------------------------
# Image sans Maven ni JDK : plus légère et moins exposée.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /build/services/apprentis/target/*.jar app.jar

EXPOSE 8081
# Utilisateur non root.
USER 1000

ENTRYPOINT ["java", "-jar", "app.jar"]
