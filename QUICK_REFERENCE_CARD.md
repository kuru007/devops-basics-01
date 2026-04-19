# Quick Reference Card

## DevOps Terminology

| Term | Definition | Example |
|------|-----------|---------|
| **CI/CD** | Continuous Integration/Deployment | GitHub Actions auto-builds and tests on every commit |
| **Container** | Packaged app + runtime | Docker container with Java + Spring Boot app |
| **Image** | Blueprint for containers | `eclipse-temurin:25-jre-alpine` |
| **Bytecode** | Compiled Java code | `.class` files; runs on JVM |
| **LTS** | Long-Term Support | Java 17, 21, 25; supported for years |
| **BOM** | Bill of Materials | Spring Boot BOM defines compatible versions |
| **Plugin** | Maven extension | Maven Compiler Plugin, Spring Boot Plugin |

---

## Java Version Timeline

```
2021: Java 17 LTS   ← Old
2023: Java 21 LTS   ← Safe choice
2026: Java 25 LTS   ← Current (April 2026)
```

**For Production:** Use LTS versions (17, 21, 25)

---

## Spring Boot Version Features

| Version | Java Min | Release | Status |
|---------|----------|---------|--------|
| 2.7.x | 8 | 2022 | EOL |
| 3.0-3.2 | 17 | 2023 | Supported |
| 3.3+ | 17 | 2024 | Supported |
| 4.0+ | 21 | 2024 | Latest |

**Migration:** Java 17 → 25 requires Spring Boot 3.x → 4.x upgrade

---

## Maven Essential Commands

| Command | Purpose |
|---------|---------|
| `mvn clean` | Remove build artifacts |
| `mvn compile` | Compile source code |
| `mvn test` | Run unit tests |
| `mvn package` | Create JAR/WAR |
| `mvn install` | Install to local repo |
| `mvn dependency:tree` | Show dependency tree |
| `mvn clean package` | Clean + compile + test + package |

---

## Docker Essential Commands

| Command | Purpose |
|---------|---------|
| `docker build -t NAME:TAG .` | Build image from Dockerfile |
| `docker run -p HOST:CONTAINER NAME:TAG` | Run container, expose port |
| `docker ps` | List running containers |
| `docker logs CONTAINER-ID` | View container output |
| `docker stop CONTAINER-ID` | Stop running container |
| `docker rm CONTAINER-ID` | Delete stopped container |
| `docker images` | List all images |
| `docker rmi IMAGE-ID` | Delete image |

---

## pom.xml Structure

```xml
<project>
    <!-- Metadata -->
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>my-app</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <!-- Properties: Variables used throughout -->
    <properties>
        <java.version>25</java.version>
        <spring.boot.version>4.0.5</spring.boot.version>
    </properties>

    <!-- Dependency Management: BOM imported versions -->
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring.boot.version}</version>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <!-- Dependencies: Libraries your app needs -->
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
    </dependencies>

    <!-- Build: How to build and package -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <release>25</release>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## Dockerfile Structure

```dockerfile
# Base image: OS + Runtime
FROM eclipse-temurin:25-jre-alpine

# Argument: Passed at build time
ARG JAR_FILE=target/app-0.0.1-SNAPSHOT.jar

# Copy: From host to container
COPY ${JAR_FILE} /app.jar

# Expose: Document which port the app uses
EXPOSE 8080

# Entrypoint: Command to run on startup
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

## Debugging Checklist

### App won't start
1. ✓ Check container logs: `docker logs container-id`
2. ✓ Verify JAR exists: `ls target/*.jar`
3. ✓ Test JAR locally: `java -jar target/app.jar`
4. ✓ Check Dockerfile ENTRYPOINT

### Compilation fails
1. ✓ Check Java version: `grep java.version pom.xml`
2. ✓ Check compiler plugin configured
3. ✓ Run `mvn clean compile`
4. ✓ Check Spring Boot version compatible with Java

### Port already in use
1. ✓ Find process using port 8080
2. ✓ Kill the process or use different port
3. ✓ `docker run -p 9090:8080 app` (map 9090 → 8080)

### Image won't build
1. ✓ Verify Dockerfile syntax
2. ✓ Check JAR exists in target/
3. ✓ Verify base image tag correct
4. ✓ Check Docker daemon running: `docker ps`

---

## File Locations

```
my-project/
├── pom.xml                          ← Update: Java version, Spring Boot version
├── Dockerfile                       ← Update: Base image tag
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       ├── Application.java (entry point)
│   │   │       └── Controller.java  (endpoints)
│   │   └── resources/
│   │       └── application.properties (config)
│   └── test/
│       └── java/                    (unit tests)
└── target/
    ├── classes/                     (compiled bytecode)
    └── *.jar                        (executable JAR)
```

---

## Upgrade Decision Tree

```
Q: Need to update Java?
├─ YES: Check Spring Boot compatibility
│  ├─ Java 8-11 → Spring Boot 2.x (3.5.x max)
│  ├─ Java 17 → Spring Boot 3.x (3.0-3.2)
│  ├─ Java 21 → Spring Boot 3.2+ or 4.x
│  └─ Java 25 → Spring Boot 4.0+ ONLY
└─ NO: Check Spring Boot for features/fixes

After version selection:
1. Update pom.xml
2. Test compilation: mvn clean compile
3. Handle breaking changes
4. Test end-to-end
5. Update Dockerfile if Java version changed
6. Rebuild Docker image
7. Test container
```

---

## Performance Tips

| Problem | Solution |
|---------|----------|
| Build slow | Use `mvn clean package -DskipTests` |
| Docker image large | Use `-alpine` base image |
| Startup slow | Increase memory: `docker run -m 1GB` |
| Container memory leak | Monitor: `docker stats` |

---

## Common Errors & Fixes

| Error | Cause | Fix |
|-------|-------|-----|
| `Source option 5 not supported` | Java version not configured | Add compiler plugin with `<release>` |
| `Unsupported class file major version 69` | Spring Boot doesn't support Java 25 | Upgrade Spring Boot to 4.0.5+ |
| `No main manifest attribute` | JAR not executable | Add `<goal>repackage</goal>` to plugin |
| `Port 8080 already in use` | Another app using port | Use `docker run -p 9090:8080` |
| `Cannot resolve symbol` | Dependency missing | Check pom.xml, run `mvn clean install` |

---

## Resources You Gave Them

1. **TEACHING_GUIDE.md** – Comprehensive learning material
2. **STEP_BY_STEP_UPGRADE.md** – Hands-on walkthrough
3. **QUICK_REFERENCE_CARD.md** – This file
4. **Original Project** – Working example with Java 25 + Docker
5. **Docker Image** – Pre-built `java-sample-app:latest` ready to run

---

## One-Liner Commands

```bash
# Build & test in Docker
docker run --rm -v "$(pwd):/ws" -w /ws eclipse-temurin:25-jdk \
  bash -c "apt-get update -qq && apt-get install -y -qq maven && mvn clean package"

# Run app + test endpoint
docker run --rm -d -p 8080:8080 --name app java-sample-app:latest && \
  sleep 3 && curl http://localhost:8080/red && docker stop app

# View all containers (including stopped)
docker ps -a

# Remove all stopped containers
docker container prune

# Remove all dangling images
docker image prune
```

---

## Asking for Help

**When stuck, provide:**
1. Exact error message (copy-paste from logs)
2. Command you ran
3. Expected vs. actual output
4. Your OS and tool versions

**Example:**
```
Error: [ERROR] Source option 5 is no longer supported
Command: mvn clean compile
Expected: Compilation succeeds
OS: Windows 10, Maven 3.8.7, Java 17
```

