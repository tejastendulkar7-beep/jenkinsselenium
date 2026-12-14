package com.example.jenkinsselenium;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeploymentUITest {

    @Test
    public void testSubmitButton() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(5));

            driver.get("http://localhost:8081/");

            driver.findElement(By.id("version"))
                .sendKeys("1.0");

            driver.findElement(By.id("environment"))
                .sendKeys("DEV");

            driver.findElement(By.id("submitBtn"))
                .click();

            org.openqa.selenium.support.ui.WebDriverWait wait =
                new org.openqa.selenium.support.ui.WebDriverWait(
                    driver, Duration.ofSeconds(10)
                );

            wait.until(d ->
                !d.findElement(By.id("message"))
                    .getText().isEmpty()
            );

            String message = driver.findElement(By.id("message"))
                .getText();

            assertEquals(
                "Deployment submitted successfully",
                message,
                "Submit button is not working correctly!"
            );

        } finally {
            driver.quit();
        }
    }
}