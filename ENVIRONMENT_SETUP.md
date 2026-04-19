# Environment Setup Guide

Get your machine ready to follow along with this DevOps Java project.

---

## System Requirements

| Component | Minimum | Recommended |
|-----------|---------|-------------|
| **RAM** | 4 GB | 8+ GB |
| **Disk** | 10 GB free | 20+ GB free |
| **OS** | Windows 10+, macOS, Ubuntu | Windows 11, macOS Monterey+, Ubuntu 22.04+ |
| **CPU** | 2 cores | 4+ cores |

---

## Windows Setup

### Step 1: Install Docker Desktop

1. Download from https://www.docker.com/products/docker-desktop
2. Run installer, choose:
   - ✓ Install required Windows components
   - ✓ WSL 2 (Windows Subsystem for Linux)
3. Restart your machine
4. Verify:
```powershell
docker --version
docker run hello-world
```

**Expected:** Docker version and "Hello from Docker!" message

### Step 2: Install Git

1. Download from https://git-scm.com/download/win
2. Run installer, use defaults
3. Verify:
```powershell
git --version
```

### Step 3: Install a Text Editor

Choose one:
- **VS Code** (recommended) – https://code.visualstudio.com
- **Notepad++** – https://notepad-plus-plus.org
- **Vim** – Built-in (advanced users)

### Step 4: Verify Setup

Open PowerShell:
```powershell
docker ps
docker images
git log --oneline
```

---

## macOS Setup

### Step 1: Install Docker Desktop

1. Download from https://www.docker.com/products/docker-desktop/alternatives
2. Choose accordingly:
   - **Intel Mac:** Docker Desktop for Mac (Intel)
   - **Apple Silicon:** Docker Desktop for Mac (Apple Silicon)
3. Drag to Applications folder
4. Launch Docker.app
5. Verify:
```bash
docker --version
docker run hello-world
```

### Step 2: Install Git

```bash
# Using Homebrew (recommended)
brew install git

# Or download from
# https://git-scm.com/download/mac
```

### Step 3: Install a Text Editor

```bash
# VS Code (recommended)
brew install --cask visual-studio-code

# Or Sublime Text
brew install --cask sublime-text
```

### Step 4: Verify Setup

```bash
docker ps
docker images
git --version
```

---

## Ubuntu/Linux Setup

### Step 1: Install Docker

```bash
# Update package manager
sudo apt-get update

# Install Docker
sudo apt-get install -y docker.io

# Add current user to docker group (no sudo needed)
sudo usermod -aG docker $USER
newgrp docker

# Verify
docker --version
docker run hello-world
```

### Step 2: Install Git

```bash
sudo apt-get install -y git
git --version
```

### Step 3: Install Text Editor

```bash
# VS Code (recommended)
sudo apt-get install -y code

# Or use nano (built-in)
# Or vim
sudo apt-get install -y vim
```

### Step 4: Verify Setup

```bash
docker ps
docker images
git --version
```

---

## Cloning the Project

### From GitHub (if available)

```bash
git clone https://github.com/YOUR-REPO/devops-basics-01.git
cd devops-basics-01
```

### Or locally (if on same machine)

```bash
cd /path/to/devops-basics-01
```

---

## Verifying You Can Build & Run

### Test 1: Docker Image Available

```bash
docker images | grep eclipse-temurin
```

**Expected:** Output showing `eclipse-temurin:25-jre-alpine` available

If not, pull it:
```bash
docker pull eclipse-temurin:25-jre-alpine
```

### Test 2: Project Builds

Navigate to `java-sample-app/` and run:

```bash
docker run --rm \
  -v "$(pwd):/workspace" \
  -w /workspace \
  eclipse-temurin:25-jdk \
  bash -lc "apt-get update -qq && apt-get install -y -qq maven && mvn clean compile"
```

**Expected:** Compilation succeeds in 20-30 seconds

### Test 3: Docker Image Builds

```bash
cd java-sample-app
docker build -t java-sample-app:test .
```

**Expected:** Image builds successfully in 5-10 seconds

### Test 4: Container Runs

```bash
docker run --rm -d -p 8080:8080 --name test-app java-sample-app:test
sleep 3
curl http://localhost:8080/red
docker stop test-app
```

**Expected:** HTTP 200 response

---

## Essential Tools (Optional but Helpful)

### For Code Editing

**VS Code Extensions:**
```bash
# Install VS Code first, then add extensions
code --install-extension ms-python.python
code --install-extension asvetliakov.vscode-neovim  # Vim keybindings
```

**IntelliJ IDEA Community** (free)
- Download: https://www.jetbrains.com/idea/download/
- Has built-in Maven and Docker support
- Excellent for debugging Java code

### For Terminal/Command Line

**Windows:**
- PowerShell 7+ (built-in)
- Windows Terminal (Microsoft Store)

**Mac/Linux:**
- Bash (built-in)
- Zsh (modern alternative)
- iTerm2 (macOS, better than Terminal)

### For Version Control

**GUI Clients (optional):**
- GitHub Desktop – https://desktop.github.com
- GitKraken – https://www.gitkraken.com
- SourceTree – https://www.sourcetreeapp.com

**Or use command line:**
```bash
git add .
git commit -m "message"
git push origin main
```

---

## Environment Variables (Optional Advanced Setup)

### Windows PowerShell Profile

Create persistent aliases:

```powershell
# Edit PowerShell profile
notepad $PROFILE

# Add these lines
function mvn-build { docker run --rm -v "$(pwd):/ws" -w /ws eclipse-temurin:25-jdk bash -lc "apt-get update -qq && apt-get install -y -qq maven && mvn clean package" }
function docker-logs-tail { docker logs -f $args[0] }
function docker-shell { docker exec -it $args[0] /bin/sh }

# Save and reload
. $PROFILE
```

### Mac/Linux Bash Profile

Add to `~/.bashrc` or `~/.zshrc`:

```bash
alias mvn-build="docker run --rm -v \$PWD:/ws -w /ws eclipse-temurin:25-jdk bash -lc 'apt-get update -qq && apt-get install -y -qq maven && mvn clean package'"
alias docker-logs="docker logs -f"
alias docker-shell="docker exec -it \$1 /bin/sh"
```

---

## Docker Compose (Optional Advanced)

For running multiple containers together, create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  app:
    build: ./java-sample-app
    ports:
      - "8080:8080"
    environment:
      - LOG_LEVEL=INFO
    container_name: java-sample-app
```

Run:
```bash
docker-compose up -d
docker-compose logs -f
docker-compose down
```

---

## Troubleshooting Setup

### Problem: Docker daemon not running
**Windows:** Start Docker Desktop from Start menu
**Mac:** Click Docker icon in Applications
**Linux:** 
```bash
sudo systemctl start docker
```

### Problem: Permission denied (Docker)
**Linux:** User not in docker group
```bash
sudo usermod -aG docker $USER
# Log out and log back in, or:
newgrp docker
```

### Problem: Port 8080 in use
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :8080
kill -9 <PID>
```

### Problem: Image pull too slow
```bash
# Check internet speed first
ping 8.8.8.8

# Try pulling manually
docker pull eclipse-temurin:25-jre-alpine

# Or specify mirror (if in China):
docker info  # Shows Docker daemon info
```

---

## First-Time Checklist

Before starting the project:

- [ ] Docker Desktop installed and running (`docker ps` works)
- [ ] Git installed (`git --version` shows version)
- [ ] Text editor installed and working
- [ ] Can clone/navigate to project folder
- [ ] Can build Docker image from Dockerfile
- [ ] Can run container and access port 8080
- [ ] Downloaded all teaching materials (TEACHING_GUIDE.md, etc.)

---

## Next Steps

Once setup is complete:

1. ✓ Read **TEACHING_GUIDE.md** for concepts
2. ✓ Follow **STEP_BY_STEP_UPGRADE.md** hands-on
3. ✓ Reference **QUICK_REFERENCE_CARD.md** while working
4. ✓ Run commands from this guide to practice
5. ✓ Try modifying the app and rebuilding

---

## Getting Help

If something doesn't work:

1. **Verify Docker is running:**
   ```bash
   docker ps
   ```

2. **Check Docker logs:**
   ```bash
   docker logs container-name
   ```

3. **Try restarting Docker:**
   - Windows/Mac: Quit Docker Desktop, restart
   - Linux: `sudo systemctl restart docker`

4. **Clean up and retry:**
   ```bash
   docker system prune -a
   docker pull eclipse-temurin:25-jre-alpine
   ```

5. **Search online** (most Docker issues have solutions on Stack Overflow)

---

## Useful Resources

- **Docker Documentation:** https://docs.docker.com
- **Docker Hub:** https://hub.docker.com (search for images)
- **Official Java Images:** https://hub.docker.com/_/openjdk
- **Maven Documentation:** https://maven.apache.org/guides
- **Spring Boot Docs:** https://spring.io/projects/spring-boot
- **Git Basics:** https://git-scm.com/book/en/v2

---

## Summary

Your environment is ready when you can:
1. ✓ Run `docker ps` successfully
2. ✓ Clone the project
3. ✓ Execute a Maven command in Docker
4. ✓ Build a Docker image
5. ✓ Run a container

Now you're ready to learn!

