# ---------------------------------------------------------------------------
# Passerelle d'API — image de production
#
# Même schéma que les microservices : construction en deux étapes, image
# finale sans Maven ni sources, utilisateur non privilégié.
#
# Contexte de construction : la RACINE du dépôt, parce que le pom de ce
# module hérite du pom parent qui s'y trouve.
#     docker build -f services/gateway/Dockerfile .
# ---------------------------------------------------------------------------

# --- Étape 1 : construction ------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Les poms d'abord, puis les dépendances : Docker met cette couche en cache
# et ne la rejoue que si un pom change, pas à chaque modification de code.

COPY pom.xml .
COPY services/apprentis/pom.xml services/apprentis/
COPY services/gateway/pom.xml services/gateway/

RUN mvn -q -pl services/gateway -am dependency:go-offline

COPY services/gateway/src services/gateway/src
RUN mvn -q -pl services/gateway -am package -DskipTests

# --- Étape 2 : exécution ---------------------------------------------------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /build/services/gateway/target/*.jar app.jar

EXPOSE 8080

# Utilisateur non privilégié.
USER 1000

ENTRYPOINT ["java", "-jar", "app.jar"]
