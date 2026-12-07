# Experiment 3: Create Jenkins Pipeline Using Scripted and Declarative Pipeline Syntax

## Aim

To install and configure Jenkins and create automated pipelines using scripted and declarative pipeline syntax.

## Tools Required

- Kali Linux
- Java 21
- Jenkins
- Firefox
- Terminal

## Scenario

Create an automated CI/CD pipeline containing `Build`, `Test`, and `Deploy` stages.

> **Environment Note:** All installation, service, and Jenkins UI steps below are for the Kali Linux practical environment.

---

## Install Java

Run the following one-time commands to install OpenJDK 21 and select it as the active Java version:

```bash
sudo apt update
sudo apt install openjdk-21-jdk -y

sudo update-alternatives --config java
java -version
```

> **Note:** If multiple Java versions are installed, you must select **Java 21**. During the practical, Java 25 was initially installed, and we switched to Java 21 using `update-alternatives` for Jenkins compatibility.

---

## Download and Install Jenkins

Use the following one-time installation commands to add the Jenkins Debian repository and install Jenkins:

```bash
sudo mkdir -p /etc/apt/keyrings

sudo wget -O /etc/apt/keyrings/jenkins-keyring.asc https://pkg.jenkins.io/debian-stable/jenkins.io-2026.key

echo "deb [signed-by=/etc/apt/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" | sudo tee /etc/apt/sources.list.d/jenkins.list

sudo apt update
sudo apt install jenkins -y

sudo systemctl enable jenkins
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
```

> **Note:** These commands require internet access and are part of the one-time installation. Because repository signing keys may change over time, verify the latest key instructions in the official Jenkins Linux installation documentation:
> https://www.jenkins.io/doc/book/installing/linux/

---

## Fix Jenkins Port Conflict

During the practical, Jenkins failed to start because Docker was already using default port `8080`.

Inspect the listening port and Jenkins logs using:

```bash
sudo ss -ltnp | grep ':8080'
sudo journalctl -u jenkins -n 50 --no-pager
```

The error encountered in the logs was:

```text
java.net.BindException: Address already in use
```

Rather than stopping or removing existing Docker containers, resolve this by configuring Jenkins to run on port `8081` via a systemd drop-in override (saved in [`override.conf`](./override.conf)):

```bash
sudo mkdir -p /etc/systemd/system/jenkins.service.d

printf '[Service]\nEnvironment="JENKINS_PORT=8081"\n' | sudo tee /etc/systemd/system/jenkins.service.d/override.conf

sudo systemctl daemon-reload
sudo systemctl reset-failed jenkins
sudo systemctl restart jenkins
sudo systemctl status jenkins --no-pager -l
```

Contents of [`override.conf`](./override.conf):

```ini
[Service]
Environment="JENKINS_PORT=8081"
```

Expected status output:

```text
Active: active (running)
```

> **Important:** All subsequent Jenkins experiments (Experiments 4 and 5) will use port `8081`. Do not stop or remove existing Docker containers to resolve this conflict.

---

## Open Jenkins and Initial Setup

Open Firefox and navigate to:

```text
http://localhost:8081
```

Retrieve the initial administrator password from the terminal:

```bash
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

Complete the initial setup wizard in Firefox:

1. Copy the initial administrator password from the terminal.
2. Paste it into the **Unlock Jenkins** page.
3. Click **Continue**.
4. Select **Install Suggested Plugins**.
5. Wait for plugin installation to finish.
6. Create your first administrator account.
7. Set the Jenkins URL to `http://localhost:8081/`.
8. Click **Save and Finish**.
9. Click **Start Using Jenkins**.

> **Note:** Plugin installation requires internet access. Never include actual passwords or administrator credentials in documentation, scripts, or repository commits.

---

## Create a Declarative Pipeline

Follow these steps to create and run [`Declarative-Jenkinsfile`](./Declarative-Jenkinsfile):

1. Open the Jenkins dashboard (`http://localhost:8081`).
2. Click **New Item**.
3. Enter the name `Declarative-Pipeline`.
4. Select **Pipeline**.
5. Click **OK**.
6. Scroll down to the **Pipeline** section.
7. Select **Pipeline script**.
8. Paste the following Groovy code:

```groovy
pipeline {
    agent any

    stages {
        stage('Build') {
            steps {
                echo 'Building application'
            }
        }

        stage('Test') {
            steps {
                echo 'Testing application'
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying application'
            }
        }
    }
}
```

9. Click **Save**.
10. Click **Build Now**.
11. Open the build number (e.g., `#1`) under **Build History**.
12. Click **Console Output**.

### Expected Output (Declarative Pipeline)

```text
Building application
Testing application
Deploying application
Finished: SUCCESS
```

---

## Create a Scripted Pipeline

Follow these steps to create and run [`Scripted-Jenkinsfile`](./Scripted-Jenkinsfile):

1. Return to the Jenkins dashboard.
2. Click **New Item**.
3. Enter the name `Scripted-Pipeline`.
4. Select **Pipeline**.
5. Click **OK**.
6. Scroll down to the **Pipeline** section.
7. Select **Pipeline script**.
8. Paste the following Groovy code:

```groovy
node {
    stage('Build') {
        echo 'Building application'
    }

    stage('Test') {
        echo 'Testing application'
    }

    stage('Deploy') {
        echo 'Deploying application'
    }
}
```

9. Click **Save**.
10. Click **Build Now**.
11. Open **Console Output** for the build.

### Expected Output (Scripted Pipeline)

```text
Building application
Testing application
Deploying application
Finished: SUCCESS
```

> **Note:** Both pipelines simulate `Build`, `Test`, and `Deploy` stages using `echo` statements. Actual application testing and deployment will be demonstrated in Experiments 4 and 5.

---

## All Commands Together

You can also view the complete ordered list in [`commands.txt`](./commands.txt).

### 1. One-Time Installation (Requires Internet)

```bash
# Install Java
sudo apt update
sudo apt install openjdk-21-jdk -y
sudo update-alternatives --config java
java -version

# Install Jenkins
sudo mkdir -p /etc/apt/keyrings

sudo wget -O /etc/apt/keyrings/jenkins-keyring.asc https://pkg.jenkins.io/debian-stable/jenkins.io-2026.key

echo "deb [signed-by=/etc/apt/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" | sudo tee /etc/apt/sources.list.d/jenkins.list

sudo apt update
sudo apt install jenkins -y

sudo systemctl enable jenkins
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
```

### 2. Port Configuration (Port 8080 Conflict -> Port 8081)

```bash
# Check port conflict if Jenkins fails
sudo ss -ltnp | grep ':8080'
sudo journalctl -u jenkins -n 50 --no-pager

# Configure Jenkins port 8081
sudo mkdir -p /etc/systemd/system/jenkins.service.d

printf '[Service]\nEnvironment="JENKINS_PORT=8081"\n' | sudo tee /etc/systemd/system/jenkins.service.d/override.conf

sudo systemctl daemon-reload
sudo systemctl reset-failed jenkins
sudo systemctl restart jenkins
sudo systemctl status jenkins --no-pager -l
```

### 3. Initial Jenkins Setup

```bash
# Retrieve initial administrator password
sudo cat /var/lib/jenkins/secrets/initialAdminPassword

# Open Jenkins
firefox http://localhost:8081
```

### 4. Regular Practical Execution (Pipeline Jobs via GUI)

1. In Jenkins (`http://localhost:8081`), create **New Item** -> `Declarative-Pipeline` (**Pipeline**) -> paste [`Declarative-Jenkinsfile`](./Declarative-Jenkinsfile) -> **Save** -> **Build Now** -> inspect **Console Output**.
2. Create **New Item** -> `Scripted-Pipeline` (**Pipeline**) -> paste [`Scripted-Jenkinsfile`](./Scripted-Jenkinsfile) -> **Save** -> **Build Now** -> inspect **Console Output**.

---

## Quick Commands for the Practical Exam

If Jenkins and the required plugins are already installed, only these commands are needed to start and open Jenkins:

```bash
java -version
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
firefox http://localhost:8081
```

Then create and execute both pipelines through the Jenkins dashboard.

> **Note:** Once Jenkins and its required plugins have been installed, these basic pipelines can be created and executed **offline**.

---

## Jenkins Service Management Commands

```bash
sudo systemctl start jenkins
sudo systemctl stop jenkins
sudo systemctl restart jenkins
sudo systemctl status jenkins
sudo systemctl enable jenkins
sudo systemctl reset-failed jenkins
sudo journalctl -u jenkins -n 50 --no-pager
```

| Command | Purpose |
|---|---|
| `sudo systemctl start jenkins` | Start the Jenkins service |
| `sudo systemctl stop jenkins` | Stop the Jenkins service |
| `sudo systemctl restart jenkins` | Restart the Jenkins service (apply configuration changes) |
| `sudo systemctl status jenkins` | Check whether Jenkins is active, failed, or stopped |
| `sudo systemctl enable jenkins` | Enable Jenkins to start automatically on system boot |
| `sudo systemctl reset-failed jenkins` | Clear failed state counters after fixing a startup error |
| `sudo journalctl -u jenkins -n 50 --no-pager` | View the last 50 log lines for the Jenkins service |

---

## Difference Between Scripted and Declarative Pipelines

| Declarative Pipeline | Scripted Pipeline |
|---|---|
| Starts with `pipeline` | Usually starts with `node` |
| Structured syntax | Flexible Groovy-based syntax |
| Easier for beginners | Suitable for complex logic |
| Uses `stages` and `steps` blocks | Uses `stage` blocks and Groovy statements |
| More predefined structure | More programming flexibility |

---

## Pipeline Flowchart

```mermaid
flowchart TD
    A[Start Jenkins] --> B[Create Pipeline]
    B --> C[Build Stage]
    C --> D[Test Stage]
    D --> E[Deploy Stage]
    E --> F[Successful Execution]
```

---

## Troubleshooting

### Java command not found

```bash
sudo apt install openjdk-21-jdk -y
```

### Incorrect Java version

```bash
sudo update-alternatives --config java
java -version
```

### Jenkins service failed

```bash
sudo systemctl status jenkins --no-pager -l
sudo journalctl -u jenkins -n 50 --no-pager
```

### Start request repeated too quickly or `start-limit-hit`

First resolve the underlying startup error (such as Java version or port conflict), then execute:

```bash
sudo systemctl daemon-reload
sudo systemctl reset-failed jenkins
sudo systemctl restart jenkins
```

### Port 8080 already in use

Configure Jenkins to use port `8081` using the `override.conf` procedure provided in the **Fix Jenkins Port Conflict** section above.

### Jenkins dashboard not opening

Check the service status and confirm Jenkins is listening on port `8081`:

```bash
sudo systemctl status jenkins
sudo ss -ltnp | grep ':8081'
```

### Initial administrator password required

```bash
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

### Pipeline syntax error

Check braces (`{ }`), spelling of keywords (`pipeline`, `agent`, `stages`, `stage`, `steps`, `node`, `echo`), quotes, and verify you used valid Declarative or Scripted pipeline syntax.

### Plugins unavailable

Verify that the **Pipeline** plugins are installed under **Manage Jenkins -> Plugins**. Internet access is required during initial plugin installation.

---

## Practical Exam Write-Up

- **Aim:** To create Jenkins pipelines using scripted and declarative pipeline syntax.
- **Tools:** Kali Linux, Java 21, Jenkins, and Firefox.
- **Procedure:** Install Java and Jenkins, configure Jenkins, create declarative and scripted pipeline jobs, define Build, Test, and Deploy stages, execute both pipelines, and verify the console output.

## Observation

Jenkins executed the defined pipeline stages in sequence and displayed their execution results.

## Result

Scripted and declarative Jenkins pipelines were successfully demonstrated after verifying the successful console output.

---

## Viva Questions and Answers

1. **What is Jenkins?**
   - An open-source automation server used for CI/CD.

2. **What is CI?**
   - Continuous Integration automatically integrates and tests code changes.

3. **What is CD?**
   - Continuous Delivery or Deployment automates software release processes.

4. **What is a Jenkins pipeline?**
   - A sequence of automated stages and tasks.

5. **What is a Jenkinsfile?**
   - A file containing Jenkins pipeline definitions.

6. **What are the two types of Jenkins pipelines?**
   - Scripted and declarative pipelines.

7. **What is a stage?**
   - A logical phase of pipeline execution.

8. **What is a step?**
   - An individual task performed within a pipeline.

9. **What is `agent any`?**
   - It allows the pipeline to run on any available Jenkins agent.

10. **What is `node` in a scripted pipeline?**
    - It allocates a Jenkins executor and workspace for execution.

11. **What is the default Jenkins port?**
    - `8080`.

12. **Which port did we use in our practical?**
    - `8081`, because port `8080` was already occupied.

13. **Why is Java required for Jenkins?**
    - Jenkins runs on the Java platform.

14. **What is Groovy?**
    - A programming language used in Jenkins pipeline syntax.

15. **What is Console Output?**
    - The execution log of a Jenkins build.

16. **What does `Finished: SUCCESS` mean?**
    - The pipeline completed successfully.
