
package com.swer;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER =
            new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver createDriver() {

        if (DRIVER.get() != null) {
            throw new IllegalStateException(
                    "A WebDriver already exists for this thread."
            );
        }

        String browser = System.getProperty(
                "browser", "chrome"
        ).trim().toLowerCase(Locale.ROOT);

        boolean headless = Boolean.parseBoolean(
                System.getProperty(
                        "BDD_HEADLESS", "false"
                )
        );

        WebDriver newDriver;

        switch (browser) {

            case "chrome": {
                ChromeOptions options = new ChromeOptions();

                options.setPageLoadStrategy(
                        PageLoadStrategy.EAGER
                );

                options.addArguments(
                        "--window-size=1920,1080",
                        "--disable-notifications"
                );

                if (headless) {
                    options.addArguments("--headless=new");
                }

                newDriver = new ChromeDriver(options);
                break;
            }

            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();

                options.setPageLoadStrategy(
                        PageLoadStrategy.EAGER
                );

                if (headless) {
                    options.addArguments("-headless");
                }

                newDriver = new FirefoxDriver(options);
                break;
            }

            case "edge": {
                EdgeOptions options = new EdgeOptions();

                options.setPageLoadStrategy(
                        PageLoadStrategy.EAGER
                );

                options.addArguments(
                        "--window-size=1920,1080",
                        "--disable-notifications"
                );

                if (headless) {
                    options.addArguments("--headless=new");
                }

                newDriver = new EdgeDriver(options);
                break;
            }

            default:
                throw new IllegalArgumentException(
                        "Unsupported browser: " + browser
                );
        }

        DRIVER.set(newDriver);

        newDriver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(45));

        newDriver.manage().timeouts()
                .scriptTimeout(Duration.ofSeconds(30));

        newDriver.manage().timeouts()
                .implicitlyWait(Duration.ZERO);

        System.out.println(
                ">> Browser started: " + browser
                + " | Thread: "
                + Thread.currentThread().getName()
        );

        return newDriver;
    }

    public static WebDriver getDriver() {

        WebDriver driver = DRIVER.get();

        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver not initialized for thread: "
                    + Thread.currentThread().getName()
            );
        }

        return driver;
    }

    public static void quitDriver() {

        WebDriver driver = DRIVER.get();

        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}