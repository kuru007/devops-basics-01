# Assessment Questions & Learning Exercises

Use these questions to test understanding and reinforce learning.

---

## Level 1: Foundations (Easy)

### Java & Compilation

**Q1.1:** What does "bytecode" mean?
- A) Machine code executed by CPU
- B) Source code written by developers
- C) Intermediate code that runs on the JVM
- D) Compiled executable file

**Answer:** C

**Q1.2:** Why is Java called "Write Once, Run Anywhere"?
- A) Java code only needs to be written once and reused
- B) Bytecode compiles identically on all operating systems
- C) Java runs on Linux, Windows, and macOS
- D) All of the above

**Answer:** D

**Q1.3:** What is the role of the JVM?
- A) Compile Java source code to bytecode
- B) Translate bytecode to machine code for the OS
- C) Manage memory and garbage collection
- D) B and C

**Answer:** D

### Maven Basics

**Q1.4:** What does `pom.xml` stand for?
- A) Project on Maven
- B) Project Object Model
- C) Package Operator Module
- D) Program Organization Manual

**Answer:** B

**Q1.5:** What command compiles Java source code?
- A) `mvn build`
- B) `mvn package`
- C) `mvn compile`
- D) `mvn install`

**Answer:** C

**Q1.6:** Where does Maven store downloaded libraries?
- A) In the project folder
- B) In `~/.m2/repository`
- C) On Maven Central Repository
- D) In the Java installation folder

**Answer:** B

### Docker Basics

**Q1.7:** What is the difference between a Docker image and a container?
- A) They're the same thing
- B) Image is a blueprint; container is a running instance
- C) Container is static; image is dynamic
- D) Image runs; container is for testing

**Answer:** B

**Q1.8:** Can you run multiple containers from a single image?
- A) No, each image supports only one container
- B) Yes, unlimited containers from one image
- C) Only if you compile the image twice
- D) Only on production servers

**Answer:** B

**Q1.9:** What does `docker build` do?
- A) Builds a container from `docker-compose.yml`
- B) Compiles Java source code
- C) Creates an image from a Dockerfile
- D) Runs a container in the background

**Answer:** C

---

## Level 2: Intermediate

### Compatibility & Versioning

**Q2.1:** Why can't Spring Boot 3.1.6 compile Java 25 bytecode?
- A) Spring Boot is too old
- B) Java 25 uses bytecode format (major version 69) that Spring Boot 3.1.6 doesn't understand
- C) There's a bug in Spring Boot
- D) Maven wasn't configured correctly

**Answer:** B

**Q2.2:** What's the minimum Spring Boot version for Java 25?
- A) 3.1.6
- B) 3.2.0
- C) 4.0.0
- D) 5.0.0

**Answer:** C

**Q2.3:** Why must you update both Java AND Spring Boot together?
- A) They're released on the same day
- B) Framework compatibility requires matching versions
- C) Maven requires it
- D) Docker doesn't support mixing versions

**Answer:** B

### pom.xml Configuration

**Q2.4:** What does this configuration do?
```xml
<configuration>
    <release>25</release>
</configuration>
```
- A) Releases version 25 to production
- B) Configures the compiler to generate Java 25 bytecode
- C) Downloads Java 25
- D) Enables testing

**Answer:** B

**Q2.5:** Why add this plugin to pom.xml?
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    ...
</plugin>
```
- A) To speed up builds
- B) To explicitly control compiler version and Java target
- C) Maven automatically uses it without declaring
- D) Only needed on Linux

**Answer:** B

**Q2.6:** What's the purpose of `spring-boot-dependencies` in `<dependencyManagement>`?
- A) Lists all dependencies your app uses
- B) Imports version numbers for compatible libraries
- C) Configures which libraries to exclude
- D) Specifies build order

**Answer:** B

### Docker & Containerization

**Q2.7:** What's the advantage of using `-alpine` in the base image?
- A) Alpine Linux has more features
- B) Alpine images are smaller and load faster
- C) Required for Java 25
- D) Improves security

**Answer:** B

**Q2.8:** What does `EXPOSE 8080` in Dockerfile do?
- A) Opens port 8080 to the internet
- B) Documents which port the app uses (for reference)
- C) Automatically maps port 8080
- D) Configures the firewall

**Answer:** B

**Q2.9:** If your JAR is not recognized as an executable after `docker build`, what's likely missing?
- A) Wrong base image
- B) `ENTRYPOINT` instruction
- C) Spring Boot's `<goal>repackage</goal>` in Maven plugin
- D) B and C

**Answer:** D

---

## Level 3: Advanced

### Architecture & Design

**Q3.1:** Why separate build-time Java (JDK) from runtime Java (JRE) in Docker?
- A) JRE is smaller and has only what's needed to run code
- B) JDK takes more disk space than needed in production
- C) Build containers use `eclipse-temurin:25-jdk`; production uses `eclipse-temurin:25-jre`
- D) All of the above

**Answer:** D

**Q3.2:** What's the benefit of containerizing a Spring Boot app?
- A) App runs identically on any machine with Docker
- B) Easier deployment and scaling
- C) Isolation from other apps
- D) All of the above

**Answer:** D

### Troubleshooting

**Q3.3:** You see: "Source option 5 is no longer supported. Use 8 or later."

What's the root cause?
- A) Java version too old
- B) Maven compiler default target is Java 5; not explicitly configured
- C) Spring Boot 4.0 doesn't support Java 5
- D) Docker base image is wrong

**Answer:** B

**Q3.4:** Your app builds successfully but container won't start. Where do you check?
- A) `docker logs container-id`
- B) `docker inspect container-id`
- C) Both A and B
- D) Rebuild the entire image

**Answer:** C

**Q3.5:** You want to test if your app works before committing. What's the best workflow?
- A) Compile, package, build image, run container, test endpoint
- B) Commit first, then test
- C) Only test in production
- D) Skip testing for faster deployment

**Answer:** A

---

## Hands-On Exercises

### Exercise 1: Modify the App (Medium)

**Objective:** Change Spring Boot version and verify compatibility

**Steps:**
1. Open `pom.xml`
2. Change `<spring.boot.version>` from `4.0.5` to `3.3.0`
3. Try to build: `docker run ... mvn clean compile`
4. Observe the error
5. Change back to `4.0.5` and verify it builds

**Learning:** Understanding version dependencies

**Time:** 15 minutes

### Exercise 2: Build Docker Image from Scratch (Hard)

**Objective:** Write a Dockerfile for a different Java app

**Steps:**
1. Create a new folder `test-app`
2. Create a simple Spring Boot app JAR (or use the existing one)
3. Write a Dockerfile from scratch that:
   - Uses `eclipse-temurin:25-jre-alpine` base
   - Copies the JAR
   - Exposes port 8080
   - Sets ENTRYPOINT to run the JAR
4. Build: `docker build -t test-app:v1 .`
5. Run: `docker run -p 8080:8080 test-app:v1`
6. Test endpoint

**Learning:** Complete Docker workflow

**Time:** 30 minutes

### Exercise 3: Upgrade a Downgraded App (Hard)

**Objective:** Simulate upgrading a Java 17 app to Java 25

**Steps:**
1. Copy `java-sample-app` to a new folder `java-sample-app-old`
2. In `pom.xml`:
   - Revert Java to 17
   - Revert Spring Boot to 3.1.6
3. Try to build with Java 25: `docker run ... maven:eclipse-temurin:25 mvn clean package`
4. Observe the error
5. Go back to `java-sample-app` and study the fixes
6. Apply those fixes to `java-sample-app-old`
7. Verify it builds

**Learning:** Real-world upgrade scenario

**Time:** 45 minutes

---

## Conceptual Questions

### DevOps Philosophy

**Q-Concept-1:** Explain why DevOps emphasizes automation.

**Sample Answer:**
Automation reduces human error, enables consistent deployments, and allows frequent releases without manual overhead. Automated builds + tests catch bugs early. Automated deployments scale reliably.

### Compatibility Chains

**Q-Concept-2:** Draw the dependency chain:
```
Java 25 → ??? → Spring Boot 4.0.5 → ??? → JRE 25
```

**Sample Answer:**
```
Java 25 (compiler)
  ↓ compiles to
Bytecode (major version 69)
  ↓ compatible with
Spring Boot 4.0.5
  ↓ packaged in
Executable JAR
  ↓ runs on
JRE 25 (eclipse-temurin:25-jre-alpine)
```

### Problem Solving

**Q-Concept-3:** Your build succeeds but the Docker container won't start with error "No main manifest attribute". Diagnose and fix.

**Sample Answer:**
The JAR isn't repackaged by Spring Boot (it's a thin JAR, not fat JAR). Fix: Add `<goal>repackage</goal>` to `spring-boot-maven-plugin` in `pom.xml` to create an executable JAR.

---

## Quiz: Full Workflow

**Scenario:** You're tasked with upgrading a Java 17 Spring Boot 3.0 web app to Java 25 and Spring Boot 4.0.

**Q-Workflow-1:** What's the first thing you check?
**Answer:** Spring Boot 4.0 compatibility with Java 25 by reviewing release notes

**Q-Workflow-2:** If compilation fails with "Unsupported class file", what's the likely fix?
**Answer:** Update Spring Boot to 4.0.5+; version 3.x doesn't support Java 25 bytecode

**Q-Workflow-3:** After updating pom.xml, what command verifies it compiles?
**Answer:** `mvn clean compile` (or in Docker: `docker run ... mvn clean compile`)

**Q-Workflow-4:** After successful build, what needs updating?
**Answer:** Dockerfile base image: change `17-jre-alpine` to `25-jre-alpine`

**Q-Workflow-5:** After updating Dockerfile, how do you verify the container works?
**Answer:** Build image → run container → test endpoint with `curl`

**Score:** 5/5 = Understand the workflow

---

## Self-Assessment Rubric

### Understanding Level
- ⭐ **Novice:** Can follow steps but doesn't understand why
- ⭐⭐ **Intermediate:** Understands most concepts; can troubleshoot simple issues
- ⭐⭐⭐ **Advanced:** Deep understanding; can design solutions independently
- ⭐⭐⭐⭐ **Expert:** Can teach others; foresee edge cases

### Skills Assessment
| Skill | Novice | Intermediate | Advanced | Proof |
|-------|--------|--------------|----------|-------|
| Maven | Can run commands | Modify pom.xml | Manage dependencies | Exercise 1 |
| Docker | Run basic commands | Build images, debug | Design production setup | Exercise 2 |
| Java Versions | Know versions exist | Understand compatibility | Plan upgrades | Exercise 3 |
| Troubleshooting | Ask for help | Debug with logs | Fix proactively | Q-Workflow |

---

## Next Learning Steps

**If you scored 80%+ (Advanced):**
- Explore Kubernetes for container orchestration
- Learn CI/CD pipeline creation
- Study infrastructure-as-code (Terraform)

**If you scored 50-80% (Intermediate):**
- Review TEACHING_GUIDE.md sections you struggled with
- Re-do exercises for deeper understanding
- Attempt Exercise 3 (full upgrade)

**If you scored <50% (Novice):**
- Re-read QUICK_REFERENCE_CARD.md
- Follow STEP_BY_STEP_UPGRADE.md again slowly
- Focus on one concept at a time from TEACHING_GUIDE.md

---

## Answer Key (For Instructors)

[Full answers provided above in the questions]

**Difficulty Distribution:**
- Level 1: 6 questions (easy fundamentals)
- Level 2: 6 questions (intermediate concepts)
- Level 3: 5 questions (advanced problem-solving)
- Exercises: 3 hands-on projects
- Conceptual: 3 essay questions

**Suggested Grading:**
- Level 1: 20 points (1 pt each)
- Level 2: 30 points (5 pts each)
- Level 3: 25 points (5 pts each)
- Exercises: 20 points (variable)
- Conceptual: 5 points
- **Total: 100 points**

Passing: 70+ points ✓

