# Selenium Interview Questions and Java Examples

This guide covers common Selenium WebDriver interview topics with Selenium 4 Java examples.

## Setup

Selenium 4 requires Java 11 or newer, and this module targets Java 11. The Selenium Java dependency is declared in the module's `pom.xml`:

```xml
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.55.0</version>
</dependency>
```

The runnable form-submission example is in `src/main/java/org/example/Main.java`. Selenium Manager can locate or download a compatible browser driver automatically in current Selenium releases. Install a supported browser, then run `org.example.Main` from an environment with Maven and a compatible JDK.

## Code-based interview Q&A

The separate package `org.example.seleniuminterview` contains a runnable catalog of 47 interview questions and answers in `SeleniumInterviewQuestions.java`. Run its `main` method to print the catalog; it does not start a browser. `SeleniumInterviewExamples.java` has reusable Selenium 4 examples for waits, dropdowns, alerts, frames, windows, Actions, screenshots, uploads, cookies, Shadow DOM, relative locators, headless Chrome, and Grid. `LoginPage.java` demonstrates the Page Object Model with explicit waits.

Run `mvn -B -f Selenium/pom.xml test` from the repository root to execute `SeleniumInterviewExamplesTest`. It runs all local browser examples in one headless Chrome session against a local demo page, and Maven fails if an example throws an error. Chrome must be installed on the machine running the test; Selenium Manager can obtain a compatible driver. The remote Grid example also runs when `SELENIUM_GRID_URL` points to a reachable Grid endpoint. You can run `org.example.seleniuminterview.SeleniumInterviewExamples` directly from IntelliJ for the same examples, and run `org.example.seleniuminterview.SeleniumInterviewQuestions` separately to print the interview Q&A catalog.

To build a deployable runtime bundle, run `mvn -B -f Selenium/pom.xml clean verify` from the repository root. Maven stages the application JAR and runtime dependencies under `Selenium/target/distribution`. On a Linux VM with Java 11, Chrome, and network access for Selenium Manager, run the local-demo examples from the bundle directory:

```bash
cd Selenium/target/distribution
java -cp "Selenium-1.0-SNAPSHOT.jar:lib/*" org.example.seleniuminterview.SeleniumInterviewExamples
```

## Jenkins CI/CD

The root `Jenkinsfile` builds this module, archives a runtime bundle, and then deploys and runs the browser automation examples on a VM. This is a browser-automation runner, not a web service. To set up push-triggered Jenkins builds:

1. **Install Jenkins plugins.** Install Pipeline (including Declarative Pipeline support), GitHub Branch Source, Pipeline Maven Integration, and SSH Agent. Install or enable the Git plugin if Jenkins does not already have it.
2. **Configure Jenkins tools.** Under **Manage Jenkins → Tools**, configure a JDK installation named exactly `Java11` with Java 11, and a Maven installation named exactly `Maven3`. These names are referenced by the root `Jenkinsfile`.
3. **Prepare a Linux build agent.** Configure an available agent with the label `linux`. It must have Chrome and `ssh`/`scp` installed, and be able to reach the source repository and Maven artifact repositories. The `clean verify` build runs the headless Selenium browser test on this agent, so Selenium Manager must also be able to obtain a compatible driver (or the driver must already be available). The pipeline uses the configured Jenkins Java and Maven tools on this agent.
4. **Create the Multibranch Pipeline job.** Select **New Item → Multibranch Pipeline**, add the GitHub repository as a branch source, and configure repository credentials with sufficient read access if it is private. Set the script path to `Jenkinsfile` (the file is at the repository root), save, and run branch indexing to discover branches that already exist.
5. **Configure the GitHub push webhook.** In the repository's **Settings → Webhooks**, add `https://<jenkins-host>/github-webhook/` as the payload URL, choose `application/json`, and enable push events. Jenkins must be reachable from GitHub over HTTPS; after saving, confirm GitHub reports successful webhook deliveries and that a pushed commit starts a branch build.

6. **Configure deployment settings in Jenkins.** In the job or its folder, provide `DEPLOY_HOST` (DNS name or IPv4 address), `DEPLOY_USER`, and `DEPLOY_DIR` (an absolute Linux base path without `..`). Add an SSH private-key credential with the exact ID `selenium-vm-ssh`. Keep the key and environment-specific values in Jenkins, not in source control. The Linux agent must trust the VM host key in its `known_hosts` file.
7. **Prepare the target VM.** Ensure the deployment user can create directories under `DEPLOY_DIR` and run Java. Install Java 11 and Chrome; Selenium Manager must be able to access the network to obtain a compatible driver, or configure the examples to use an available Selenium Grid.
8. **Push and inspect a trusted-branch build.** Push a commit and open its branch job in Jenkins. The stages are `Checkout`, `Build and verify`, `Archive runtime bundle`, and `Deploy and run on VM`. The build stage runs `mvn -B -f Selenium/pom.xml clean verify`; the archive stage stores `Selenium/target/distribution/**`. The deploy stage copies the bundle into a revision-specific subdirectory under `DEPLOY_DIR` and runs `org.example.seleniuminterview.SeleniumInterviewExamples` there. Check the stage status and console output through the final remote Java command; a green Maven stage alone only confirms compilation and packaging, not browser execution. The local bundle build and run commands above can help distinguish a Maven/package problem from a VM runtime problem.

**Credential safety:** the current `Jenkinsfile` has no branch condition on deployment, so its deploy stage runs for every branch build that reaches it. Only make `selenium-vm-ssh` and deployment settings available to trusted branch builds; do not run untrusted pull-request pipeline code with these credentials. If pull requests need builds, ensure their pipeline code cannot access deployment credentials—for example, by separating deployment into a trusted-branch job or adding an explicit trusted-branch deployment gate and configuring the GitHub Branch Source trust policy.

Common failures include unavailable Jenkins tools or a missing `linux` agent label; missing deployment variables or credential; SSH authentication, host-key, or remote-directory permission errors; and missing Java, Chrome, driver access, or Grid configuration on the VM. These failures stop the corresponding stage and make the pipeline run fail, even if Maven verification succeeded.

## Interview questions

The short snippets below omit imports for brevity; the complete example at the end includes them.

### 1. What is Selenium WebDriver?

Selenium WebDriver is an API for automating browser interactions. A test sends commands through a browser-specific driver, which controls the browser. Selenium Grid can run WebDriver sessions on remote machines and across browser or platform combinations.

### 2. What locator strategies does WebDriver support?

Common strategies include `id`, `name`, `className`, `tagName`, `linkText`, `partialLinkText`, `cssSelector`, and `xpath`. Prefer stable, unique attributes such as an ID or a purpose-built `data-testid`; use CSS selectors or XPath when needed.

```java
By userName = By.id("username");
By submitButton = By.cssSelector("button[type='submit']");
By accountLink = By.linkText("Account");
```

### 3. What is the difference between `findElement` and `findElements`?

`findElement` returns the first matching element and throws `NoSuchElementException` when there is no match. `findElements` returns all matching elements, or an empty list when there are none.

```java
WebElement search = driver.findElement(By.name("q"));
List<WebElement> results = driver.findElements(By.cssSelector(".result"));
```

### 4. What is the difference between implicit and explicit waits?

An implicit wait applies globally to element lookups. An explicit wait polls for a particular condition, such as visibility or clickability, and is usually easier to apply precisely. Avoid mixing implicit and explicit waits because their combined timing can be unpredictable.

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement save = wait.until(
        ExpectedConditions.elementToBeClickable(By.id("save")));
save.click();
```

### 5. Why should fixed `Thread.sleep` calls be avoided?

A fixed sleep always waits the full duration, even when the page is ready sooner, and may still be too short on a slow run. Use an explicit wait for the state the test needs.

### 6. What causes `StaleElementReferenceException`?

The DOM changed after the element was located, so the stored reference no longer points to the current element. Wait for the update if necessary, then locate the element again instead of reusing the stale reference.

### 7. How do you handle a native HTML dropdown?

Use Selenium's `Select` class only for a real `<select>` element. Custom dropdown widgets need regular element interactions and appropriate waits.

```java
WebElement countryElement = driver.findElement(By.id("country"));
Select country = new Select(countryElement);
country.selectByVisibleText("Canada");
```

### 8. How do you switch to an alert, frame, or new window?

WebDriver must switch context before interacting with alerts, frames, or other windows. For a new window, compare window handles before and after the action, then switch to the new handle.

```java
driver.switchTo().alert().accept();

driver.switchTo().frame("payment-frame");
// Interact with elements inside the frame.
driver.switchTo().defaultContent();

String originalWindow = driver.getWindowHandle();
// Perform the action that opens a new window.
for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(originalWindow)) {
        driver.switchTo().window(handle);
        break;
    }
}
```

### 9. What is the Page Object Model?

The Page Object Model keeps page locators and page-specific actions in page classes, separate from test assertions and test flow. It reduces duplication and makes UI changes easier to maintain.

```java
public class LoginPage {
    private final WebDriver driver;
    private final By userName = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.id("login");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void login(String user, String secret) {
        driver.findElement(userName).sendKeys(user);
        driver.findElement(password).sendKeys(secret);
        driver.findElement(loginButton).click();
    }
}
```

### 10. How should a test manage the browser lifecycle?

Create the driver before the test and call `quit()` in a `finally` block or test-framework teardown hook. `quit()` closes the browser session and its windows; `close()` closes only the current window.

### 11. What are common limitations of Selenium?

Selenium automates web browsers, not desktop applications. It does not provide built-in test assertions, test reporting, or reliable automation for operating-system dialogs; teams generally combine it with a test framework and use browser-native APIs or other tools where appropriate.

## Complete example: fill and submit a form

This example uses the public Selenium demo form. The explicit waits synchronize with the page, and the `finally` block ensures the browser session is closed.

```java
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SeleniumInterviewDemo {
    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.selenium.dev/selenium/web/web-form.html");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement textInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.name("my-text")));
            textInput.sendKeys("Selenium interview");

            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button")))
                    .click();
            wait.until(ExpectedConditions.urlContains("submitted-form.html"));

            System.out.println("Submitted page: " + driver.getCurrentUrl());
        } finally {
            driver.quit();
        }
    }
}
```