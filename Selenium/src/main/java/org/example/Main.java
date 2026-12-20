package org.example;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Main {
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
