# Experiment 6: Understanding Docker Architecture, Container Lifecycle, Image Management and Custom Docker Image Creation

## Aim

To understand Docker architecture, manage Docker images and containers, perform container lifecycle operations, and create a custom Docker image using a `Dockerfile`.

## Tools Required

- Kali Linux
- Docker Engine
- Docker CLI
- Docker Hub
- Nginx
- Firefox
- Terminal

## Scenario

A developer wants to deploy a personal portfolio website using Docker. First, demonstrate Docker container lifecycle operations using Nginx, then create a custom Docker image containing the existing portfolio website.

> **Environment Note:** All Docker commands and verification steps below are intended for the Kali Linux practical environment.

---

## Download and Install Docker

Docker is already installed in the Kali Linux lab environment. First verify the existing installation (do not reinstall Docker if it is already available):

```bash
docker --version
```

If Docker is not installed, run the following one-time installation commands for Kali Linux:

```bash
sudo apt update
sudo apt install docker.io -y

sudo systemctl enable docker
sudo systemctl start docker

docker --version
```

To allow the current user to execute Docker commands without `sudo`:

```bash
sudo usermod -aG docker $USER
newgrp docker
```

> **Security Note:** Membership in the `docker` group grants root-equivalent system privileges and should only be configured for trusted users. You may also need to log out and log back in for group changes to apply across all terminal sessions.

Verify Docker is working:

```bash
sudo systemctl status docker --no-pager
docker ps
docker images
```

---

## Docker Architecture

- **Docker Client:** The CLI tool (`docker`) that accepts commands from the user and sends them to the Docker Daemon.
- **Docker Daemon (`dockerd`):** The background service that manages Docker images, containers, networks, and volumes.
- **Docker Image:** A read-only template containing an application, runtime, libraries, and configuration used to create containers.
- **Docker Container:** A runnable (running or stopped) isolated instance created from a Docker image.
- **Docker Registry:** A service that stores and distributes Docker images.
- **Docker Hub:** The default public Docker image registry (`hub.docker.com`).
- **Dockerfile:** A plain text file containing step-by-step instructions to build a custom Docker image.

### Docker Architecture Diagram

```mermaid
flowchart LR
    A[User] --> B[Docker Client]
    B --> C[Docker Daemon]
    C --> D[Docker Images]
    C --> E[Docker Containers]
    C --> F[Docker Networks and Volumes]
    C <--> G[Docker Hub]
```

---

## Start Docker

Ensure the Docker service is running:

```bash
sudo systemctl start docker
sudo systemctl status docker --no-pager

docker --version
docker ps
```

**Expected Docker service status:**

```text
Active: active (running)
```

---

## Download an Nginx Image

Pull the official Nginx web server image from Docker Hub:

```bash
docker pull nginx
docker images
```

`docker pull` downloads an image from a Docker registry (Docker Hub by default). Internet access is required if the `nginx` image is not already cached locally.

---

## Create and Run a Container

Create and launch a detached Nginx container mapped to host port `9090`:

```bash
docker run -d --name demo-container -p 9090:80 nginx
```

**Argument Breakdown:**
- `docker run`: Creates and starts a new container from an image.
- `-d`: Runs the container in detached (background) mode.
- `--name`: Assigns a custom name (`demo-container`) to the container.
- `-p`: Maps a host port to a container port.
- `9090:80`: Maps host port `9090` to container port `80` (Nginx's default HTTP port).
- `nginx`: Specifies the Docker image to run.

Verify the running container:

```bash
docker ps
docker ps -a
```

Open Firefox and visit `http://localhost:9090`, or test from the terminal:

```bash
curl http://localhost:9090
```

**Expected output:** `Welcome to nginx!` (inside the default Nginx HTML welcome page).

---

## Docker Container Lifecycle

Perform the lifecycle operations one by one on `demo-container`:

### 1. Stop the Container

Gracefully stops a running container (`Exited` status):

```bash
docker stop demo-container
docker ps -a
```

### 2. Start the Container

Starts the stopped container again (`Up` status):

```bash
docker start demo-container
docker ps
```

### 3. Pause the Container

Suspends all processes inside the running container without stopping it (`Paused` status):

```bash
docker pause demo-container
docker ps
```

### 4. Unpause the Container

Resumes all suspended processes (`Up` status):

```bash
docker unpause demo-container
docker ps
```

### 5. Restart the Container

Stops and immediately starts the container again (`Up` status):

```bash
docker restart demo-container
docker ps
```

### 6. View Container Logs

Displays stdout/stderr logs produced by the container (such as Nginx HTTP access logs):

```bash
docker logs demo-container
```

### 7. Inspect the Container

Displays detailed low-level JSON metadata (IP address, mounts, ports, state):

```bash
docker inspect demo-container
```

### 8. Stop and Remove the Container

Stops the demonstration container and removes it permanently from `docker ps -a`:

```bash
docker stop demo-container
docker rm demo-container
docker ps -a
```

### Container Lifecycle Diagram

```mermaid
flowchart TD
    A[Docker Image] --> B[Created Container]
    B --> C[Running Container]
    C --> D[Paused Container]
    D --> C
    C --> E[Stopped Container]
    E --> C
    E --> F[Removed Container]
```

---

## Docker Image Management

Inspect locally available images and their layers:

```bash
docker images
docker image ls
docker image inspect nginx
docker image history nginx
```

To remove an unused image (optional):

```bash
docker rmi IMAGE_NAME
```

> **Note:** Do **not** remove the `nginx` image here—it is required as the base image for building your custom portfolio image. Also avoid removing unrelated Docker images or containers.

---

## Reuse the Portfolio Website

Reuse the portfolio website created in Experiments 1 and 2 (do not overwrite existing files unnecessarily):

```bash
cd ~/portfolio-website
ls
cat index.html
cat contact.html
```

If `~/portfolio-website` is unavailable on the current machine, create it with the following files:

```bash
cd ~
mkdir -p portfolio-website
cd portfolio-website
nano index.html
```

[`portfolio-website/index.html`](./portfolio-website/index.html):

```html
<h1>My Portfolio</h1>
<section>Projects</section>
<p>Updated from GitHub</p>
```

Create `contact.html` if it does not already exist:

```bash
nano contact.html
```

[`portfolio-website/contact.html`](./portfolio-website/contact.html):

```html
<h1>Contact Me</h1>
```

---

## Create a Dockerfile

Inside `~/portfolio-website`, create a file named `Dockerfile`:

```bash
cd ~/portfolio-website
nano Dockerfile
```

Paste the primary [`portfolio-website/Dockerfile`](./portfolio-website/Dockerfile) used during the practical:

```dockerfile
FROM nginx
COPY index.html /usr/share/nginx/html/index.html
```

**Instruction Breakdown:**
- `FROM nginx`: Uses the official `nginx` image as the base image.
- `COPY`: Copies local website files from the build context into the container image.
- `/usr/share/nginx/html/`: The default web root directory served by Nginx.

### Optional Variation (Include Both HTML Pages)

To deploy both `index.html` and `contact.html`, you can use a wildcard `COPY` instruction:

```dockerfile
FROM nginx
COPY *.html /usr/share/nginx/html/
```

This optional variation makes `contact.html` accessible in the browser alongside `index.html`. The repository keeps the original two-line `Dockerfile` as the primary version.

---

## Build a Custom Docker Image

Build the image from inside `~/portfolio-website`:

```bash
docker build -t portfolio-website .
```

**Argument Breakdown:**
- `docker build`: Builds a custom Docker image from a `Dockerfile`.
- `-t portfolio-website`: Tags (names) the resulting image `portfolio-website`.
- `.` (trailing dot): Specifies the current directory as the build context.

> **IMPORTANT:** During the practical, forgetting the trailing dot caused `docker build` to fail. **The final dot (`.`) is mandatory**—never omit it.

Verify the newly built image:

```bash
docker images
```

**Expected image name:** `portfolio-website`

---

## Run the Custom Docker Image

Run a container from your custom image mapped to host port `9091`:

```bash
docker run -d --name portfolio-container -p 9091:80 portfolio-website
```

Verify the container is running:

```bash
docker ps
```

Open Firefox and visit `http://localhost:9091`, or check via terminal:

```bash
curl http://localhost:9091
```

**Expected website content:**

```html
<h1>My Portfolio</h1>
<section>Projects</section>
<p>Updated from GitHub</p>
```

Firefox should display your portfolio webpage instead of the default Nginx welcome page. (If you used the optional `COPY *.html` Dockerfile, also verify `http://localhost:9091/contact.html`.)

---

## Verify the Deployed Website

Run the final verification commands:

```bash
docker images
docker ps
docker ps -a
docker logs portfolio-container
curl http://localhost:9091
```

Optionally open a shell inside the running container to inspect the copied files:

```bash
docker exec -it portfolio-container sh
```

Inside the container:

```bash
ls /usr/share/nginx/html
cat /usr/share/nginx/html/index.html
exit
```

`docker exec` executes commands directly inside an already running container.

---

## All Commands Together

You can copy the complete ordered command list from [`commands.txt`](./commands.txt).

> **Note:** These commands assume fresh demonstration container names (`demo-container` and `portfolio-container`). Inspect existing containers with `docker ps -a` before repeating the experiment.

### 1. Installation & Docker Setup

```bash
# Verify Docker installation
docker --version

# Optional installation if Docker is unavailable
sudo apt update
sudo apt install docker.io -y

# Start Docker
sudo systemctl enable docker
sudo systemctl start docker
sudo systemctl status docker --no-pager

# Optional Docker permission configuration
sudo usermod -aG docker $USER
newgrp docker

# Verify Docker
docker ps
docker images
```

### 2. Container Lifecycle Operations

```bash
# Download Nginx image
docker pull nginx
docker images

# Create and run a container
docker run -d --name demo-container -p 9090:80 nginx

docker ps
docker ps -a
curl http://localhost:9090

# Container lifecycle operations
docker stop demo-container
docker start demo-container
docker pause demo-container
docker unpause demo-container
docker restart demo-container

# View container details
docker logs demo-container
docker inspect demo-container

# Stop and remove demonstration container
docker stop demo-container
docker rm demo-container
docker ps -a
```

### 3. Custom Image Creation & Deployment

```bash
# Reuse portfolio website
cd ~/portfolio-website
ls
cat index.html

# Create Dockerfile
nano Dockerfile

# Paste:
# FROM nginx
# COPY index.html /usr/share/nginx/html/index.html

# Build custom Docker image
docker build -t portfolio-website .

# Verify image
docker images

# Run custom container
docker run -d --name portfolio-container -p 9091:80 portfolio-website

# Verify deployment
docker ps
curl http://localhost:9091

# Final verification
docker images
docker ps -a
docker logs portfolio-container
```

### Source Files Referenced

- [`portfolio-website/Dockerfile`](./portfolio-website/Dockerfile)
- [`portfolio-website/index.html`](./portfolio-website/index.html)
- [`portfolio-website/contact.html`](./portfolio-website/contact.html)

---

## Quick Practical Exam Commands

If Docker and the `nginx` image are already available:

```bash
sudo systemctl start docker

docker images

docker run -d --name demo-container -p 9090:80 nginx

docker ps
docker stop demo-container
docker start demo-container
docker pause demo-container
docker unpause demo-container
docker restart demo-container
docker logs demo-container
docker stop demo-container
docker rm demo-container

cd ~/portfolio-website
nano Dockerfile
```

Paste into `Dockerfile`:

```dockerfile
FROM nginx
COPY index.html /usr/share/nginx/html/index.html
```

Continue:

```bash
docker build -t portfolio-website .

docker run -d --name portfolio-container -p 9091:80 portfolio-website

docker images
docker ps
curl http://localhost:9091
```

Open in Firefox: `http://localhost:9091`

---

## Offline Practical Preparation

Docker containers and builds can run completely offline once the required base images are already downloaded locally.

Before the examination, pull `nginx` and confirm it appears in `docker images`:

```bash
docker pull nginx
docker images
```

To build your custom image offline using the locally cached `nginx` image without contacting Docker Hub:

```bash
docker build --pull=false -t portfolio-website .
```

### Optional: Transferring Images Between Machines

On an internet-connected machine:

```bash
docker pull nginx
docker save -o nginx-image.tar nginx
```

On the offline machine (assuming Docker Engine is already installed):

```bash
docker load -i nginx-image.tar
docker images
```

> **Note:** Never commit large `.tar` image archives like `nginx-image.tar` to GitHub.

---

## Important Docker Commands

| Command | Purpose |
|---|---|
| `docker --version` | Check Docker version |
| `docker pull` | Download an image |
| `docker images` | List available images |
| `docker run` | Create and start a container |
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker stop` | Stop a container |
| `docker start` | Start a stopped container |
| `docker pause` | Pause a running container |
| `docker unpause` | Resume a paused container |
| `docker restart` | Restart a container |
| `docker logs` | Display container logs |
| `docker inspect` | Display detailed information |
| `docker rm` | Remove a container |
| `docker rmi` | Remove an image |
| `docker build` | Build a custom image |
| `docker exec` | Execute commands inside a running container |
| `docker save` | Export an image |
| `docker load` | Import an image |

---

## Docker Image vs Docker Container

| Docker Image | Docker Container |
|---|---|
| Read-only application template | Instance of an image |
| Contains application and dependencies | Executes the application |
| Created using `docker build` or downloaded | Created using `docker run` |
| Can be reused multiple times | Has its own runtime state |
| Listed using `docker images` | Listed using `docker ps -a` |

---

## Docker vs Virtual Machine

| Docker Container | Virtual Machine |
|---|---|
| Shares the host operating system kernel | Uses its own guest operating system kernel |
| Lightweight | Generally requires more resources |
| Usually starts quickly | Generally takes longer to start |
| Application-level isolation | Machine-level virtualization |
| Uses Docker Engine | Uses a hypervisor |

---

## Port Allocation

Keep the following port assignments consistent across the lab (do not modify Jenkins or existing Docker services):

| Service | Port |
|---|---|
| Existing service using port 8080 | `8080` |
| Jenkins | `8081` |
| Default Nginx demonstration | `9090` |
| Custom portfolio website | `9091` |

---

## Troubleshooting

### Docker command not found

```bash
sudo apt install docker.io -y
```

### Cannot connect to Docker daemon

```bash
sudo systemctl start docker
sudo systemctl status docker
```

### Permission denied while connecting to Docker socket

```bash
sudo usermod -aG docker $USER
newgrp docker
```

Alternatively, prefix the Docker command with `sudo`.

### Docker build requires a build context argument

- **Incorrect:** `docker build -t portfolio-website`
- **Correct:** `docker build -t portfolio-website .`

The trailing dot (`.`) specifying the build context directory is mandatory.

### Dockerfile not found

```bash
cd ~/portfolio-website
ls
```

Ensure the filename is exactly `Dockerfile` (with a capital `D` and no `.txt` extension).

### Container name already in use

Inspect existing containers:

```bash
docker ps -a
```

Only after confirming a container belongs to this disposable practical demonstration, remove it:

```bash
docker rm -f demo-container
```

or for the portfolio demonstration container:

```bash
docker rm -f portfolio-container
```

### Port already allocated

Check what process is listening on port `9091`:

```bash
sudo ss -ltnp | grep ':9091'
```

Alternatively, map to another free host port:

```bash
docker run -d --name portfolio-demo-alt -p 9095:80 portfolio-website
```

Then open `http://localhost:9095`.

### Website displays default Nginx page

Check the `COPY` instruction in `Dockerfile` and the contents of `index.html`, then rebuild:

```bash
docker build -t portfolio-website .
```

Remove only the previous `portfolio-container` and run a fresh container from the updated `portfolio-website` image.

### Image not found

```bash
docker images
```

Pull (`docker pull nginx`) or build (`docker build -t portfolio-website .`) the missing image.

### Unable to download image

Check internet connectivity in Kali Linux, or load a previously exported image archive using `docker load -i nginx-image.tar`.

### Container exited unexpectedly

```bash
docker ps -a
docker logs CONTAINER_NAME
```

### Contact page not found

The primary two-line `Dockerfile` copies only `index.html`. Use the optional `COPY *.html /usr/share/nginx/html/` Dockerfile if you also want `contact.html` served at `/contact.html`.

---

## Practical Exam Write-Up

- **Aim:** To understand Docker architecture, perform container lifecycle operations, and create a custom Docker image using a `Dockerfile`.
- **Tools:** Kali Linux, Docker, Docker Hub, Nginx, and Firefox.
- **Procedure:** Start Docker, download the Nginx image, create a container, perform lifecycle operations, create a `Dockerfile` for the portfolio website, build a custom image, and deploy the website using Docker.

## Observation

Docker successfully managed container lifecycle operations and hosted the portfolio website using a custom Docker image.

## Result

Docker image management, container lifecycle operations, and custom image creation were successfully demonstrated after verifying the expected outputs.

---

## Viva Questions and Answers

1. **What is Docker?**
   - A platform for building, distributing, and running applications in containers.

2. **What is a Docker image?**
   - A read-only template used to create containers.

3. **What is a Docker container?**
   - An instance of a Docker image.

4. **What is a `Dockerfile`?**
   - A file containing instructions to build a Docker image.

5. **What is Docker Hub?**
   - A registry for storing and distributing Docker images.

6. **What is Docker Daemon?**
   - A background service that manages Docker resources.

7. **What is Docker Client?**
   - An interface used to communicate with Docker Daemon.

8. **What does `docker pull` do?**
   - Downloads a Docker image.

9. **What does `docker run` do?**
   - Creates and starts a container.

10. **What does `docker ps` do?**
    - Displays running containers.

11. **What does `docker ps -a` do?**
    - Displays all containers.

12. **What does `docker stop` do?**
    - Stops a running container.

13. **What does `docker pause` do?**
    - Temporarily suspends container processes.

14. **What does `docker unpause` do?**
    - Resumes paused container processes.

15. **What does `docker rm` do?**
    - Removes a container.

16. **What does `docker rmi` do?**
    - Removes a Docker image.

17. **What does `docker build` do?**
    - Builds a custom Docker image.

18. **What does `FROM` mean in a `Dockerfile`?**
    - Specifies the base image.

19. **What does `COPY` mean in a `Dockerfile`?**
    - Copies files from the build context into the image.

20. **What does `-d` mean?**
    - Runs the container in detached mode.

21. **What does `-p` mean?**
    - Maps a host port to a container port.

22. **What is Nginx?**
    - A web server used to serve websites and applications.

23. **Why is the dot required in `docker build`?**
    - It specifies the current directory as the build context.

24. **What is the difference between Docker and a virtual machine?**
    - Docker containers share the host kernel, while virtual machines run their own guest operating system kernel.

25. **Can Docker work offline?**
    - Yes, if Docker and the required images are already available locally.

26. **What does `docker exec` do?**
    - Executes commands inside a running container.

27. **Which port is used for our portfolio website?**
    - Host port `9091` mapped to container port `80`.

28. **What is containerization?**
    - Packaging an application and its dependencies into an isolated container environment.
