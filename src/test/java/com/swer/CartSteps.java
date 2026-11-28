
package com.swer;

import com.swer.pages.CartPage;
import com.swer.pages.HomePage;
import com.swer.pages.LoginPage;
import com.swer.pages.ProductDetailsPage;
import com.swer.pages.ProductsPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import org.openqa.selenium.WebDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartSteps {

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private HomePage homePage() {
        return new HomePage(driver());
    }

    private LoginPage loginPage() {
        return new LoginPage(driver());
    }

    private ProductsPage productsPage() {
        return new ProductsPage(driver());
    }

    private ProductDetailsPage productDetailsPage() {
        return new ProductDetailsPage(driver());
    }

    private CartPage cartPage() {
        return new CartPage(driver());
    }

    private void announce(String message) {
        System.out.println(">> " + message);
    }

    @Given("the user is on the Automation Exercise website")
    public void theUserIsOnTheWebsite() {

        homePage().open();
        Hooks.cleanPage();

        announce(
                "Opening the Automation Exercise website"
        );

        assertTrue(
                homePage().isOpened(),
                "Unexpected homepage title"
        );
    }

    @Given("the user is logged in with email {string} and password {string}")
    public void theUserIsLoggedIn(
            String email,
            String password
    ) {

        if (loginPage().isLoggedIn()) {
            announce("Already logged in");
            return;
        }

        announce(
                "Logging in with configured test account"
        );

        loginPage().open();
        Hooks.cleanPage();

        loginPage().login(
                TestConfig.resolve(email),
                TestConfig.resolve(password)
        );

        String expectedName =
                TestConfig.resolve("${TEST_USERNAME}");

        assertTrue(
                loginPage().isLoggedInAs(expectedName),
                "Expected login as " + expectedName
        );
    }

    @Given("the user's cart is cleared")
    public void theUsersCartIsCleared() {

        announce("Clearing existing cart items");

        cartPage().clear();
        Hooks.cleanPage();
    }

    @Given("the user has added {string} to the cart")
    public void theUserHasAddedToTheCart(
            String product
    ) {
        addProductFromListing(product);
    }

    private void addProductFromListing(
            String product
    ) {

        productsPage().open();
        Hooks.cleanPage();

        announce("Adding " + product + " to cart");

        productsPage().addProductToCart(product);
    }

    @When("the user adds {string} to the cart")
    public void theUserAddsToTheCart(
            String product
    ) {
        addProductFromListing(product);
    }

    @When("the user adds {string} from the search results to the cart")
    public void theUserAddsFromSearchResults(
            String product
    ) {

        productsPage().addProductToCart(product);
    }

    @When("the user opens the cart")
    public void theUserOpensTheCart() {

        announce("Opening the cart");

        cartPage().open();
        Hooks.cleanPage();
    }

    @When("the user removes {string} from the cart")
    public void theUserRemovesFromTheCart(
            String product
    ) {

        cartPage().removeProduct(product);
    }

    @When("the user opens the details of {string}")
    public void theUserOpensTheDetailsOf(
            String product
    ) {

        productsPage().open();
        Hooks.cleanPage();

        productsPage().openProductDetails(product);

        Hooks.cleanPage();
    }

    @When("the user sets the quantity to {int}")
    public void theUserSetsTheQuantityTo(
            int quantity
    ) {

        productDetailsPage().setQuantity(quantity);
    }

    @When("the user adds the product to the cart")
    public void theUserAddsTheProductToTheCart() {

        productDetailsPage().addToCart();
    }

    @Then("{string} should be displayed in the cart")
    public void shouldBeDisplayedInTheCart(
            String product
    ) {

        assertTrue(
                cartPage().containsProduct(product),
                product + " was not found in the cart"
        );
    }

    @Then("the cart should contain {int} products")
    public void theCartShouldContainProducts(
            int expected
    ) {

        assertEquals(
                expected,
                cartPage().getProductCount(),
                "Unexpected number of products"
        );
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {

        assertTrue(
                cartPage().isEmpty(),
                "Expected an empty cart"
        );
    }

    @Then("the quantity of {string} should be {int}")
    public void theQuantityOfShouldBe(
            String product,
            int expected
    ) {

        assertEquals(
                expected,
                cartPage().getQuantity(product),
                "Wrong quantity for " + product
        );
    }

    @Then("the price of {string} should be Rs. {int}")
    public void thePriceOfShouldBe(
            String product,
            int expected
    ) {

        assertEquals(
                expected,
                cartPage().getPrice(product),
                "Wrong price for " + product
        );
    }

    @Then("the total of {string} should be Rs. {int}")
    public void theTotalOfShouldBe(
            String product,
            int expected
    ) {

        assertEquals(
                expected,
                cartPage().getTotal(product),
                "Wrong total for " + product
        );
    }
}
