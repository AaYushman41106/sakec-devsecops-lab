# Experiment 5: Use Jenkins to Deploy and Run Test Cases for Java Applications Using JUnit

## Aim

To automate the building, testing, and deployment of a Java application using Jenkins, Maven, and JUnit.

## Tools Required

- Kali Linux
- Java 21
- Jenkins
- Apache Maven
- JUnit
- Firefox
- Terminal

## Scenario

Develop a simple Java calculator application, verify its addition operation using JUnit, and automate its `Build`, `Test`, and `Deploy` stages using Jenkins.

> **Environment Note:** All installation, terminal, and Jenkins GUI instructions below are for the Kali Linux practical environment.

---

## Installation and Prerequisites

This experiment reuses **Java 21** and **Jenkins** from Experiment 3, and **Apache Maven** from Experiment 4. Jenkins is already configured to run on port `8081`.

Verify the existing installations without reinstalling tools unnecessarily:

```bash
java -version
mvn -version
sudo systemctl status jenkins --no-pager
```

If Java or Maven is unavailable, install them using:

```bash
sudo apt update
sudo apt install openjdk-21-jdk maven -y
```

If Jenkins is not installed yet, refer to [Experiment 3: Jenkins Scripted and Declarative Pipelines](../Experiment-03-Jenkins-Pipeline/README.md).

> **Note:** Maven automatically downloads JUnit dependencies declared in `pom.xml`.

---

## Project Folder Structure

```text
calculator-project/
├── pom.xml
└── src/
    ├── main/
    │   └── java/
    │       └── Calculator.java
    └── test/
        └── java/
            └── CalculatorTest.java
```

---

## Step-by-Step Procedure

### Step 1: Create the Java Project

Execute the following commands in Kali Linux:

```bash
cd ~
mkdir calculator-project
cd calculator-project

mkdir -p src/main/java
mkdir -p src/test/java

nano pom.xml
```

> **Nano Tip:** Press `Ctrl+O`, then `Enter` to save the file, and `Ctrl+X` to exit Nano.

### Step 2: Create Maven Configuration (`pom.xml`)

Paste the following XML into [`calculator-project/pom.xml`](./calculator-project/pom.xml):

```xml
<project>
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.demo</groupId>
    <artifactId>calculator</artifactId>
    <version>1.0</version>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>

    <dependencies>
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
- `artifactId`: Identifies the project and forms the base name of the generated JAR (`calculator`).
- `version`: Specifies the release/build version of the artifact (`1.0`).
- **Java compiler properties** (`maven.compiler.source` / `maven.compiler.target`): Instruct Maven to compile Java source and bytecode for Java 21.
- **JUnit dependency**: Downloads JUnit `4.13.2` automatically so unit tests can be compiled and run.
- **`test` scope**: Ensures JUnit is used only during test compilation and execution, not bundled into the final application JAR.

### Step 3: Create the Java Calculator Application

Open `Calculator.java` in Nano:

```bash
nano src/main/java/Calculator.java
```

Paste the following code (saved in [`calculator-project/src/main/java/Calculator.java`](./calculator-project/src/main/java/Calculator.java)):

```java
public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        Calculator c = new Calculator();
        System.out.println(c.add(10, 20));
    }
}
```

The `add(int a, int b)` method accepts two integers and returns their sum. The `main` method creates a `Calculator` object, calls `add(10, 20)`, and prints `30`.

### Step 4: Create the JUnit Test Case

Open `CalculatorTest.java` in Nano:

```bash
nano src/test/java/CalculatorTest.java
```

Paste the following code (saved in [`calculator-project/src/test/java/CalculatorTest.java`](./calculator-project/src/test/java/CalculatorTest.java)):

```java
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class CalculatorTest {

    @Test
    public void testAdd() {
        Calculator c = new Calculator();

        assertEquals(30, c.add(10, 20));
    }
}
```

**Code Explanation:**
- `@Test`: Identifies `testAdd()` as a JUnit test method.
- `Calculator c = new Calculator();`: Creates an object of the `Calculator` class.
- `c.add(10, 20)`: Calculates the actual result (`30`).
- `assertEquals(30, c.add(10, 20))`: Compares the expected result (`30`) with the actual result; the test passes only if both values are equal.

### Step 5: Build and Test the Application Locally

Execute the Maven lifecycle commands:

```bash
cd ~/calculator-project

mvn compile
mvn test
mvn package
```

**Command Differences:**
- `mvn compile`: Compiles the Java source code in `src/main/java`.
- `mvn test`: Compiles and executes JUnit test cases in `src/test/java`.
- `mvn package`: Runs compilation, tests, and packages the compiled application into a JAR file.

**Expected Local Test Output:**

```text
Tests run: 1
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Verify the generated JAR file at `target/calculator-1.0.jar`:

```bash
ls target
```

### Step 6: Run the Java Application

Execute the packaged JAR file:

```bash
java -cp target/calculator-1.0.jar Calculator
```

**Expected Output:**

```text
30
```

The `-cp` (`-classpath`) option tells the Java runtime where to find the compiled `Calculator` class inside `target/calculator-1.0.jar`.

### Step 7: Prepare the Project for Jenkins

Jenkins runs under a separate Linux user account (`jenkins`) and cannot read files inside your personal home directory (`~`). Copy the project into `/opt/calculator-project` and assign ownership to `jenkins`:

```bash
cd ~/calculator-project

sudo mkdir -p /opt/calculator-project

sudo cp -r pom.xml src /opt/calculator-project/

sudo chown -R jenkins:jenkins /opt/calculator-project

ls -l /opt/calculator-project
```

Copying to `/opt` places the project in a shared system location, and `chown -R jenkins:jenkins` grants the `jenkins` user full access to read, compile, and package the project.

### Step 8: Start Jenkins

Start Jenkins and open the dashboard in Firefox ESR:

```bash
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager
firefox-esr http://localhost:8081
```

### Step 9: Create the Jenkins Deployment Pipeline

Follow these GUI steps in Jenkins:

1. Open `http://localhost:8081`.
2. Sign in to Jenkins.
3. Click **New Item**.
4. Enter the name `Calculator-Deployment`.
5. Select **Pipeline**.
6. Click **OK**.
7. Scroll down to the **Pipeline** section.
8. Select **Pipeline script**.
9. Paste the following code (saved in [`Jenkinsfile`](./Jenkinsfile)):

```groovy
pipeline {
    agent any

    stages {

        stage('Build') {
            steps {
                sh 'cp -r /opt/calculator-project/. .'
                sh 'mvn compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }

        stage('Deploy') {
            steps {
                sh 'mvn package -DskipTests'
                sh 'mkdir -p deploy'
                sh 'cp target/calculator-1.0.jar deploy/'
                sh 'java -cp deploy/calculator-1.0.jar Calculator'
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
14. Verify the **Build**, **Test**, and **Deploy** stages.

---

## Pipeline Stage Breakdown

- **Build stage:** Copies the Java project from `/opt/calculator-project` into the Jenkins workspace and compiles the Java source code using `mvn compile`.
- **Test stage:** Executes the JUnit test case (`mvn test`) and verifies whether `10 + 20` equals `30`.
- **Deploy stage:** Packages the application into a JAR file (`mvn package -DskipTests`), creates a `deploy` directory, copies `target/calculator-1.0.jar` into `deploy/`, and runs the deployed Java application.
- **Post section:** Publishes JUnit XML test reports (`target/surefire-reports/*.xml`) and displays test results in Jenkins.

> **Scope Note:** This experiment demonstrates **local deployment inside the Jenkins workspace** (`deploy/`). It does not deploy the application to an external production server.

---

## Expected Jenkins Output

```text
[Pipeline] { (Build)

BUILD SUCCESS

[Pipeline] { (Test)

Tests run: 1
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS

[Pipeline] { (Deploy)

BUILD SUCCESS

30

Recording test results

Finished: SUCCESS
```

> **Note:** The outputs above are expected practical results, not fabricated execution logs.

### Viewing the Test Result and Workspace in Jenkins

- **Test Result:** Open your build under **Build History** -> click **Test Result** in the left sidebar to inspect `CalculatorTest.testAdd` (`Passed`, `0` failures).
- **Workspace:** Open the job or build -> click **Workspace** in the left sidebar to inspect the copied `pom.xml`, `src/`, compiled `target/calculator-1.0.jar`, and `deploy/calculator-1.0.jar`.

---

## All Commands Together

You can copy the full execution script from [`commands.txt`](./commands.txt).

> **Note:** These commands assume a fresh project directory (`~/calculator-project`). If `calculator-project` already exists, inspect its contents before repeating the experiment.

### Installation / Verification (One-Time Setup)

```bash
# Verify installations
java -version
mvn -version

# Optional installation if required
sudo apt update
sudo apt install openjdk-21-jdk maven -y
```

### Practical Execution

```bash
# Create project
cd ~
mkdir calculator-project
cd calculator-project

mkdir -p src/main/java
mkdir -p src/test/java

# Create Maven configuration
nano pom.xml

# Paste pom.xml code and save (Ctrl+O, Enter, Ctrl+X)

# Create Java application
nano src/main/java/Calculator.java

# Paste Calculator.java code and save (Ctrl+O, Enter, Ctrl+X)

# Create JUnit test
nano src/test/java/CalculatorTest.java

# Paste CalculatorTest.java code and save (Ctrl+O, Enter, Ctrl+X)

# Build and test
mvn compile
mvn test
mvn package

# Verify JAR file
ls target

# Run application
java -cp target/calculator-1.0.jar Calculator

# Prepare project for Jenkins
sudo mkdir -p /opt/calculator-project

sudo cp -r pom.xml src /opt/calculator-project/

sudo chown -R jenkins:jenkins /opt/calculator-project

# Start Jenkins
sudo systemctl start jenkins
sudo systemctl status jenkins --no-pager

# Open Jenkins
firefox-esr http://localhost:8081
```

### Complete Files & Manual Jenkins GUI Steps

- **`pom.xml`:** [`calculator-project/pom.xml`](./calculator-project/pom.xml)
- **`Calculator.java`:** [`calculator-project/src/main/java/Calculator.java`](./calculator-project/src/main/java/Calculator.java)
- **`CalculatorTest.java`:** [`calculator-project/src/test/java/CalculatorTest.java`](./calculator-project/src/test/java/CalculatorTest.java)
- **`Jenkinsfile`:** [`Jenkinsfile`](./Jenkinsfile)
- **Manual Jenkins GUI Steps:** Open `http://localhost:8081` -> **New Item** -> `Calculator-Deployment` (**Pipeline**) -> paste `Jenkinsfile` -> **Save** -> **Build Now** -> verify **Console Output**, **Test Result**, and **Workspace**.

---

## Quick Practical Exam Commands

If all tools and project files are already available:

```bash
cd ~/calculator-project

mvn package

java -cp target/calculator-1.0.jar Calculator

sudo mkdir -p /opt/calculator-project

sudo cp -r pom.xml src /opt/calculator-project/

sudo chown -R jenkins:jenkins /opt/calculator-project

sudo systemctl start jenkins

firefox-esr http://localhost:8081
```

Then create the `Calculator-Deployment` pipeline, paste the `Jenkinsfile`, and click **Build Now**.

---

## Offline Execution (Optional Alternative)

Unlike Experiment 4, this experiment does not require access to an external website. It can run offline once Maven dependencies and required Jenkins plugins have been downloaded and cached for **both** the Kali user (`~/.m2`) and the `jenkins` user (`/var/lib/jenkins/.m2`).

Offline local Maven commands:

```bash
mvn -o compile
mvn -o test
mvn -o package
```

For offline Jenkins execution, replace the Maven commands inside the pipeline with:

```groovy
sh 'mvn -o compile'
sh 'mvn -o test'
sh 'mvn -o package -DskipTests'
```

> **Note:** Keep this as an optional offline alternative. Offline execution (`-o`) will succeed only if all required Maven dependencies, plugins, and Surefire/Compiler plugins are already cached locally for the user running the build.

---

## Optional Failed Test Demonstration

To observe how JUnit prevents broken code from reaching deployment:

1. Temporarily change the assertion in `CalculatorTest.java` from:

```java
assertEquals(30, c.add(10, 20));
```

to an incorrect expected value:

```java
assertEquals(40, c.add(10, 20));
```

2. Execute:

```bash
mvn test
```

**Expected Failure Output:**

```text
Expected: 40
Actual: 30

Failures: 1

BUILD FAILURE
```

3. Restore the correct assertion (`assertEquals(30, c.add(10, 20));`) and run `mvn test` again:

**Expected Success Output:**

```text
BUILD SUCCESS
```

Automated testing stops failed builds at the **Test** stage so buggy artifacts do not proceed through the normal deployment pipeline. (The final repository keeps the correct test case.)

---

## Important Commands and Concepts

| Command or concept | Purpose |
|---|---|
| `mvn compile` | Compile Java source code |
| `mvn test` | Execute JUnit tests |
| `mvn package` | Generate the JAR file |
| `mvn clean` | Remove generated build files |
| `mvn -o` | Run Maven offline |
| `-DskipTests` | Skip test execution |
| `java -cp` | Execute a Java class using a specified classpath |
| `pom.xml` | Maven configuration |
| `@Test` | Identify a JUnit test |
| `assertEquals` | Compare expected and actual results |
| `JAR` | Packaged Java application |
| `Jenkinsfile` | Define automated pipeline stages |
| `junit` | Publish test reports |
| `chown` | Change file ownership |

---

## Architecture and Flowchart

```mermaid
flowchart TD
    A[Java Source Code] --> B[Jenkins Pipeline]
    B --> C[Build Stage]
    C --> D[Maven Compile]
    D --> E[Test Stage]
    E --> F[JUnit Testing]
    F --> G{Tests Passed?}
    G -->|Yes| H[Deploy Stage]
    G -->|No| I[Build Failure]
    H --> J[Generate JAR]
    J --> K[Copy to Deployment Directory]
    K --> L[Run Java Application]
    L --> M[Output: 30]
```

**How it works:** The Jenkins pipeline copies `Calculator.java`, `CalculatorTest.java`, and `pom.xml` into its workspace and compiles the source in the **Build** stage. In the **Test** stage, Maven runs JUnit; only if all tests pass does the **Deploy** stage package `calculator-1.0.jar`, copy it into `deploy/`, and execute `Calculator` to print `30`.

---

## Difference Between Experiment 4 and Experiment 5

| Experiment 4 | Experiment 5 |
|---|---|
| Selenium browser testing | JUnit unit testing |
| Tests a webpage | Tests Java application logic |
| Uses Firefox and GeckoDriver | Does not require a browser for tests |
| Verifies webpage title | Verifies calculator addition |
| Focuses on automated web testing | Focuses on building, testing and deployment |

> **Note:** Experiment 4 also uses JUnit as the test runner to execute its Selenium browser test.

---

## Troubleshooting

### Maven command not found

```bash
sudo apt install maven -y
```

### Incorrect Java version

```bash
sudo update-alternatives --config java
java -version
```

### No POM found

```bash
cd ~/calculator-project
ls
```

Ensure `pom.xml` exists in the current directory.

### Compilation failure

Check Java syntax, matching filenames (`Calculator.java`, `CalculatorTest.java`), and public class names (`Calculator`, `CalculatorTest`).

### JUnit test failure

Compare the expected value and actual method output in `CalculatorTest.java` and verify `Calculator.add(10, 20)` returns `a + b`.

### JAR file not found

```bash
mvn package
ls target
```

### Could not find or load main class

Inspect the contents of the JAR and run with the exact class name:

```bash
jar tf target/calculator-1.0.jar

java -cp target/calculator-1.0.jar Calculator
```

### Jenkins permission denied

```bash
sudo chown -R jenkins:jenkins /opt/calculator-project
```

### Jenkins dashboard not opening

```bash
sudo systemctl status jenkins
sudo ss -ltnp | grep ':8081'
```

### Maven dependencies unavailable

Connect to the internet and run the Maven build so dependencies download. Remember that Jenkins runs under the `jenkins` user and maintains a separate `/var/lib/jenkins/.m2` cache, so it may need to download dependencies independently on its first build.

### Jenkins test reports not found

Verify that Maven generated XML test reports inside `target/surefire-reports/` before the `post` step ran.

### Deployment stage failed

Verify that `mvn package -DskipTests` produced `target/calculator-1.0.jar` and that the Jenkins workspace `deploy/` directory is writable.

---

## Practical Exam Write-Up

- **Aim:** To automate Java application building, testing, and deployment using Jenkins and JUnit.
- **Tools:** Kali Linux, Java, Maven, Jenkins, and JUnit.
- **Procedure:** Create a Java calculator application, configure Maven dependencies, write a JUnit test case, build the application, create a Jenkins pipeline with Build, Test, and Deploy stages, and verify the output.

## Observation

Jenkins compiled the Java application, executed the JUnit test, and packaged and ran the application after successful testing.

## Result

Automated building, testing, and local deployment of a Java application were successfully demonstrated after verifying the expected output.

---

## Viva Questions and Answers

1. **What is JUnit?**
   - A Java framework used for automated testing.

2. **What is unit testing?**
   - Testing individual functions or components of an application.

3. **What is Maven?**
   - A Java build and dependency management tool.

4. **What is a JAR file?**
   - A Java Archive containing packaged Java classes and resources.

5. **What is `assertEquals`?**
   - A method used to compare expected and actual results.

6. **What is `@Test`?**
   - An annotation identifying a test method.

7. **What is Jenkins?**
   - An automation server used for CI/CD.

8. **What is a Jenkins pipeline?**
   - A sequence of automated stages and tasks.

9. **What are the stages used in this experiment?**
   - Build, Test, and Deploy.

10. **What does `mvn compile` do?**
    - Compiles Java source code.

11. **What does `mvn test` do?**
    - Executes project test cases.

12. **What does `mvn package` do?**
    - Packages the application into its configured output format.

13. **What does `-DskipTests` do?**
    - Skips test execution during the Maven build.

14. **Why are tests skipped during the Deploy stage?**
    - Because they have already been executed during the Test stage.

15. **What is deployment?**
    - Making a built application available for execution or use.

16. **What happens if a JUnit test fails?**
    - The Maven build fails and the normal Jenkins pipeline does not proceed to deployment.

17. **What is the difference between Selenium and JUnit?**
    - Selenium automates browsers, while JUnit provides a framework for running Java tests.

18. **What is the expected output of our calculator application?**
    - `30`.

19. **What is Continuous Integration?**
    - Automatically integrating and testing code changes.

20. **Can this experiment run offline?**
    - Yes, provided all required tools, dependencies, and plugins are already available locally.
