# Experiment 9: Create Threat Models to Identify Vulnerabilities in a System Using OWASP Threat Dragon

## Aim

To create a threat model using OWASP Threat Dragon, identify potential security threats using the STRIDE methodology, and recommend appropriate security mitigations.

## Tools Required

- Kali Linux
- Docker Engine
- OWASP Threat Dragon
- Firefox
- Terminal
- STRIDE threat modelling methodology

## Scenario

An organization uses a web-based login and authentication system. Users enter their credentials through a web application, which communicates with a database to authenticate them. Identify potential security threats affecting the system and recommend appropriate countermeasures.

> **Environment & Status Note:** All Docker, terminal, and browser steps below are intended for the Kali Linux practical environment. This document clearly distinguishes:
> - **Actual observed installation error:** `manifest for owasp/threat-dragon:latest not found`
> - **Proposed installation correction:** `owasp/threat-dragon:stable` (verified against official Threat Dragon documentation)
> - **Expected practical procedure & proposed STRIDE findings:** Educational design-level threat analysis
> - **Actual execution results:** Pending practical execution and screenshot verification in Kali Linux

---

## Introduction to Threat Modelling

- **Threat modelling** identifies potential security threats early—before application deployment.
- **OWASP Threat Dragon** is an open-source threat modelling tool maintained by OWASP.
- Threat Dragon lets teams draw **Data Flow Diagrams (DFDs)** and attach threat analyses directly to system components.
- **STRIDE** is a systematic framework for classifying six categories of potential security threats.
- Threat modelling helps developers and architects design more secure systems from the start.
- It is a core practice in **DevSecOps** and secure software development.

> **Key Concept:** Threat modelling identifies **potential design-level risks** so you can add preventive controls early—it does **not** prove that a vulnerability is actively exploitable like a penetration test does.

---

## Docker Prerequisites

Reuse **Docker** installed during Experiments 6, 7, and 8B. Do not reinstall Docker unnecessarily.

Verify Docker is running:

```bash
docker --version

sudo systemctl start docker

sudo systemctl status docker --no-pager

docker ps
docker images
```

If Docker is unavailable, refer to [Experiment 6: Docker Architecture, Lifecycle and Dockerfile](../Experiment-06-Docker-Dockerfile/README.md).

---

## Download OWASP Threat Dragon

### Actual Observed Installation Error

During the practical, attempting to pull the `:latest` tag:

```bash
docker pull owasp/threat-dragon:latest
```

returned the following error:

```text
Error response from daemon: manifest for owasp/threat-dragon:latest not found: manifest unknown: manifest unknown
```

### Verified Installation Correction

Checking the official OWASP Threat Dragon documentation confirms that the official Docker Hub repository (`owasp/threat-dragon`) publishes releases under the `stable` tag (and specific version tags such as `v2.x`) rather than `latest`, and the web application container listens on internal port `3000` using a `.env` configuration mounted at `/app/.env`.

Use the proposed corrected command with the `stable` tag:

```bash
docker pull owasp/threat-dragon:stable
```

Verify the downloaded image:

```bash
docker images
```

> **Status Note:** This `stable` pull command is the **proposed correction** verified against official documentation—do **not** assume the `stable` image has already been downloaded in the Kali environment until you run it.

**Official OWASP Threat Dragon Resources:**
- Project Page: https://owasp.org/www-project-threat-dragon/
- GitHub Repository: https://github.com/OWASP/threat-dragon
- Official Documentation: https://www.threatdragon.com/

---

## Create the Threat Dragon Configuration

Create a working directory and generate the required `.env` configuration file (official Threat Dragon v2 Docker deployments require encryption and JWT signing keys in `.env`, otherwise the server refuses to start):

```bash
cd ~
mkdir -p threat-dragon
cd threat-dragon
```

Generate `.env` using OpenSSL random hex keys:

```bash
cat > .env <<EOF
NODE_ENV=development
SERVER_API_PROTOCOL=http
ENCRYPTION_JWT_SIGNING_KEY=$(openssl rand -hex 16)
ENCRYPTION_JWT_REFRESH_SIGNING_KEY=$(openssl rand -hex 16)
ENCRYPTION_KEYS=[{"isPrimary":true,"id":0,"value":"$(openssl rand -hex 16)"}]
EOF
```

Restrict permissions on `.env` to the file owner only:

```bash
chmod 600 .env
```

**Configuration Explanation:**
- `.env` stores runtime environment variables required by Threat Dragon's Node.js backend.
- `openssl rand -hex 16` generates cryptographically random keys for JWT signing and internal encryption.
- These keys must remain **private** and are intended strictly for a controlled local practical demonstration.
- *(Note: GitHub/GitLab/Bitbucket OAuth keys are optional if using the **Login to Local Session** mode.)*

> **Security Warning:** Never commit the `.env` file or generated encryption keys to GitHub.

---

## Run OWASP Threat Dragon

Run the official container mapped to `127.0.0.1:3000` with the `.env` file mounted at `/app/.env` (matching official OWASP Threat Dragon Docker guidelines):

```bash
docker run -d --name threat-dragon \
-p 127.0.0.1:3000:3000 \
-v "$(pwd)/.env:/app/.env" \
owasp/threat-dragon:stable
```

*(Alternatively, `--env-file .env` can also pass variables if preferred.)*

**Argument Breakdown:**
- `-d`: Runs the container in detached (background) mode.
- `--name threat-dragon`: Assigns a clear container name.
- `-p 127.0.0.1:3000:3000`: Maps local loopback port `3000` to container port `3000`.
- `127.0.0.1`: Restricts access to the local Kali machine only.
- `-v "$(pwd)/.env:/app/.env"`: Mounts your local `.env` configuration into `/app/.env` inside the container.

Verify the container status and startup logs:

```bash
docker ps

docker ps -a

docker logs threat-dragon
```

**Expected Result (Pending Execution):** Threat Dragon starts cleanly without missing-env errors and becomes accessible via `http://localhost:3000`. *(Labelled as an expected result, not an observed successful execution.)*

---

## Open Threat Dragon

Open Firefox ESR and navigate to `http://localhost:3000`:

```bash
firefox-esr http://localhost:3000
```

On the Threat Dragon welcome page, you should see options to sign in using a **Local Session** (`Login to Local Session`) or an external Git provider (such as GitHub). *(Exact button labels may vary slightly depending on the Threat Dragon version installed.)*

---

## Create a Threat Model

Use Threat Dragon's **Local Session** mode so GitHub OAuth authentication is not required:

1. Open OWASP Threat Dragon (`http://localhost:3000`).
2. Select **Login to Local Session** (browser/local model storage option).
3. Click **Create a new empty threat model** (or **New Threat Model**).
4. Enter the following model details:

| Field | Value |
|---|---|
| **Model title** | `Login and Authentication System` |
| **Owner** | `AaYushman Parab` |
| **Description** | `Threat modelling of a web-based authentication system` |
| **Threat modelling methodology** | `STRIDE` |
| **Diagram title** | `Login System DFD` |

5. Save the threat model and open `Login System DFD`.

---

## Create a Data Flow Diagram (DFD)

Inside the `Login System DFD` STRIDE diagram workspace, add the following components:

| Element | Threat Dragon component |
|---|---|
| `User` | External Entity / Actor |
| `Login Application` | Process |
| `User Database` | Data Store |
| `Application Trust Boundary` | Trust Boundary |

### DFD Element Definitions

- **External Entity (Actor):** Represents a human user or external system interacting with the application from outside its control.
- **Process:** Represents an application component that receives, validates, transforms, or routes data.
- **Data Store:** Represents a database, file store, or repository where data is persisted.
- **Data Flow:** Represents information moving between components (request/response arrows).
- **Trust Boundary:** Represents a security boundary separating components with different levels of trust (e.g., untrusted browser user vs. internal application & database).

---

## Connect the Diagram Components

Place **`User`** **outside** `Application Trust Boundary`, and place **`Login Application`** and **`User Database`** **inside** `Application Trust Boundary`.

Connect them with the following four **Data Flows**:

| Source | Destination | Data flow name |
|---|---|---|
| `User` | `Login Application` | `Login Credentials` |
| `Login Application` | `User Database` | `Authentication Query` |
| `User Database` | `Login Application` | `User Record` |
| `Login Application` | `User` | `Login Response` |

*(This represents a simplified authentication architecture designed for educational threat modelling.)*

---

## System Architecture Reference Diagram

The reference Mermaid diagram below is stored in [`threat-model/system-design.md`](./threat-model/system-design.md):

```mermaid
flowchart TD
    U[User]

    subgraph TB[Application Trust Boundary]
        P((Login Application))
        D[(User Database)]
    end

    U -->|Login Credentials| P
    P -->|Authentication Query| D
    D -->|User Record| P
    P -->|Login Response| U
```

> **Note:** This Mermaid diagram serves as a visual reference for building the actual DFD inside OWASP Threat Dragon—it is **not** a substitute for performing the Threat Dragon practical.

---

## STRIDE Methodology

STRIDE classifies security threats into six categories to ensure systematic coverage across components and data flows:

| Letter | Threat | Meaning |
|---|---|---|
| **S** | Spoofing | Pretending to be another user or system |
| **T** | Tampering | Unauthorized modification of information |
| **R** | Repudiation | Denying an action that was performed |
| **I** | Information Disclosure | Unauthorized exposure of sensitive information |
| **D** | Denial of Service | Making a service unavailable |
| **E** | Elevation of Privilege | Obtaining unauthorized permissions |

---

## Identify Threats and Mitigations

Full threat details are documented in [`threat-model/threat-analysis.md`](./threat-model/threat-analysis.md).

> **Educational Scope:** The six entries below are **proposed educational threat modelling findings**, not verified vulnerabilities discovered by penetration testing. Suggested severity levels are illustrative and should be tailored to a real deployment's architecture, likelihood, and impact.

### Threat 1 – Spoofing

- **Affected component:** `Login Application`
- **Threat title:** Unauthorized User Impersonation
- **Description:** An unauthorized person may attempt to authenticate using stolen credentials.
- **Suggested severity:** `High`
- **Mitigation:**
  - Implement multi-factor authentication (MFA).
  - Use secure authentication mechanisms.
  - Apply login rate limiting.

### Threat 2 – Tampering

- **Affected component:** `Login Credentials` data flow
- **Threat title:** Modification of Login Data
- **Description:** Authentication information may be modified while being transmitted over an insecure connection.
- **Suggested severity:** `High`
- **Mitigation:**
  - Use HTTPS and TLS.
  - Validate input on the server.
  - Protect communication integrity.

### Threat 3 – Repudiation

- **Affected component:** `Login Application`
- **Threat title:** Missing Authentication Audit Logs
- **Description:** Users may deny performing authentication-related activities if appropriate logs are unavailable.
- **Suggested severity:** `Medium`
- **Mitigation:**
  - Maintain authentication audit logs.
  - Record timestamps and relevant user identifiers.
  - Protect logs against unauthorized modification.
  - Never record plaintext passwords.

### Threat 4 – Information Disclosure

- **Affected component:** `User Database`
- **Threat title:** Exposure of Sensitive User Information
- **Description:** Sensitive account information may be exposed through unauthorized database access or insecure storage.
- **Suggested severity:** `High`
- **Mitigation:**
  - Hash passwords using a suitable password hashing algorithm such as Argon2id or bcrypt.
  - Restrict database access.
  - Protect sensitive information using appropriate encryption.

### Threat 5 – Denial of Service

- **Affected component:** `Login Application`
- **Threat title:** Excessive Authentication Requests
- **Description:** Excessive login requests may consume application resources and affect service availability.
- **Suggested severity:** `Medium`
- **Mitigation:**
  - Implement request rate limiting.
  - Monitor abnormal traffic.
  - Configure resource limits and appropriate traffic protection.

### Threat 6 – Elevation of Privilege

- **Affected component:** `Login Application`
- **Threat title:** Unauthorized Administrative Access
- **Description:** Weak authorization controls may allow a normal user to access administrative functionality.
- **Suggested severity:** `High`
- **Mitigation:**
  - Implement role-based access control (RBAC).
  - Apply the principle of least privilege.
  - Validate permissions on the server for every protected operation.

---

## Add Threats Inside Threat Dragon

Follow these GUI steps in Threat Dragon (exact field names may vary slightly by version):

1. Click on the relevant diagram component (`Login Application`, `User Database`) or data flow (`Login Credentials`).
2. Open the **Threats** panel/section.
3. Click **New Threat** (or **Add Threat**).
4. Enter the **Threat Title**.
5. Select the **STRIDE** threat category (`Type`).
6. Enter the **Description**.
7. Select the appropriate **Severity / Priority** (`High`, `Medium`, `Low`).
8. Enter the proposed **Mitigation**.
9. Click **Save** / **Accept**.
10. Repeat for all six threats (`T1`–`T6`).

> **Important Guidance:**
> - If your Threat Dragon version offers **Threat Suggestions / Auto-generation**, treat it only as an optional starting aid—Threat Dragon does **not** automatically discover actual exploitable vulnerabilities.
> - Keep every threat status set to **`Open` (Not Mitigated)** unless the corresponding security controls have actually been implemented and verified in code/infrastructure.

---

## Threat Analysis Summary

| ID | STRIDE category | Threat | Suggested severity | Proposed mitigation |
|---|---|---|---|---|
| `T1` | Spoofing | User impersonation | High | MFA and secure authentication |
| `T2` | Tampering | Modification of credentials | High | HTTPS and TLS |
| `T3` | Repudiation | Missing audit logs | Medium | Protected audit logging |
| `T4` | Information Disclosure | Sensitive data exposure | High | Password hashing and access control |
| `T5` | Denial of Service | Excessive login requests | Medium | Rate limiting |
| `T6` | Elevation of Privilege | Unauthorized admin access | High | RBAC and least privilege |

### Proposed Threat Summary

- **Total identified potential threats:** `6`
- **High severity:** `4`
- **Medium severity:** `2`
- **Proposed mitigations:** `6`
- **Verified implemented mitigations:** Not yet established

*(These counts summarize the proposed educational design threats above—do not present them as actual generated Threat Dragon report results until the practical is executed.)*

---

## Save and Export the Threat Model

1. Save the completed diagram inside Threat Dragon.
2. Save the overall threat model.
3. Export or download the threat model in **JSON** format (if supported by your session/toolbar).
4. Generate or print the **PDF** threat model report (if supported).
5. Review all components, threats, severities, and mitigations in the exported files.

**Suggested Export Filenames:**

```text
login-system-threat-model.json
login-system-threat-report.pdf
```

> **Note:** No fabricated JSON export or PDF report is included in this repository. Only genuine files exported directly from Threat Dragon should be added after completing the practical.

---

## Required Screenshots

See [`screenshots/README.md`](./screenshots/README.md) for full details. Capture these eight screenshots during your practical:

1. Threat Dragon Docker container running.
2. Threat Dragon welcome dashboard.
3. Threat model creation.
4. Completed login system data flow diagram.
5. STRIDE threat details.
6. Threat mitigation details.
7. Final threat summary.
8. Exported threat model or report.

> **Reminders:** Do not create fake placeholder screenshots, and never expose authentication credentials, `.env` encryption keys, or personal tokens in screenshots.

---

## All Commands Together

You can copy the full ordered sequence and GUI walkthrough from [`commands.txt`](./commands.txt).

### Terminal Commands (Kali Linux)

```bash
# Verify Docker
docker --version

# Start Docker
sudo systemctl start docker

sudo systemctl status docker --no-pager

# Download Threat Dragon
docker pull owasp/threat-dragon:stable

# Verify image
docker images

# Create project directory
cd ~
mkdir -p threat-dragon
cd threat-dragon

# Create environment configuration
cat > .env <<EOF
NODE_ENV=development
SERVER_API_PROTOCOL=http
ENCRYPTION_JWT_SIGNING_KEY=$(openssl rand -hex 16)
ENCRYPTION_JWT_REFRESH_SIGNING_KEY=$(openssl rand -hex 16)
ENCRYPTION_KEYS=[{"isPrimary":true,"id":0,"value":"$(openssl rand -hex 16)"}]
EOF

# Protect configuration
chmod 600 .env

# Run Threat Dragon
docker run -d --name threat-dragon \
-p 127.0.0.1:3000:3000 \
-v "$(pwd)/.env:/app/.env" \
owasp/threat-dragon:stable

# Verify container
docker ps
docker ps -a

# Check logs
docker logs threat-dragon

# Open dashboard
firefox-esr http://localhost:3000
```

### GUI Procedure Summary

1. Choose **Login to Local Session** -> **Create a new empty threat model**.
2. Set Title `Login and Authentication System`, Owner `AaYushman Parab`, Description `Threat modelling of a web-based authentication system`, Methodology `STRIDE`, Diagram `Login System DFD`.
3. Place `User` outside `Application Trust Boundary`, and `Login Application` + `User Database` inside it.
4. Connect the four data flows (`Login Credentials`, `Authentication Query`, `User Record`, `Login Response`).
5. Add all six STRIDE threats (`T1`–`T6`) with suggested severities and proposed mitigations (status `Open`).
6. Save the model and export JSON (`login-system-threat-model.json`) / PDF report (`login-system-threat-report.pdf`).

---

## Quick Practical Exam Procedure

If Threat Dragon is already installed and configured:

```bash
sudo systemctl start docker

docker start threat-dragon

docker ps

firefox-esr http://localhost:3000
```

Then in Threat Dragon:
1. Create a new threat model.
2. Name it `Login and Authentication System`.
3. Create a STRIDE diagram (`Login System DFD`).
4. Add `User`, `Login Application`, and `User Database`.
5. Add `Application Trust Boundary`.
6. Connect the four data flows.
7. Add all six STRIDE threats (`T1`–`T6`).
8. Enter the proposed mitigations.
9. Save the threat model.
10. Export the report / JSON if supported.

---

## Offline Practical Preparation

OWASP Threat Dragon can support local threat modelling without internet access once the Docker image and `.env` configuration are prepared beforehand.

Before the examination:

```bash
docker pull owasp/threat-dragon:stable

docker images
```

Optionally export and restore the Docker image:

```bash
# On an internet-connected machine
docker save -o threat-dragon-image.tar owasp/threat-dragon:stable

# On an offline compatible Docker machine
docker load -i threat-dragon-image.tar
```

**Offline Requirements & Limitations:**
- Docker Engine must already be installed on the machine.
- The `.env` configuration file must be created locally (`~/threat-dragon/.env`).
- Local browser networking (`127.0.0.1:3000`) must be functional.
- **Local model storage** (`Login to Local Session`) must be used—GitHub or cloud storage requires internet access.
- Always test offline execution beforehand; do not guarantee offline functionality without verifying your installed version.
- Never commit `.tar` image archives to GitHub.

---

## Threat Modelling Workflow

```mermaid
flowchart TD
    A[Start Threat Dragon] --> B[Create Threat Model]
    B --> C[Create Data Flow Diagram]
    C --> D[Identify System Components]
    D --> E[Define Trust Boundaries]
    E --> F[Identify STRIDE Threats]
    F --> G[Assess Severity]
    G --> H[Recommend Mitigations]
    H --> I[Save Threat Model]
    I --> J[Generate Report]
```

---

## Threat Modelling vs Vulnerability Scanning

| Threat Modelling | Vulnerability Scanning |
|---|---|
| Identifies potential design-level threats | Identifies detectable security weaknesses |
| Can be performed before implementation | Usually analyzes existing software or systems |
| Uses architecture and data flow diagrams | Uses scanning tools and vulnerability information |
| Recommends preventive security controls | Recommends remediation for detected findings |
| Example: OWASP Threat Dragon | Example: Snyk dependency scanning |

---

## Comparison with Previous Security Experiments

| Tool | Primary purpose in our practical |
|---|---|
| **Snyk** (Experiment 8A) | Dependency vulnerability scanning (SCA) |
| **SonarQube** (Experiment 8B) | Static source code analysis (SAST & code quality) |
| **OWASP Threat Dragon** (Experiment 9) | Design-level threat modelling (STRIDE & DFD) |

Together, these three tools secure different phases of the SDLC: **Threat Dragon** catches architectural risks during design, **SonarQube** catches insecure coding patterns and quality defects before build/merge, and **Snyk** catches vulnerable third-party packages before deployment.

---

## Important Commands

| Command | Purpose |
|---|---|
| `docker pull` | Download Docker image |
| `docker images` | List downloaded images |
| `docker run` | Create and start a container |
| `docker start` | Start an existing container |
| `docker stop` | Stop a container |
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker logs` | Display container logs |
| `mkdir -p` | Create a directory |
| `openssl rand` | Generate random values |
| `chmod 600` | Restrict file access to its owner |
| `firefox-esr` | Open Firefox browser |
| `docker save` | Export a Docker image |
| `docker load` | Import a Docker image |

---

## Port Allocation

| Service | Host port |
|---|---|
| Existing service | `8080` |
| Jenkins | `8081` |
| SonarQube | `9000` |
| Experiment 6 Nginx | `9090` |
| Experiment 6 portfolio website | `9091` |
| Experiment 7 Nginx | `9092` |
| OWASP Threat Dragon | `3000` |

Do not modify port configurations for previous experiments.

---

## Troubleshooting

### Manifest unknown

**Actual error encountered:**

```text
manifest for owasp/threat-dragon:latest not found
```

**Proposed solution:**

```bash
docker pull owasp/threat-dragon:stable
```

Verify supported release tags in the official OWASP Threat Dragon documentation if needed.

### Docker daemon not running

```bash
sudo systemctl start docker
sudo systemctl status docker
```

### Container not running

```bash
docker ps -a
docker logs threat-dragon
```

### Container name already in use

```bash
docker ps -a
docker start threat-dragon
```

Do not remove existing containers unnecessarily.

### Port `3000` already allocated

```bash
sudo ss -ltnp | grep ':3000'
```

If port `3000` is in use, map another free loopback port (for example `-p 127.0.0.1:3001:3000`) and open `http://localhost:3001` in Firefox.

### Missing environment configuration

Verify that `.env` exists in `~/threat-dragon`:

```bash
cd ~/threat-dragon
ls -la
```

Verify the required keys (`NODE_ENV`, `SERVER_API_PROTOCOL`, `ENCRYPTION_JWT_SIGNING_KEY`, `ENCRYPTION_JWT_REFRESH_SIGNING_KEY`, `ENCRYPTION_KEYS`) and mount path (`/app/.env`) against official documentation. **Do not print secret key values to logs or screenshots.**

### Threat Dragon dashboard not opening

```bash
docker ps
docker logs threat-dragon
curl -I http://localhost:3000
```

Confirm the container is `Up` and bound to `127.0.0.1:3000`.

### OpenSSL command not found

```bash
sudo apt update
sudo apt install openssl -y
```

### Threat model not saving

Verify you selected **Login to Local Session** (browser/local storage) and check Firefox permissions/storage settings, or use the JSON export button if available.

### Internet unavailable

Use the pre-pulled `owasp/threat-dragon:stable` image (or `docker load`) together with **Login to Local Session** storage.

### GUI labels are different

Interface labels can evolve across Threat Dragon releases (e.g., `Actor` vs `External Entity`, `Store` vs `Data Store`). Refer to https://www.threatdragon.com/ for your installed version.

---

## Repository `.gitignore`

[`.gitignore`](./.gitignore) excludes local secrets, Docker archives, and dependencies:

```gitignore
.env
.env.*
*.tar
*.tar.gz
*.log
node_modules/
```

Never commit generated encryption keys, authentication tokens, personal credentials, or Docker image archives.

---

## Practical Exam Write-Up

- **Aim:** To create a threat model and identify potential security threats using OWASP Threat Dragon.
- **Tools:** Kali Linux, Docker, OWASP Threat Dragon, Firefox, and STRIDE.
- **Procedure:** Install and start Threat Dragon, create a threat model, design a login system data flow diagram, identify STRIDE threats, assign severity levels, recommend security mitigations, and generate a report.

### Expected Observation

Potential security threats affecting the authentication system are identified and classified using STRIDE.

### Expected Result

A threat model containing system architecture, identified potential threats, and recommended security mitigations is created using OWASP Threat Dragon.

> **Status Note:** The Observation and Result above are labeled **Expected** until the practical execution and screenshots are completed in Kali Linux.

---

## Viva Questions and Answers

1. **What is threat modelling?**
   - A process of identifying and evaluating potential security threats in a system.

2. **What is OWASP?**
   - Open Worldwide Application Security Project.

3. **What is OWASP Threat Dragon?**
   - An open-source threat modelling tool.

4. **What is STRIDE?**
   - A methodology for classifying six categories of security threats.

5. **What does S in STRIDE represent?**
   - Spoofing.

6. **What does T represent?**
   - Tampering.

7. **What does R represent?**
   - Repudiation.

8. **What does I represent?**
   - Information Disclosure.

9. **What does D represent?**
   - Denial of Service.

10. **What does E represent?**
    - Elevation of Privilege.

11. **What is spoofing?**
    - Pretending to be another user or system.

12. **What is tampering?**
    - Unauthorized modification of information.

13. **What is repudiation?**
    - Denying an action that was performed.

14. **What is information disclosure?**
    - Unauthorized exposure of sensitive information.

15. **What is denial of service?**
    - Making a service unavailable to legitimate users.

16. **What is elevation of privilege?**
    - Obtaining unauthorized access permissions.

17. **What is a DFD?**
    - A Data Flow Diagram showing how information moves through a system.

18. **What is an external entity?**
    - A user or external system interacting with an application.

19. **What is a process?**
    - A component that receives, processes, or transfers information.

20. **What is a data store?**
    - A location where information is stored.

21. **What is a trust boundary?**
    - A separation between components with different trust levels.

22. **What is threat mitigation?**
    - A measure used to reduce the likelihood or impact of a threat.

23. **What is MFA?**
    - Multi-factor authentication.

24. **What is RBAC?**
    - Role-Based Access Control.

25. **How can spoofing be reduced?**
    - By using secure authentication and MFA.

26. **How can tampering be reduced?**
    - By using integrity protection, TLS, and input validation.

27. **How can repudiation be reduced?**
    - By maintaining protected audit logs.

28. **How can information disclosure be reduced?**
    - By using encryption, password hashing, and access controls.

29. **How can denial of service be reduced?**
    - By using rate limiting and appropriate traffic protection.

30. **How can elevation of privilege be reduced?**
    - By enforcing RBAC and least privilege.

31. **Which port is proposed for Threat Dragon in our practical?**
    - Host port `3000`.

32. **What is the difference between a threat and a vulnerability?**
    - A threat is a potential cause of harm, while a vulnerability is a weakness that may be exploited.

33. **Is threat modelling the same as penetration testing?**
    - No. Threat modelling identifies potential design-level risks, while penetration testing evaluates security through authorized testing.

34. **When should threat modelling be performed?**
    - During system design and throughout the development lifecycle.

35. **Why is threat modelling important in DevSecOps?**
    - It helps identify and address security risks before deployment.

36. **Can Threat Dragon be used without coding?**
    - Yes, threat models can be created using its graphical interface.

37. **Does identifying a threat mean the system has been successfully attacked?**
    - No. It identifies a potential security risk.

38. **What is the principle of least privilege?**
    - Giving users and processes only the permissions required for their tasks.

39. **Which system is used in our practical?**
    - A web-based login and authentication system.

40. **How many STRIDE categories are there?**
    - Six.
