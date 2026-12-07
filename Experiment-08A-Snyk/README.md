# Experiment 8A: Perform Application and Code Security Testing Using Snyk

## Aim

To identify vulnerabilities in application dependencies using Snyk and remediate the detected vulnerabilities by upgrading insecure dependencies.

## Tools Required

- Kali Linux
- Node.js
- npm
- Snyk CLI
- Firefox
- Terminal
- Lodash

## Scenario

An organization develops a JavaScript application using third-party npm packages. An outdated dependency contains known security vulnerabilities. Use Snyk to identify these vulnerabilities, upgrade the dependency, and verify that the vulnerabilities have been resolved.

> **Environment Note:** All commands and tool workflows below are intended for the Kali Linux practical environment.

---

## What Is Snyk?

- **Snyk** is a developer security platform.
- It identifies known vulnerabilities in application dependencies.
- It provides vulnerability severity ratings (`Critical`, `High`, `Medium`, `Low`).
- It recommends remediation steps and safe dependency upgrades.
- It supports integrating automated security checks into DevSecOps CI/CD pipelines.
- **Software Composition Analysis (SCA)** is the process of identifying security risks and licensing issues in third-party software components and open-source libraries.

> **Scope Note:** This practical uses **Snyk Open Source** dependency scanning through the `snyk test` command. **Snyk Code** static analysis is a separate capability and is not the primary scan performed in this experiment.

---

## Install Node.js and npm

Execute the following commands in Kali Linux:

```bash
sudo apt update
sudo apt install nodejs npm -y

node -v
npm -v
```

**Versions observed during the original practical:**

```text
Node.js: v24.22.2
npm: 12.2.2
```

*(Installed versions may differ on other machines.)*

- **Node.js** executes JavaScript outside a web browser.
- **npm** manages JavaScript packages and project dependencies.

---

## Download and Install Snyk

Install Snyk globally using npm:

```bash
sudo npm install -g snyk

snyk --version
```

- `npm install`: Installs an npm package.
- `-g`: Installs the package globally so the `snyk` command is available system-wide.
- `snyk --version`: Verifies that Snyk is installed properly.

**Version observed during the original practical:** `1.1309.1`

> **Note:** Internet access is required for the initial installation of Node.js, npm, and Snyk.

---

## Fix the Snyk Installation Permission Error (Conditional)

During the original practical, npm restricted the Snyk post-installation script, and Snyk subsequently failed when attempting to download its binary into a root-owned global installation directory, reporting:

```text
EACCES: permission denied
```

First check where global npm packages are installed:

```bash
npm root -g
```

If you encounter the same `EACCES: permission denied` error and confirm the Snyk package directory is `/usr/local/lib/node_modules/snyk`, the following command resolved the issue in the Kali environment:

```bash
sudo chown -R "$(whoami):$(id -gn)" /usr/local/lib/node_modules/snyk

snyk --version
```

> **Important Guidance:**
> - This ownership change is **not a mandatory installation step**—apply it **only** if the same `EACCES` permission error occurs and `/usr/local/lib/node_modules/snyk` is your actual Snyk installation directory.
> - **Never** change permissions or ownership of the entire `/usr/local` directory.
> - Configuring a user-owned npm prefix directory is generally preferable to avoid global package permission issues altogether.

---

## Authenticate Snyk

Authenticate the CLI with your Snyk account:

```bash
snyk auth
```

**Steps:**
1. Execute `snyk auth` in the Kali terminal.
2. Firefox opens the Snyk authentication page.
3. Sign in or create a free Snyk account.
4. Click to authorize the Snyk CLI.
5. Return to the terminal.
6. Confirm authentication succeeded.

**Expected Output:**

```text
Your account has been authenticated.
```

*(The exact wording may vary slightly across Snyk CLI versions.)*

- Official Snyk website: https://snyk.io/
- Official Snyk documentation: https://docs.snyk.io/

> **Security Warning:** Never store or commit actual Snyk authentication tokens, API keys, passwords, or personal credentials in documentation or Git repositories.

---

## Step-by-Step Procedure

### Step 1: Create a Vulnerable JavaScript Project

Create a fresh project folder and initialize `package.json`:

```bash
cd ~
mkdir -p security-project
cd security-project

npm init -y
```

`npm init -y` generates a default `package.json` without interactive prompts.

Verify the created file:

```bash
ls
cat package.json
```

### Step 2: Install a Vulnerable Dependency (`lodash@4.17.15`)

Install Lodash version `4.17.15`:

```bash
npm install lodash@4.17.15
```

- **Lodash** is a popular JavaScript utility library.
- Version `4.17.15` is intentionally chosen for this controlled educational demonstration because it has known vulnerabilities. **Do not deploy this vulnerable configuration publicly.**

Verify the installed version:

```bash
npm list lodash
cat package.json
```

Reference configuration saved in [`security-project/vulnerable/package.json`](./security-project/vulnerable/package.json):

```json
{
  "name": "security-project",
  "version": "1.0.0",
  "private": true,
  "description": "Controlled Snyk dependency scanning demonstration",
  "dependencies": {
    "lodash": "4.17.15"
  }
}
```

*(Using the exact version `"4.17.15"` without `^` or `~` prevents npm from automatically installing a newer patched release.)*

### Step 3: Perform the First Security Scan

Run Snyk against the vulnerable project:

```bash
snyk test
```

Snyk analyzes `package.json` and the installed `node_modules` dependency tree against the Snyk vulnerability database.

#### Results Observed During the Original Practical

During the original practical run on `lodash@4.17.15`, Snyk detected:

```text
8 vulnerabilities

5 High severity
3 Medium severity
```

| Vulnerability category | Number detected |
|---|---:|
| Prototype Pollution | 5 |
| Regular Expression Denial of Service | 1 |
| Code Injection | 1 |
| Arbitrary Code Injection | 1 |
| **Total** | **8** |

> **Important Note:** The counts above are the **results observed during the original practical**, not newly generated outputs. Future scan results may differ because the Snyk vulnerability database is continuously updated with newly disclosed CVEs and advisories.

---

## Understanding the Detected Vulnerabilities and Severity

### Detected Vulnerability Categories

- **Prototype Pollution:** A vulnerability where unsafe modification of JavaScript object prototypes (`Object.prototype`) can alter application behavior unexpectedly.
- **Regular Expression Denial of Service (ReDoS):** A vulnerability where inefficient regular expression evaluation on crafted input can consume excessive CPU time and slow down or stall the application.
- **Code Injection:** A vulnerability where untrusted input may be interpreted and executed as code.
- **Arbitrary Code Injection:** A severe condition where an attacker could trigger unintended code execution under vulnerable usage patterns.

### Vulnerability Severity Levels

| Severity | Meaning |
|---|---|
| `Critical` | Extremely serious security risk |
| `High` | Serious vulnerability requiring prompt attention |
| `Medium` | Moderate security risk |
| `Low` | Lower severity security risk |

Snyk displays each issue's severity, affected dependency path/version, and recommended upgrade path.

---

### Step 4: Fix the Detected Vulnerabilities (`lodash@4.18.1`)

During the original practical, Snyk recommended upgrading Lodash to `4.18.1`. Install the remediated version:

```bash
npm install lodash@4.18.1
```

Verify the upgraded dependency:

```bash
npm list lodash
cat package.json
```

Reference configuration saved in [`security-project/fixed/package.json`](./security-project/fixed/package.json):

```json
{
  "name": "security-project",
  "version": "1.0.0",
  "private": true,
  "description": "Remediated Snyk dependency scanning demonstration",
  "dependencies": {
    "lodash": "4.18.1"
  }
}
```

> **Note:** Version `4.18.1` is preserved because it was the remediated version used successfully during the original practical. Always follow the latest remediation advice reported by `snyk test` if the vulnerability database has since been updated.

### Step 5: Perform the Second Security Scan

Re-scan the project with Snyk:

```bash
snyk test
```

During the original practical, the second scan reported **no vulnerable paths**.

Run `npm audit` as an additional check:

```bash
npm audit
```

**Expected output observed during the original practical:**

```text
found 0 vulnerabilities
```

Upgrading Lodash resolved the vulnerabilities detected during the original scan. Note, however, that zero detected vulnerabilities does **not** guarantee the entire application is completely free of all possible security bugs—it only confirms no known dependency vulnerabilities were found within the scanner's database and scope.

---

## Before and After Comparison (Original Practical Results)

| Parameter | Before remediation | After remediation |
|---|---|---|
| Lodash version | `4.17.15` | `4.18.1` |
| Total vulnerabilities | 8 | 0 |
| High severity | 5 | 0 |
| Medium severity | 3 | 0 |
| Security scan | Vulnerabilities detected | No known vulnerabilities detected |
| Remediation | Required | Completed for detected issues |

All eight vulnerabilities identified in the original scan were resolved after upgrading to `4.18.1`.

```mermaid
flowchart LR
    A[Lodash 4.17.15] --> B[Snyk Scan]
    B --> C[8 Vulnerabilities]
    C --> D[Upgrade to 4.18.1]
    D --> E[Rescan]
    E --> F[0 Detected Vulnerabilities]
```

---

## All Commands Together

You can copy the ordered command sequence from [`commands.txt`](./commands.txt).

> **Important:** `snyk test` returns a **nonzero exit status** when vulnerabilities are detected—this is normal and expected during the first scan. **Do not chain** the first `snyk test` and the upgrade command using `&&`, or the upgrade step will not execute.

### 1. One-Time Installation

```bash
# Install Node.js and npm
sudo apt update
sudo apt install nodejs npm -y

# Verify installation
node -v
npm -v

# Install Snyk
sudo npm install -g snyk

# Verify Snyk
snyk --version
```

### 2. Conditional Permission Troubleshooting (Only If `EACCES` Occurs)

```bash
npm root -g

sudo chown -R "$(whoami):$(id -gn)" /usr/local/lib/node_modules/snyk

snyk --version
```

### 3. Authentication

```bash
# Authenticate Snyk
snyk auth
```

### 4. Vulnerable Dependency Installation

```bash
# Create JavaScript project
cd ~
mkdir -p security-project
cd security-project

# Initialize npm project
npm init -y

# Install vulnerable dependency
npm install lodash@4.17.15

# Verify dependency
npm list lodash
cat package.json
```

### 5. First Security Scan

```bash
# Perform first security scan
snyk test
```

### 6. Remediation

```bash
# Upgrade vulnerable dependency
npm install lodash@4.18.1

# Verify updated dependency
npm list lodash
```

### 7. Second Security Scan

```bash
# Perform second security scan
snyk test

# Additional security verification
npm audit
```

---

## Quick Practical Exam Commands

If Node.js, npm, and Snyk are already installed and authenticated (inspect `~/security-project` first if it already exists):

```bash
cd ~
mkdir -p security-project
cd security-project

npm init -y

npm install lodash@4.17.15

snyk test

npm install lodash@4.18.1

snyk test

npm audit
```

---

## Alternative Execution Using Repository Files

You can demonstrate both the vulnerable and fixed configurations directly from the cloned repository without manually editing `package.json`:

**Scan the vulnerable configuration:**

```bash
cd Experiment-08A-Snyk/security-project/vulnerable

npm install
npm list lodash
snyk test
```

**Scan the fixed configuration:**

```bash
cd ../fixed

npm install
npm list lodash
snyk test
npm audit
```

> **Note:** Never commit generated `node_modules/` directories to GitHub.

---

## Internet and Offline Examination Requirements

Unlike the Docker and basic Jenkins experiments, **Experiment 8A generally requires active internet access** because the Snyk CLI communicates with Snyk cloud services to query its vulnerability database.

Internet access is typically needed for:
- Installing Node.js and npm
- Installing Snyk CLI
- Authenticating via `snyk auth`
- Downloading npm packages (`lodash`)
- Running `snyk test` vulnerability scans
- Running `npm audit`

> **Important:** Pre-installing dependencies and authenticating beforehand does **not** guarantee that `snyk test` or `npm audit` will work offline. If the exam environment disables internet access, confirm with the examiner whether network access will be enabled for Experiment 8A.

---

## Important Commands

| Command | Purpose |
|---|---|
| `node -v` | Check Node.js version |
| `npm -v` | Check npm version |
| `npm install -g snyk` | Install Snyk globally |
| `snyk --version` | Check Snyk version |
| `snyk auth` | Authenticate the Snyk CLI |
| `npm init -y` | Initialize a JavaScript project |
| `npm install PACKAGE` | Install a dependency |
| `npm install PACKAGE@VERSION` | Install a specific dependency version |
| `npm list` | List installed dependencies |
| `npm list lodash` | Check installed Lodash version |
| `npm root -g` | Display global npm package directory |
| `snyk test` | Scan dependencies for known vulnerabilities |
| `npm audit` | Check npm dependencies for known vulnerabilities |
| `cat package.json` | Display project configuration |
| `chown` | Change file ownership |

---

## Snyk Security Scanning Architecture

```mermaid
flowchart TD
    A[JavaScript Application] --> B[package.json]
    B --> C[npm Dependencies]
    C --> D[Snyk CLI]
    D --> E[Snyk Vulnerability Database]
    E --> F[Security Scan Report]
    F --> G{Vulnerabilities Detected?}
    G -->|Yes| H[Upgrade Vulnerable Dependencies]
    H --> I[Rescan Application]
    I --> F
    G -->|No| J[No Known Vulnerabilities Detected]
```

**How it works:** Snyk CLI reads `package.json` and the installed npm dependency tree, compares package versions against Snyk's cloud vulnerability database, and generates a severity report with upgrade paths. Upgrading vulnerable packages and rescanning confirms remediation.

---

## Snyk vs `npm audit`

| Snyk | npm audit |
|---|---|
| Developer security platform | npm security auditing feature |
| Supports multiple ecosystems | Focuses on npm dependency auditing |
| Provides vulnerability and remediation information | Reports dependency vulnerabilities and remediation information |
| Can integrate with CI/CD platforms | Available through the npm CLI |
| Uses `snyk test` | Uses `npm audit` |

Both tools help detect known dependency vulnerabilities; using both reinforces verification.

---

## SCA vs SAST

| Software Composition Analysis | Static Application Security Testing |
|---|---|
| Analyzes third-party dependencies | Analyzes application source code |
| Identifies known dependency vulnerabilities | Identifies potentially insecure coding patterns |
| Example: Snyk Open Source | Example: Snyk Code or SonarQube security analysis |
| Primary focus of Experiment 8A | Covered through static analysis in Experiment 8B |

*(Note: SonarQube in Experiment 8B also analyzes overall code quality, bugs, and maintainability in addition to security.)*

---

## Troubleshooting

### Node.js or npm command not found

```bash
sudo apt install nodejs npm -y
```

### Snyk command not found

```bash
sudo npm install -g snyk
snyk --version
```

### `EACCES` permission denied

Inspect the global npm package directory:

```bash
npm root -g
```

If the same installation issue occurs at `/usr/local/lib/node_modules/snyk`, apply the specific ownership workaround shown in **Fix the Snyk Installation Permission Error** above (do not `chown` all of `/usr/local`).

### Snyk authentication required

```bash
snyk auth
```

Complete the browser sign-in and authorization prompt.

### Authentication browser not opening

Copy and open the authentication URL printed in the terminal using Firefox. Never expose tokens in screenshots or documentation.

### No supported project detected

```bash
cd ~/security-project
ls
cat package.json
```

Ensure `package.json` exists in the current directory.

### Dependencies not installed

```bash
npm install
```

### Incorrect Lodash version

```bash
npm list lodash
```

Install the exact version needed (`npm install lodash@4.17.15` for the vulnerable demo or `npm install lodash@4.18.1` for remediation).

### `snyk test` returns a nonzero exit status

This is expected when vulnerabilities are found! Read the terminal scan summary rather than assuming the tool crashed.

### Vulnerabilities still detected after upgrading

Check `npm list lodash` to verify the installed version updated, and review Snyk's latest remediation advice.

### Network connection error

Check internet connectivity and firewall/proxy access to Snyk (`https://snyk.io`) and the npm registry.

### Different number of vulnerabilities

Vulnerability databases evolve continuously. Always record the actual numbers observed in your live scan rather than forcing them to match the original 8 vulnerabilities.

### `npm audit` reports different results

Snyk and `npm audit` maintain separate vulnerability databases and scoring rules, so minor differences in findings or severity counts are normal.

---

## Practical Exam Write-Up

- **Aim:** To identify and remediate application dependency vulnerabilities using Snyk.
- **Tools:** Kali Linux, Node.js, npm, Snyk CLI, and Lodash.
- **Procedure:** Install and authenticate Snyk, create an npm project, install an outdated Lodash dependency, perform a security scan, identify vulnerabilities, upgrade the dependency, and rescan the application.

## Observation

The initial scan detected eight vulnerabilities, including five high-severity and three medium-severity issues. After upgrading Lodash, the subsequent scan detected no known vulnerabilities during the original practical.

## Result

Application dependency security testing and vulnerability remediation were successfully demonstrated using Snyk.

---

## Viva Questions and Answers

1. **What is Snyk?**
   - A developer security platform used to identify and remediate security vulnerabilities.

2. **What is DevSecOps?**
   - Integrating security into software development and operations.

3. **What is a vulnerability?**
   - A weakness that may be exploited to compromise a system or application.

4. **What is Node.js?**
   - A runtime environment for executing JavaScript outside a browser.

5. **What is npm?**
   - A package manager for JavaScript dependencies.

6. **What is Lodash?**
   - A JavaScript utility library.

7. **What is `package.json`?**
   - A file containing JavaScript project information and dependency definitions.

8. **What does `npm init -y` do?**
   - Creates a `package.json` file using default settings.

9. **What does `snyk auth` do?**
   - Authenticates the Snyk CLI with a Snyk account.

10. **What does `snyk test` do?**
    - Scans project dependencies for known vulnerabilities.

11. **What is Software Composition Analysis?**
    - Security analysis of third-party software components and dependencies.

12. **What is SAST?**
    - Static Application Security Testing, which analyzes application source code.

13. **What is vulnerability remediation?**
    - Fixing or reducing an identified security weakness.

14. **What is Prototype Pollution?**
    - Unsafe modification of JavaScript object prototypes.

15. **What is ReDoS?**
    - Regular Expression Denial of Service.

16. **What is Code Injection?**
    - A vulnerability where untrusted input may be interpreted as executable code.

17. **Which vulnerable dependency did we use?**
    - Lodash version `4.17.15`.

18. **Which version did we upgrade to?**
    - Lodash version `4.18.1`.

19. **How many vulnerabilities were initially detected?**
    - Eight vulnerabilities during the original practical.

20. **How many were high severity?**
    - Five.

21. **How many were medium severity?**
    - Three.

22. **How many vulnerabilities were detected after remediation?**
    - Zero during the original second scan.

23. **What does `npm audit` do?**
    - Checks npm dependencies for known vulnerabilities.

24. **Why do we update vulnerable dependencies?**
    - To obtain security fixes and reduce known security risks.

25. **Can Snyk integrate with Jenkins?**
    - Yes, Snyk scans can be integrated into CI/CD pipelines.

26. **Does a successful Snyk scan guarantee complete application security?**
    - No. It only reports issues detected within the scope of its analysis.

27. **What is a security vulnerability database?**
    - A collection of information about known security vulnerabilities.

28. **Does standard Snyk scanning require internet access?**
    - Generally yes, because the CLI communicates with Snyk services.

29. **Why is security testing important in DevSecOps?**
    - It helps identify security weaknesses earlier in the development lifecycle.

30. **What is dependency scanning?**
    - Checking third-party application packages for known security vulnerabilities.
