# Experiment 8B: Perform Static Code Analysis Using SonarQube

## Aim

To perform static analysis of application source code using SonarQube and identify code quality issues, maintainability problems, and potential security weaknesses.

## Tools Required

- Kali Linux
- Docker Engine
- SonarQube Community Edition
- SonarScanner CLI
- JavaScript
- Node.js
- Firefox
- Terminal

## Scenario

An organization wants to improve application security and source code quality before deploying its software. Use SonarQube to analyze JavaScript source code, identify issues, and recommend improvements.

> **Environment Note:** All Docker, sysctl, terminal, and browser steps below are intended for the Kali Linux practical environment.

---

## Introduction to SonarQube

- **SonarQube** is a platform for continuous source code quality and security analysis.
- It identifies potential **bugs**, **security vulnerabilities**, **security hotspots**, and **maintainability issues** (code smells).
- It performs **static code analysis**—analyzing source code without executing the application.
- It generates visual code quality reports and metrics through a web dashboard.
- It integrates smoothly with CI/CD servers such as Jenkins.
- **SonarScanner** inspects local project files and uploads the analysis report to the SonarQube server.

Performing static analysis before deployment helps catch bugs, messy code, and security weaknesses early in the DevSecOps lifecycle.

---

## Installation and Prerequisites

This experiment reuses **Docker** from Experiments 6 and 7, and **Node.js** from Experiment 8A. Do not reinstall Docker unnecessarily.

Verify Docker:

```bash
docker --version

sudo systemctl start docker
sudo systemctl status docker --no-pager

docker ps
docker images
```

If Docker is unavailable, refer to [Experiment 6: Docker Architecture, Lifecycle and Dockerfile](../Experiment-06-Docker-Dockerfile/README.md).

Verify Node.js if needed:

```bash
node -v
npm -v
```

---

## Configure Linux Memory Settings

SonarQube uses **Elasticsearch** internally, which requires a higher `vm.max_map_count` limit than the default Linux value.

Apply the temporary kernel setting (primary practical method):

```bash
sudo sysctl -w vm.max_map_count=524288
```

Verify:

```bash
sysctl vm.max_map_count
```

**Expected output:**

```text
vm.max_map_count = 524288
```

`vm.max_map_count` increases the maximum number of memory-mapped areas available to processes so Elasticsearch can start properly. This temporary setting resets after a system reboot.

### Optional Persistent Configuration

To persist this setting across reboots:

```bash
echo "vm.max_map_count=524288" | sudo tee /etc/sysctl.d/99-sonarqube.conf

sudo sysctl --system
```

*(Keep the temporary `sysctl -w` command as the primary practical exam method.)*

---

## Download SonarQube Docker Image

Pull the SonarQube Community Edition image:

```bash
docker pull sonarqube:community

docker images
```

Internet access is required if `sonarqube:community` is not already available locally.

- Official SonarQube website: https://www.sonarsource.com/products/sonarqube/
- Official SonarQube documentation: https://docs.sonarsource.com/

---

## Run SonarQube Container

Start the SonarQube container mapped to port `9000`:

```bash
docker run -d --name sonarqube -p 9000:9000 sonarqube:community
```

Verify the container is running:

```bash
docker ps
docker ps -a
```

Monitor startup logs until SonarQube finishes initializing:

```bash
docker logs -f sonarqube
```

Wait until the logs indicate that SonarQube is operational (this may take several minutes). Press `Ctrl+C` to stop following the logs—this returns you to your terminal **without** stopping the container.

> **Note:** Do not stop or remove unrelated Docker containers from previous experiments.

---

## Open SonarQube Dashboard

Open Firefox and visit `http://localhost:9000`:

```bash
firefox-esr http://localhost:9000
```

For a fresh SonarQube installation, the documented default credentials are normally:

```text
Username: admin
Password: admin
```

SonarQube may prompt you to change the default password upon first login.

> **Security Note:** `admin` / `admin` are the documented default installation credentials, **not** personal credentials. Never commit your updated SonarQube password to the repository.

---

## Create a SonarQube Project

Complete the following steps in the SonarQube web dashboard (exact labels may vary slightly by SonarQube version):

1. Sign in to SonarQube.
2. Open **Projects**.
3. Click **Create Project**.
4. Select the **Local** project creation option.
5. Enter the project display name: `Security Project`.
6. Enter the project key: `security-project`.
7. Enter the main branch name `main`, if requested.
8. Click **Next**.
9. Select the default configuration (e.g., Global/Default settings).
10. Create the project.
11. Select the **Locally** executed analysis method.

---

## Generate an Authentication Token

SonarScanner requires an authentication token to submit reports to the SonarQube server.

Recommended steps:

1. Click your account profile icon in the top-right corner.
2. Open **My Account**.
3. Open the **Security** tab (direct URL: `http://localhost:9000/account/security`).
4. Navigate to the **Generate Tokens** section.
5. Enter the token name: `Scanner`.
6. Select **User Token** for this controlled local demonstration.
7. Choose an appropriate expiration period, such as **30 days**.
8. Click **Generate**.
9. Copy the generated token immediately and store it securely in memory.

*(A Project Analysis Token with appropriate project permissions can also be used.)*

> **Security Warning:** Never store actual SonarQube tokens in source files, `sonar-project.properties`, documentation, screenshots, terminal logs, or Git commits.

---

## Step-by-Step Procedure

### Step 1: Reuse the Existing Security Project

Navigate to the `~/security-project` directory created in Experiment 8A (do not delete the existing npm project or its dependencies):

```bash
cd ~/security-project

ls
```

If the directory does not exist:

```bash
cd ~
mkdir -p security-project
cd security-project
```

### Step 2: Create the JavaScript Source File (`app.js`)

Create `app.js`:

```bash
nano app.js
```

Paste the original code used during the practical (saved in [`security-project/app.js`](./security-project/app.js)):

```javascript
function calculate(a, b) {
    var unused = 100;

    if (a > 0) {
        return a + b;
    } else {
        return a + b;
    }
}

console.log(calculate(10, 20));
```

**Why this code has maintainability issues:**
- Contains an **unused variable** (`var unused = 100;`).
- Contains **duplicate logic** in both the `if` and `else` branches (`return a + b;`).
- Contains an **unnecessary conditional statement** (`if (a > 0)`).
- Uses `var` instead of modern `let`/`const` declarations where applicable.

*(The exact issues reported depend on the active SonarQube rules and quality profile. Note that this example focuses on maintainability/code quality—do not assume it necessarily contains an exploitable security vulnerability.)*

Optionally run the file with Node.js:

```bash
node app.js
```

**Expected application output:** `30` (demonstrating that a program can produce correct runtime output while still having code quality problems).

### Step 3: Create SonarQube Configuration (`sonar-project.properties`)

Create `sonar-project.properties`:

```bash
nano sonar-project.properties
```

Paste the configuration (saved in [`security-project/sonar-project.properties`](./security-project/sonar-project.properties)):

```properties
sonar.projectKey=security-project
sonar.projectName=Security Project
sonar.sources=.
sonar.exclusions=node_modules/**,app-fixed.js
sonar.host.url=http://localhost:9000
```

| Property | Purpose |
|---|---|
| `sonar.projectKey` | Unique project identifier |
| `sonar.projectName` | Project display name |
| `sonar.sources` | Directory containing source code |
| `sonar.exclusions` | Files and directories excluded from analysis |
| `sonar.host.url` | SonarQube server address |

> **Note:** The original practical excluded `node_modules/**`. `app-fixed.js` is additionally excluded here so the optional remediation example in this repository does not affect the initial scan. **Do not** add your authentication token to `sonar-project.properties`.

### Step 4: Download SonarScanner CLI

Pull the official Docker-based SonarScanner image:

```bash
docker pull sonarsource/sonar-scanner-cli

docker images
```

Using the Docker-based SonarScanner avoids installing the scanner CLI and its Java runtime manually on Kali Linux.

### Step 5: Configure the Authentication Token Securely

Read your token into the `SONAR_TOKEN` environment variable without echoing it to the terminal or shell history:

```bash
unset SONAR_TOKEN

read -rs SONAR_TOKEN

export SONAR_TOKEN
```

After running `read -rs SONAR_TOKEN`, paste your actual token and press `Enter` (input remains hidden).

- `SONAR_TOKEN` is the **environment variable name**; the generated token is its **value**.
- **Never** use the token itself as a variable name (do not write `export ACTUAL_TOKEN`), and **never** print it with `echo`.

Verify only that the variable is non-empty:

```bash
test -n "$SONAR_TOKEN" && echo "Token configured"
```

### Step 6: Validate the SonarQube Token

Before launching the scanner, validate the token against SonarQube's authentication API:

```bash
curl -s \
-H "Authorization: Bearer $SONAR_TOKEN" \
http://localhost:9000/api/authentication/validate
```

**Expected successful response:**

```json
{"valid":true}
```

If the response is `{"valid":false}`, **do not** run the scanner yet—generate a new token and re-export `SONAR_TOKEN`. *(Note: `{"valid":true}` confirms authentication, though project-specific analysis permissions are still governed by the project's permission settings.)*

### Step 7: Run SonarScanner

Confirm `app.js` and `sonar-project.properties` are in `~/security-project`:

```bash
cd ~/security-project

ls
```

Run SonarScanner using Docker:

```bash
docker run --rm \
--network host \
-e SONAR_TOKEN \
-v "$(pwd):/usr/src" \
sonarsource/sonar-scanner-cli
```

**Argument Breakdown:**
- `docker run`: Creates and starts the scanner container.
- `--rm`: Automatically removes the container once scanning finishes.
- `--network host`: Connects the container to the Kali Linux host network so it can reach `http://localhost:9000`.
- `-e SONAR_TOKEN`: Passes the `SONAR_TOKEN` environment variable securely into the container.
- `-v "$(pwd):/usr/src"`: Mounts the current project directory into `/usr/src` inside the scanner container.
- `sonarsource/sonar-scanner-cli`: Specifies the SonarScanner CLI image.

> **Platform Note:** These commands are intended for Docker Engine on Kali Linux; `--network host` behavior differs on Windows and macOS.

---

## Expected Scanner Output vs. Original Practical Status

### Expected Successful Output (When Authentication & Permissions Succeed)

```text
INFO: Analysis report generated
INFO: Analysis report uploaded
INFO: ANALYSIS SUCCESSFUL
INFO: EXECUTION SUCCESS
```

### Actual Original Practical Status

> **Important Transparency Note:** The output above is the **representative expected output** for a valid token setup—it is **not** a log from the original lab run. During the original practical:
> - SonarQube was successfully installed and running on port `9000`.
> - The dashboard was accessible and the project and scanner configuration were prepared.
> - However, the scanner encountered an **HTTP 401 Unauthorized** authentication error, so final analysis completion was not yet confirmed during that session.

---

## View the Analysis Dashboard

Once a scan succeeds:

1. Open `http://localhost:9000`.
2. Select **Security Project**.
3. Wait for background task processing to complete.
4. Open the **Overview** section.
5. Open the **Issues** section.
6. Review the reported issues.
7. Click individual source code lines to inspect findings.
8. Review suggested improvements.
9. Check the **Quality Gate** status.

**Dashboard Concepts** *(labels may vary slightly across SonarQube versions)*:
- **Bugs:** Code defects that may cause incorrect runtime behavior.
- **Vulnerabilities:** Potential security weaknesses in source code.
- **Code Smells:** Maintainability problems making code harder to read or update.
- **Security Hotspots:** Security-sensitive code segments requiring human review.
- **Duplications:** Repeated blocks of code across or within files.
- **Coverage:** Percentage of source code exercised by automated tests.
- **Quality Gate:** Configured pass/fail criteria determining whether code meets quality standards.

---

## Optional: Improve the JavaScript Code (`app-fixed.js`)

[`security-project/app-fixed.js`](./security-project/app-fixed.js) provides an improved version of `app.js`:

```javascript
function calculate(a, b) {
    return a + b;
}

console.log(calculate(10, 20));
```

**Improvements Made:**
- Removed the unused variable (`unused`).
- Removed the unnecessary `if-else` condition.
- Removed duplicate `return a + b;` logic.
- Preserved the exact expected output (`30`).

### How to Test Remediation Locally

1. Back up the original code and swap in the fixed code:

```bash
cp app.js app-original.backup
cp app-fixed.js app.js
node app.js
```

*(Expected output: `30`. If working directly in Kali without `app-fixed.js`, create it with the code above first.)*

2. Re-run SonarScanner and refresh the SonarQube dashboard to compare findings before and after remediation:

```bash
docker run --rm \
--network host \
-e SONAR_TOKEN \
-v "$(pwd):/usr/src" \
sonarsource/sonar-scanner-cli
```

3. Restore the original demonstration file when finished:

```bash
cp app-original.backup app.js
```

*(Note: This optional remediation flow was not executed to completion during the original practical because of the HTTP 401 error.)*

---

## Before and After Code Comparison

*(This is a source code comparison, not a verified SonarQube scan result.)*

| Parameter | Original code | Improved code |
|---|---|---|
| Unused variable | Present | Removed |
| Duplicate branch logic | Present | Removed |
| Unnecessary condition | Present | Removed |
| Application output | `30` | `30` |
| Readability | Less clear | Improved |
| Maintainability | Potential issues | Improved structure |

---

## All Commands Together

You can view the complete ordered list in [`commands.txt`](./commands.txt).

### 1. Installation & SonarQube Setup

```bash
# Verify Docker
docker --version

# Start Docker
sudo systemctl start docker
sudo systemctl status docker --no-pager

# Configure Linux memory settings
sudo sysctl -w vm.max_map_count=524288

# Download SonarQube
docker pull sonarqube:community

# Run SonarQube
docker run -d --name sonarqube -p 9000:9000 sonarqube:community

# Verify container
docker ps

# Monitor startup (press Ctrl+C to return to terminal without stopping container)
docker logs -f sonarqube

# Open SonarQube
firefox-esr http://localhost:9000
```

### 2. Manual GUI Configuration

- Sign in (`admin` / `admin`, then update password if prompted).
- Create **Security Project** with project key `security-project` and main branch `main`.
- Generate a valid User Token under **My Account -> Security** (`http://localhost:9000/account/security`).

### 3. Project Files, Authentication & Scanner Execution

```bash
# Reuse existing project
cd ~/security-project

# Create JavaScript source file
nano app.js
# Paste the provided app.js code

# Create scanner configuration
nano sonar-project.properties
# Paste the provided sonar-project.properties content

# Download SonarScanner
docker pull sonarsource/sonar-scanner-cli

# Configure authentication securely
unset SONAR_TOKEN
read -rs SONAR_TOKEN
export SONAR_TOKEN

# Validate authentication
curl -s \
-H "Authorization: Bearer $SONAR_TOKEN" \
http://localhost:9000/api/authentication/validate
```

**Only after receiving `{"valid":true}`, execute the scanner:**

```bash
docker run --rm \
--network host \
-e SONAR_TOKEN \
-v "$(pwd):/usr/src" \
sonarsource/sonar-scanner-cli
```

Open `http://localhost:9000` to inspect the dashboard, and clear the token from your shell when finished:

```bash
unset SONAR_TOKEN
```

### Reference Files in Repository

- [`security-project/app.js`](./security-project/app.js)
- [`security-project/app-fixed.js`](./security-project/app-fixed.js)
- [`security-project/sonar-project.properties`](./security-project/sonar-project.properties)
- [`security-project/.gitignore`](./security-project/.gitignore)

---

## Quick Practical Exam Commands

If the Docker images and `sonarqube` container are already available (and `app.js` + `sonar-project.properties` already exist in `~/security-project`):

```bash
sudo systemctl start docker

sudo sysctl -w vm.max_map_count=524288

docker start sonarqube

docker ps

firefox-esr http://localhost:9000
```

Once SonarQube is ready and you have a valid token:

```bash
cd ~/security-project

unset SONAR_TOKEN
read -rs SONAR_TOKEN
export SONAR_TOKEN

curl -s \
-H "Authorization: Bearer $SONAR_TOKEN" \
http://localhost:9000/api/authentication/validate
```

After receiving `{"valid":true}`:

```bash
docker run --rm \
--network host \
-e SONAR_TOKEN \
-v "$(pwd):/usr/src" \
sonarsource/sonar-scanner-cli
```

Open `http://localhost:9000` and review the actual results.

---

## Offline Practical Preparation

Unlike Snyk, a locally hosted SonarQube server can potentially perform static analysis offline without contacting an external cloud service.

Before the examination (while internet access is available):

```bash
docker pull sonarqube:community
docker pull sonarsource/sonar-scanner-cli

docker images
```

Start SonarQube, create `Security Project`, and run a successful trial scan while online so required analyzers and scanner plugins are downloaded and cached.

### Optional Image Backup

```bash
# On an internet-connected machine
docker save -o sonarqube-images.tar \
sonarqube:community \
sonarsource/sonar-scanner-cli

# On the offline machine
docker load -i sonarqube-images.tar
```

> **Important Offline Limitations:**
> - Docker Engine must already be installed on the machine.
> - The SonarQube container must be running locally (`vm.max_map_count=524288`).
> - Required scanner components and language analyzers must already be cached.
> - A valid local SonarQube authentication token is required.
> - Local host networking must work properly.
> - `docker save` image archives do **not** contain your SonarQube project database or tokens.
> - Always test offline execution beforehand—do not commit `.tar` image archives to GitHub.

---

## SonarQube Architecture and Analysis Workflow

### SonarQube Architecture

```mermaid
flowchart TD
    A[JavaScript Source Code] --> B[SonarScanner CLI]
    C[sonar-project.properties] --> B
    D[Authentication Token] --> B
    B --> E[SonarQube Server]
    E --> F[Analysis Processing]
    F --> G[SonarQube Dashboard]
    G --> H[Code Quality Issues]
    G --> I[Security Findings]
    G --> J[Quality Gate]
    H --> K[Code Improvement]
    I --> K
    K --> A
```

SonarScanner reads `app.js` and `sonar-project.properties`, authenticates with `SONAR_TOKEN`, and uploads an analysis report to the SonarQube server. SonarQube processes the rules and displays issues, security findings, and Quality Gate status on the dashboard to guide code improvements.

### SonarQube Analysis Workflow

```mermaid
flowchart TD
    A[Start Docker] --> B[Start SonarQube]
    B --> C[Create Project]
    C --> D[Generate Token]
    D --> E[Create Source Code]
    E --> F[Configure Scanner]
    F --> G{Token Valid?}
    G -->|No| H[Regenerate Token]
    H --> G
    G -->|Yes| I[Run SonarScanner]
    I --> J[View Analysis Dashboard]
    J --> K[Improve Source Code]
    K --> L[Rescan Project]
```

---

## Snyk vs SonarQube

| Experiment 8A: Snyk | Experiment 8B: SonarQube |
|---|---|
| Dependency vulnerability scanning | Static source code analysis |
| Analyzes npm dependencies | Analyzes application source code |
| Uses `snyk test` | Uses SonarScanner |
| Identifies known package vulnerabilities | Identifies code quality and potential security issues |
| Recommends dependency upgrades | Recommends source code improvements |
| Standard scan uses Snyk services | Can use a locally hosted server |
| Demonstrated with Lodash | Demonstrated with JavaScript code |

*(Both platforms also provide broader capabilities beyond the specific demonstrations covered in Experiments 8A and 8B.)*

---

## Important Commands

| Command | Purpose |
|---|---|
| `docker pull` | Download Docker image |
| `docker run` | Create and start container |
| `docker start` | Start existing container |
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker logs` | Display container logs |
| `docker logs -f` | Follow container logs |
| `sysctl` | Configure Linux kernel parameters |
| `nano` | Edit a file |
| `read -rs` | Read input without displaying it |
| `export` | Make an environment variable available to child processes |
| `unset` | Remove an environment variable |
| `curl` | Send HTTP requests |
| `--network host` | Use the host network |
| `-e` | Pass environment variables |
| `-v` | Mount a host directory |
| `--rm` | Remove container after execution |
| `node app.js` | Execute JavaScript source code |

---

## Port Allocation

| Service | Host port |
|---|---|
| Existing service | `8080` |
| Jenkins | `8081` |
| Experiment 6 Nginx | `9090` |
| Experiment 6 portfolio website | `9091` |
| Experiment 7 Nginx | `9092` |
| SonarQube | `9000` |

Do not alter port allocations for previous experiments.

---

## Troubleshooting

### Docker daemon not running

```bash
sudo systemctl start docker
sudo systemctl status docker
```

### SonarQube container exited

```bash
docker ps -a
docker logs sonarqube
```

### Elasticsearch memory configuration error

```bash
sudo sysctl -w vm.max_map_count=524288
```

### SonarQube dashboard not opening

```bash
docker ps
docker logs sonarqube
sudo ss -ltnp | grep ':9000'
```

Wait for SonarQube initialization logs to complete before refreshing the browser.

### Container name already in use

```bash
docker ps -a
```

If the existing `sonarqube` container belongs to this practical, start it instead of deleting it (removing it could wipe your SonarQube project database):

```bash
docker start sonarqube
```

### Port `9000` already allocated

```bash
sudo ss -ltnp | grep ':9000'
```

If another port is required, update the Docker port mapping, browser URL, validation API URL, and `sonar.host.url` consistently—do not stop unrelated services.

### HTTP 401 Unauthorized

This was the actual scanner error encountered during the original practical. Common causes include:
- Invalid, expired, or revoked token
- Incorrectly configured `SONAR_TOKEN` variable
- Token generated for a different SonarQube server instance

**Recommended troubleshooting steps:**
1. Open `http://localhost:9000/account/security`.
2. Revoke any exposed or invalid token.
3. Generate a new **User Token**.
4. Re-export and validate it before running the scanner:

```bash
unset SONAR_TOKEN
read -rs SONAR_TOKEN
export SONAR_TOKEN

curl -s \
-H "Authorization: Bearer $SONAR_TOKEN" \
http://localhost:9000/api/authentication/validate
```

Proceed to `docker run ... sonarsource/sonar-scanner-cli` only after receiving `{"valid":true}`. *(Note: Because final scanner execution was not confirmed during the original run, this procedure represents standard troubleshooting rather than a confirmed fix of that session's error.)*

### Token valid but analysis permission denied

Verify that the user/token has **Execute Analysis** permission for `security-project`, and verify `sonar.projectKey` and token scope.

### Incorrect environment variable

The variable must be named `SONAR_TOKEN` with the generated token as its value. Never use the token string itself as an environment variable name.

### Scanner cannot connect to SonarQube

```bash
curl http://localhost:9000/api/system/status
```

Verify `sonar.host.url=http://localhost:9000` and `--network host` in the Docker command.

### Project configuration not found

```bash
cd ~/security-project
ls
cat sonar-project.properties
```

### Scanner directory permission denied

Verify project directory ownership and permissions so the container can read source files and create `.scannerwork/`. Do **not** use `chmod 777` as a blanket fix.

### `node_modules` being scanned

Ensure `sonar.exclusions=node_modules/**,app-fixed.js` is set in `sonar-project.properties`.

### Dashboard does not show updated results

Wait for SonarQube background task processing to finish, and verify the scanner output and `sonar.projectKey`.

### Insufficient system memory

```bash
free -h
docker stats --no-stream
```

Allocate sufficient RAM to the Kali VM to satisfy SonarQube and Elasticsearch requirements.

---

## Repository `.gitignore`

[`security-project/.gitignore`](./security-project/.gitignore) excludes generated files, scanner caches, backups, and local secret files from Git:

```gitignore
node_modules/
.scannerwork/
.sonar/
.env
*.log
*.backup
```

Never store actual authentication tokens in any repository file.

---

## Practical Exam Write-Up

- **Aim:** To perform static source code analysis using SonarQube.
- **Tools:** Kali Linux, Docker, SonarQube, SonarScanner, and JavaScript.
- **Procedure:** Configure Docker and Linux memory settings, start SonarQube, create a project, generate an authentication token, create JavaScript source code, configure SonarScanner, validate authentication, execute static analysis, and inspect the dashboard findings.

### Expected Observation

SonarQube analyzes the source code and reports detected code quality issues and potential security weaknesses.

### Expected Result

Static source code analysis is successfully demonstrated after verifying scanner execution and dashboard results.

> **Status Distinction:** The Observation and Result above describe the **expected practical outcome**. In the original practical session, SonarQube setup and configuration were completed, while scanner authentication encountered an unresolved HTTP 401 error.

---

## Viva Questions and Answers

1. **What is SonarQube?**
   - A platform for continuous source code quality and security analysis.

2. **What is static code analysis?**
   - Analyzing source code without executing the application.

3. **What is SAST?**
   - Static Application Security Testing.

4. **What is SonarScanner?**
   - A tool that analyzes source code and sends analysis results to SonarQube.

5. **What is a code smell?**
   - A coding pattern that may reduce maintainability.

6. **What is a bug?**
   - A defect that may cause incorrect application behavior.

7. **What is a vulnerability?**
   - A weakness that may compromise application security.

8. **What is a security hotspot?**
   - Security-sensitive code that requires review.

9. **What is a Quality Gate?**
   - A set of configured conditions used to evaluate code quality.

10. **What is a Quality Profile?**
    - A collection of analysis rules applied to a programming language.

11. **What is code duplication?**
    - Repetition of similar or identical source code.

12. **What is code coverage?**
    - A measurement of source code exercised by tests.

13. **What is maintainability?**
    - The ease with which software can be understood, modified, and maintained.

14. **Why is SonarQube used in DevSecOps?**
    - To identify source code problems earlier in development.

15. **Which port is used by SonarQube in our practical?**
    - Port `9000`.

16. **Why do we use Docker?**
    - To simplify installation and execution of SonarQube and SonarScanner.

17. **What is `sonar-project.properties`?**
    - A configuration file containing SonarQube project analysis settings.

18. **What is `sonar.projectKey`?**
    - A unique identifier for the SonarQube project.

19. **What is `sonar.sources`?**
    - The location of source code to be analyzed.

20. **What is `sonar.exclusions`?**
    - A configuration used to exclude selected files or directories.

21. **Why do we exclude `node_modules`?**
    - To avoid analyzing unnecessary third-party dependency files during this source code demonstration.

22. **What is `SONAR_TOKEN`?**
    - An environment variable containing the SonarQube authentication token.

23. **Why should authentication tokens not be committed to GitHub?**
    - They may provide unauthorized access to protected resources.

24. **What does HTTP 401 mean?**
    - Authentication is missing or invalid.

25. **What does HTTP 403 mean?**
    - The server refuses the requested operation, commonly because permission is insufficient.

26. **What is the difference between Snyk and SonarQube in this practical?**
    - Snyk scans dependencies, while SonarQube analyzes source code.

27. **Why is the unused variable removed?**
    - To improve code readability and maintainability.

28. **Why is duplicate code removed?**
    - To simplify the program and reduce maintenance effort.

29. **Can SonarQube integrate with Jenkins?**
    - Yes, it can be integrated into CI/CD pipelines.

30. **Can SonarQube work offline?**
    - A local installation can potentially analyze code offline if all required components are available.

31. **Does a successful Quality Gate guarantee complete application security?**
    - No. It only indicates that configured analysis conditions were satisfied.

32. **What is Elasticsearch?**
    - A search and indexing engine used internally by SonarQube.

33. **What is the purpose of `vm.max_map_count`?**
    - It controls the maximum number of memory-mapped areas a process can have.

34. **Why is static analysis performed before deployment?**
    - To identify potential problems before software reaches users.

35. **What is the output of our JavaScript calculator?**
    - `30`.
