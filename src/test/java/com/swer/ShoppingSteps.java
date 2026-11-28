
package com.swer;

import com.swer.pages.CartPage;
import com.swer.pages.HomePage;
import com.swer.pages.LoginPage;
import com.swer.pages.ProductsPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShoppingSteps {

    private String firstProductName;
    private String searchKeyword;

    private HomePage homePage() {
        return new HomePage(
                DriverFactory.getDriver()
        );
    }

    private LoginPage loginPage() {
        return new LoginPage(
                DriverFactory.getDriver()
        );
    }

    private ProductsPage productsPage() {
        return new ProductsPage(
                DriverFactory.getDriver()
        );
    }

    private CartPage cartPage() {
        return new CartPage(
                DriverFactory.getDriver()
        );
    }

    @Given("the user is on the home page")
    public void theUserIsOnTheHomePage() {

        homePage().open();
        Hooks.cleanPage();

        assertTrue(
                homePage().isOpened(),
                "Automation Exercise homepage did not open"
        );
    }

    @Given("the user opens the login page")
    public void theUserOpensTheLoginPage() {

        loginPage().open();
        Hooks.cleanPage();
    }

    @Given("the user opens the products page")
    public void theUserOpensTheProductsPage() {

        productsPage().open();
        Hooks.cleanPage();
    }

    @When("the user logs in with email {string} and password {string}")
    public void theUserLogsIn(
            String email,
            String password
    ) {

        loginPage().login(
                TestConfig.resolve(email),
                TestConfig.resolve(password)
        );
    }

    @When("the user searches for {string}")
    public void theUserSearchesFor(String keyword) {

        searchKeyword = keyword;
        productsPage().searchProduct(keyword);
    }

    @When("the user adds the first product to the cart")
    public void theUserAddsTheFirstProductToTheCart() {

        firstProductName =
                productsPage().addFirstProductToCart();
    }

    @When("the user starts signing up with name {string} and email {string}")
    public void theUserStartsSigningUp(
            String name,
            String email
    ) {

        loginPage().startSignup(
                TestConfig.resolve(name),
                TestConfig.resolve(email)
        );
    }

    @Then("the user should be logged in as {string}")
    public void theUserShouldBeLoggedInAs(String name) {

        String expectedName = TestConfig.resolve(name);

        assertTrue(
                loginPage().isLoggedInAs(expectedName),
                "Expected login as " + expectedName
        );
    }

    @Then("an error message {string} should be displayed")
    public void anErrorMessageShouldBeDisplayed(
            String message
    ) {

        assertTrue(
                loginPage().isErrorDisplayed(message),
                "Expected error message: " + message
        );
    }

    @Then("the search results should include products")
    public void theSearchResultsShouldIncludeProducts() {

        assertTrue(
                searchKeyword != null
                        && productsPage().resultsMatch(
                                searchKeyword
                        ),
                "Search results do not match keyword: "
                        + searchKeyword
        );
    }

    @Then("the product should appear in the cart")
    public void theProductShouldAppearInTheCart() {

        assertTrue(
                firstProductName != null,
                "No product was selected"
        );

        cartPage().openFromProductModal();

        assertTrue(
                cartPage().containsProduct(firstProductName),
                firstProductName
                        + " was not found in the cart"
        );
    }
}
