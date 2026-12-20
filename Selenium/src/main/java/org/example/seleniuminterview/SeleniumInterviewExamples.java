package org.example.seleniuminterview;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

import com.sun.net.httpserver.HttpServer;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.locators.RelativeLocator;

public final class SeleniumInterviewExamples {
    private static final Duration DEMO_TIMEOUT = Duration.ofSeconds(10);

    private SeleniumInterviewExamples() {
    }

    public static void main(String[] args) throws Exception {
        runAllExamples();
    }

    public static void runAllExamples() throws Exception {
        HttpServer server = startDemoServer();
        Path uploadFile = Files.createTempFile("selenium-interview-upload-", ".txt");
        Files.write(uploadFile, "Selenium upload demo".getBytes(StandardCharsets.UTF_8));
        WebDriver driver = null;

        try {
            driver = new ChromeDriver(headlessChromeOptions());
            String demoUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
            driver.get(demoUrl);

            findVisible(driver, By.id("name"), DEMO_TIMEOUT).sendKeys("Selenium interview");
            findClickable(driver, By.id("ready-button"), DEMO_TIMEOUT).click();
            System.out.println("Found demo items: " + findAll(driver, By.cssSelector(".item")).size());
            selectNativeDropdown(driver, By.id("country"), "Canada");

            findClickable(driver, By.id("alert-button"), DEMO_TIMEOUT).click();
            acceptAlert(driver, DEMO_TIMEOUT);

            switchToFrame(driver, By.id("demo-frame"), DEMO_TIMEOUT);
            findVisible(driver, By.id("frame-input"), DEMO_TIMEOUT).sendKeys("Frame example");
            driver.switchTo().defaultContent();

            String originalWindow = driver.getWindowHandle();
            Set<String> windowsBefore = driver.getWindowHandles();
            findClickable(driver, By.id("open-window"), DEMO_TIMEOUT).click();
            switchToNewWindow(driver, windowsBefore, DEMO_TIMEOUT);
            driver.close();
            driver.switchTo().window(originalWindow);

            openUrlInNewTab(driver, demoUrl);
            driver.close();
            driver.switchTo().window(originalWindow);

            hover(driver, By.id("hover-target"));
            dragAndDrop(driver, By.id("drag-source"), By.id("drop-target"));
            scrollIntoView(driver, By.id("bottom-marker"));
            System.out.println("Screenshot bytes: " + takeScreenshot(driver).length);
            uploadFile(driver, By.id("file-input"), uploadFile.toAbsolutePath().toString());
            addCookie(driver, "interviewDemo", "ready");
            findInShadowRoot(driver, By.id("shadow-host"), By.id("shadow-input"))
                    .sendKeys("Shadow DOM example");
            findInputAbove(driver, By.id("relative-label")).sendKeys("Relative locator example");
            System.out.println("Table rows: " + readTexts(driver, By.cssSelector(".table-row")));
            setViewportSize(driver, 1280, 900);

            new LoginPage(driver, DEMO_TIMEOUT).login("demo-user", "demo-password");
            System.out.println("Login example button displayed: "
                    + new LoginPage(driver, DEMO_TIMEOUT).isLoginButtonDisplayed());
        } finally {
            try {
                if (driver != null) {
                    driver.quit();
                }
            } finally {
                server.stop(0);
                Files.deleteIfExists(uploadFile);
            }
        }

        runGridExampleIfConfigured();
    }

    public static WebElement findVisible(WebDriver driver, By locator, Duration timeout) {
        return waitFor(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement findClickable(WebDriver driver, By locator, Duration timeout) {
        return waitFor(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static List<WebElement> findAll(WebDriver driver, By locator) {
        return driver.findElements(locator);
    }

    public static void selectNativeDropdown(WebDriver driver, By locator, String visibleText) {
        new Select(driver.findElement(locator)).selectByVisibleText(visibleText);
    }

    public static void acceptAlert(WebDriver driver, Duration timeout) {
        Alert alert = waitFor(driver, timeout).until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }

    public static void switchToFrame(WebDriver driver, By frameLocator, Duration timeout) {
        waitFor(driver, timeout)
                .until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    public static String switchToNewWindow(WebDriver driver, Set<String> handlesBeforeAction,
                                           Duration timeout) {
        waitFor(driver, timeout).until(
                currentDriver -> currentDriver.getWindowHandles().size() > handlesBeforeAction.size());
        for (String handle : driver.getWindowHandles()) {
            if (!handlesBeforeAction.contains(handle)) {
                driver.switchTo().window(handle);
                return handle;
            }
        }
        throw new IllegalStateException("A new window was expected but no new handle was found");
    }

    public static void openUrlInNewTab(WebDriver driver, String url) {
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(url);
    }

    public static void hover(WebDriver driver, By locator) {
        new Actions(driver).moveToElement(driver.findElement(locator)).perform();
    }

    public static void dragAndDrop(WebDriver driver, By source, By target) {
        new Actions(driver).dragAndDrop(driver.findElement(source), driver.findElement(target))
                .perform();
    }

    public static void scrollIntoView(WebDriver driver, By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    public static byte[] takeScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static void uploadFile(WebDriver driver, By fileInput, String absoluteFilePath) {
        driver.findElement(fileInput).sendKeys(absoluteFilePath);
    }

    public static void addCookie(WebDriver driver, String name, String value) {
        driver.manage().addCookie(new Cookie(name, value));
    }

    public static WebElement findInShadowRoot(WebDriver driver, By hostLocator, By innerLocator) {
        return driver.findElement(hostLocator).getShadowRoot().findElement(innerLocator);
    }

    public static WebElement findInputAbove(WebDriver driver, By labelLocator) {
        return driver.findElement(
                RelativeLocator.with(By.cssSelector("input[type='text']")).above(labelLocator));
    }

    public static List<String> readTexts(WebDriver driver, By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(locator)) {
            texts.add(element.getText());
        }
        return texts;
    }

    public static void setViewportSize(WebDriver driver, int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    public static ChromeOptions headlessChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        return options;
    }

    public static WebDriver createRemoteChromeDriver(URL gridUrl, ChromeOptions options) {
        return new RemoteWebDriver(gridUrl, options);
    }

    private static WebDriverWait waitFor(WebDriver driver, Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    private static HttpServer startDemoServer() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        byte[] page = demoPage().getBytes(StandardCharsets.UTF_8);
        server.createContext("/", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, page.length);
            try (OutputStream response = exchange.getResponseBody()) {
                response.write(page);
            }
        });
        server.start();
        return server;
    }

    private static void runGridExampleIfConfigured() throws Exception {
        String gridUrl = System.getenv("SELENIUM_GRID_URL");
        if (gridUrl == null || gridUrl.trim().isEmpty()) {
            System.out.println("Grid example skipped; set SELENIUM_GRID_URL to run it.");
            return;
        }

        WebDriver remoteDriver = createRemoteChromeDriver(new URL(gridUrl), headlessChromeOptions());
        try {
            String page = "<title>Selenium Grid demo</title><p>Grid is ready</p>";
            String dataUrl = "data:text/html;charset=utf-8;base64,"
                    + Base64.getEncoder().encodeToString(page.getBytes(StandardCharsets.UTF_8));
            remoteDriver.get(dataUrl);
            System.out.println("Grid page title: " + remoteDriver.getTitle());
        } finally {
            remoteDriver.quit();
        }
    }

    private static String demoPage() {
        return "<!doctype html><html><head><meta charset='UTF-8'><title>Selenium Interview Demo</title>"
                + "<style>body{min-height:1400px;font-family:sans-serif}#relative-input,#relative-label{display:block}"
                + ".box{display:inline-block;padding:20px;margin:10px;border:1px solid}</style></head><body>"
                + "<input id='name'><button id='ready-button'>Ready</button><ul><li class='item'>One</li>"
                + "<li class='item'>Two</li></ul><select id='country'><option>USA</option>"
                + "<option>Canada</option></select><button id='alert-button' onclick=\"alert('Demo alert')\">Alert</button>"
                + "<iframe id='demo-frame' srcdoc='&lt;input id=&quot;frame-input&quot;&gt;'></iframe>"
                + "<button id='open-window' onclick=\"window.open('about:blank','seleniumDemo')\">Open window</button>"
                + "<div id='hover-target' class='box'>Hover</div><div id='drag-source' class='box' draggable='true'>Drag</div>"
                + "<div id='drop-target' class='box' ondragover='event.preventDefault()' "
                + "ondrop=\"event.preventDefault();this.textContent='Dropped'\">Drop</div>"
                + "<input id='file-input' type='file'><div id='shadow-host'></div>"
                + "<input id='relative-input' type='text'><label id='relative-label'>Relative locator</label>"
                + "<table><tr class='table-row'><td>Row one</td></tr><tr class='table-row'><td>Row two</td></tr></table>"
                + "<section><input id='username'><input id='password' type='password'>"
                + "<button type='submit' id='login'>Login</button></section><div id='bottom-marker'>Bottom</div>"
                + "<script>document.getElementById('shadow-host').attachShadow({mode:'open'})"
                + ".innerHTML='<input id=\"shadow-input\">';</script></body></html>";
    }
}