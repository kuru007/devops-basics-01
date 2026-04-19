# End-to-End Deployment Workflow: From Git Init to Production

## Overview

This document shows the **complete journey** of deploying an application:
- Starting from an empty directory
- Creating project files
- Version controlling with git
- Building locally
- Creating Docker containers
- Pushing to registry
- Deploying to production

**This is what a real DevOps process looks like.**

---

## Table of Contents

1. [Phase 0: Initialize Empty Project](#phase-0-initialize-empty-project)
2. [Phase 1: Create Project Files](#phase-1-create-project-files)
3. [Phase 2: Local Development & Testing](#phase-2-local-development--testing)
4. [Phase 3: Version Control with Git](#phase-3-version-control-with-git)
5. [Phase 4: Containerize Your Application](#phase-4-containerize-your-application)
6. [Phase 5: Build & Test Container Locally](#phase-5-build--test-container-locally)
7. [Phase 6: Push to Container Registry](#phase-6-push-to-container-registry)
8. [Phase 7: Automated CI/CD Pipeline](#phase-7-automated-cicd-pipeline)
9. [Phase 8: Deploy to Production](#phase-8-deploy-to-production)
10. [Phase 9: Monitor & Maintain](#phase-9-monitor--maintain)
11. [Phase 10: Update & Rollback](#phase-10-update--rollback)
12. [Troubleshooting Each Phase](#troubleshooting-each-phase)

---

## Phase 0: Initialize Empty Project

**Goal:** Set up the basic project directory structure and git

### Step 1: Create Project Directory

```bash
# Create project folder
mkdir my-app
cd my-app

# Verify you're in the right place
pwd
# Output: /path/to/my-app
```

### Step 2: Initialize Git Repository

```bash
# Initialize git (creates .git folder)
git init

# Check status
git status
# Output:
# On branch master
# No commits yet
# nothing to commit
```

**What happened:**
- Git created a hidden `.git/` folder
- This folder tracks all version history
- You're now on the `master` (or `main`) branch
- Ready to start tracking files

### Step 3: Create .gitignore

**What:** A file that tells git which files to ignore

```bash
# Create .gitignore
cat > .gitignore << 'EOF'
# IDE
.vscode/
.idea/

# Build artifacts
target/
build/
node_modules/

# Docker
.dockerignore

# Environment
.env
.env.local

# OS
.DS_Store
Thumbs.db

# Logs
*.log
EOF

# Verify
cat .gitignore
```

### Step 4: Create README.md

```bash
# Create project documentation
cat > README.md << 'EOF'
# My App

A Java Spring Boot application deployed with Docker.

## Quick Start

```
docker run -p 8080:8080 my-app:latest
```

## Development

```
mvn clean package
docker build -t my-app .
docker run -p 8080:8080 my-app
```
EOF
```

**Initial Directory Structure:**

```
my-app/
├── .git/              (hidden, created by git init)
├── .gitignore         (tells git what to ignore)
└── README.md          (project documentation)
```

---

## Phase 1: Create Project Files

**Goal:** Create the actual application files

### Step 1: Create Java/Spring Boot Project Structure

```bash
# Create directory structure for Maven project
mkdir -p src/main/java/com/example/myapp
mkdir -p src/main/resources
mkdir -p src/test/java/com/example/myapp

# Directory tree:
# my-app/
# ├── src/
# │   ├── main/
# │   │   ├── java/com/example/myapp/
# │   │   │   ├── MyApp.java
# │   │   │   └── Controller.java
# │   │   └── resources/
# │   │       └── application.properties
# │   └── test/
# │       └── java/com/example/myapp/
```

### Step 2: Create pom.xml (Maven Configuration)

```bash
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>my-app</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.source>25</maven.compiler.source>
        <maven.compiler.target>25</maven.compiler.target>
        <spring.boot.version>4.0.5</spring.boot.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring.boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
    </dependencies>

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
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring.boot.version}</version>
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
</project>
EOF
```

### Step 3: Create Java Application File

```bash
cat > src/main/java/com/example/myapp/MyApp.java << 'EOF'
package com.example.myapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyApp {
    public static void main(String[] args) {
        SpringApplication.run(MyApp.class, args);
    }
}
EOF
```

### Step 4: Create REST Controller

```bash
cat > src/main/java/com/example/myapp/Controller.java << 'EOF'
package com.example.myapp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {
    @GetMapping("/")
    public String hello() {
        return "Hello from My App!";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
EOF
```

### Step 5: Create application.properties

```bash
cat > src/main/resources/application.properties << 'EOF'
spring.application.name=my-app
server.port=8000
logging.level.root=INFO
EOF
```

**Directory Structure After Phase 1:**

```
my-app/
├── src/
│   ├── main/
│   │   ├── java/com/example/myapp/
│   │   │   ├── MyApp.java
│   │   │   └── Controller.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .git/
├── .gitignore
├── README.md
└── pom.xml
```

---

## Phase 2: Local Development & Testing

**Goal:** Compile, test, and run application locally

### Step 1: Compile Project

```bash
# Compile Java code
mvn clean compile

# Output should show:
# BUILD SUCCESS
```

**What happened:**
- `mvn clean` → Removed old build artifacts
- `mvn compile` → Compiled Java code into bytecode
- `.class` files created in `target/classes/`

### Step 2: Run Tests

```bash
# Run unit tests
mvn test

# Output should show:
# BUILD SUCCESS
# Tests run: X, Failures: 0, Errors: 0
```

### Step 3: Package Application (Build JAR)

```bash
# Create executable JAR
mvn clean package

# Output should show:
# BUILD SUCCESS
# Building jar: target/my-app-1.0.0.jar

# Verify JAR exists
ls -lh target/my-app-1.0.0.jar
```

### Step 4: Run Application Locally

```bash
# Run the JAR file
java -jar target/my-app-1.0.0.jar

# Output should show:
# [main] INFO org.springframework.boot.StartupInfoLogger : Started MyApp
# [main] INFO org.springframework.boot.StartupInfoLogger : Tomcat started
# [main] INFO org.springframework.boot.StartupInfoLogger : Started MyApp in X.XXX seconds

# Application is now running on http://localhost:8000
```

### Step 5: Test the Application

```bash
# In another terminal, test the endpoint
curl http://localhost:8000/
# Output: Hello from My App!

curl http://localhost:8000/health
# Output: OK
```

**Success! Application works locally.**

Stop the application: Press `Ctrl+C` in the terminal

---

## Phase 3: Version Control with Git

**Goal:** Track code changes and maintain history

### Step 1: Check Current Status

```bash
# See what git knows about
git status

# Output should show:
# Untracked files:
#   (use "git add <file>..." to include in what will be committed)
#         README.md
#         pom.xml
#         src/
```

### Step 2: Add Files to Staging

```bash
# Add all files to staging area
git add -A

# Or add specific files
git add README.md pom.xml src/

# Check status again
git status

# Output should show:
# Changes to be committed:
#   (use "git rm --cached <file>..." to unstage)
#         new file: README.md
#         new file: pom.xml
#         new file: src/main/java/...
```

**What is "staging"?**
- Git has 3 areas: Working (your edits) → Staging (ready to commit) → Repository (committed history)
- `git add` moves files from working to staging
- Only staged files will be committed

### Step 3: Commit to Local Repository

```bash
# Create first commit
git commit -m "Initial project setup: Spring Boot app with REST endpoints"

# Output should show:
# [master (root-commit) a1b2c3d] Initial project setup: Spring Boot app with REST endpoints
#  5 files changed, 150 insertions(+)
#  create mode 100644 README.md
#  create mode 100644 pom.xml
#  ...

# Verify commit
git log --oneline

# Output:
# a1b2c3d Initial project setup: Spring Boot app with REST endpoints
```

**What happened:**
- Commit snapshot saved to `.git/`
- Each commit has unique ID (a1b2c3d)
- Commit message describes what changed

### Step 4: View Commit History

```bash
# See detailed commit history
git log

# Output shows:
# commit a1b2c3d... (HEAD -> master)
# Author: Your Name <your@email.com>
# Date:   Fri Apr 19 10:30:00 2026 +0000
#     Initial project setup: Spring Boot app with REST endpoints

# See one-line summary
git log --oneline

# See changes in a commit
git show a1b2c3d
```

### Step 5: Edit Code and Create Second Commit

```bash
# Modify a file
echo "" >> src/main/java/com/example/myapp/Controller.java

# Check what changed
git status

# Output:
# modified: src/main/java/com/example/myapp/Controller.java

# View exact changes
git diff src/main/java/com/example/myapp/Controller.java

# Stage the change
git add src/main/java/com/example/myapp/Controller.java

# Commit
git commit -m "Add trailing newline to Controller"

# View history
git log --oneline

# Output shows 2 commits:
# x2y3z4a Add trailing newline to Controller
# a1b2c3d Initial project setup: Spring Boot app with REST endpoints
```

**Commit Workflow:**

```
Edit files
    ↓
git status (what changed?)
    ↓
git diff (exact changes)
    ↓
git add (stage for commit)
    ↓
git commit -m (save to history)
    ↓
git log (verify it's saved)
```

---

## Phase 4: Containerize Your Application

**Goal:** Create Docker image so application runs anywhere

### Step 1: Create Dockerfile

```bash
cat > Dockerfile << 'EOF'
# Multi-stage build

# Stage 1: Build JAR
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app
COPY pom.xml .
COPY src src/
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/my-app-1.0.0.jar app.jar

EXPOSE 8000
ENV JAVA_OPTS="-Xmx512m"

ENTRYPOINT ["java", "-jar", "app.jar"]
EOF

# Verify
cat Dockerfile
```

### Step 2: Create .dockerignore

```bash
# Tell Docker what to ignore during build
cat > .dockerignore << 'EOF'
.git
.gitignore
.vscode
target
*.log
EOF
```

### Step 3: Understand the Dockerfile

```
FROM maven:3.9-eclipse-temurin-25 AS builder
  ↓ Start with Maven + Java 25 (build tools)
  ↓ Name this stage "builder"

WORKDIR /app
  ↓ Set working directory inside container

COPY pom.xml .
  ↓ Copy pom.xml from host to container

COPY src src/
  ↓ Copy source code

RUN mvn clean package -DskipTests
  ↓ Compile and package (creates JAR)
  ↓ Result: /app/target/my-app-1.0.0.jar

───────────────────────────────────────

FROM eclipse-temurin:25-jre-alpine
  ↓ New stage: start with just Java runtime (not build tools)
  ↓ Result: smaller image (150 MB instead of 800 MB)

COPY --from=builder /app/target/my-app-1.0.0.jar app.jar
  ↓ Copy JAR from builder stage to this stage

EXPOSE 8000
  ↓ Document that app listens on port 8000

ENTRYPOINT ["java", "-jar", "app.jar"]
  ↓ Command to run when container starts
```

### Step 4: Commit Dockerfile to Git

```bash
# Stage new files
git add Dockerfile .dockerignore

# Commit
git commit -m "Add Docker configuration for containerization"

# Verify
git log --oneline
```

---

## Phase 5: Build & Test Container Locally

**Goal:** Build Docker image and verify it runs

### Step 1: Build Docker Image

```bash
# Build image (takes 1-2 minutes first time, faster with cache)
docker build -t my-app:1.0.0 .

# Output should show:
# [+] Building 25.3s (15/15) FINISHED
# ...
# => [2/2] COPY --from=builder /app/target/my-app-1.0.0.jar app.jar
# => exporting to image
# => => naming to docker.io/library/my-app:1.0.0
# => => writing image sha256:abc123def456...

# Verify image exists
docker images

# Output shows:
# REPOSITORY  TAG      IMAGE ID      CREATED        SIZE
# my-app      1.0.0    abc123def456  X seconds ago   150MB
```

**What happened:**
- Docker read Dockerfile
- Executed each instruction
- Created layers (cached for future builds)
- Tagged image as `my-app:1.0.0`

### Step 2: Run Container

```bash
# Run the container
docker run -d -p 8000:8000 --name my-app-test my-app:1.0.0

# Output:
# abc123def456... (container ID)

# Check if running
docker ps

# Output:
# CONTAINER ID  IMAGE         COMMAND                 STATUS
# abc123def456  my-app:1.0.0  "java -jar app.jar"    Up X seconds
```

### Step 3: Test Container

```bash
# Wait a few seconds for startup
sleep 3

# Test endpoint
curl http://localhost:8000/
# Output: Hello from My App!

curl http://localhost:8000/health
# Output: OK

# View logs
docker logs my-app-test
```

### Step 4: Stop Container

```bash
# Stop gracefully
docker stop my-app-test

# Verify it's stopped
docker ps
# (should be empty)

# See all containers (including stopped)
docker ps -a
```

**Success! Docker image works.**

---

## Phase 6: Push to Container Registry

**Goal:** Upload image to registry so others can pull and run it

### Step 1: Set Up Container Registry

**Options:**
- Docker Hub (public, free)
- Private registry (Azure Container Registry, AWS ECR, etc.)
- Self-hosted (Harbor)

**Example: Docker Hub**

```bash
# Create account at Docker Hub (docker.io)
# Username: my-username

# Login to Docker Hub
docker login
# Enter username and password
```

### Step 2: Tag Image for Registry

```bash
# Tag image with registry path
docker tag my-app:1.0.0 my-username/my-app:1.0.0

# Verify
docker images

# Output shows both tags pointing to same image:
# REPOSITORY              TAG      IMAGE ID      SIZE
# my-username/my-app      1.0.0    abc123def456  150MB
# my-app                  1.0.0    abc123def456  150MB
```

### Step 3: Push to Registry

```bash
# Push to Docker Hub
docker push my-username/my-app:1.0.0

# Output:
# The push refers to repository [docker.io/my-username/my-app]
# ...
# 1.0.0: digest: sha256:xyz789...

# Verify on Docker Hub website
# https://hub.docker.com/r/my-username/my-app
```

### Step 4: Test Pull from Another Machine

```bash
# Simulate another machine, delete local image
docker rmi my-username/my-app:1.0.0

# Pull from registry
docker pull my-username/my-app:1.0.0

# Output:
# 1.0.0: Pulling from my-username/my-app
# ...
# Status: Downloaded newer image for my-username/my-app:1.0.0

# Verify image exists
docker images
```

**Success! Anyone can now pull and run your image.**

---

## Phase 7: Automated CI/CD Pipeline

**Goal:** Automatically build, test, and deploy on each code change

### Understanding CI/CD

```
CI = Continuous Integration
├─ Every commit triggers automatic build & test
├─ If tests fail, block the merge
└─ Catch bugs early

CD = Continuous Deployment/Delivery
├─ If CI passes, automatically deploy
├─ Or prepare for manual approval before deploy
└─ Get changes to production faster
```

### Typical Pipeline Flow

```
Developer commits code to git
  ↓
"push" event triggers CI/CD
  ↓
Pull code from git
  ↓
Run tests (mvn test)
  ↓
If tests FAIL:
  └─→ Stop, notify developer
  
If tests PASS:
  ↓
Build Docker image (docker build)
  ↓
Push to registry (docker push)
  ↓
Deploy to production (kubernetes apply, docker run, etc.)
  ↓
Verify deployment
  ↓
Send notification: "Deployed successfully!"
```

### Step 1: Create GitHub Actions Workflow (Example)

**GitHub Actions** is a free CI/CD tool included with GitHub repositories

```bash
# Create workflow directory
mkdir -p .github/workflows

# Create workflow file
cat > .github/workflows/deploy.yml << 'EOF'
name: Build and Deploy

on:
  push:
    branches: [main, master]

env:
  REGISTRY: docker.io
  IMAGE_NAME: my-username/my-app

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      # Step 1: Checkout code
      - name: Checkout code
        uses: actions/checkout@v3

      # Step 2: Set up Java
      - name: Set up Java
        uses: actions/setup-java@v3
        with:
          java-version: '25'
          distribution: 'temurin'

      # Step 3: Build with Maven
      - name: Build with Maven
        run: mvn clean package

      # Step 4: Build Docker image
      - name: Build Docker image
        run: docker build -t ${{ env.IMAGE_NAME }}:latest .

      # Step 5: Login to Docker Registry
      - name: Login to Docker Hub
        uses: docker/login-action@v2
        with:
          username: ${{ secrets.DOCKER_USERNAME }}
          password: ${{ secrets.DOCKER_PASSWORD }}

      # Step 6: Push to Docker Registry
      - name: Push to Docker Hub
        run: docker push ${{ env.IMAGE_NAME }}:latest

      # Step 7: Deploy
      - name: Deploy to production
        run: |
          # Example: restart container on deployment server
          echo "Deploying to production..."
          # docker pull ${{ env.IMAGE_NAME }}:latest
          # docker run -d -p 8000:8000 ...
EOF

# View the workflow
cat .github/workflows/deploy.yml
```

### Step 2: Commit Workflow

```bash
# Add workflow to git
git add .github/workflows/deploy.yml

# Commit
git commit -m "Add CI/CD pipeline with GitHub Actions"

# Verify
git log --oneline
```

### Step 3: Push to GitHub

```bash
# After pushing to GitHub, workflow automatically triggers
git push origin master

# GitHub Actions starts:
# 1. Pulls your code
# 2. Runs all steps
# 3. Shows results in GitHub UI
# 4. Deploys if successful
```

**Result:**
- Every commit automatically builds and deploys
- No manual steps needed
- Developers just `git push`
- Everything else is automatic

---

## Phase 8: Deploy to Production

**Goal:** Get application running on production server

### Option 1: Docker Compose (Simple, Single Server)

**Setup on production server:**

```bash
# On production server:
mkdir -p /opt/my-app
cd /opt/my-app

# Create docker-compose.yml
cat > docker-compose.yml << 'EOF'
version: '3'
services:
  app:
    image: my-username/my-app:latest
    ports:
      - "8000:8000"
    environment:
      JAVA_OPTS: "-Xmx512m"
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8000/health"]
      interval: 30s
      timeout: 10s
      retries: 3
EOF

# Start application
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f app
```

### Option 2: Kubernetes (Enterprise, Multi-Server)

**Kubernetes manifest:**

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: my-app
spec:
  replicas: 3  # Run 3 instances
  selector:
    matchLabels:
      app: my-app
  template:
    metadata:
      labels:
        app: my-app
    spec:
      containers:
      - name: app
        image: my-username/my-app:latest
        ports:
        - containerPort: 8000
        resources:
          limits:
            memory: "512Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /health
            port: 8000
          initialDelaySeconds: 30
          periodSeconds: 10

---
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: my-app-service
spec:
  selector:
    app: my-app
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8000
  type: LoadBalancer
```

**Deploy to Kubernetes:**

```bash
# Apply deployment
kubectl apply -f deployment.yaml

# Apply service
kubectl apply -f service.yaml

# Check deployment
kubectl get pods

# Check service
kubectl get svc
```

---

## Phase 9: Monitor & Maintain

**Goal:** Keep application healthy in production

### Step 1: Set Up Monitoring

```bash
# View logs from all instances
docker-compose logs -f

# Or in Kubernetes:
kubectl logs -f deployment/my-app

# Monitor resource usage
docker stats

# Or in Kubernetes:
kubectl top pod
```

### Step 2: Health Checks

```bash
# Regular health endpoint test
curl http://localhost:8000/health
# Output: OK

# In Docker Compose (healthcheck configured):
docker-compose ps
# STATUS shows: "Up X seconds (healthy)"

# Manual check
docker ps --format "table {{.Names}}\t{{.Status}}"
```

### Step 3: Set Up Alerts

**Example: Alert if app is down**

```bash
#!/bin/bash
# Simple health check script

while true; do
  response=$(curl -s http://localhost:8000/health)
  
  if [ "$response" != "OK" ]; then
    echo "ALERT: App is unhealthy!"
    # Send email, Slack message, etc.
    curl -X POST https://hooks.slack.com/... \
      -d '{"text": "App health check failed"}'
  fi
  
  sleep 30  # Check every 30 seconds
done
```

### Step 4: View Logs

```bash
# Recent logs
docker logs --tail 100 my-app-test

# Stream logs in real-time
docker logs -f my-app-test

# Logs with timestamps
docker logs -t --tail 50 my-app-test

# Or in Kubernetes:
kubectl logs -f pod/my-app-xyz123
```

---

## Phase 10: Update & Rollback

**Goal:** Deploy new version or revert to previous version

### Scenario 1: Deploy New Version

```bash
# In source code, make changes
# Commit and push
git commit -am "Add new feature"
git push origin master

# GitHub Actions automatically:
# 1. Builds new version
# 2. Pushes as my-username/my-app:latest
# 3. Deploys to production

# Production sees new version immediately
curl http://localhost:8000/
# Output: Shows new feature
```

### Scenario 2: Emergency Rollback

**Problem: New version has bugs, need to go back to previous version**

```bash
# Docker Compose: Stop and restart with old image
docker-compose down
docker pull my-username/my-app:v1.0.0  # Previous version
docker run -d -p 8000:8000 \
  my-username/my-app:v1.0.0

# Or update docker-compose.yml:
# image: my-username/my-app:v1.0.0

docker-compose up -d

# In Kubernetes:
kubectl set image deployment/my-app \
  app=my-username/my-app:v1.0.0

# Rollback is instant (seconds)
```

### Scenario 3: Blue-Green Deployment (Zero Downtime)

```
Blue environment (current production):
├─ Version 1.0.0
├─ 5 instances running
└─ Processing all traffic

Green environment (new version):
├─ Version 2.0.0
├─ 5 instances (not receiving traffic yet)
└─ Ready and tested

Switchover:
├─ Load balancer switches traffic from Blue to Green
├─ Blue instances still running (safety net)
├─ If Green has issues, switch back instantly
└─ Once stable for 24 hours, shut down Blue

Result: Zero downtime, instant rollback capability
```

---

## Troubleshooting Each Phase

### Phase 0-1: Project Setup Issues

| Problem | Solution |
|---------|----------|
| `git: command not found` | Install Git; `git --version` to verify |
| `mkdir: cannot create directory` | Check permissions; use absolute path |
| `No such file or directory` | Verify directory exists; `ls` to check |

### Phase 2: Build Issues

| Problem | Solution |
|---------|----------|
| `mvn: command not found` | Install Maven; `mvn --version` to verify |
| `Java not found` | Install JDK; `java --version` to verify |
| `BUILD FAILURE` | Check error message; usually dependency issue |
| `Tests failed` | Fix code or skip tests: `mvn package -DskipTests` |

### Phase 3: Git Issues

| Problem | Solution |
|---------|----------|
| `Not a git repository` | Run `git init` in project root |
| `Permission denied` | Check directory permissions; `chmod 755` |
| `fatal: bad default revision 'HEAD'` | You haven't committed yet; add files and commit |
| `Your branch is ahead of 'origin/master'` | Run `git push` to upload commits |

### Phase 4-5: Docker Issues

| Problem | Solution |
|---------|----------|
| `docker: command not found` | Install Docker Desktop |
| `Cannot connect to Docker daemon` | Start Docker Desktop application |
| `Build fails with 'Dockerfile not found'` | Ensure Dockerfile in current directory |
| `Image build takes too long` | First build is slow; builds 2-5 seconds after (cache) |
| `Port already in use` | Use different port: `-p 9000:8000` |
| `no main manifest attribute` | Ensure Spring Boot repackage goal configured |

### Phase 6: Registry Issues

| Problem | Solution |
|---------|----------|
| `authentication required` | Run `docker login` and provide credentials |
| `denied: access denied` | Check username and permissions |
| `image not found` | Verify correct tag; `docker images` |
| `push takes too long` | Normal for first push; network speed dependent |

### Phase 7-8: CI/CD & Deployment

| Problem | Solution |
|---------|----------|
| `Pipeline fails` | Check error logs in GitHub Actions; usually build failure |
| `Docker pull fails` | Verify image pushed to registry |
| `Health check fails` | Check if app is actually running: `docker logs app` |
| `404 Not Found` | Wrong endpoint; check Controller.java routes |
| `Connection refused` | Port not mapped; verify `-p 8000:8000` |

---

## Complete Workflow Summary

```
START: Empty Directory
  ↓
$ git init
  ↓
Create files: pom.xml, Dockerfile, Java code
  ↓
$ git add -A && git commit
  ↓
$ mvn clean package (build locally)
  ↓
$ docker build (create image)
  ↓
$ docker run (test locally)
  ↓
$ docker push (upload to registry)
  ↓
$ git push (upload to GitHub)
  ↓
GitHub Actions automatically:
  ├─ Builds
  ├─ Tests
  ├─ Pushes Docker image
  └─ Deploys to production
  ↓
curl http://production-app (verify running)
  ↓
Monitor & maintain
  ↓
When ready for update:
  └─ Commit → Push → Auto-deploys → Done
```

---

## Quick Reference: Commands for Each Phase

```bash
# Phase 0: Initialize
git init
git add -A
git commit -m "Initial commit"

# Phase 2: Local Development
mvn clean package
java -jar target/my-app-1.0.0.jar

# Phase 5: Docker Local
docker build -t my-app:1.0.0 .
docker run -p 8000:8000 my-app:1.0.0
docker logs -f container-id

# Phase 6: Push to Registry
docker login
docker tag my-app:1.0.0 my-username/my-app:1.0.0
docker push my-username/my-app:1.0.0

# Phase 8: Deploy
docker-compose up -d
docker-compose ps
docker-compose logs -f

# Phase 10: Update
git commit -am "New version"
git push origin master
# (CI/CD automatically deploys)

# Phase 10: Rollback
docker pull my-username/my-app:v1.0.0
docker run -p 8000:8000 my-username/my-app:v1.0.0
```

---

## Key Concepts to Understand

### Version Control (Git)

**Why use it?**
- Track all code changes
- Revert to old versions if needed
- Collaborate with team
- History of who changed what

**Key commands:**
- `git init` – Start tracking project
- `git add` – Stage changes
- `git commit` – Save to history
- `git log` – View history
- `git push` – Upload to server

### Containerization (Docker)

**Why use it?**
- Same app runs everywhere
- No "works on my machine" issues
- Easy to share and deploy
- Reproducible environments

**Key concepts:**
- Image – Blueprint (immutable)
- Container – Running instance
- Registry – Place to store images
- Layer – Snapshot in image

### Continuous Integration/Deployment (CI/CD)

**Why use it?**
- Automatic testing on every commit
- Automatic deployment on success
- Consistent, predictable process
- Faster feedback on failures

**Key flow:**
- Code commit → Trigger pipeline → Build → Test → Deploy → Done

---

## From Zero to Production

**Timeline:**

```
Day 1:
├─ 10 min: Create project directory, git init
├─ 20 min: Write Java code
├─ 15 min: Build and test locally
└─ 10 min: First git commit

Day 2:
├─ 20 min: Create Dockerfile
├─ 15 min: Build Docker image locally
├─ 10 min: Test container
└─ 10 min: Push to registry

Day 3:
├─ 15 min: Set up GitHub repo
├─ 15 min: Create GitHub Actions workflow
├─ 20 min: Deploy to production server
└─ 10 min: Verify running

Total: 3 days effort
Result: Professional DevOps pipeline from scratch
```

---

## Hands-On Exercise

**Complete this workflow yourself:**

1. Create empty directory: `mkdir practice-app && cd practice-app`
2. Initialize git: `git init`
3. Create pom.xml (from Phase 1)
4. Create Java files (from Phase 1)
5. Compile: `mvn clean package`
6. Create Dockerfile (from Phase 4)
7. Build image: `docker build -t practice-app:1.0.0 .`
8. Run container: `docker run -p 8000:8000 practice-app:1.0.0`
9. Commit: `git commit -am "Initial project"`
10. Push: `git push` (if GitHub repo set up)

**Success Criteria:**
- ✅ Project compiles
- ✅ Tests pass
- ✅ Docker image builds
- ✅ Container runs
- ✅ HTTP endpoint responds
- ✅ Git history shows commits

---

## Next Steps

After mastering this workflow:

1. **Advanced Git:** Branches, merging, pull requests
2. **Advanced Docker:** Multi-container apps, Docker Compose
3. **Container Orchestration:** Kubernetes basics
4. **CI/CD Advanced:** Complex pipelines, multiple environments
5. **Infrastructure:** Terraform, cloud deployment
6. **Monitoring:** Prometheus, Grafana, alerting
7. **Security:** Image scanning, secrets management

---

**This is the complete journey from empty directory to production deployment.**

Questions? This document explains the "why" behind each step in the DevOps lifecycle.

