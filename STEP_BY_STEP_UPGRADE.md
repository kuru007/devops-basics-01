# Step-by-Step Upgrade Guide: Java 17 → Java 25 

## Quick Summary
Upgrade a Spring Boot web app from Java 17 + Spring Boot 3.1.6 to Java 25 + Spring Boot 4.0.5, then containerize it with Docker.

**Time:** 1-2 hours | **Difficulty:** Intermediate

---

## Prerequisites

You'll need:
- Git installed
- Docker Desktop installed and running
- A Spring Boot project (Java 17, Spring Boot 3.x)
- Text editor or IDE (VS Code, IntelliJ, Eclipse)

**Verify Setup:**
```bash
git --version
docker --version
java -version          # Not strictly needed, but helpful
```

---

## Step 1: Assess Current State

### 1.1 Examine the current pom.xml
```bash
cd your-project-folder
cat pom.xml | grep -A2 "java.version\|spring.boot.version"
```

**Expected:**
```xml
<java.version>17</java.version>
<spring.boot.version>3.1.6</spring.boot.version>
```

### 1.2 Check current Dockerfile
```bash
cat Dockerfile
```

**Expected:**
```dockerfile
FROM eclipse-temurin:17-jre-alpine
```

### 1.3 Verify build works (baseline)
```bash
mvn clean package
```

**Expected:** Build succeeds, JAR created in `target/`

---

## Step 2: Plan the Upgrade

### 2.1 Identify compatibility requirements

| Target | Minimum Requirement | Reason |
|--------|-------------------|--------|
| Java 25 | Spring Boot 4.0+ | Java 25 bytecode (major version 69) incompatible with Spring Boot 3.x |
| Spring Boot 4.0+ | Maven 3.8.1+ | Connector API changes |
| Maven Compiler | 3.11.0+ | Supports Java 25 bytecode generation |

### 2.2 Document changes
Create a file `UPGRADE_NOTES.md`:
```markdown
## Upgrade: Java 17 → Java 25

### Changes
- Java: 17 → 25 (LTS)
- Spring Boot: 3.1.6 → 4.0.5
- Maven Compiler: 3.1 → 3.11.0
- Dockerfile: 17-jre-alpine → 25-jre-alpine

### Compatibility
- Java 25 requires Spring Boot 4.0+
- Spring Boot 4.0 not tested on Java 17
- Must upgrade both together

### Risk
- Breaking changes in Spring Boot 4.0
- Potential dependency conflicts

### Rollback Plan
- Revert pom.xml and Dockerfile if tests fail
- Keep old JAR for comparison
```

---

## Step 3: Update pom.xml

### 3.1 Update Java version and Spring Boot version
Open `pom.xml` and find the `<properties>` section:

```xml
<!-- OLD -->
<properties>
    <java.version>17</java.version>
    <spring.boot.version>3.1.6</spring.boot.version>
</properties>

<!-- NEW -->
<properties>
    <java.version>25</java.version>
    <spring.boot.version>4.0.5</spring.boot.version>
    <maven.compiler.plugin.version>3.11.0</maven.compiler.plugin.version>
    <spring.boot.maven.plugin.version>4.0.5</spring.boot.maven.plugin.version>
</properties>
```

### 3.2 Add explicit Maven compiler configuration
Find the `<build><plugins>` section and add:

```xml
<build>
    <plugins>
        <!-- Add this maven-compiler-plugin -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>${maven.compiler.plugin.version}</version>
            <configuration>
                <release>${java.version}</release>
            </configuration>
        </plugin>

        <!-- Update spring-boot-maven-plugin to have repackage goal -->
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <version>${spring.boot.maven.plugin.version}</version>
            <executions>
                <execution>
                    <goals>
                        <goal>repackage</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### 3.3 Validate pom.xml
```bash
mvn validate
```

**Expected:** No errors

---

## Step 4: Test Compilation

### 4.1 Attempt compilation (Docker method – no local Java needed)
```bash
docker run --rm \
  -v "$(pwd):/workspace" \
  -w /workspace \
  eclipse-temurin:25-jdk \
  bash -lc "apt-get update -qq && apt-get install -y -qq maven > /tmp/install.log 2>&1 && mvn -q clean test-compile"
```

**Expected:** Compilation succeeds

### 4.2 If compilation fails:
Look for errors like "Unsupported class file major version" or "package not found"

**Common Fixes:**
- Verify `<java.version>25</java.version>` is set
- Ensure `maven-compiler-plugin` is configured with `<release>`
- Check that Spring Boot version is 4.0.5+

---

## Step 5: Update Dockerfile

### 5.1 Change base image
Open `Dockerfile`:

```dockerfile
# OLD
FROM eclipse-temurin:17-jre-alpine

# NEW
FROM eclipse-temurin:25-jre-alpine
ARG JAR_FILE=target/java-sample-app-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

**What changed:**
- Base image tag: `17-jre-alpine` → `25-jre-alpine`
- Everything else stays the same

---

## Step 6: Build & Package

### 6.1 Create executable JAR (Docker method)
```bash
docker run --rm \
  -v "$(pwd):/workspace" \
  -w /workspace \
  eclipse-temurin:25-jdk \
  bash -lc "DEBIAN_FRONTEND=noninteractive apt-get update -qq && DEBIAN_FRONTEND=noninteractive apt-get install -y -qq maven > /tmp/install.log 2>&1 && mvn -q clean package"
```

**Expected:** No errors, JAR created at `target/java-sample-app-0.0.1-SNAPSHOT.jar`

### 6.2 Verify JAR exists
```bash
ls -lh target/*.jar
```

**Expected:** JAR file ~25MB (Spring Boot executable JAR)

---

## Step 7: Build Docker Image

### 7.1 Build the image
```bash
docker build -t java-sample-app:v2.0 .
```

**Expected:** Build completes successfully

### 7.2 Verify image
```bash
docker images java-sample-app
```

**Expected:** Image listed with tag `v2.0`

---

## Step 8: Test the Container

### 8.1 Run container
```bash
docker run --rm -d -p 8080:8080 --name java-sample-app java-sample-app:v2.0
sleep 3  # Wait for startup
```

### 8.2 Test HTTP endpoint (assuming app has `/red` endpoint)
```bash
# Windows PowerShell
Invoke-WebRequest -Uri http://localhost:8080/red -UseBasicParsing | Select-Object StatusCode

# Linux/Mac bash
curl http://localhost:8080/red
```

**Expected:** HTTP 200 status code

### 8.3 View logs (if needed for debugging)
```bash
docker logs java-sample-app
```

**Expected:** Spring Boot startup messages showing Java 25 version

### 8.4 Stop container
```bash
docker stop java-sample-app
```

---

## Step 9: Verify Running in Java 25

### 9.1 Run container in foreground to see startup logs
```bash
docker run --rm -p 8080:8080 java-sample-app:v2.0 2>&1 | head -n 50
```

**Look for:**
```
OpenJDK 64-Bit Server VM Temurin-25.0.2 (build 25.0.2+10-LTS, mixed mode)
```

This confirms Java 25 is running!

---

## Step 10: Testing Other Endpoints

### 10.1 If your app has multiple endpoints, test each
```bash
# Assuming endpoints: /red, /green, /blue
docker run --rm -d -p 8080:8080 --name test-app java-sample-app:v2.0
sleep 3

# Windows PowerShell
Invoke-WebRequest -Uri http://localhost:8080/red -UseBasicParsing
Invoke-WebRequest -Uri http://localhost:8080/green -UseBasicParsing
Invoke-WebRequest -Uri http://localhost:8080/blue -UseBasicParsing

docker stop test-app
```

**Expected:** All return HTTP 200

### 10.2 Browser test (optional)
```bash
# Run the container
docker run --rm -d -p 8080:8080 --name app java-sample-app:v2.0
sleep 3

# Open in browser
start http://localhost:8080/red
start http://localhost:8080/green
start http://localhost:8080/blue

# Stop container when done
docker stop app
```

---

## Step 11: Commit Changes

### 11.1 Review changes
```bash
git diff pom.xml
git diff Dockerfile
```

### 11.2 Commit
```bash
git add pom.xml Dockerfile
git commit -m "Upgrade: Java 17 → 25, Spring Boot 3.1.6 → 4.0.5"
```

### 11.3 Tag release
```bash
git tag v2.0.0 -m "Java 25 & Spring Boot 4.0.5 release"
git push origin main v2.0.0
```

---

## Troubleshooting

### Problem: Build fails with "Unsupported class file major version 69"
```
[ERROR] Failed to execute goal ... Unsupported class file major version 69
```

**Solution:**
```bash
# Verify Spring Boot is 4.0.5+
grep spring.boot.version pom.xml

# Rebuild
mvn clean package
```

### Problem: Container won't start
```bash
docker run -it java-sample-app:v2.0 /bin/sh  # Drop into shell
echo $JAVA_HOME
java -version
```

### Problem: Class file compilation error
```
[ERROR] Source option 5 is no longer supported. Use 8 or later.
```

**Solution:**
Verify maven-compiler-plugin configuration is present:
```xml
<plugin>
    <artifactId>maven-compiler-plugin</artifactId>
    ...
    <configuration>
        <release>25</release>
    </configuration>
</plugin>
```

---

## Verification Checklist

- [ ] `pom.xml` updated with Java 25, Spring Boot 4.0.5
- [ ] Maven compiler plugin configured
- [ ] Dockerfile base image updated to `eclipse-temurin:25-jre-alpine`
- [ ] `mvn clean package` builds successfully
- [ ] Docker image builds successfully
- [ ] Container starts without errors
- [ ] HTTP endpoint returns 200 status
- [ ] Container logs show Java 25 version
- [ ] Changes committed to git
- [ ] Tag created for release

---

## Quick Commands Reference

```bash
# Full build + test pipeline
mvn clean package

# Docker build
docker build -t app:v2.0 .

# Docker run & test
docker run --rm -d -p 8080:8080 --name app app:v2.0
sleep 3
curl http://localhost:8080
docker stop app

# Check versions
grep java.version pom.xml
grep spring.boot.version pom.xml
docker run --rm eclipse-temurin:25-jdk java -version
```

---

## Next Steps

1. **Automated Testing** – Add unit tests to `src/test/java`
2. **CI/CD** – Create GitHub Actions workflow to automate this process
3. **Monitoring** – Add logging and metrics to the app
4. **Scaling** – Deploy multiple containers behind a load balancer
5. **Documentation** – Keep upgrade guide updated for future versions

---

## Resources

- [Java 25 Release Notes](https://openjdk.org/projects/jdk/25/)
- [Spring Boot 4.0 Migration Guide](https://spring.io/blog/2024/03/14/spring-boot-4-0-0-released)
- [Docker Getting Started](https://docs.docker.com/get-started/)
- [Maven POM Reference](https://maven.apache.org/pom.html)

