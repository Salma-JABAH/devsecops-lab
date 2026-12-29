# Image d'exécution : contient le JAR déjà testé (lancer d'abord Maven verify)
FROM eclipse-temurin:21-jre-alpine@sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70
RUN apk upgrade --no-cache && addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY target/tasks.jar app.jar
USER app
EXPOSE 8080
HEALTHCHECK --start-period=30s CMD wget -qO /dev/null http://localhost:8080/ || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
