
@csv @data-driven
Feature: Data-Driven Login Testing

  As a tester
  I want to load login test data from a CSV file
  So that I can validate different login outcomes

  Scenario Outline: Login using external CSV data
    Given the user opens the login page
    When the user logs in using CSV case "<caseId>"
    Then the CSV login outcome should match

    Examples:
      | caseId  |
      | invalid |
      | valid   |
