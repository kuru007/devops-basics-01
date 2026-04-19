# java-sample-app

This is a simple Java web application built with Spring Boot.
It exposes three color pages:

- `/red`
- `/green`
- `/blue`

## Run locally

1. Build the app:
   ```bash
   mvn clean package
   ```
2. Run the JAR:
   ```bash
   java -jar target/java-sample-app-0.0.1-SNAPSHOT.jar
   ```
3. Open in browser:
   - http://localhost:8080/red
   - http://localhost:8080/green
   - http://localhost:8080/blue

## Build Docker image

```bash
docker build -t java-color-app .
```

## Run Docker container

```bash
docker run -p 8080:8080 java-color-app
```

Then open the same URLs in your browser.
