package org.example.seleniuminterview;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class SeleniumInterviewQuestions {
    public static final List<Question> QUESTIONS = Collections.unmodifiableList(Arrays.asList(
            question("What is Selenium?", "Selenium is an open-source suite for automating web browsers. WebDriver is its browser-automation API; Selenium IDE records and replays browser actions, and Selenium Grid runs sessions remotely and in parallel."),
            question("How does WebDriver communicate with a browser?", "A test calls the WebDriver API, which sends commands through the browser's driver or supported browser implementation using the W3C WebDriver protocol. The browser performs the action and returns a response."),
            question("What changed from Selenium 3 to Selenium 4?", "Selenium 4 uses the W3C WebDriver standard, provides relative locators and new-window APIs, and includes improved Grid and browser DevTools integration. Most everyday WebDriver calls remain familiar."),
            question("What is Selenium Manager?", "Selenium Manager is Selenium's built-in driver and browser management tool. It can discover, download, and cache a compatible driver when one is not otherwise configured."),
            question("Which locator strategies are available?", "WebDriver supports id, name, class name, tag name, link text, partial link text, CSS selector, and XPath. Prefer stable, unique attributes; the examples use By.id, By.cssSelector, and By.xpath."),
            question("How do you choose a reliable locator?", "Prefer a unique, stable ID or a purpose-built data-testid. Keep selectors scoped and readable, avoid positional selectors that depend on layout, and coordinate stable test attributes with the application team."),
            question("What is the difference between findElement and findElements?", "findElement returns the first match and throws NoSuchElementException if none exists. findElements returns all matches, or an empty list when there are no matches."),
            question("What is the difference between get and navigate?", "driver.get(url) opens a URL and waits according to the page-load strategy. driver.navigate() also supports back, forward, and refresh operations."),
            question("What are implicit, explicit, and fluent waits?", "An implicit wait applies to element lookups globally. An explicit WebDriverWait polls for a specific condition; FluentWait offers configurable polling and ignored exceptions. Prefer explicit waits for dynamic UI state."),
            question("Why avoid Thread.sleep and mixing wait types?", "A fixed sleep wastes time when the page is ready early and can still be too short when it is slow. Mixing implicit and explicit waits can produce confusing compounded timeouts; use condition-based explicit waits consistently."),
            question("How do you set page-load and script timeouts?", "Use driver.manage().timeouts().pageLoadTimeout(duration) for navigation and scriptTimeout(duration) for asynchronous JavaScript execution. These are separate from waiting for a particular element or application state."),
            question("What causes StaleElementReferenceException?", "The DOM node changed or was replaced after Selenium found it. Wait for the old element to become stale when appropriate, then locate the current element again; do not keep reusing the stale reference."),
            question("How do you handle ElementClickInterceptedException?", "The target may be covered by an overlay, animation, or another element. Wait until it is clickable, dismiss or wait for the overlay, and use the actual user interaction; JavaScript clicks should not hide a real UI problem."),
            question("How do you handle ElementNotInteractableException?", "Check that the element is visible and enabled, that the correct frame or window is selected, and that the locator targets the interactive control rather than a hidden container."),
            question("How do you select an HTML dropdown option?", "Use org.openqa.selenium.support.ui.Select only with a native select element. Select by visible text, value, or index; custom dropdown widgets require normal element interactions and waits."),
            question("How do you interact with checkboxes and radio buttons?", "Check isSelected() before clicking if the desired state matters, then verify the resulting state. For radio groups, select the intended option and confirm that it is selected."),
            question("How do you enter, replace, and read text?", "Use sendKeys(text) to type, clear() before entering replacement text when appropriate, and getAttribute(\"value\") to read an input's current value. getText() is for rendered element text."),
            question("How do you handle JavaScript alerts and prompts?", "Wait for ExpectedConditions.alertIsPresent(), switch with driver.switchTo().alert(), then accept, dismiss, or sendKeys for a prompt. Read alert text through getText()."),
            question("How do you work with an iframe?", "Switch into it with driver.switchTo().frame(element, name, or index), interact with its contents, and return using defaultContent() or parentFrame(). Wait for the frame before switching."),
            question("How do you switch between windows or tabs?", "Capture the current window handle, perform the action that opens a window, wait for the handle count to grow, and switch to the new handle. Use close() only when done with that window, then switch to a remaining handle."),
            question("What is the Actions class used for?", "Actions builds advanced user interactions such as hover, drag-and-drop, key combinations, and context clicks. Call perform() to execute the built action sequence."),
            question("When should you use JavascriptExecutor?", "Use it sparingly for browser-side tasks not otherwise available through WebDriver, such as scrolling an element into view. Prefer WebDriver interactions for normal user behavior so tests still validate the real interaction path."),
            question("How do you take a screenshot?", "Use TakesScreenshot.getScreenshotAs(OutputType.BYTES or OutputType.FILE). Capture it on failure or at a meaningful point, and store it using the test framework or CI artifact mechanism."),
            question("How do you upload a file?", "Send the absolute file path to the input[type=file] element with sendKeys(path). This avoids automating the operating system file chooser; the input may need to be located even if it is visually styled."),
            question("How do you handle file downloads?", "Configure the browser's download directory and preferences before starting the session, trigger the download, and verify the resulting file and its contents outside WebDriver. Selenium does not provide a universal download API."),
            question("How do you use browser cookies?", "Use driver.manage().getCookies(), addCookie(), deleteCookie(), or deleteAllCookies(). Navigate to the site's domain before adding a cookie, and avoid using production-sensitive cookie data in tests."),
            question("How do you interact with Shadow DOM?", "Locate the shadow host, call getShadowRoot(), then locate elements from the returned SearchContext. The host and shadow-root contents are separate lookup contexts."),
            question("What are Selenium 4 relative locators?", "Relative locators find an element based on its spatial relationship to another element, for example above, below, near, toLeftOf, or toRightOf. Use them only when positional relationships are stable."),
            question("What is the Page Object Model?", "POM puts page locators and page-specific actions in page classes, separating UI mechanics from test flow and assertions. LoginPage in this package is a small example."),
            question("What is PageFactory?", "PageFactory is an optional support utility that initializes annotated page fields, often with lazy proxies. It is not required for POM; explicit By locators are often easier to reason about and re-find after DOM updates."),
            question("Does Selenium include assertions or a test runner?", "No. Selenium automates the browser; use a test framework such as JUnit or TestNG for test discovery, assertions, setup/teardown, and reporting."),
            question("What is data-driven testing?", "Data-driven tests run the same behavior with multiple input sets supplied by parameters, providers, CSV, JSON, or another source. Keep test data separate from page interaction code and make cases independently understandable."),
            question("What is Selenium Grid?", "Grid routes WebDriver sessions to remote browser nodes and supports parallel execution across browsers, versions, and platforms. Tests connect through RemoteWebDriver and request capabilities."),
            question("What are capabilities and browser options?", "Capabilities describe the requested session configuration, such as browser name, platform, or options. Use browser-specific options classes such as ChromeOptions to configure arguments and preferences."),
            question("How do you run a browser in headless mode?", "Configure the browser options before creating the driver, for example add the supported headless argument to ChromeOptions. Run the same assertions in headless and headed environments when rendering differences matter."),
            question("How do you make parallel WebDriver tests safe?", "Give each test its own WebDriver session and never share a mutable driver across concurrent tests. A ThreadLocal can isolate per-thread sessions, but each session still needs deterministic teardown in finally or framework hooks."),
            question("How do you test across browsers?", "Run the same behavioral tests against supported browser/driver combinations, locally or through Grid. Keep browser-specific setup isolated and avoid asserting implementation details that differ without affecting user behavior."),
            question("How do you inspect a dynamic web table?", "Locate rows and cells with stable selectors, wait for the expected data to appear, and read cell text. Avoid hard-coded row indexes when the row identity or content is available."),
            question("How should WebDriver exceptions be handled?", "Handle exceptions at the level where recovery is meaningful: wait for transient conditions, re-find stale elements, or fail with useful context. Avoid broad catch blocks that hide failures or retry every exception indiscriminately."),
            question("What is the difference between close and quit?", "close() closes the current browser window. quit() ends the WebDriver session and closes all associated windows; use quit() during test teardown, typically in a finally block."),
            question("How do you reduce flaky tests?", "Use stable locators, wait for observable application state, isolate test data, keep tests independent, clean up sessions, and capture useful diagnostics. Do not mask timing or application defects with arbitrary sleeps or blind retries."),
            question("What are Selenium's limitations?", "Selenium automates web browsers, not desktop applications. It does not itself provide test assertions, test data management, or universal control of operating-system dialogs and downloads; integrate appropriate tools for those needs."),
            question("How do you use Selenium in CI?", "Install or provision the required browsers and runtime, run tests headlessly or against Grid, keep credentials in the CI secret store, and publish test reports, screenshots, and logs as build artifacts."),
            question("When should you not use Selenium?", "Do not use browser automation to test lower-level business logic or APIs when a faster unit or service test is sufficient. Reserve UI tests for important end-to-end behavior and user-visible integration."),
            question("What is a good WebDriver lifecycle pattern?", "Create one driver per test, configure it before navigation, and always call quit() in a finally block or test-framework teardown. Keep driver creation in a factory or setup method as the suite grows."),
            question("How can Selenium 4 work with browser DevTools?", "Selenium 4 provides browser-specific DevTools integrations for supported browsers and versions, enabling tasks such as network or console inspection. These APIs are browser-specific; keep ordinary cross-browser interactions on WebDriver."),
            question("How do you set a browser window size?", "Use driver.manage().window().setSize(new Dimension(width, height)) for a consistent viewport. Maximize is available, but a fixed size is often more reproducible for layout-sensitive tests.")
    ));

    private SeleniumInterviewQuestions() {
    }

    public static void main(String[] args) {
        int number = 1;
        for (Question question : QUESTIONS) {
            System.out.println(number++ + ". Q: " + question.getQuestion());
            System.out.println("   A: " + question.getAnswer());
            System.out.println();
        }
        System.out.println("Practical Selenium code examples: " + SeleniumInterviewExamples.class.getName());
    }

    private static Question question(String question, String answer) {
        return new Question(question, answer);
    }

    public static final class Question {
        private final String question;
        private final String answer;

        private Question(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public String getAnswer() {
            return answer;
        }
    }
}