# Image d'exécution : contient le JAR déjà testé (lancer d'abord Maven verify)
FROM eclipse-temurin:25-jre-alpine@sha256:69c2a26e9894016e274c880fa542956d005b3755f84db765145185e87405bd89
RUN apk upgrade --no-cache && addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY target/tasks.jar app.jar
USER app
EXPOSE 8080
HEALTHCHECK --start-period=30s CMD wget -qO /dev/null http://localhost:8080/ || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
