@cart
Feature: Shopping Cart Management
  As an online shopper
  I want to manage products in my cart
  So that I can review my items before checkout

  
Background:
  Given the user is on the Automation Exercise website
  And the user is logged in with email "${TEST_EMAIL}" and password "${TEST_PASSWORD}"
  And the user's cart is cleared


  @smoke
  Scenario: Add one product to cart
    When the user adds "Blue Top" to the cart
    And the user opens the cart
    Then "Blue Top" should be displayed in the cart

  @regression
  Scenario: Add two different products
    When the user adds "Blue Top" to the cart
    And the user adds "Men Tshirt" to the cart
    And the user opens the cart
    Then the cart should contain 2 products
    And "Blue Top" should be displayed in the cart
    And "Men Tshirt" should be displayed in the cart

  @regression
  Scenario: Remove a product from cart
    Given the user has added "Blue Top" to the cart
    When the user opens the cart
    And the user removes "Blue Top" from the cart
    Then the cart should be empty

  @regression
  Scenario Outline: Add product with different quantities
    When the user opens the details of "Blue Top"
    And the user sets the quantity to <quantity>
    And the user adds the product to the cart
    And the user opens the cart
    Then the quantity of "Blue Top" should be <quantity>

    Examples:
      | quantity |
      | 1        |
      | 4        |
      | 10       |

  @pricing
  Scenario Outline: Verify product price and total
    When the user opens the details of "<product>"
    And the user sets the quantity to <quantity>
    And the user adds the product to the cart
    And the user opens the cart
    Then the price of "<product>" should be Rs. <price>
    And the total of "<product>" should be Rs. <total>

    Examples:
      | product    | quantity | price | total |
      | Blue Top   | 1        | 500   | 500   |
      | Blue Top   | 4        | 500   | 2000  |
      | Men Tshirt | 3        | 400   | 1200  |