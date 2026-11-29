# syntax=docker/dockerfile:1
# ---------- Etapa 1: compilacion con Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Primero solo el pom: la capa de dependencias se reutiliza mientras el pom no cambie
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Las pruebas ya se ejecutan en el pipeline de CI (mvn verify); aqui solo se empaqueta
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: imagen de ejecucion (solo JRE + jar) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S bibliotech && adduser -S bibliotech -G bibliotech
COPY --from=build /app/target/bibliotech-*.jar app.jar
USER bibliotech
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
  CMD wget -qO- http://localhost:${PORT:-8080}/actuator/health | grep -q UP || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
