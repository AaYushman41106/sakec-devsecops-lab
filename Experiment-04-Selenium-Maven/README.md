# Experiment 4: Setup and Run Selenium Tests in Jenkins Using Maven for Automated Testing

## Aim

To automate web application testing using Selenium, Maven, JUnit, and Jenkins.

## Tools Required

- Kali Linux
- Java 21
- Jenkins
- Apache Maven
- Selenium WebDriver
- JUnit
- Firefox ESR
- GeckoDriver

## Scenario

Automatically open a website using Selenium, verify its page title, and execute the test through a Jenkins pipeline.

> **Environment Note:** All installation, terminal, and Jenkins GUI instructions below are for the Kali Linux practical environment.

---

## Prerequisites

This experiment reuses **Java 21** and **Jenkins** installed in Experiment 3. Jenkins is configured to run on port `8081` instead of `8080`.

Verify the existing installation:

```bash
java -version
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
```

Jenkins URL: `http://localhost:8081`

---

## Download and Install Maven and Firefox

Run the following one-time installation commands:

```bash
sudo apt update
sudo apt install maven firefox-esr -y

java -version
mvn -version
firefox-esr --version
```

- **Maven** automatically downloads Selenium and JUnit dependencies specified in `pom.xml`.
- **Selenium Manager** automatically downloads and manages **GeckoDriver** when required.
- **Internet access** is required for the initial download of dependencies and browser drivers.

---

## Project Folder Structure

```text
selenium-project/
├── pom.xml
└── src/
    └── test/
        └── java/
            └── BrowserTest.java
```

---

## Step-by-Step Procedure

### Step 1: Create the Selenium Project

Execute the following commands in Kali Linux:

```bash
cd ~
mkdir selenium-project
cd selenium-project
mkdir -p src/test/java
nano pom.xml
```

> **Nano Tip:** Press `Ctrl+O`, then `Enter` to save the file, and `Ctrl+X` to exit Nano.

### Step 2: Create `pom.xml`

Add the following complete Maven configuration inside [`selenium-project/pom.xml`](./selenium-project/pom.xml):

```xml
<project>
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.demo</groupId>
    <artifactId>selenium-project</artifactId>
    <version>1.0</version>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>4.27.0</version>
        </dependency>

        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>4.13.2</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

**Configuration Explanation:**
- `groupId`: Identifies the project group or organization (`com.demo`).
- `artifactId`: Identifies the specific project (`selenium-project`).
- `dependencies`: Lists the external libraries Maven downloads automatically.
- **Selenium (`selenium-java`)**: Automates and controls the web browser.
- **JUnit (`junit`)**: Executes test methods and verifies assertions.

### Step 3: Create the Selenium Test Case

Open `BrowserTest.java` in Nano:

```bash
nano src/test/java/BrowserTest.java
```

Paste the following Java code (saved in [`selenium-project/src/test/java/BrowserTest.java`](./selenium-project/src/test/java/BrowserTest.java)):

```java
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class BrowserTest {

    @Test
    public void testWebsite() {

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-headless");

        WebDriver driver = new FirefoxDriver(options);

        try {
            driver.get("https://example.com");

            assertEquals("Example Domain", driver.getTitle());

            System.out.println("Test Passed");

        } finally {
            driver.quit();
        }
    }
}
```

**Code Explanation:**
- `FirefoxOptions`: Configures browser settings for Firefox.
- `-headless` (Headless mode): Runs Firefox in the background without opening a visible browser window.
- `FirefoxDriver`: Controls the Firefox browser instance.
- `driver.get()`: Opens the target website URL.
- `driver.getTitle()`: Retrieves the title of the currently loaded webpage.
- `assertEquals()`: Compares the expected title against the actual title.
- `driver.quit()`: Closes the browser and ends the WebDriver session cleanly.
- `@Test`: Identifies the method as a JUnit test case.

### Step 4: Run the Selenium Test Locally

Execute Maven tests from inside the project directory:

```bash
cd ~/selenium-project
mvn test
```

> **Note:** The first execution may take longer because Maven downloads project dependencies and Selenium Manager obtains GeckoDriver.

**Expected Local Output:**

```text
Test Passed

Tests run: 1
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

### Step 5: Prepare the Project for Jenkins

Jenkins runs under a separate Linux user account (`jenkins`). Copy the project files to `/opt/selenium-project` and transfer ownership so Jenkins can access and run them:

```bash
sudo mkdir -p /opt/selenium-project

sudo cp -r ~/selenium-project/pom.xml ~/selenium-project/src /opt/selenium-project/

sudo chown -R jenkins:jenkins /opt/selenium-project

ls -l /opt/selenium-project
```

`chown` changes file and directory ownership to the `jenkins` user and group so the pipeline has read/write access.

### Step 6: Start Jenkins

Ensure Jenkins is running and open it in Firefox ESR:

```bash
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
firefox-esr http://localhost:8081
```

### Step 7: Create the Jenkins Selenium Pipeline

Follow these GUI steps in Jenkins:

1. Open `http://localhost:8081`.
2. Sign in to Jenkins.
3. Click **New Item**.
4. Enter the name `Selenium-Testing`.
5. Select **Pipeline**.
6. Click **OK**.
7. Scroll down to the **Pipeline** section.
8. Select **Pipeline script**.
9. Paste the following code (saved in [`Jenkinsfile`](./Jenkinsfile)):

```groovy
pipeline {
    agent any

    stages {
        stage('Selenium Testing') {
            steps {
                sh 'cp -r /opt/selenium-project/. .'
                sh 'mvn test'
            }
        }
    }

    post {
        always {
            junit 'target/surefire-reports/*.xml'
        }
    }
}
```

10. Click **Save**.
11. Click **Build Now**.
12. Open the build number (e.g., `#1`).
13. Click **Console Output**.
14. Verify the test results.

---

## Expected Jenkins Output

```text
[Pipeline] stage
[Pipeline] { (Selenium Testing)

Test Passed

Tests run: 1
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS

Recording test results

Finished: SUCCESS
```

> **Note:** The outputs shown above are expected practical results, not fabricated execution logs.

### Viewing the Test Result Section in Jenkins

1. Open your finished build under **Build History** (e.g., `#1`) on the `Selenium-Testing` job page.
2. Click **Test Result** in the left sidebar (published by the `junit 'target/surefire-reports/*.xml'` post-build step).
3. Expand the package/class (`BrowserTest`) to confirm `testWebsite` shows **Passed** with `0` failures and `0` skipped tests.

---

## All Commands Together

You can copy the full execution script from [`commands.txt`](./commands.txt).

> **Note:** These commands assume a fresh practice project (`~/selenium-project`). If `selenium-project` already exists, inspect its contents before repeating the experiment.

### Terminal Commands

```bash
# Verify Java
java -version

# Install Maven and Firefox
sudo apt update
sudo apt install maven firefox-esr -y

mvn -version
firefox-esr --version

# Create Selenium project
cd ~
mkdir selenium-project
cd selenium-project
mkdir -p src/test/java

# Create Maven configuration
nano pom.xml

# Paste the provided pom.xml code
# Save and exit (Ctrl+O, Enter, Ctrl+X)

# Create Selenium test case
nano src/test/java/BrowserTest.java

# Paste the provided Java code
# Save and exit (Ctrl+O, Enter, Ctrl+X)

# Run Selenium test locally
mvn test

# Prepare project for Jenkins
sudo mkdir -p /opt/selenium-project

sudo cp -r ~/selenium-project/pom.xml ~/selenium-project/src /opt/selenium-project/

sudo chown -R jenkins:jenkins /opt/selenium-project

# Start Jenkins
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager

# Open Jenkins
firefox-esr http://localhost:8081
```

### Project Files & Pipeline Code

1. **`~/selenium-project/pom.xml`:** See [`selenium-project/pom.xml`](./selenium-project/pom.xml) above.
2. **`~/selenium-project/src/test/java/BrowserTest.java`:** See [`selenium-project/src/test/java/BrowserTest.java`](./selenium-project/src/test/java/BrowserTest.java) above.
3. **Jenkins Pipeline (`Jenkinsfile`):** See [`Jenkinsfile`](./Jenkinsfile) above.
4. **Manual Jenkins GUI Steps:** Open `http://localhost:8081` -> **New Item** -> `Selenium-Testing` (**Pipeline**) -> paste `Jenkinsfile` -> **Save** -> **Build Now** -> inspect **Console Output** and **Test Result**.

---

## Quick Practical Exam Commands

If Java, Jenkins, Maven, Firefox ESR, and the project files are already available:

```bash
cd ~/selenium-project
mvn test

sudo mkdir -p /opt/selenium-project

sudo cp -r pom.xml src /opt/selenium-project/

sudo chown -R jenkins:jenkins /opt/selenium-project

sudo systemctl start jenkins

firefox-esr http://localhost:8081
```

Then create the `Selenium-Testing` pipeline job in Jenkins, paste the `Jenkinsfile` code, and click **Build Now**.

---

## Offline Practical Alternative (Optional)

The standard Selenium test opens `https://example.com`, which requires internet access. If internet access is unavailable during the exam, you can test against a local HTML file instead (keep this as an optional alternative without replacing the original experiment code):

1. Create `~/selenium-project/test.html`:

```html
<html>
<head>
    <title>Example Domain</title>
</head>
<body>
    <h1>Selenium Testing</h1>
</body>
</html>
```

2. Serve it locally in a separate terminal and keep the Python HTTP server running during the tests:

```bash
cd ~/selenium-project
python3 -m http.server 8000
```

3. Temporarily point `BrowserTest.java` to the local server while keeping the same title assertion:

```java
driver.get("http://localhost:8000/test.html");
assertEquals("Example Domain", driver.getTitle());
```

4. Run Maven in offline mode:

```bash
mvn -o test
```

> **Important:** Offline execution (`mvn -o test`) works only if all required Maven dependencies, plugins, and GeckoDriver are already cached locally for the executing user, including the `jenkins` user when running through Jenkins.

---

## Important Commands and Concepts

| Command or concept | Purpose |
|---|---|
| `mvn -version` | Check Maven installation |
| `mvn test` | Compile and execute tests |
| `mvn -o test` | Execute tests using cached dependencies |
| `pom.xml` | Maven project configuration |
| `WebDriver` | Controls the browser |
| `FirefoxDriver` | Automates Firefox |
| `Headless mode` | Runs browser without visible GUI |
| `assertEquals` | Compares expected and actual values |
| `@Test` | Identifies a test method |
| `driver.quit()` | Closes the browser session |
| `chown` | Changes file ownership |
| `junit` | Publishes test results in Jenkins |

---

## Architecture and Flowchart

```mermaid
flowchart TD
    A[Jenkins Pipeline] --> B[Maven]
    B --> C[JUnit Test]
    C --> D[Selenium WebDriver]
    D --> E[Firefox Browser]
    E --> F[Verify Website Title]
    F --> G[Test Results]
    G --> H[Jenkins Report]
```

**How it works:** The Jenkins pipeline copies the Maven project into its workspace and runs `mvn test`. Maven invokes JUnit to execute `BrowserTest`, which uses Selenium WebDriver and GeckoDriver to launch Firefox in headless mode, open the webpage, and verify its title. JUnit writes XML results to `target/surefire-reports/`, and Jenkins publishes the report in the build summary.

---

## Troubleshooting

### Maven command not found

```bash
sudo apt install maven -y
```

### Firefox not installed

```bash
sudo apt install firefox-esr -y
```

### Incorrect Java version

```bash
sudo update-alternatives --config java
java -version
```

### GeckoDriver compatibility warning

Selenium Manager may print a browser-driver compatibility warning in the console. If the test still passes (`BUILD SUCCESS`), the warning does not necessarily indicate a failure. If the test fails, verify Firefox ESR and GeckoDriver compatibility and update the driver or Selenium version appropriately.

### Unable to obtain GeckoDriver

Check internet connectivity and Selenium Manager's cache (`~/.cache/selenium`). Ensure the driver is accessible to both your Kali user and the `jenkins` user (`/var/lib/jenkins/.cache/selenium`).

### Jenkins permission denied

```bash
sudo chown -R jenkins:jenkins /opt/selenium-project
```

### Jenkins dashboard not opening

```bash
sudo systemctl status jenkins
sudo ss -ltnp | grep ':8081'
```

### Maven dependencies not downloaded

```bash
cd ~/selenium-project
mvn test
```

> **Note:** Because Jenkins runs under the `jenkins` user account, its local Maven repository (`/var/lib/jenkins/.m2`) is separate from your Kali user's `~/.m2` cache, so Jenkins may need internet access on its first `mvn test` run to download dependencies.

### No POM found

Ensure the terminal is inside the directory containing `pom.xml`:

```bash
cd ~/selenium-project
ls
```

### Browser not opening in Jenkins

Ensure headless mode is enabled in `BrowserTest.java` so Firefox does not require an interactive graphical display:

```java
options.addArguments("-headless");
```

### Test failed due to incorrect title

Check the actual `<title>` of the target webpage and compare it carefully with the expected string in `assertEquals(...)`.

### Website unavailable

Verify internet connectivity in Kali Linux, or use the optional local HTML testing method (`python3 -m http.server 8000`) described above.

### Jenkins test reports not found

Confirm that Maven completed `mvn test` and generated XML report files inside `target/surefire-reports/` before the `post { always { junit ... } }` step ran.

---

## Practical Exam Write-Up

- **Aim:** To automate Selenium web application testing using Jenkins and Maven.
- **Tools:** Kali Linux, Java, Jenkins, Maven, Selenium, JUnit, and Firefox.
- **Procedure:** Create a Maven project, configure Selenium and JUnit dependencies, write a Selenium test case, execute the test locally, configure a Jenkins pipeline, and verify the automated test results.

## Observation

Selenium automatically opened the website, verified its title, and generated test results through Maven and Jenkins.

## Result

Automated web application testing using Selenium, Maven, and Jenkins was successfully demonstrated after verifying the test results.

---

## Viva Questions and Answers

1. **What is Selenium?**
   - An open-source tool for automating web browsers.

2. **What is Maven?**
   - A Java build and dependency management tool.

3. **What is JUnit?**
   - A Java testing framework.

4. **What is WebDriver?**
   - An interface used to control web browsers.

5. **What is GeckoDriver?**
   - A browser driver used to automate Firefox.

6. **What is `pom.xml`?**
   - The Maven project configuration file.

7. **What is headless testing?**
   - Browser testing without a visible browser window.

8. **What is `assertEquals`?**
   - A method that compares expected and actual values.

9. **What is `@Test`?**
   - An annotation identifying a JUnit test method.

10. **What does `mvn test` do?**
    - Compiles and executes project tests.

11. **What does `driver.get()` do?**
    - Opens a specified website.

12. **What does `driver.getTitle()` do?**
    - Retrieves the current webpage title.

13. **What does `driver.quit()` do?**
    - Closes the browser and ends the WebDriver session.

14. **Why is Jenkins used?**
    - To automate test execution and CI/CD workflows.

15. **What is the purpose of the `junit` step in Jenkins?**
    - To publish JUnit test reports.

16. **What does `BUILD SUCCESS` indicate?**
    - Maven completed the requested build or test operation successfully.

17. **Why do we use headless mode in Jenkins?**
    - Jenkins can execute browser tests without requiring a graphical desktop.

18. **What is automated testing?**
    - Executing tests automatically using scripts and tools.
