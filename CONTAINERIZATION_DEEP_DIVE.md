# Containerization Technology: Complete Deep Dive

## Table of Contents
1. [Introduction](#introduction)
2. [Core Concepts](#core-concepts)
3. [How Containers Work](#how-containers-work)
4. [Containerization vs Alternatives](#containerization-vs-alternatives)
5. [Docker: The Industry Standard](#docker-the-industry-standard)
6. [Container Architecture](#container-architecture)
7. [Container Lifecycle](#container-lifecycle)
8. [Image Layers & Build Context](#image-layers--build-context)
9. [Networking & Storage](#networking--storage)
10. [Security in Containers](#security-in-containers)
11. [Container Orchestration](#container-orchestration)
12. [Advanced Topics](#advanced-topics)
13. [Real-World Patterns](#real-world-patterns)
14. [Troubleshooting & Debugging](#troubleshooting--debugging)

---

## Introduction

### Why Containerization Matters

**Problem Before Containers:**
- "Works on my machine" syndrome
- Different OS (Windows dev, Linux prod)
- Different versions (Java 11 locally, Java 17 on server)
- Complex dependency management
- Slow deployment (minutes to hours)
- Resource waste (VMs for single app)
- Difficult rollback to previous versions

**Solution: Containerization**
- Package everything together (app + dependencies + runtime)
- Same container runs everywhere (dev, test, prod)
- Instant startup (seconds)
- Efficient resource use (lightweight)
- Atomic units (deploy/rollback together)
- Version pinning (reproducibility)

### What is a Container?

**Simple Definition:**
A container is a **lightweight, isolated execution environment** that packages:
- Application code
- Runtime (JVM, Python interpreter, Node.js)
- System libraries
- Dependencies
- Configuration files
- Environment variables

**Key Properties:**
- **Isolated:** Processes inside can't affect host or other containers
- **Lightweight:** Uses 10-50MB (vs 1-2GB for VMs)
- **Portable:** Same container on any OS with containerization platform
- **Fast:** Starts in seconds (vs minutes for VMs)
- **Reproducible:** "If it works in a container once, it works everywhere"

### Analogy: Shipping Container

```
BEFORE CONTAINERS (Old Way):
Company A → "I need to ship my product"
Company A prepares shipment for Ship Company
Ship Company loads on ship
Port A receives, unpacks, repacks into local truck
Truck delivered to Customer A
Customer A unpacks, configures, fixes issues

Problems: Damage, loss, confusion, doesn't fit, someone forgot a part

AFTER CONTAINERS (Modern Way):
Company A → "I'll package in a standard shipping container"
Container packed, sealed, labeled
Container loaded on ship as-is
Port receives container as-is
Container loaded on truck as-is
Customer receives container, opens, ready to use

Result: Standardized, safe, fast, predictable
```

**In Software:**
```
BEFORE:
Dev writes code → QA gets code, installs Java 11 (but config installs 17)
  → QA tests fail (version mismatch)
  → QA reports bug
  → Dev clarifies "works on my machine with Java 11"
  → Ops gets new JVM, installs Java 11
  → Production now different from QA
  → Issues appear only in production

AFTER (With Containers):
Dev writes code → Docker image includes Java 25
  → QA gets same image, runs it
  → Tests pass
  → Prod gets same image, runs it
  → Tests still pass
  → Same Java 25 everywhere
```

---

## Core Concepts

### 1. Images vs Containers

#### Images (Static)
- **What:** A blueprint/template
- **How:** Read-only filesystem snapshot
- **Analogy:** Class definition in Java
- **Size:** Typically 50MB - 500MB
- **Lifecycle:** Built once, used many times
- **Storage:** On disk or container registry
- **Example:** `eclipse-temurin:25-jre-alpine` is an image

```
Docker Image Structure:
┌─────────────────────────────────┐
│  Layer 1: OS Base (Alpine)      │ (Read-only)
├─────────────────────────────────┤
│  Layer 2: Java 25 JRE           │ (Read-only)
├─────────────────────────────────┤
│  Layer 3: JAR file              │ (Read-only)
├─────────────────────────────────┤
│  Layer 4: Configuration         │ (Read-only)
└─────────────────────────────────┘
```

#### Containers (Dynamic)
- **What:** Running instance of an image
- **How:** Image + read-write layer
- **Analogy:** Object instance at runtime
- **Size:** Same as image + changes made
- **Lifecycle:** Created, runs, stops, deleted
- **Storage:** In memory + temporary storage
- **Example:** `java-sample-app-xyz` running now is a container

```
Container = Image + Running Processes + State

┌─────────────────────────────────┐
│  Image Layers (Immutable)       │ (Read-only)
├─────────────────────────────────┤
│  Container Layer (Read-write)   │ (Your changes)
├─────────────────────────────────┤
│  Running Processes (PID 1, etc) │ (Java process, bash, etc)
├─────────────────────────────────┤
│  Mounted Volumes (Optional)     │ (Shared storage)
└─────────────────────────────────┘
```

### 2. Key Terminology

| Term | Definition | Example |
|------|-----------|---------|
| **Registry** | Where images are stored (remote) | Docker Hub, private registry |
| **Repository** | Collection of related images | `eclipse-temurin` (contains 17, 25, etc) |
| **Tag** | Version identifier for image | `eclipse-temurin:25-jre-alpine` |
| **Digest** | Unique SHA256 hash of image | `sha256:e5fef921...` |
| **Dockerfile** | Recipe to build image | File with instructions |
| **Build Context** | Files available during build | All files in current directory |
| **Layer** | Read-only snapshot (part of image) | Each `RUN`, `COPY` creates layer |
| **Volume** | Persistent storage outside container | Database data, logs |
| **Port Mapping** | Link container port to host port | `-p 8080:8080` |
| **Port Exposure** | Declare port (in Dockerfile) | `EXPOSE 8000` |
| **Environment Variable** | Configuration passed to container | `-e JAVA_OPTS="-Xmx512m"` |
| **Command** | What runs at container startup | `java -jar app.jar` |
| **Entrypoint** | Default executable | `/bin/bash`, `java` |
| **Working Directory** | Default location inside container | `WORKDIR /app` |
| **User** | UID:GID running processes | `USER nobody` (security) |

### 3. Image Naming Convention

```
registry/namespace/repository:tag

Example: docker.io/eclipse/temurin:25-jre-alpine
         └─┬────┘ └────┬────┘  └──────┬──────┘
        Registry namespace  repository   tag/image:version

Breakdown:
- docker.io           = Docker Hub registry (default if omitted)
- eclipse             = Namespace/organization
- temurin             = Repository name
- 25-jre-alpine       = Tag (Java 25, JRE only, Alpine OS)

Simplified (Docker Hub default):
eclipse/temurin:25-jre-alpine
```

---

## How Containers Work

### The Container Runtime (Inside the Kernel)

**Key Insight:** Containers are NOT mini-VMs. They're processes on your OS with restrictions.

#### 1. Namespaces (Isolation)

Namespaces partition system resources so each container sees its own isolated view:

```
HOST (your computer):
├─ Process Namespace
│  ├─ PID 1: linux kernel
│  ├─ PID 2: systemd
│  ├─ PID 3: Docker daemon
│  ├─ PID 4: Container A [PID 1 inside container]
│  │  ├─ Java process (PID 1 inside, PID 4 outside)
│  │  └─ Bash (PID 2 inside)
│  └─ PID 5: Container B [PID 1 inside container]
│
├─ Network Namespace
│  ├─ Host interface eth0: 192.168.1.100
│  ├─ Container A veth0: 172.17.0.2 (internal network)
│  └─ Container B veth0: 172.17.0.3 (internal network)
│
├─ Filesystem Namespace
│  ├─ Host /: /dev, /etc, /usr, /var on disk
│  ├─ Container A /: image layers + rw layer (isolated)
│  └─ Container B /: image layers + rw layer (isolated)
│
├─ User Namespace (optional)
│  ├─ Host root: UID 0
│  ├─ Container A root: UID 100000 (mapped to host UID 100000)
│  └─ Container B root: UID 100001 (mapped to host UID 100001)
│
└─ IPC, UTS, Cgroup Namespaces...
```

**What Each Namespace Does:**

| Namespace | What It Isolates | Effect |
|-----------|------------------|--------|
| **PID** | Process IDs | `ps` inside container shows only its processes; Process 1 = container init |
| **Network** | Network interfaces, routing | Each container has own IP, ports; can't see host network directly |
| **Mount** | Filesystem roots | `/` inside container is different from host `/` |
| **User** | UID/GID mappings | Container "root" (UID 0) mapped to unprivileged user on host |
| **IPC** | Shared memory, semaphores | Processes can't interfere with other containers' shared memory |
| **UTS** | Hostname | Each container can have its own hostname |

#### 2. Control Groups (Cgroups) - Resource Limits

Cgroups prevent containers from consuming all resources:

```
Physical Host:
├─ CPU: 16 cores
├─ RAM: 32 GB
└─ Disk: 1 TB

Divided by cgroups:
├─ Container A: CPU=2, RAM=4GB, Disk I/O=100MB/s
├─ Container B: CPU=4, RAM=8GB, Disk I/O=200MB/s
├─ Container C: CPU=2, RAM=2GB, Disk I/O=50MB/s
└─ Host: CPU=8, RAM=18GB, remaining I/O
```

**Cgroup Limits (in Docker):**

```bash
# Limit container to 2 CPUs and 1GB RAM
docker run --cpus="2" --memory="1g" image-name

# In kubernetes manifest:
resources:
  limits:
    cpu: "2"
    memory: "1Gi"
  requests:
    cpu: "1"
    memory: "512Mi"
```

#### 3. Union Filesystem (Layering)

Images are built in layers; containers stack them and add a writable layer:

```
Image Build Process:
Step 1: FROM alpine:3.19
  → Layer 0: Alpine OS (read-only)

Step 2: RUN apk add openjdk25-jre
  → Layer 1: Java 25 installed (read-only)

Step 3: COPY app.jar /app.jar
  → Layer 2: JAR file copied (read-only)

Step 4: ENTRYPOINT ["java", "-jar", "/app.jar"]
  → Layer 3: Metadata (read-only)

Container Runtime:
Images layers + Container layer (read-write)

When container starts:
1. Read /app.jar from Layer 2 (original)
2. Write logs to /var/log (Container layer - new)
3. JVM creates temp files in /tmp (Container layer - new)
4. If you modify /app.jar (writes to Container layer - shadow)
```

**Layering Benefits:**
- Multiple containers share same image layers (save space)
- Building images is fast (reuse layers)
- Rollback is instant (delete container layer, keep image)

**Example: 3 Java Containers from Same Image**

```
Image: java-app:1.0 (300 MB)
├─ Layer: Alpine OS (50 MB)
├─ Layer: Java JRE (150 MB)
└─ Layer: app.jar (100 MB)

Host Disk:
├─ Image = 300 MB (on disk once)
├─ Container A = 50 MB (container layer, live data)
├─ Container B = 40 MB (different data)
└─ Container C = 35 MB (different data)

Total: 300 + 50 + 40 + 35 = 425 MB
(instead of 300 × 3 = 900 MB without sharing)

Memory: All 3 read same image layers, only diff in RAM
```

---

## Containerization vs Alternatives

### 1. Containers vs Virtual Machines (VMs)

```
APPLICATION ARCHITECTURE COMPARISON

┌─────────────────────────────────────────────────────────────┐
│ Traditional Server (Your Computer)                          │
├─────────────────────────────────────────────────────────────┤
│ OS: Windows                                                 │
│ │                                                           │
│ ├─ App 1 (Java 17)                                         │
│ ├─ App 2 (Java 25)                                         │
│ ├─ App 3 (Node.js)                                         │
│ │                                                           │
│ Problem: Version conflicts, resource waste, hard to deploy │
└─────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│ Virtual Machine (VM) Approach                                │
├──────────────────────────────────────────────────────────────┤
│ Host OS: Windows                                             │
│ │                                                            │
│ ├─ Hypervisor (VirtualBox, Hyper-V)                         │
│ │  ├─ VM 1 (Full OS) – 1 GB                                 │
│ │  │  ├─ OS: Ubuntu 22.04                                   │
│ │  │  ├─ Java 17                                            │
│ │  │  └─ App 1                                              │
│ │  │                                                         │
│ │  ├─ VM 2 (Full OS) – 1 GB                                 │
│ │  │  ├─ OS: Ubuntu 22.04                                   │
│ │  │  ├─ Java 25                                            │
│ │  │  └─ App 2                                              │
│ │  │                                                         │
│ │  └─ VM 3 (Full OS) – 1 GB                                 │
│ │     ├─ OS: CentOS 8                                       │
│ │     ├─ Node.js                                            │
│ │     └─ App 3                                              │
│ │                                                            │
│ Disk: 3-4 GB | Memory used: 3-6 GB | Startup: 1-2 min     │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│ Container Approach (Docker)                                  │
├──────────────────────────────────────────────────────────────┤
│ Host OS: Windows (native kernel)                             │
│ │                                                            │
│ ├─ Docker Engine                                            │
│ │  ├─ Container 1 – 100 MB (shared OS)                      │
│ │  │  ├─ Image layers: Alpine + Java 17 + App 1            │
│ │  │  └─ App 1 process (isolated)                          │
│ │  │                                                        │
│ │  ├─ Container 2 – 100 MB (shared OS)                      │
│ │  │  ├─ Image layers: Alpine + Java 25 + App 2            │
│ │  │  └─ App 2 process (isolated)                          │
│ │  │                                                        │
│ │  └─ Container 3 – 80 MB (shared OS)                       │
│ │     ├─ Image layers: Alpine + Node.js + App 3            │
│ │     └─ App 3 process (isolated)                          │
│ │                                                            │
│ Disk: 300-350 MB | Memory used: 300-500 MB | Startup: 2-5s │
└──────────────────────────────────────────────────────────────┘
```

### 2. Detailed Comparison Table

| Aspect | Traditional Server | Virtual Machine | Container |
|--------|-------------------|-----------------|-----------|
| **Isolation** | None | Full OS isolation | Process isolation |
| **Disk Size** | N/A | 1-2 GB per VM | 50-500 MB per image |
| **Memory Per App** | Shared, conflicts | 500MB-2GB per VM | 50-200MB per app |
| **Startup Time** | Deployed once | 1-2 minutes | 2-5 seconds |
| **Resource Efficiency** | Poor (conflicts) | Poor (wasteful) | Excellent (shared) |
| **Portability** | OS-dependent | Medium (VM format) | Excellent (universal) |
| **OS Included** | Host OS only | Full OS (3-4x) | Lightweight OS layer |
| **Version Conflicts** | High risk | Zero (each has own OS) | Zero (isolated) |
| **Deploy Time** | Manual, slow | Medium | Fast (pull+run) |
| **Scalability** | Manual | Manual, expensive | Auto-scale (K8s) |
| **DevOps Friendly** | No | Medium | Excellent |

### 3. Use Cases for Each

```
Traditional Server:
- ✅ Single application, stable
- ✅ No version conflicts
- ❌ Hard to scale
- ❌ "Works on my machine" issues

Virtual Machines:
- ✅ Complete OS isolation
- ✅ Good for sensitive workloads
- ❌ Resource-heavy (1-2GB each)
- ❌ Slow startup
- ✅ Old infrastructure migration

Containers:
- ✅ Microservices (many small apps)
- ✅ Rapid deployment
- ✅ Version management
- ✅ Scale to 1000+ instances
- ✅ DevOps automation
- ❌ Requires container runtime (Docker, Podman)
- ❌ Less isolation than VM (single kernel)

HYBRID (Most Production):
├─ VM: Security boundary, full isolation
│  └─ Container 1, 2, 3, 4, 5... (inside VM)
│
└─ VM: Different team/app
   └─ Container A, B, C... (inside VM)
```

---

## Docker: The Industry Standard

### Docker Architecture

```
┌─────────────────────────────────────────────────────────────┐
│ Docker Architecture Overview                                │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  YOUR COMPUTER                                             │
│  ┌────────────────────────────────────────────┐           │
│  │ Docker Client (docker CLI)                 │           │
│  │ $ docker run, build, push, pull            │           │
│  └─────────────┬────────────────────────────┘           │
│                │ (communicates via REST API)            │
│                ▼                                        │
│  ┌────────────────────────────────────────────┐           │
│  │ Docker Daemon (dockerd)                    │           │
│  │ Management, networking, storage            │           │
│  │                                            │           │
│  │  Image Storage:                            │           │
│  │  ├─ eclipse/temurin:25-jre-alpine         │           │
│  │  ├─ java-sample-app:latest                │           │
│  │  └─ alpine:3.19                           │           │
│  │                                            │           │
│  │  Container Management:                     │           │
│  │  ├─ Container A (running)                 │           │
│  │  ├─ Container B (exited)                  │           │
│  │  └─ Container C (paused)                  │           │
│  │                                            │           │
│  │  Network Management:                       │           │
│  │  ├─ bridge network (default)               │           │
│  │  ├─ custom networks                        │           │
│  │  └─ port mapping rules                     │           │
│  │                                            │           │
│  │  Storage (Volumes):                        │           │
│  │  ├─ /var/lib/docker/volumes/...          │           │
│  │  └─ Persistent data                        │           │
│  └────────────────────────────────────────────┘           │
│                │                                         │
│                ▼                                         │
│  ┌────────────────────────────────────────────┐           │
│  │ Container Runtime (containerd)             │           │
│  │ Uses kernel namespaces & cgroups          │           │
│  │                                            │           │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐│           │
│  │  │Container │  │Container │  │Container ││           │
│  │  │    A     │  │    B     │  │    C     ││           │
│  │  │ (Java)   │  │(Node.js) │  │(Python)  ││           │
│  │  └──────────┘  └──────────┘  └──────────┘│           │
│  └────────────────────────────────────────────┘           │
│                │                                         │
│                ▼                                         │
│  ┌────────────────────────────────────────────┐           │
│  │ Linux Kernel (Namespaces, Cgroups)        │           │
│  │ Provides isolation & resource limits       │           │
│  └────────────────────────────────────────────┘           │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Docker Command Flow

```
BUILDING AN IMAGE:

$ docker build -t my-app:1.0 .

Step 1: Read Dockerfile ──────┐
                              ├─→ Docker Daemon
Step 2: Parse instructions   │
                              │
Step 3: Build layers ────────┘
  │
  ├─→ RUN apk add openjdk25-jre
  │   └─→ Layer: Alpine + Java 25 (new container, save snapshot)
  │
  ├─→ COPY app.jar /app.jar
  │   └─→ Layer: app.jar added (save snapshot)
  │
  └─→ Finalize image
      └─→ Image SHA: sha256:e5fef... (immutable)

Store image: /var/lib/docker/images/

───────────────────────────────────────────────────────────────

RUNNING A CONTAINER:

$ docker run -p 8080:8080 my-app:1.0

Step 1: Find image ──────────────┐
                                 ├─→ Docker Daemon
Step 2: Verify locally           │
  (Pull from registry if missing) │
                                 ├─→ Linux kernel (namespaces)
Step 3: Create container         │
  (image layers + rw layer)       │
                                 ├─→ Start isolation namespaces:
Step 4: Setup networking         │   - PID namespace
  (port 8080 → container port)    │   - Network namespace
                                 │   - Mount namespace
Step 5: Setup storage            │   - User namespace
  (volumes, if specified)         │   - etc.
                                 │
Step 6: Create cgroup ───────────┤─→ Apply resource limits
  (CPU, memory limits)            │
                                 ├─→ Start init process (PID 1)
Step 7: Execute entrypoint       │
  (java -jar /app.jar)            │
                                 └─→ Application running
```

---

## Container Architecture

### 1. Dockerfile Syntax & Execution

A `Dockerfile` is a recipe with instructions. Each instruction creates a layer.

```dockerfile
FROM alpine:3.19                              # Layer 0: Base OS
LABEL maintainer="dev@example.com"            # Metadata (no layer)
RUN apk add --no-cache openjdk25-jre          # Layer 1: Java
RUN echo "#!/bin/sh" > /startup.sh            # Layer 2: Script
COPY app.jar /app/app.jar                     # Layer 3: JAR
COPY config.yml /app/config.yml               # Layer 4: Config (merged with 3)
WORKDIR /app                                  # Metadata (no layer)
EXPOSE 8080                                   # Metadata (no layer)
ENV JAVA_OPTS="-Xmx512m"                      # Metadata (no layer)
USER app-user                                 # Metadata (no layer)
HEALTHCHECK --interval=30s \
  CMD curl -f http://localhost:8080/health    # Metadata (no layer)
ENTRYPOINT ["java", "-jar", "app.jar"]        # Metadata (no layer)
```

**How Each Instruction Works:**

| Instruction | What It Does | Creates Layer? | Use Case |
|------------|-------------|-----------------|----------|
| `FROM <image>` | Base image (required, must be first) | N/A | Inheritance |
| `RUN <command>` | Execute command, save snapshot | ✅ YES | Install packages, config |
| `COPY <src> <dst>` | Copy files from host to container | ✅ YES | Add application code |
| `ADD <src> <dst>` | Like COPY, but handles URLs, archives | ✅ YES | Avoid if COPY suffices |
| `WORKDIR <path>` | Set working directory | ❌ No | All subsequent commands start here |
| `EXPOSE <port>` | Document port (doesn't actually publish) | ❌ No | Documentation; use `-p` on `run` |
| `ENV <key=value>` | Set environment variable | ❌ No | Runtime configuration |
| `LABEL key=value` | Add metadata | ❌ No | Searchable metadata |
| `USER <user>` | Switch to user | ❌ No | Security (non-root) |
| `ENTRYPOINT` | Default executable | ❌ No | Main process to start |
| `CMD <args>` | Default arguments | ❌ No | Used if no args provided to `docker run` |
| `HEALTHCHECK` | Periodic liveness test | ❌ No | Container orchestration signal |
| `ARG <key=default>` | Build-time variable | ❌ No | `--build-arg` flag to change |
| `VOLUME <path>` | Mount point (declare) | ❌ No | Persistent storage location |

### 2. ENTRYPOINT vs CMD

**The Difference:**

```dockerfile
# Example 1: Using CMD
FROM alpine
CMD ["echo", "hello"]

$ docker run myimage
hello

$ docker run myimage /bin/sh
(new shell started, CMD ignored)

───────────────────────────────

# Example 2: Using ENTRYPOINT
FROM alpine
ENTRYPOINT ["echo"]

$ docker run myimage
(error: echo requires argument)

$ docker run myimage hello
hello

$ docker run myimage /bin/sh
/bin/sh (run /bin/sh with echo as wrapper - broken)

───────────────────────────────

# Example 3: ENTRYPOINT + CMD (Best Practice)
FROM alpine
ENTRYPOINT ["java", "-jar"]
CMD ["app.jar"]

$ docker run myimage
java -jar app.jar

$ docker run myimage other.jar
java -jar other.jar

$ docker run myimage --version
java -jar --version (options passed to entrypoint)
```

**When to Use:**
- **ENTRYPOINT:** When you have a fixed main process (java, python, node)
- **CMD:** For default arguments or when container can have different entry points
- **BEST:** Use both together: ENTRYPOINT [fixed], CMD [variable]

### 3. Multi-Stage Builds (Advanced)

**Problem:** Build images are huge (includes compiler, build tools not needed at runtime)

```dockerfile
# Single-stage build (BAD - 800 MB image)
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package

FROM eclipse-temurin:25-jre-alpine
COPY --from=builder /app/target/app.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]

# Build image: 800 MB (includes Maven, compiler)
# Final image: 250 MB (includes only JRE and JAR)

───────────────────────────────

# Multi-stage build (GOOD - much smaller)
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package

FROM eclipse-temurin:25-jre-alpine        # Stage 2: Runtime
COPY --from=builder /app/target/app.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]

Result:
- Build stage: 800 MB (discarded after build)
- Runtime image: 150 MB (only what's used)
```

---

## Container Lifecycle

### 1. Container States

```
┌───────────────────────────────────────────────────────────────┐
│ Container Lifecycle States                                    │
└───────────────────────────────────────────────────────────────┘

      NEW ($ docker create)
         │
         ▼
    ┌─────────────┐
    │   CREATED   │
    └─────────────┘
         │
         ▼
    ┌─────────────┐
    │   RUNNING   │◄─────── ($ docker unpause)
    └─────────────┘         
         │                   (main process running)
         │
    (5 conditions can stop a container)
    │
    ├─→ process exits normally ─────────────────┐
    ├─→ main process crashes ────────────────────┤
    ├─→ $ docker stop (graceful SIGTERM) ────────┼─→ EXITED state
    ├─→ $ docker kill (forceful SIGKILL) ────────┤
    └─→ host OS shuts down ──────────────────────┘
         │
         ▼
    ┌─────────────┐
    │   EXITED    │
    └─────────────┘
         │
    ├─→ (keep for logs/inspection)
    │   $ docker logs container-id
    │   $ docker inspect container-id
    │
    ├─→ (restart)
    │   $ docker start container-id ────────────→ RUNNING
    │
    └─→ (clean up)
        $ docker rm container-id ────────────────→ DELETED


INTERMEDIATE STATE ($ docker pause):
    
    RUNNING ──(docker pause)──→ PAUSED ──(docker unpause)──→ RUNNING
    (process frozen)  (all processes suspended)  (resume)
```

### 2. Container Lifecycle: Stop vs Kill

```
$ docker stop container-id (graceful)
   │
   ├─ Send SIGTERM signal
   ├─ Wait 10 seconds (default)
   ├─ If still running, send SIGKILL
   └─ Container stops cleanly (can log/cleanup)
      Time: 0-10 seconds

───────────────────────────────────

$ docker kill container-id (forceful)
   │
   ├─ Send SIGKILL signal immediately
   ├─ No wait, no cleanup
   └─ Container stops
      Time: instant (abrupt, may lose data)

───────────────────────────────────

$ docker pause container-id (suspend)
   │
   ├─ Freeze all processes (not running, not exited)
   ├─ Memory preserved
   └─ $ docker unpause to resume
      Time: instant
```

### 3. Container Logs

```bash
# Stream live logs
docker logs -f container-id

# Last 100 lines
docker logs --tail 100 container-id

# Show timestamps
docker logs -t container-id

# Since a certain time
docker logs --since 2026-04-19T10:00:00 container-id

# Log view in lifecycle:
RUNNING container:    logs show in real-time
EXITED container:     logs preserved unless container deleted
DELETED container:    logs lost
```

---

## Image Layers & Build Context

### 1. How Layers Are Built

```dockerfile
FROM alpine:3.19                # Layer 0 size: 7 MB
RUN apk add --no-cache java     # Layer 1 size: +150 MB = Total 157 MB
COPY app.jar /app.jar           # Layer 2 size: +50 MB = Total 207 MB
RUN mkdir -p /data              # Layer 3 size: +0.1 MB = Total 207.1 MB
```

**Build Process:**

```
1. Start with alpine:3.19        Image: 7 MB
2. RUN apk add java              Add layer: +150 MB → Total: 157 MB
   (Creates temp container, runs command, saves filesystem snapshot)
3. COPY app.jar                  Add layer: +50 MB → Total: 207 MB
4. RUN mkdir /data               Add layer: +0.1 MB → Total: 207.1 MB
```

**On Disk:**

```
/var/lib/docker/image/overlay2/layers/
├─ Layer 0 (alpine): 7 MB
├─ Layer 1 (java): 150 MB
├─ Layer 2 (jar): 50 MB
└─ Layer 3 (mkdir): 0.1 MB

Total image size: 207.1 MB
```

### 2. Layer Caching (Build Speed)

```dockerfile
# Build 1: First time (cache miss)
FROM alpine:3.19
RUN apk add java                    # MISS: build and cache
COPY app.jar /app.jar               # MISS: build and cache
RUN chmod +x /app.jar               # MISS: build and cache
Time: 30 seconds

# Build 2: Same Dockerfile (cache hit)
FROM alpine:3.19
RUN apk add java                    # HIT: use cached layer (instant)
COPY app.jar /app.jar               # HIT: use cached layer (instant)
RUN chmod +x /app.jar               # HIT: use cached layer (instant)
Time: 1 second
```

**Cache Invalidation (forces rebuild):**

```dockerfile
FROM alpine:3.19                 # Layer 0: hash stays same (same tag)
RUN apk add java                 # Layer 1: hash stays same (command identical)
COPY app.jar /app.jar            # Layer 2: hash CHANGES if app.jar changed
RUN chmod +x /app.jar            # Layer 3: rebuild due to previous layer changed
```

### 3. Build Context

**What is it?** All files in the directory when you run `docker build .`

```bash
$ cd /app
$ docker build -t myapp:1.0 .
                           └─ Build context = current directory

Build context files:
├─ Dockerfile                (required)
├─ app.jar                   (can be COPY'ed)
├─ src/                      (can be COPY'ed)
├─ .git/                     (HUGE if included)
├─ node_modules/             (HUGE if included)
└─ target/                   (build temp, should exclude)
```

**Optimization: .dockerignore**

```dockerfile
# .dockerignore (like .gitignore)
.git
node_modules
target
*.log
.env
.vscode

# Effect:
# Build context = 5 MB (instead of 200 MB)
# Build time = 5 seconds (instead of 30 seconds)
```

---

## Networking & Storage

### 1. Container Networking

#### Bridge (Default Network)

```
Host Network vs Container Network:

┌──────────────────────────────────────────┐
│ Host Machine                             │
│ IP: 192.168.1.100                        │
│ eth0: 192.168.1.100                      │
│                                          │
│ ┌─────────────────────────────────────┐  │
│ │ Docker Bridge Network               │  │
│ │ (docker0 interface: 172.17.0.1)     │  │
│ │                                     │  │
│ │ ┌─────────────────┐                │  │
│ │ │ Container A     │                │  │
│ │ │ IP: 172.17.0.2  │                │  │
│ │ └─────────────────┘                │  │
│ │                                     │  │
│ │ ┌─────────────────┐                │  │
│ │ │ Container B     │                │  │
│ │ │ IP: 172.17.0.3  │                │  │
│ │ └─────────────────┘                │  │
│ │                                     │  │
│ └─────────────────────────────────────┘  │
└──────────────────────────────────────────┘

Key Point: Container can see other containers (172.17.0.x)
           Container cannot reach host (192.168.1.100)
           Host cannot reach container (172.17.0.2)
           Unless PORT MAPPED
```

#### Port Mapping

```bash
# Map host port 8080 to container port 8000
docker run -p 8080:8000 myapp

Effect:
  Host listening on 8080 ─→ Docker redirects to container port 8000

Usage:
  curl http://localhost:8080     (Host machine, works ✓)
  curl http://172.17.0.2:8000    (Inside container, works ✓)
  curl http://172.17.0.2:8080    (Inside container, fails ✗)
  curl http://192.168.1.100:8080 (Inside container, maps to host)

Multiple ports:
docker run -p 8080:8000 -p 9000:9000 -p 5432:5432 myapp
```

#### Custom Network

```bash
# Create custom bridge network
docker network create mynetwork

# Run containers on custom network
docker run --network mynetwork --name app1 myapp:1.0
docker run --network mynetwork --name app2 myapp:1.0

# Inside custom network:
# Container 1 can reach Container 2 using hostname
curl http://app2:8000

# Standard docker0 network doesn't support hostname resolution
# (need custom network or --link flag, deprecated)
```

### 2. Container Storage

#### Ephemeral Storage (Container Layer)

```
Container lifecycle:
Running → writes to /tmp, /var/log, etc. → stored in container layer
│
└─ EXITED state
   └─ Container layer still exists (can docker start it again)
   
DELETED (docker rm)
└─ Container layer deleted
   └─ Data LOST (unless in volume)
```

#### Persistent Volumes

```
┌────────────────────────────────────┐
│ Host Machine                       │
│ /data/mydata/ (real directory)    │
│                                    │
│ Mount into container:              │
│ ┌──────────────────────────────┐   │
│ │ Container                    │   │
│ │ /app/data ──(volume mount)──┼──→ /data/mydata/
│ │                              │   (same files)
│ │ Write to /app/data/file.txt  │   (appears on host)
│ └──────────────────────────────┘   │
│                                    │
│ Even after container deleted,      │
│ /data/mydata/file.txt persists     │
└────────────────────────────────────┘
```

**Volume Types:**

```bash
# Type 1: Named Volume (managed by Docker)
docker volume create mydata
docker run -v mydata:/app/data myapp
# Data at: /var/lib/docker/volumes/mydata/_data/

# Type 2: Bind Mount (directory on host)
docker run -v /local/path:/container/path myapp
# Maps host /local/path to container /container/path

# Type 3: tmpfs (memory, not persistent)
docker run --tmpfs /tmp:rw,size=512m myapp
# tmpfs created in RAM, deleted on container deletion
```

---

## Security in Containers

### 1. Container Isolation Limitations

**Containers do NOT provide strong isolation like VMs:**

```
┌─────────────────┐
│ Escaped Attack  │
├─────────────────┤
│                 │
│ Container A ──┐ │
│ (compromised) │ │
│               ▼ │
│         Linux kernel exploit
│               ▼ │
│     Host OS compromised ◄─── VMs protected (separate kernel)
│                 │
│ Container B    │ (can be affected)
│               ▼ │
│ Container C    │ (can be affected)
│                 │
└─────────────────┘

Solution: VMs provide additional isolation layer
```

### 2. Security Best Practices

#### 1. Don't Run as Root

```dockerfile
# BAD: Running as root (UID 0)
FROM alpine
RUN apk add myapp
ENTRYPOINT ["myapp"]
# Container runs as root – if compromised, full host access

# GOOD: Create non-root user
FROM alpine
RUN apk add myapp && \
    addgroup app && \
    adduser -D -G app app
USER app
ENTRYPOINT ["myapp"]
# Container runs as 'app' user – limited privileges
```

#### 2. Drop Unnecessary Capabilities

```bash
# Run without dangerous capabilities
docker run --cap-drop=ALL --cap-add=NET_BIND_SERVICE myapp

Capabilities:
├─ CAP_SYS_ADMIN    (DROP: allows mounting, namespace creation)
├─ CAP_NET_ADMIN    (DROP: network configuration)
├─ CAP_SYS_MODULE   (DROP: kernel module loading)
└─ CAP_SYS_BOOT     (DROP: reboot)
```

#### 3. Read-Only Root Filesystem

```bash
docker run --read-only myapp
# / filesystem read-only, can't write anywhere

# Allow specific writable directories
docker run --read-only --tmpfs /tmp myapp
```

#### 4. Resource Limits (Prevent DoS)

```bash
docker run \
  --cpus="2" \
  --memory="512m" \
  --memory-swap="512m" \
  myapp

# Prevents: Rogue process consuming all resources
# Result: Container killed if exceeds limit
```

#### 5. Network Isolation

```bash
# Isolate from other containers
docker run --network none myapp       # No network access
docker run --network host myapp       # Use host network
docker run --network custom myapp     # Custom network

# Firewall between containers
docker network create isolated1
docker network create isolated2
# Containers in isolated1 cannot reach isolated2
```

### 3. Image Security

#### Scanning for Vulnerabilities

```bash
# Scan image for CVEs
docker scout cves myapp:1.0

# Find outdated dependencies
docker scout recommendations myapp:1.0

# Use signed images
docker content trust inspect myapp:1.0
```

#### Base Image Selection

```dockerfile
# Avoid: Large base images
FROM ubuntu:22.04          # 77 MB
FROM debian:12             # 114 MB

# Prefer: Minimal base images
FROM alpine:3.19           # 7 MB
FROM distroless/java25     # 55 MB (no package manager)
```

---

## Container Orchestration

### 1. Why Orchestration is Needed

**Problem: Multiple Containers at Scale**

```
Single Container (simple):
$ docker run myapp
$ docker stop myapp

Multiple Containers (complex):
├─ Run 50 instances of App-v1
├─ Deploy App-v2 (5 instances), retire App-v1 (5 at a time)
├─ Monitor health, restart crashed instances
├─ Auto-scale during peak hours
├─ Load balance traffic
├─ Update to new version without downtime
├─ Manage storage, networking, security
└─ Cost optimization

Manual scripts? NO – use orchestrator
```

### 2. Kubernetes (Industry Standard)

```
Kubernetes = Docker container orchestration platform

Components:
├─ Control Plane (Kubernetes API, decisions)
│  ├─ API Server
│  ├─ Scheduler
│  ├─ etcd (state database)
│  └─ Controller Manager
│
└─ Worker Nodes (actual containers run here)
   ├─ Node 1: Container, Container, Service
   ├─ Node 2: Container, Container, Service
   └─ Node 3: Container, Container, Service
```

### 3. Docker Compose (Simple Multi-Container)

```yaml
version: '3'
services:
  web:
    image: myapp:1.0
    ports:
      - "8080:8000"
    environment:
      DATABASE_URL: postgresql://db:5432/mydb
    depends_on:
      - db
  
  db:
    image: postgres:15
    environment:
      POSTGRES_PASSWORD: secret
    volumes:
      - db_data:/var/lib/postgresql/data

volumes:
  db_data:
```

**Run entire stack:**
```bash
docker-compose up                # Start
docker-compose down              # Stop
docker-compose logs -f           # Stream logs
```

---

## Advanced Topics

### 1. Container Registries

**What:** Repositories where images are stored and shared

```
Docker Hub (public):
├─ library/alpine (official)
├─ library/nginx (official)
└─ username/myapp (personal)

Private Registries:
├─ AWS ECR
├─ Azure Container Registry
├─ Google Container Registry
├─ Harbor (self-hosted)
└─ Docker Registry (self-hosted)

Push to registry:
$ docker tag myapp:1.0 myregistry.azurecr.io/myapp:1.0
$ docker push myregistry.azurecr.io/myapp:1.0

Pull from registry:
$ docker pull myregistry.azurecr.io/myapp:1.0
```

### 2. Container Logging

**Default: stdout/stderr captured**

```bash
# View container logs
docker logs container-id

# Stream logs
docker logs -f container-id

# Configure log driver
docker run --log-driver=awslogs \
  --log-opt awslogs-group=/ecs/myapp \
  myapp
```

**Common Log Drivers:**
- `json-file` (default)
- `awslogs` (AWS CloudWatch)
- `splunk` (Splunk)
- `gcplogs` (Google Cloud Logging)
- `jaeger` (distributed tracing)

### 3. Container Monitoring

**Key Metrics:**

```bash
docker stats container-id

# Shows:
CONTAINER  CPU%    MEM USAGE / LIMIT  MEM%
app        12.50%  256MiB / 512MiB    50%
db        25.00%   1.2GiB / 2GiB      60%

# What to monitor:
├─ CPU usage (high = performance issue)
├─ Memory usage (high = OOMKill risk)
├─ Network I/O (high = bandwidth issue)
├─ Disk I/O (high = storage bottleneck)
└─ Process count (high = resource leak)
```

---

## Real-World Patterns

### 1. Development Loop with Containers

```bash
# 1. Development (local machine)
for code change:
  do:
    Edit code
    docker build -t myapp:dev .
    docker run -it myapp:dev /bin/bash
    (test in container)
  done

# 2. Share with team
docker push myregistry.io/myapp:dev

# 3. CI/CD Pipeline
git commit
  ├─ → CI server detects commit
  ├─ → CI pulls code
  ├─ → CI builds image
  ├─ → CI runs tests
  ├─ → CI scans for vulnerabilities
  └─ → CI pushes to registry

# 4. Deployment
kubernetes/docker-compose
  ├─ → Pulls latest image
  ├─ → Replaces old version
  └─ → Verifies health
```

### 2. Debugging Containers

```bash
# View container details
docker inspect container-id

# Exec into running container
docker exec -it container-id /bin/sh
(now inside, debug interactively)

# Copy files out
docker cp container-id:/app/logs.txt ./logs.txt

# View build history
docker history myapp:1.0

# Check image layers
docker inspect --format='{{json .RootFS.Layers}}' myapp:1.0 | jq .
```

### 3. Rolling Updates (Zero Downtime)

```
Version 1: 5 instances running
             ┌────────┬────────┬────────┬────────┬────────┐
             │ App-v1 │ App-v1 │ App-v1 │ App-v1 │ App-v1 │
             └────────┴────────┴────────┴────────┴────────┘
Load balancer distributes traffic

Step 1: Start new version (6 running)
             ┌────────┬────────┬────────┬────────┬────────┬────────┐
             │ App-v1 │ App-v1 │ App-v1 │ App-v1 │ App-v1 │ App-v2 │
             └────────┴────────┴────────┴────────┴────────┴────────┘

Step 2: Stop old version one at a time (4 v1, 1 v2)
             ┌────────┬────────┬────────┬────────┐────────┐────────┐
             │ App-v1 │ App-v1 │ App-v1 │ App-v1 │ App-v2 │ App-v2 │
             └────────┴────────┴────────┴────────┴────────┴────────┘

Step 3: Complete rollout (all v2)
             ┌────────┬────────┬────────┬────────┬────────┐
             │ App-v2 │ App-v2 │ App-v2 │ App-v2 │ App-v2 │
             └────────┴────────┴────────┴────────┴────────┘

Result: NO downtime, old version running as backup
```

---

## Troubleshooting & Debugging

### 1. Common Issues

| Issue | Cause | Solution |
|-------|-------|----------|
| `docker: command not found` | Docker not installed | Install Docker Desktop |
| `Cannot connect to Docker daemon` | Docker daemon not running | `docker ps` or start Docker app |
| `Image not found` | Typo in image name | `docker images` to list available |
| `port already in use` | Port 8080 in use by another app | Use different port `-p 9000:8000` |
| `No space left on device` | Disk full from images/containers | `docker system prune -a` |
| `oom-kill` | Out of memory | Increase memory limit `--memory=2g` |
| `Connection refused` | Port not mapped | Use `-p 8080:8000` |
| `no main manifest attribute` | JAR not packaged correctly | Use fat JAR (Spring Boot plugin) |

### 2. Debugging Commands

```bash
# See what's running
docker ps                         # Running containers
docker ps -a                      # All containers (including exited)
docker images                     # All images

# Inspect
docker logs container-id          # View logs
docker inspect container-id       # Full metadata
docker stats container-id         # Resource usage

# Debug inside
docker exec -it container-id /bin/sh    # Open shell
docker attach container-id              # Attach stdin/stdout

# Clean up
docker rm container-id            # Delete container
docker rmi image-id               # Delete image
docker system prune               # Remove unused containers/images/networks
docker system prune -a            # Remove all unused (more aggressive)
```

### 3. Build Failures

```dockerfile
# Problem: Build takes too long, want to see progress
FROM alpine
RUN apk add openjdk25-jre # long operation, no feedback

# Solution: Use --progress flag
$ docker build --progress=plain -t myapp .

# Problem: Command failed but container exited
# Solution: Add && echo "Success" to verify
RUN apk add openjdk25-jre && echo "Java installed"

# Problem: File COPY failed silently
# Solution: Use explicit error handling
COPY app.jar /app/ || exit 1
```

---

## Summary & Key Takeaways

### What Containers Solve

✅ **Reproducibility:** Code + runtime + dependencies bundled together
✅ **Efficiency:** 10-50x smaller than VMs
✅ **Portability:** Same container on any OS
✅ **Speed:** Seconds to start vs. minutes for VMs
✅ **Scalability:** Easy to run 1000+ instances
✅ **DevOps Ready:** Integrates with CI/CD pipelines

### When to Use Containers

✅ Microservices architecture
✅ Multiple versions of same software
✅ Rapid deployment needed
✅ DevOps/cloud environment
✅ Consistent dev → prod environment

❌ Traditional monolith (single instance)
❌ Highest security needs (VMs + containers better)
❌ Real-time performance critical (minimal overhead)

### Container Alternatives

| Approach | When to Use | Trade-off |
|----------|-----------|-----------|
| Traditional Server | Single stable app | No isolation, hard to version |
| Virtual Machine | Strong isolation needed | Resource-heavy, slow startup |
| Container | Scale + DevOps | Requires container runtime |
| Serverless (Lambda) | Event-driven, scale to zero | Less control, vendor lock-in |
| Hybrid | Security + scale | More complex infrastructure |

### Learning Path

1. **Understand concepts** (namespaces, cgroups, layers)
2. **Learn Docker commands** (build, run, push, pull)
3. **Write Dockerfiles** (FROM, RUN, COPY, ENTRYPOINT)
4. **Debug containers** (logs, exec, inspect)
5. **Multi-container apps** (Docker Compose)
6. **Container orchestration** (Kubernetes basics)
7. **Production patterns** (security, monitoring, updates)

---

## Glossary

| Term | Definition |
|------|-----------|
| **Image** | Immutable template for containers |
| **Container** | Running instance of an image |
| **Layer** | Read-only snapshot (part of image) |
| **Registry** | Remote repository for images (Docker Hub) |
| **Dockerfile** | Recipe file to build an image |
| **Build Context** | Files available during Docker build |
| **Entrypoint** | Main process started in container |
| **Volume** | Persistent storage outside container |
| **Port Mapping** | Link host port to container port |
| **Namespace** | Isolation boundary for resources |
| **Cgroup** | Resource limit enforcement |
| **Daemon** | Docker background service |
| **Union Filesystem** | Layer-based stacking of filesystems |
| **Container Orchestration** | Managing multiple containers at scale |
| **CVE** | Vulnerability in software |

---

**Congratulations!** You now understand containerization at a deep level.

Use this knowledge to:
- Teach others about containers
- Write efficient Dockerfiles
- Debug container issues
- Design scalable container-based systems
- Understand Docker's role in DevOps

