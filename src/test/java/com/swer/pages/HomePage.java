package com.swer.pages;

import org.openqa.selenium.WebDriver;

public class HomePage {

    private static final String BASE_URL =
            "https://automationexercise.com";

    private final WebDriver driver;

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get(BASE_URL);
    }

    public boolean isOpened() {
        return driver.getTitle()
                .contains("Automation Exercise");
    }
}
