
package com.swer.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

    private static final String BASE_URL =
            "https://automationexercise.com";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Login Locators
    private final By loginEmail =
            By.cssSelector("[data-qa='login-email']");

    private final By loginPassword =
            By.cssSelector("[data-qa='login-password']");

    private final By loginButton =
            By.cssSelector("[data-qa='login-button']");

    private final By loggedInLabel =
            By.xpath("//a[contains(.,'Logged in as')]");

    // Signup Locators
    private final By signupName =
            By.cssSelector("[data-qa='signup-name']");

    private final By signupEmail =
            By.cssSelector("[data-qa='signup-email']");

    private final By signupButton =
            By.cssSelector("[data-qa='signup-button']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );
    }

    // Open Login and Signup Page
    public void open() {
        driver.get(BASE_URL + "/login");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        loginEmail
                )
        );
    }

    // Helper for Input Fields
    private void enterText(By locator, String value) {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator
                )
        );

        element.clear();
        element.sendKeys(value);
    }

    // Helper for Button Clicks
    
private void click(By locator) {

    WebElement button = wait.until(
            ExpectedConditions.elementToBeClickable(locator)
    );

    button.click();
}


    // Login Action
    public void login(String email, String password) {
        enterText(loginEmail, email);
        enterText(loginPassword, password);
        click(loginButton);
    }

    // Signup Action
    public void startSignup(String name, String email) {
        enterText(signupName, name);
        enterText(signupEmail, email);
        click(signupButton);
    }

    // Verify Logged In User
    public boolean isLoggedInAs(String name) {
        WebElement label = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        loggedInLabel
                )
        );

        return label.getText().contains(name);
    }

    // Verify Error Message
    public boolean isErrorDisplayed(String message) {
        By errorMessage = By.xpath(
                "//p[contains(.,\"" + message + "\")]"
        );

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        errorMessage
                )
        ).isDisplayed();
    }

public boolean isLoggedIn() {
    return !driver.findElements(
            By.xpath("//a[contains(.,'Logged in as')]")
    ).isEmpty();
}

}