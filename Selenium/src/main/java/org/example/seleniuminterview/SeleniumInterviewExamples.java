package org.example.seleniuminterview;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.locators.RelativeLocator;

public final class SeleniumInterviewExamples {
    private SeleniumInterviewExamples() {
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
        return driver.getScreenshotAs(OutputType.BYTES);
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
        return driver.findElement(RelativeLocator.with(By.tagName("input")).above(labelLocator));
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
}