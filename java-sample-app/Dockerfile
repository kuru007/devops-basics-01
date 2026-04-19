FROM eclipse-temurin:25-jre-alpine

ARG JAR_FILE=target/java-sample-app-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
