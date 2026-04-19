# Complete DevOps & Java Teaching Guide

## Table of Contents
1. [DevOps Fundamentals](#devops-fundamentals)
2. [Java & Spring Boot Basics](#java--spring-boot-basics)
3. [Docker & Containerization](#docker--containerization)
4. [Java Runtime Upgrade (Hands-on Project)](#java-runtime-upgrade-hands-on-project)
5. [Project Structure](#project-structure)
6. [Key Technologies](#key-technologies)
7. [Step-by-Step Learning Path](#step-by-step-learning-path)
8. [Troubleshooting Guide](#troubleshooting-guide)
9. [Best Practices](#best-practices)

---

## DevOps Fundamentals

### What is DevOps?
**DevOps** = **Dev**elopment + **Op**erations

It's a philosophy and set of practices that bridges the gap between software developers and IT operations teams.

**Key Principles:**
- **Automation** – Automate builds, tests, and deployments
- **Collaboration** – Development and operations teams work together
- **Continuous Integration/Continuous Deployment (CI/CD)** – Code changes are automatically built, tested, and deployed
- **Infrastructure as Code (IaC)** – Infrastructure defined in version-controllable code
- **Monitoring & Logging** – Continuously monitor application health

### Why is DevOps Important?
- **Faster Releases** – Deploy code multiple times per day if needed
- **Reliability** – Automated testing catches errors early
- **Scalability** – Infrastructure can be duplicated and managed via code
- **Cost Reduction** – Automation reduces manual labor
- **Security** – Security checks integrated into the build pipeline

### DevOps Lifecycle
```
Plan → Code → Build → Test → Release → Deploy → Operate → Monitor → (Back to Plan)
```

---

## Java & Spring Boot Basics

### What is Java?
**Java** is a programming language known for "Write Once, Run Anywhere" (WORA). Code compiled to Java bytecode can run on any machine with a Java Virtual Machine (JVM).

**Key Concepts:**
- **Compiled to Bytecode** – Java source code (.java) compiles to bytecode (.class/.jar)
- **JVM** – The Java Virtual Machine interprets bytecode across different OSes
- **Version** – Java 8, 11, 17, 21, 25 (LTS versions have long-term support)
- **Latest LTS** – Java 25 (April 2026) is the current LTS release

### What is Spring Boot?
**Spring Boot** is a framework that simplifies building Java web applications.

**Benefits:**
- **Embedded Server** – No need to deploy to external Tomcat; server runs inside the JAR
- **Auto-Configuration** – Automatically configures many common settings
- **REST APIs** – Easy way to build REST APIs with `@GetMapping`, `@PostMapping`
- **Dependency Management** – Handles library versions automatically via Spring Boot BOM

**Spring Boot Versions:**
- Spring Boot 3.x – Requires Java 17+, uses Jakarta EE (jakarta.*)
- Spring Boot 4.x – Requires Java 21+, latest improvements

### JAR vs WAR
- **JAR** – Java Archive; includes app + embedded server; runnable with `java -jar app.jar`
- **WAR** – Web Archive; deployed to external server; older approach

### Maven & pom.xml
**Maven** is a build tool that:
- Compiles Java source code
- Manages dependencies (libraries)
- Runs tests
- Packages applications

**pom.xml** – Maven configuration file defining:
- Project metadata (name, version)
- Dependencies (Spring Boot, etc.)
- Plugin configurations (compiler, packaging)
- Build properties (Java version, etc.)

---

## Docker & Containerization

### What is Docker?
**Docker** is a containerization platform that packages your application and its runtime environment into a self-contained unit (container).

**Key Benefits:**
- **Consistency** – "Runs on my machine" → "Runs everywhere"
- **Isolation** – Container runs independently; no conflicts with other apps
- **Lightweight** – Smaller than virtual machines; starts in seconds
- **Repeatability** – Same container runs identically on laptop, server, cloud

### Docker Concepts

#### 1. **Image**
A blueprint for containers. Defined by a `Dockerfile`.
- Contains OS, runtime (Java), app code, dependencies
- Immutable once built
- Stored in repositories (Docker Hub, private registries)

#### 2. **Container**
A running instance of an image.
- The actual application execution environment
- Can be started and stopped
- Can be deleted without affecting the image

#### 3. **Dockerfile**
A text file defining how to build a Docker image.

```dockerfile
FROM eclipse-temurin:25-jre-alpine
# Base image: Java 25 on Alpine Linux

ARG JAR_FILE=target/java-sample-app-0.0.1-SNAPSHOT.jar
# Build argument: path to the JAR file

COPY ${JAR_FILE} /app.jar
# Copy the JAR into the container

EXPOSE 8080
# Document that the app listens on port 8080

ENTRYPOINT ["java", "-jar", "/app.jar"]
# Command to run when container starts
```

### Docker Workflow
```
Dockerfile → docker build → Image → docker run → Container → docker stop → (restart as needed)
```

### Common Docker Commands
```bash
docker build -t app-name:tag .              # Build image from Dockerfile
docker run -d -p 8080:8080 app-name:tag    # Run container in background
docker ps                                   # List running containers
docker logs container-id                    # View container logs
docker stop container-id                    # Stop running container
docker rm container-id                      # Delete stopped container
docker images                               # List all images
docker rmi image-id                         # Delete image
```

### Base Image Selection
For Java applications:
- `eclipse-temurin:25-jdk` – Full JDK (compiler, tools; ~500MB)
- `eclipse-temurin:25-jre` – JRE only (runtime; ~150MB)
- `eclipse-temurin:25-jre-alpine` – JRE on Alpine Linux (~100MB; smallest)

**For production**: Use `-jre-alpine` to keep image size small.

---

## Java Runtime Upgrade (Hands-on Project)

### Project Overview
We took a Spring Boot web application and:
1. Upgraded Java from 17 to 25
2. Upgraded Spring Boot from 3.1.6 to 4.0.5 (required for Java 25 compatibility)
3. Containerized it with Docker
4. Tested it end-to-end

### Why Upgrade?
- **Security** – Older Java versions have known vulnerabilities
- **Performance** – Each release brings optimizations
- **Features** – New language features and APIs
- **Support** – LTS versions guarantee support for years

### Compatibility Chain
```
Java 25 (target)
  ↓ requires
Spring Boot 4.0.5 (new framework version)
  ↓ requires
Maven Compiler Plugin 3.11.0 (new compiler)
  ↓ produces
Bytecode compatible with Java 25
```

### What Changed in the Project

#### 1. **pom.xml**
```xml
<!-- Before -->
<java.version>17</java.version>
<spring.boot.version>3.1.6</spring.boot.version>

<!-- After -->
<java.version>25</java.version>
<spring.boot.version>4.0.5</spring.boot.version>
<maven.compiler.plugin.version>3.11.0</maven.compiler.plugin.version>

<!-- Added explicit compiler configuration -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>${maven.compiler.plugin.version}</version>
    <configuration>
        <release>${java.version}</release>
    </configuration>
</plugin>
```

#### 2. **Dockerfile**
```dockerfile
<!-- Before -->
FROM eclipse-temurin:17-jre-alpine

<!-- After -->
FROM eclipse-temurin:25-jre-alpine
```

### Common Issues & Solutions

#### Issue 1: "Unsupported class file major version 69"
**Cause:** Spring Boot version doesn't support Java 25 bytecode
**Solution:** Upgrade to Spring Boot 4.0.5+

#### Issue 2: "Source option 5 is no longer supported"
**Cause:** Maven not configured with target Java version
**Solution:** Add explicit Maven compiler plugin configuration

#### Issue 3: "No main manifest attribute"
**Cause:** JAR not repackaged by Spring Boot plugin
**Solution:** Configure `spring-boot-maven-plugin` with `<goal>repackage</goal>`

---

## Project Structure

```
devops-basics-01/
├── java-sample-app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/javasampleapp/
│   │       │       ├── JavaSampleAppApplication.java (Main entry point)
│   │       │       └── ColorController.java (REST endpoints)
│   │       └── resources/
│   │           └── application.properties (Spring Boot config)
│   ├── target/
│   │   ├── classes/ (Compiled Java bytecode)
│   │   └── java-sample-app-0.0.1-SNAPSHOT.jar (Executable JAR)
│   ├── pom.xml (Maven configuration)
│   ├── Dockerfile (Container definition)
│   └── README.md
├── .github/
│   └── java-upgrade/
│       └── 20260419073858/
│           └── plan.md (Upgrade documentation)
└── README.md
```

### Key Files Explained

#### **pom.xml**
- Defines Maven project metadata
- Lists dependencies (Spring Boot, etc.)
- Configures build plugins
- Sets compiler version and Java target version

#### **Dockerfile**
- Defines how to build the Docker image
- Specifies base OS/runtime
- Copies application JAR
- Exposes network port
- Defines startup command

#### **ColorController.java**
- Spring Boot `@Controller` class
- Defines REST endpoints: `/red`, `/green`, `/blue`
- Each returns a colored HTML page

#### **JavaSampleAppApplication.java**
- Main entry point
- Decorated with `@SpringBootApplication`
- Calls `SpringApplication.run()` to start the application

---

## Key Technologies

### Technology Stack
| Layer | Technology | Version | Purpose |
|-------|-----------|---------|---------|
| **Runtime** | Java | 25 LTS | Execute bytecode |
| **Framework** | Spring Boot | 4.0.5 | Web application framework |
| **Build Tool** | Maven | 3.8.7+ | Compile, test, package |
| **Container** | Docker | 29.4.0+ | Containerize application |
| **Base Image** | Alpine Linux | Latest | Lightweight OS |
| **Server** | Tomcat | Embedded | HTTP server |

### Version Compatibility Matrix
```
┌─────────────┬──────────────────┬──────────────────┬──────────────┐
│ Java Ver.   │ Spring Boot Ver. │ Min Maven Ver.   │ Status       │
├─────────────┼──────────────────┼──────────────────┼──────────────┤
│ 8, 11       │ 2.x              │ 3.6+             │ EOL          │
│ 17          │ 3.x              │ 3.8.1+           │ Supported    │
│ 21          │ 3.2+, 4.x        │ 3.9+             │ Supported    │
│ 25          │ 4.0+             │ 3.9+, 4.0+       │ Latest LTS   │
└─────────────┴──────────────────┴──────────────────┴──────────────┘
```

---

## Step-by-Step Learning Path

### Phase 1: Foundations (1-2 days)
**Learn:** Java basics, Maven, Spring Boot

1. Install JDK 25
2. Write a simple Java program
3. Understand Maven `pom.xml` structure
4. Create a basic Spring Boot app with one REST endpoint
5. Build and run with `mvn spring-boot:run`

### Phase 2: Containerization (1-2 days)
**Learn:** Docker, images, containers

1. Install Docker Desktop
2. Pull a base image: `docker pull alpine:latest`
3. Create your first Dockerfile
4. Build image: `docker build -t my-app:v1 .`
5. Run container: `docker run -p 8080:8080 my-app:v1`
6. Test with curl: `curl http://localhost:8080`

### Phase 3: Integration (1 day)
**Learn:** Combining Java + Spring Boot + Docker

1. Package Spring Boot app as JAR: `mvn clean package`
2. Create Dockerfile that copies the JAR
3. Build Docker image
4. Run in container
5. Verify endpoints respond

### Phase 4: Upgrade Project (1-2 days)
**Learn:** Practical upgrade scenario

1. Identify current versions in `pom.xml`
2. Research compatibility requirements
3. Update `pom.xml` with new versions
4. Handle compilation errors
5. Update `Dockerfile` base image
6. Test end-to-end

### Phase 5: DevOps Practices (Ongoing)
**Learn:** Automation, CI/CD, best practices

1. Version control (`git`)
2. Automated builds (Maven, Docker)
3. Testing strategies
4. Deployment automation
5. Monitoring and logging

---

## Troubleshooting Guide

### Build Issues

#### Problem: Compilation fails with "Source option not supported"
**Root Cause:** Mismatch between Maven compiler and Java version
```xml
<!-- Solution: Add explicit compiler configuration -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
    <configuration>
        <release>25</release>
    </configuration>
</plugin>
```

#### Problem: "Failed to resolve dependency"
**Root Cause:** Dependency not found in Maven Central Repository
**Solution:**
1. Check `.m2/repository` cache
2. Run `mvn clean install`
3. Verify dependency coordinates in `pom.xml`

### Container Issues

#### Problem: Container exits immediately after starting
**Root Cause:** Application crashed (check logs)
```bash
docker logs container-id              # View error messages
docker run -it image-id /bin/sh       # Drop into container shell
```

#### Problem: "Port already in use"
**Root Cause:** Another process uses port 8080
```bash
# Windows: Find process using port 8080
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Stop existing container
docker stop container-id
```

#### Problem: "No route to host"
**Root Cause:** Container not bound to your machine's IP
**Solution:**
```bash
docker run -p 0.0.0.0:8080:8080 app-name   # Bind to 0.0.0.0
# Or access via: http://localhost:8080
```

### Version Issues

#### Problem: "Unsupported class file major version X"
**Root Cause:** Bytecode version exceeds runtime version
| Major Version | Java Version |
|--------------|-------------|
| 65 | Java 21 |
| 66 | Java 22 |
| 69 | Java 25 |

**Solution:** Ensure base image Java version matches compiled bytecode

---

## Best Practices

### 1. **Version Management**
✅ **DO:**
- Use LTS versions (17, 21, 25)
- Pin exact versions in `pom.xml`
- Pin Docker base image tags (`25-jre-alpine`, not `latest`)
- Track version changes in git

❌ **DON'T:**
- Use `latest` tags in production
- Mix major versions (Java 17 + Spring Boot 4.x)
- Update multiple dependencies simultaneously

### 2. **Docker Best Practices**
✅ **DO:**
- Use minimal base images (`-alpine`)
- Run containers as non-root user
- Expose only needed ports
- Use `.dockerignore` to exclude unnecessary files
- Tag images with version: `app:v1.0.0`

❌ **DON'T:**
- Install unnecessary packages
- Use `latest` tag in production
- Run as root
- Create gigantic images

### 3. **Maven Best Practices**
✅ **DO:**
- Use parent POM for shared config
- Organize dependencies clearly
- Run `mvn clean package` for dist builds
- Use `mvn dependency:tree` to analyze dependencies
- Lock plugin versions explicitly

❌ **DON'T:**
- Mix Maven and Gradle in same project
- Leave dependencies unpinned
- Rely on transitive dependency resolution without inspection
- Use deprecated Maven plugins

### 4. **Spring Boot Best Practices**
✅ **DO:**
- Use dependency management from Spring Boot BOM
- Configure application via `application.properties`/`application.yml`
- Use Spring Boot's embedded server
- Package as executable JAR
- Use `@SpringBootTest` for testing

❌ **DON'T:**
- Deploy as WAR unless necessary
- Mix Spring Boot 3.x/4.x without testing
- Store secrets in code; use environment variables
- Disable security without reason

### 5. **Compatibility Checking**
**Before Changing Versions:**
1. Research official compatibility matrix
2. Check Spring Boot release notes
3. Test with simple app first
4. Check for deprecated APIs in changelogs
5. Test full application end-to-end

---

## Teaching Checklist

### For Teaching Others:

#### **Session 1: Concepts (2 hours)**
- [ ] Explain DevOps philosophy
- [ ] Show Java bytecode compilation
- [ ] Introduce Spring Boot benefits
- [ ] Demo Docker image vs. container
- [ ] Q&A

#### **Session 2: Hands-on Maven (2 hours)**
- [ ] Have them create `pom.xml` from scratch
- [ ] Run `mvn clean compile`
- [ ] Show dependency tree
- [ ] Modify dependency version, rebuild
- [ ] Q&A

#### **Session 3: Hands-on Docker (2 hours)**
- [ ] Write simple Dockerfile together
- [ ] Build image, run container
- [ ] Modify image, rebuild
- [ ] Scale to multiple containers
- [ ] Q&A

#### **Session 4: Real Project (3 hours)**
- [ ] Walk through current `pom.xml`
- [ ] Identify upgrade opportunity
- [ ] Change versions together
- [ ] Handle compile errors
- [ ] Update Docker image
- [ ] Test end-to-end
- [ ] Q&A

#### **Session 5: DevOps Practices (2 hours)**
- [ ] Introduction to CI/CD
- [ ] Git version control
- [ ] Automated tests
- [ ] Deployment strategies
- [ ] Q&A

---

## Quick Reference Commands

### Maven
```bash
mvn clean package                      # Full build
mvn clean compile                      # Compile only
mvn clean test                         # Run tests
mvn dependency:tree                    # Show dependencies
mvn spring-boot:run                    # Run app directly
```

### Docker
```bash
docker build -t app:v1 .               # Build image
docker run -p 8080:8080 app:v1         # Run container
docker exec -it container-id /bin/sh   # Shell into container
docker logs container-id               # View logs
docker stop container-id               # Stop container
```

### Java & Compilation
```bash
java -version                          # Check Java version
javac HelloWorld.java                  # Compile source
java HelloWorld                        # Run bytecode
java -jar app.jar                      # Run executable JAR
```

---

## Summary

This project taught:
1. **DevOps mindset** – Automation, collaboration, continuous improvement
2. **Practical Java** – Understanding versions, bytecode, frameworks
3. **Containerization** – Docker for consistency across environments
4. **Real-world upgrade** – Handling breaking changes systematically
5. **End-to-end ownership** – From code to running container

**Key Takeaway:** Modern development isn't just about writing code; it's about building, testing, containerizing, and deploying it reliably every time.

