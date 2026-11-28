
package com.swer;

import com.swer.pages.LoginPage;
import com.swer.CsvDataReader.LoginData;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CsvLoginSteps {

    private LoginData data;

    @When("the user logs in using CSV case {string}")
    public void loginUsingCsv(String caseId) {

        data = CsvDataReader.getLoginCase(caseId);

        LoginPage loginPage = new LoginPage(
                DriverFactory.getDriver()
        );

        loginPage.login(
                data.email(),
                data.password()
        );
    }

    @Then("the CSV login outcome should match")
    public void verifyCsvLoginOutcome() {

        if (data == null) {
            throw new IllegalStateException(
                    "CSV test data was not loaded."
            );
        }

        LoginPage loginPage = new LoginPage(
                DriverFactory.getDriver()
        );

        switch (data.expectedStatus().toLowerCase()) {

            case "success":
                assertTrue(
                        loginPage.isLoggedInAs(
                                data.expectedMessage()
                        ),
                        "Expected successful login for case: "
                                + data.caseId()
                );
                break;

            case "error":
                assertTrue(
                        loginPage.isErrorDisplayed(
                                data.expectedMessage()
                        ),
                        "Expected login error for case: "
                                + data.caseId()
                );
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown expectedStatus: "
                                + data.expectedStatus()
                );
        }
    }
}
