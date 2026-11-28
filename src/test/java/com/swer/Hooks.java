
package com.swer;

import java.util.List;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class Hooks {

    public static final long WAIT_SECONDS =
            Long.parseLong(
                    System.getProperty(
                            "BDD_WAIT_SECONDS", "15"
                    )
            );

    @Before
    public void setUp() {
        DriverFactory.createDriver();
    }

    @After
    public void tearDown(Scenario scenario) {

        try {
            WebDriver driver = DriverFactory.getDriver();

            if (scenario.isFailed()) {
                try {
                    byte[] screenshot =
                            ((TakesScreenshot) driver)
                                    .getScreenshotAs(
                                            OutputType.BYTES
                                    );

                    scenario.attach(
                            screenshot,
                            "image/png",
                            "Failure Screenshot"
                    );

                } catch (Exception e) {
                    System.out.println(
                            "Screenshot warning: "
                            + e.getMessage()
                    );
                }
            }

        } catch (IllegalStateException e) {
            System.out.println(
                    "No browser session to close."
            );

        } finally {
            DriverFactory.quitDriver();

            System.out.println(
                    ">> Thread finished: "
                    + Thread.currentThread().getName()
            );
        }
    }

    public static void cleanPage() {

        WebDriver driver = DriverFactory.getDriver();

        try {
            List<WebElement> consent =
                    driver.findElements(
                            By.cssSelector(
                                    "button.fc-cta-consent"
                            )
                    );

            if (!consent.isEmpty()) {
                try {
                    consent.get(0).click();
                } catch (Exception ignored) {
                }
            }

            ((JavascriptExecutor) driver)
                    .executeScript(
                            "document.querySelectorAll("
                            + "'ins.adsbygoogle, "
                            + "iframe[id^=\"aswift\"], "
                            + "iframe[id^=\"google_ads\"], "
                            + ".google-auto-placed'"
                            + ").forEach(e => e.remove());"
                    );

        } catch (Exception e) {
            System.out.println(
                    ">> Page cleanup warning: "
                    + e.getMessage()
            );
        }
    }
}