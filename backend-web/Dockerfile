# ── Etapa 1: compilar y empaquetar ─────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ── Etapa 2: servidor de aplicaciones ──────────────────────────────────────
FROM tomcat:9.0-jdk11-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/vision-web.war /usr/local/tomcat/webapps/vision.war
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s \
  CMD curl -fs http://localhost:8080/vision/login || exit 1
