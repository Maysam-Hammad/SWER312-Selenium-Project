package com.swer.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shopping cart navigation, cleaning, and observable values. */
public class CartPage {

    private static final String CART_URL = "https://automationexercise.com/view_cart";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cartLink = By.cssSelector(".navbar-nav a[href='/view_cart']");
    private final By deleteButtons = By.cssSelector("a.cart_quantity_delete");
    private final By cartTable = By.id("cart_info_table");
    private final By emptyCart = By.id("empty_cart");
    private final By cartRows = By.cssSelector("#cart_info_table tbody tr");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    private By productRow(String productName) {
        return By.xpath("//table[@id='cart_info_table']//tr[td[contains(@class,'cart_description')]"
                + "//a[normalize-space()='" + productName + "']]");
    }

    private WebElement visibleProductRow(String productName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productRow(productName)));
    }

    private int parseAmount(String text) {
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    /** Navigate from the current page through the cart link. */
    public void open() {
        jsClick(wait.until(ExpectedConditions.presenceOfElementLocated(cartLink)));
        wait.until(ExpectedConditions.urlContains("/view_cart"));
    }

    /** Reset persisted cart contents before each scenario. */
    
public void clear() {

    WebDriverWait cartWait = new WebDriverWait(
            driver, Duration.ofSeconds(20)
    );

    for (int attempt = 1; attempt <= 3; attempt++) {

        driver.get(CART_URL);

        cartWait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(cartTable),
                ExpectedConditions.visibilityOfElementLocated(emptyCart)
        ));

        List<WebElement> deletes =
                driver.findElements(deleteButtons);

        while (!deletes.isEmpty()) {

            WebElement first = deletes.get(0);
            jsClick(first);

            cartWait.until(
                    ExpectedConditions.stalenessOf(first)
            );

            deletes = driver.findElements(deleteButtons);
        }

        driver.navigate().refresh();

        try {
            cartWait.until(
                    ExpectedConditions.visibilityOfElementLocated(emptyCart)
            );

            if (!driver.findElements(cartRows).isEmpty()
                    || !driver.findElements(deleteButtons).isEmpty()) {

                throw new AssertionError(
                        "Cart still contains products after cleanup"
                );
            }

            System.out.println(
                    "Cart cleared successfully"
            );
            return;

        } catch (org.openqa.selenium.TimeoutException e) {

            System.out.println(
                    "Cart empty-state verification attempt "
                            + attempt + " failed"
            );

            if (attempt == 3) {
                throw new AssertionError(
                        "Unable to verify an empty cart "
                                + "after three attempts",
                        e
                );
            }
        }
    }
}

    public void removeProduct(String productName) {
        WebElement row = visibleProductRow(productName);
        jsClick(row.findElement(By.cssSelector("a.cart_quantity_delete")));
        wait.until(ExpectedConditions.stalenessOf(row));
    }

    public boolean containsProduct(String productName) {
        return visibleProductRow(productName).isDisplayed();
    }

    public int getProductCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartTable));
        return driver.findElements(cartRows).size();
    }

    public boolean isEmpty() {
        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(emptyCart));
        return message.getText().contains("Cart is empty");
    }

    public int getQuantity(String productName) {
        WebElement cell = visibleProductRow(productName)
                .findElement(By.cssSelector("td.cart_quantity button"));
        return parseAmount(cell.getText());
    }

    public int getPrice(String productName) {
        WebElement cell = visibleProductRow(productName)
                .findElement(By.cssSelector("td.cart_price p"));
        return parseAmount(cell.getText());
    }

    public int getTotal(String productName) {
        WebElement cell = visibleProductRow(productName)
                .findElement(By.cssSelector("td.cart_total p.cart_total_price"));
        return parseAmount(cell.getText());
    }

public void openFromProductModal() {

    By viewCartButton = By.cssSelector(
            "#cartModal a[href='/view_cart']"
    );

    WebElement button = wait.until(
            ExpectedConditions.elementToBeClickable(
                    viewCartButton
            )
    );

    ((JavascriptExecutor) driver).executeScript(
            "arguments[0].click();",
            button
    );

    wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                    By.id("cart_info_table")
            )
    );
}

}
