# API REST de Clinica Vitalis (Spring Boot). Imagen en dos etapas:
# 1) compila el jar con Maven; 2) lo ejecuta sobre un JRE 17 liviano.
# Construir:  docker build -t citas-medicas-api ./backend
# Ejecutar:   docker run -p 8080:8080 -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... citas-medicas-api

FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S vitalis && adduser -S vitalis -G vitalis
COPY --from=build /app/target/citas-medicas-*.jar app.jar
USER vitalis
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
