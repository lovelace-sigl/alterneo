# Se construit depuis la racine du dépôt (besoin du pom parent) :
#   docker build -f services/projets/Dockerfile -t alterneo/projets .

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .
COPY services/projets/pom.xml services/projets/
RUN mvn -q -f services/projets/pom.xml dependency:go-offline

COPY services/projets/src services/projets/src
RUN mvn -q -f services/projets/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /build/services/projets/target/*.jar app.jar

EXPOSE 8082
USER 1000

ENTRYPOINT ["java", "-jar", "app.jar"]