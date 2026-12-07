# Experiment 7: Use Docker to Run Containers for Different Applications and Operating Systems

## Aim

To demonstrate how Docker can run different Linux environments and applications using Docker containers.

## Tools Required

- Kali Linux
- Docker Engine
- Docker Hub
- Ubuntu
- Alpine Linux
- Nginx
- Python
- Firefox
- Terminal

## Scenario

An organization wants to run multiple applications and Linux environments on a single machine without installing separate virtual machines. Use Docker to run Ubuntu, Alpine Linux, Nginx, and Python containers.

> **Environment Note:** All Docker and container commands below are for the Kali Linux practical environment. Throughout this guide, each code block specifies whether commands run in the **Kali Linux terminal**, **inside a container shell**, or **inside the Python interpreter**.

---

## Installation and Prerequisites

This experiment reuses **Docker** installed in Experiment 6. Do not reinstall Docker unnecessarily.

Verify the existing installation:

```bash
docker --version
sudo systemctl start docker
sudo systemctl status docker --no-pager

docker images
docker ps
```

If Docker is unavailable, install it using:

```bash
sudo apt update
sudo apt install docker.io -y

sudo systemctl enable docker
sudo systemctl start docker
```

If Docker socket permission is denied:

```bash
sudo usermod -aG docker $USER
newgrp docker
```

> **Security Note:** Docker group membership provides root-equivalent system privileges and should only be configured for trusted users. For detailed Docker setup and troubleshooting, refer to [Experiment 6: Docker Architecture, Lifecycle and Dockerfile](../Experiment-06-Docker-Dockerfile/README.md).

---

## Download Required Docker Images

Execute in the **Kali Linux terminal**:

```bash
docker pull ubuntu
docker pull alpine
docker pull nginx
docker pull python:3.12-slim

docker images
```

| Image | Purpose |
|---|---|
| `ubuntu` | Run an Ubuntu Linux environment |
| `alpine` | Run a lightweight Linux environment |
| `nginx` | Run a web server |
| `python:3.12-slim` | Run Python applications |

> **Note:** Internet access is required for downloading images that are not already cached locally. The `nginx` image may already be available locally from Experiment 6.

---

## Step-by-Step Procedure

### Step 1: Run an Ubuntu Container

Run in the **Kali Linux terminal**:

```bash
docker run -it --name ubuntu-demo ubuntu bash
```

**Option Breakdown:**
- `-i`: Keeps standard input (`STDIN`) open for interaction.
- `-t`: Allocates a pseudo-TTY terminal.
- `--name`: Assigns the container name `ubuntu-demo`.
- `ubuntu`: Specifies the Ubuntu image.
- `bash`: Starts the Bash shell inside the container.

Execute **inside the Ubuntu container**:

```bash
cat /etc/os-release
pwd
ls
whoami
echo "Hello from Ubuntu"
exit
```

**Expected Output:**

```text
NAME="Ubuntu"

Hello from Ubuntu
```

*(The exact Ubuntu version displayed in `/etc/os-release` depends on the downloaded image.)*

You are interacting with an Ubuntu userspace environment inside a Docker container while **Kali Linux remains the host operating system**. Running `exit` closes the Bash shell and stops `ubuntu-demo`.

Verify from the **Kali Linux terminal**:

```bash
docker ps -a
```

---

### Step 2: Run an Alpine Linux Container

Run in the **Kali Linux terminal**:

```bash
docker run -it --name alpine-demo alpine sh
```

Execute **inside the Alpine container**:

```bash
cat /etc/os-release
pwd
ls
whoami
echo "Hello from Alpine"
exit
```

**Expected Output:**

```text
NAME="Alpine Linux"

Hello from Alpine
```

**Why `sh` instead of `bash`?** Alpine is a minimal, lightweight Linux distribution commonly used for small container images. The standard `alpine` image uses `sh` (BusyBox Ash) and does not include Bash by default.

Verify from the **Kali Linux terminal**:

```bash
docker ps -a
```

---

### Step 3: Run an Nginx Web Server Container

Reuse the `nginx` image downloaded in Experiment 6. Run in the **Kali Linux terminal**:

```bash
docker run -d --name nginx-demo -p 9092:80 nginx

docker ps
```

**Option Breakdown:**
- `-d`: Runs the container in detached (background) mode.
- `-p 9092:80`: Maps host port `9092` to container port `80`.
- `nginx-demo`: Assigns the container name.

Open Firefox and visit `http://localhost:9092`, or execute from the **Kali Linux terminal**:

```bash
curl http://localhost:9092
```

**Expected Browser Output:**

```text
Welcome to nginx!
```

View container logs from the **Kali Linux terminal**:

```bash
docker logs nginx-demo
```

`nginx-demo` continues running in the background while you run other containers.

> **Port Note:** Do not use ports `8080`, `8081`, `9090`, or `9091` here because they are reserved for services from previous experiments.

---

### Step 4: Run a Python Application Container

Download the Python image if it is not yet pulled, then start the interactive Python interpreter in the **Kali Linux terminal**:

```bash
docker pull python:3.12-slim
docker run -it --name python-demo python:3.12-slim python
```

Execute **inside the Python interpreter (`>>>`)**:

```python
print("Hello from Docker")
print(10 + 20)
exit()
```

**Expected Output:**

```text
Hello from Docker
30
```

Python runs cleanly inside the isolated container without requiring Python to be installed directly on the host for this demonstration.

Verify from the **Kali Linux terminal**:

```bash
docker ps -a
```

---

### Step 5 (Optional): Run a Python Source File Using Docker

Instead of typing code interactively, you can mount and run a Python file such as [`examples/hello.py`](./examples/hello.py):

```python
print("Hello from Docker")
print(10 + 20)
```

Execute in the **Kali Linux terminal**:

```bash
cd ~
mkdir -p docker-python-demo
cd docker-python-demo
nano hello.py
```

Paste the Python code above, save (`Ctrl+O`, `Enter`), and exit (`Ctrl+X`). Then run:

```bash
docker run --rm \
-v "$(pwd):/app:ro" \
-w /app \
python:3.12-slim python hello.py
```

**Expected Output:**

```text
Hello from Docker
30
```

**Option Breakdown:**
- `--rm`: Automatically removes the container once execution finishes.
- `-v "$(pwd):/app:ro"`: Bind-mounts the current host directory to `/app` inside the container.
- `:ro`: Mounts the directory as **read-only** so the container cannot modify host files.
- `-w /app`: Sets `/app` as the container working directory.
- `python hello.py`: Executes the Python script inside the container.

*(Keep this as an optional additional demonstration; the interactive Python interpreter remains the primary practical method.)*

---

### Step 6: Verify All Images and Containers

Run in the **Kali Linux terminal**:

```bash
docker images
docker ps
docker ps -a
```

**Expected Experiment 7 Containers:**

| Container | Image | Expected status |
|---|---|---|
| `ubuntu-demo` | `ubuntu` | Exited |
| `alpine-demo` | `alpine` | Exited |
| `nginx-demo` | `nginx` | Running |
| `python-demo` | `python:3.12-slim` | Exited |

- `ubuntu-demo`, `alpine-demo`, and `python-demo` stop (`Exited`) when their main interactive shell or interpreter exits.
- `nginx-demo` stays `Running` because its Nginx server daemon keeps running in the background.
- Containers from previous experiments (such as `portfolio-container` from Experiment 6) may also appear in `docker ps -a`.

---

## Restart Existing Containers (Optional)

You can restart and reattach to stopped interactive containers from the **Kali Linux terminal**:

**Restart Ubuntu:**

```bash
docker start -ai ubuntu-demo
```

Inside Ubuntu: `exit`

**Restart Alpine:**

```bash
docker start -ai alpine-demo
```

Inside Alpine: `exit`

**Restart Python:**

```bash
docker start -ai python-demo
```

Inside Python:

```python
print("Python restarted")
exit()
```

Here, `-a` attaches terminal output to the container and `-i` enables interactive input.

---

## Optional Cleanup

After finishing the demonstration, stop `nginx-demo` and remove **only** the containers created for Experiment 7:

```bash
docker stop nginx-demo

docker rm ubuntu-demo
docker rm alpine-demo
docker rm nginx-demo
docker rm python-demo

docker ps -a
```

> **Important:** Do **not** remove unrelated containers from previous experiments, and do **not** remove Docker images because they are useful for offline practical exam preparation.

---

## All Commands Together

You can view the annotated sequence in [`commands.txt`](./commands.txt).

> **Note:** Because several steps enter interactive container shells (`ubuntu`, `alpine`) or the Python interpreter, run each block in the indicated environment rather than running this as an unattended shell script.

### Kali Linux Terminal -> Interactive Containers

```bash
# [Kali Terminal] Verify & start Docker
docker --version
sudo systemctl start docker
sudo systemctl status docker --no-pager
docker images
docker ps

# [Kali Terminal] Download required images
docker pull ubuntu
docker pull alpine
docker pull nginx
docker pull python:3.12-slim
docker images

# [Kali Terminal] Run Ubuntu
docker run -it --name ubuntu-demo ubuntu bash
```

```bash
# [Inside Ubuntu Container]
cat /etc/os-release
pwd
ls
whoami
echo "Hello from Ubuntu"
exit
```

```bash
# [Kali Terminal] Run Alpine
docker run -it --name alpine-demo alpine sh
```

```bash
# [Inside Alpine Container]
cat /etc/os-release
pwd
ls
whoami
echo "Hello from Alpine"
exit
```

```bash
# [Kali Terminal] Run Nginx & verify
docker run -d --name nginx-demo -p 9092:80 nginx
docker ps
curl http://localhost:9092
docker logs nginx-demo

# [Kali Terminal] Run Python
docker run -it --name python-demo python:3.12-slim python
```

```python
# [Inside Python Interpreter]
print("Hello from Docker")
print(10 + 20)
exit()
```

```bash
# [Kali Terminal] Final verification
docker images
docker ps
docker ps -a
```

*(Optional restart, Python source file execution via [`examples/hello.py`](./examples/hello.py), and cleanup commands are provided in the dedicated sections above and in [`commands.txt`](./commands.txt).)*

---

## Quick Practical Exam Commands

If Docker and all four required images are already available locally:

```bash
# [Kali Terminal]
sudo systemctl start docker
docker images

docker run -it --name ubuntu-demo ubuntu bash
```

Inside Ubuntu:

```bash
cat /etc/os-release
exit
```

Back in Kali:

```bash
docker run -it --name alpine-demo alpine sh
```

Inside Alpine:

```bash
cat /etc/os-release
exit
```

Back in Kali:

```bash
docker run -d --name nginx-demo -p 9092:80 nginx
curl http://localhost:9092

docker run -it --name python-demo python:3.12-slim python
```

Inside Python:

```python
print("Hello from Docker")
print(10 + 20)
exit()
```

Back in Kali:

```bash
docker images
docker ps
docker ps -a
```

---

## Offline Practical Preparation

Before the examination, download all required images while connected to the internet:

```bash
docker pull ubuntu
docker pull alpine
docker pull nginx
docker pull python:3.12-slim

docker images
```

Once downloaded locally, all demonstrations run completely without internet access.

### Optional: Export and Import Images

On an internet-connected machine:

```bash
docker save -o experiment7-images.tar ubuntu alpine nginx python:3.12-slim
```

Transfer `experiment7-images.tar` to the offline machine (where Docker Engine must already be installed) and load it:

```bash
docker load -i experiment7-images.tar

docker images
```

> **Note:** Do not upload large `.tar` Docker image archives to GitHub.

---

## Architecture Diagram

```mermaid
flowchart TD
    A[Kali Linux Host] --> B[Docker Engine]
    B --> C[Ubuntu Container]
    B --> D[Alpine Container]
    B --> E[Nginx Container]
    B --> F[Python Container]
    C --> G[Ubuntu Shell]
    D --> H[Alpine Shell]
    E --> I[Web Server Port 9092]
    F --> J[Python Interpreter]
```

**Kernel Sharing Explained:** All four containers share the **Kali Linux host's Linux kernel**, while each container runs its own isolated userspace filesystem, libraries, and processes. Docker does **not** boot four independent operating system kernels.

---

## Comparison of Docker Images

| Image | Category | Main use | Execution mode |
|---|---|---|---|
| `Ubuntu` | Linux distribution | General Linux environment | Interactive |
| `Alpine` | Lightweight Linux distribution | Minimal Linux environment | Interactive |
| `Nginx` | Web server | Hosting websites | Detached |
| `Python` | Programming runtime | Executing Python programs | Interactive |

> **Note:** Alpine is generally much smaller than Ubuntu because it uses minimal utilities (BusyBox and musl libc), though exact image sizes vary by image version/tag.

---

## Interactive vs Detached Mode

| Interactive mode | Detached mode |
|---|---|
| Uses `-it` | Uses `-d` |
| User interacts with the process | Process runs in the background |
| Suitable for shells and interpreters | Suitable for web servers |
| Example: Ubuntu Bash | Example: Nginx |

---

## Important Commands

| Command | Purpose |
|---|---|
| `docker pull` | Download an image |
| `docker images` | List local images |
| `docker run` | Create and start a container |
| `docker run -it` | Run interactively |
| `docker run -d` | Run in the background |
| `docker run --name` | Assign a container name |
| `docker run -p` | Map host and container ports |
| `docker run --rm` | Remove container after execution |
| `docker run -v` | Mount a host directory |
| `docker run -w` | Set the working directory |
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker start -ai` | Restart and attach interactively |
| `docker stop` | Stop a container |
| `docker rm` | Remove a container |
| `docker logs` | View container logs |
| `docker save` | Export Docker images |
| `docker load` | Import Docker images |
| `cat /etc/os-release` | Display Linux distribution information |
| `exit` | Exit the current shell |

---

## Port Allocation

| Service | Host port |
|---|---|
| Existing service | `8080` |
| Jenkins | `8081` |
| Experiment 6 default Nginx | `9090` |
| Experiment 6 portfolio website | `9091` |
| Experiment 7 Nginx | `9092` |

`ubuntu-demo`, `alpine-demo`, and the interactive `python-demo` container do not require published ports. Do not alter the port configurations of previous experiments.

---

## Troubleshooting

### Docker command not found

```bash
sudo apt install docker.io -y
```

### Docker daemon is not running

```bash
sudo systemctl start docker
sudo systemctl status docker
```

### Docker socket permission denied

```bash
sudo usermod -aG docker $USER
newgrp docker
```

### Unable to find image locally

Pull the missing image (substitute the affected image name):

```bash
docker pull ubuntu
```

### Container name already in use

Inspect existing containers:

```bash
docker ps -a
```

If the container already belongs to this practical, restart it:

```bash
docker start -ai ubuntu-demo
```

Or remove only the disposable demonstration container after verifying it is safe:

```bash
docker rm ubuntu-demo
```

### Bash not found in Alpine

Use `sh` instead of `bash`, because Alpine uses `sh` by default:

```bash
docker run -it --name alpine-demo alpine sh
```

### Port `9092` already allocated

Check which process is using port `9092`:

```bash
sudo ss -ltnp | grep ':9092'
```

Or map Nginx to another free port (e.g., `9093`):

```bash
docker run -d --name nginx-demo-alt -p 9093:80 nginx
```

Then open `http://localhost:9093`.

### Nginx webpage not opening

```bash
docker ps
docker logs nginx-demo
curl http://localhost:9092
```

### Python command not found on Kali

Python commands for the main demonstration must be executed **inside the Python container**, not directly on Kali:

```bash
docker run -it --name python-demo python:3.12-slim python
```

### Container disappeared from `docker ps`

`docker ps` lists only running containers. View stopped/exited containers too with:

```bash
docker ps -a
```

### Internet unavailable

Use images already downloaded locally (`docker images`) or load an offline archive with `docker load -i experiment7-images.tar`.

### Accidentally entered the wrong terminal environment

Check your environment with `cat /etc/os-release` (for Ubuntu/Alpine) or look for the `>>>` prompt (Python interpreter). Type `exit` (in Bash/sh) or `exit()` (in Python) to return to the Kali Linux host terminal.

---

## Practical Exam Write-Up

- **Aim:** To run containers for different applications and operating system environments using Docker.
- **Tools:** Kali Linux, Docker, Ubuntu, Alpine Linux, Nginx, and Python.
- **Procedure:** Start Docker, download the required images, run Ubuntu and Alpine containers, execute Linux commands, deploy an Nginx web server, run Python programs, and verify the status of all containers.

## Observation

Docker allows multiple isolated Linux environments and applications to execute on a single host machine.

## Result

Different Linux environments and applications were successfully demonstrated using Docker containers after verifying their expected outputs.

---

## Viva Questions and Answers

1. **What is Docker?**
   - A platform used to build and run applications in containers.

2. **What is a Docker image?**
   - A read-only template used to create containers.

3. **What is a Docker container?**
   - An instance of a Docker image.

4. **What is Ubuntu?**
   - A general-purpose Linux distribution.

5. **What is Alpine Linux?**
   - A lightweight Linux distribution commonly used in containers.

6. **What is Nginx?**
   - A web server used to serve websites and applications.

7. **What is Python?**
   - A high-level programming language.

8. **What does `docker run -it` mean?**
   - Runs a container with interactive input and a terminal.

9. **What does `docker run -d` mean?**
   - Runs a container in the background.

10. **What does `docker pull` do?**
    - Downloads an image from a registry.

11. **What does `docker ps` do?**
    - Displays running containers.

12. **What does `docker ps -a` do?**
    - Displays all containers, including stopped containers.

13. **Why do we use `sh` in Alpine?**
    - Because Bash is not installed by default in the standard Alpine image.

14. **What does `cat /etc/os-release` display?**
    - Information about the Linux distribution.

15. **Can multiple Docker containers run simultaneously?**
    - Yes.

16. **Do Docker containers have separate operating system kernels?**
    - No. Linux containers share the host Linux kernel.

17. **Can Docker run Python without installing Python directly on the host?**
    - Yes, by using a Python Docker image.

18. **Why is Nginx executed in detached mode?**
    - So that the web server continues running in the background.

19. **Why does the Ubuntu container stop after `exit`?**
    - Because its main Bash process terminates.

20. **What is port mapping?**
    - Connecting a host port to a container port.

21. **Which port is used for Nginx in this experiment?**
    - Host port `9092` mapped to container port `80`.

22. **What is a bind mount?**
    - A mechanism for making a host file or directory accessible inside a container.

23. **What does `--rm` do?**
    - Automatically removes the container after it exits.

24. **Can Docker containers run offline?**
    - Yes, when the required images are already available locally.

25. **What is the difference between Docker and a virtual machine?**
    - Docker containers share the host kernel, while virtual machines have their own guest operating system kernel.

26. **What is the main advantage of Alpine Linux?**
    - Its small image size and lightweight environment.

27. **What does `docker start -ai` do?**
    - Starts an existing container and attaches interactive input and output.

28. **What is container isolation?**
    - Separating application processes and resources from other containers and the host environment.
