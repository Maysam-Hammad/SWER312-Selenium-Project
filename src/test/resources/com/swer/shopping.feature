
@shopping
Feature: Online Shopping - Account and Cart on Automation Exercise

  Background:
    Given the user is on the home page

  @login @positive
  Scenario: Login with valid credentials
    Given the user opens the login page
    When the user logs in with email "${TEST_EMAIL}" and password "${TEST_PASSWORD}"
    Then the user should be logged in as "${TEST_USERNAME}"

  @login @negative
  Scenario: Login with a wrong password
    Given the user opens the login page
    When the user logs in with email "${TEST_EMAIL}" and password "WrongPass999"
    Then an error message "Your email or password is incorrect!" should be displayed

  @search @positive
  Scenario: Search for a product
    Given the user opens the products page
    When the user searches for "Tshirt"
    Then the search results should include products

  @add-to-cart @positive
  Scenario: Add a product to the cart
    Given the user opens the products page
    When the user adds the first product to the cart
    Then the product should appear in the cart

  @signup @negative
  Scenario: Signup with an already registered email
    Given the user opens the login page
    When the user starts signing up with name "${TEST_USERNAME}" and email "${TEST_EMAIL}"
    Then an error message "Email Address already exist!" should be displayed
