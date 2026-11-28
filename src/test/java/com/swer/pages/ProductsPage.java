
package com.swer.pages;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductsPage {

    private static final String BASE_URL =
            "https://automationexercise.com";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By searchBox =
            By.id("search_product");

    private final By searchButton =
            By.id("submit_search");

    private final By searchHeading =
            By.xpath(
                    "//h2[contains(.,'Searched Products')]"
            );

    private final By productNames =
            By.cssSelector(
                    ".features_items .productinfo p"
            );

    private final By cartModal =
            By.id("cartModal");

    private final By closeModal =
            By.cssSelector(
                    "#cartModal button.close-modal"
            );

    public ProductsPage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(15)
        );
    }

    public void open() {

        driver.get(BASE_URL + "/products");

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(searchBox)
        );
    }

    public void searchProduct(String keyword) {

        WebElement input = wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(searchBox)
        );

        input.clear();
        input.sendKeys(keyword);

        WebElement button = wait.until(
                ExpectedConditions
                        .elementToBeClickable(searchButton)
        );

        button.click();

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(searchHeading)
        );
    }

    public boolean hasSearchResults() {

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(searchHeading)
        );

        return !driver.findElements(productNames)
                .isEmpty();
    }

    
public boolean resultsMatch(String keyword) {

    wait.until(
            ExpectedConditions
                    .visibilityOfElementLocated(searchHeading)
    );

    String expected = keyword
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]", "");

    List<WebElement> names =
            driver.findElements(productNames);

    if (expected.isEmpty() || names.isEmpty()) {
        return false;
    }

    boolean allMatch = true;

    for (WebElement element : names) {

        String actualName = element.getText().trim();

        String normalizedName = actualName
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        boolean matches =
                normalizedName.contains(expected);

        System.out.println(
                "Search result: " + actualName
                        + " | matches: " + matches
        );

        if (!matches) {
            allMatch = false;
        }
    }

    return allMatch;
}


    private WebElement findProductCard(
            String productName
    ) {

        By card = By.xpath(
                "(//div[contains(@class,'product-image-wrapper')]"
                        + "[.//p[normalize-space()='"
                        + productName
                        + "']])[1]"
        );

        try {
            return wait.until(
                    ExpectedConditions
                            .presenceOfElementLocated(card)
            );

        } catch (TimeoutException e) {

            throw new AssertionError(
                    "Product not found: " + productName
                            + " | URL: "
                            + driver.getCurrentUrl(),
                    e
            );
        }
    }

    private void jsClick(WebElement element) {

        ((JavascriptExecutor) driver)
                .executeScript(
                        "arguments[0].click();",
                        element
                );
    }

    public String addFirstProductToCart() {

        String name = wait.until(
                ExpectedConditions
                        .presenceOfElementLocated(productNames)
        ).getAttribute("textContent").trim();

        WebElement addButton = wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                By.cssSelector(
                                        ".product-image-wrapper "
                                                + "a.add-to-cart"
                                )
                        )
        );

        jsClick(addButton);

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(cartModal)
        );

        return name;
    }

    public void addProductToCart(
            String productName
    ) {

        WebElement card =
                findProductCard(productName);

        WebElement addButton = card.findElement(
                By.cssSelector(
                        ".productinfo a.add-to-cart"
                )
        );

        jsClick(addButton);

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(cartModal)
        );

        jsClick(
                wait.until(
                        ExpectedConditions
                                .elementToBeClickable(closeModal)
                )
        );

        wait.until(
                ExpectedConditions
                        .invisibilityOfElementLocated(cartModal)
        );
    }

    
public void openProductDetails(String productName) {

    WebElement card = findProductCard(productName);

    WebElement viewProduct = card.findElement(
            By.cssSelector("a[href*='/product_details/']")
    );

    String detailsUrl = viewProduct.getAttribute("href");

    if (detailsUrl == null
            || !detailsUrl.contains("/product_details/")) {
        throw new AssertionError(
                "Invalid product details URL for: " + productName
        );
    }

    By quantityField = By.id("quantity");

    By productTitle = By.cssSelector(
            ".product-information h2"
    );

    for (int attempt = 1; attempt <= 2; attempt++) {

        driver.get(detailsUrl);

        try {
            wait.until(
                    ExpectedConditions.urlContains(
                            "/product_details/"
                    )
            );

            wait.until(
                    ExpectedConditions
                            .visibilityOfElementLocated(quantityField)
            );

            String actualName = wait.until(
                    ExpectedConditions
                            .visibilityOfElementLocated(productTitle)
            ).getText().trim();

            if (!actualName.equalsIgnoreCase(
                    productName.trim()
            )) {
                throw new AssertionError(
                        "Wrong product details page. Expected: "
                                + productName
                                + ", actual: "
                                + actualName
                );
            }

            System.out.println(
                    "Product details loaded: "
                            + actualName
                            + " | attempt: " + attempt
            );

            return;

        } catch (TimeoutException e) {

            System.out.println(
                    "Product details loading failed"
                            + " | attempt: " + attempt
                            + " | URL: "
                            + driver.getCurrentUrl()
            );

            if (attempt == 2) {
                throw new AssertionError(
                        "Unable to load product details for "
                                + productName,
                        e
                );
            }
        }
    }
}


    private void checkServerAvailability() {

        String pageText = driver.findElement(
                By.tagName("body")
        ).getText();

        if (pageText.contains("under heavy load")
                || pageText.contains("queue full")) {

            throw new IllegalStateException(
                    "Automation Exercise server is overloaded."
            );
        }
    }
}
