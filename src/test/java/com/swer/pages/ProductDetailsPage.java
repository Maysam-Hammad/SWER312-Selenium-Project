package com.swer.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Operations on an individual product details page. */
public class ProductDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By quantityField = By.id("quantity");
    private final By addToCartButton = By.cssSelector("button.cart");
    private final By cartModal = By.id("cartModal");

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(quantityField));
        input.clear();
        input.sendKeys(String.valueOf(quantity));
    }

    public void addToCart() {
        WebElement button = wait.until(ExpectedConditions.presenceOfElementLocated(addToCartButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartModal));
    }}