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

In IntelliJ IDEA, run `org.example.seleniuminterview.SeleniumInterviewExamples` to run the browser examples in one trigger against a local demo page. This starts headless Chrome and creates/deletes a temporary upload file automatically. To also run the remote Grid example, set `SELENIUM_GRID_URL` to a reachable Grid endpoint first. Run `org.example.seleniuminterview.SeleniumInterviewQuestions` separately to print the interview Q&A catalog.

To build a deployable runtime bundle, run `mvn -B -f Selenium/pom.xml clean verify` from the repository root. Maven stages the application JAR and runtime dependencies under `Selenium/target/distribution`. On a Linux VM with Java 11, Chrome, and network access for Selenium Manager, run the local-demo examples from the bundle directory:

```bash
cd Selenium/target/distribution
java -cp "Selenium-1.0-SNAPSHOT.jar:lib/*" org.example.seleniuminterview.SeleniumInterviewExamples
```

## Jenkins CI/CD

The root `Jenkinsfile` builds this module and archives the runtime bundle. To enable push-triggered builds:

1. Install the Pipeline, Pipeline Maven Integration, GitHub Branch Source, and SSH Agent plugins.
2. In Jenkins tool configuration, add a Java 11 JDK named `Java11` and Maven named `Maven3`; the names must match the `Jenkinsfile`.
3. Configure a Linux build agent with the label `linux`, then create a Multibranch Pipeline job, add this GitHub repository as its branch source, and keep the Jenkinsfile script path set to `Jenkinsfile`.
4. Add a GitHub repository webhook pointing to `https://<jenkins-host>/github-webhook/`, with `application/json` content type and push events enabled. Jenkins must be reachable by GitHub.

The pipeline runs `mvn -B -f Selenium/pom.xml clean verify` and archives `Selenium/target/distribution`. For deployment, configure `DEPLOY_HOST` (DNS name or IPv4), `DEPLOY_USER`, and `DEPLOY_DIR` (absolute Linux base path without `..`) in the Jenkins job/folder environment. Each commit is transferred to a subdirectory named for its Git revision. Add an SSH private-key credential with ID `selenium-vm-ssh`; do not commit the key or VM values. The Linux agent must trust the VM host key in its `known_hosts` file.

The target VM needs Java 11 and Chrome, plus network access for Selenium Manager to obtain a compatible driver. If using Grid instead, configure the environment as described in the Selenium examples. A successful Maven build is required before transfer; SSH, copy, or remote browser-execution failures fail the Jenkins run.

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