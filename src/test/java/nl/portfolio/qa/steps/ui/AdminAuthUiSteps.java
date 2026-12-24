package nl.portfolio.qa.steps.ui;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nl.portfolio.qa.ui.pages.AdminLoginPage;
import nl.portfolio.qa.utils.AssertionAudit;

public class AdminAuthUiSteps {

    private final AdminLoginPage adminLoginPage;

    public AdminAuthUiSteps(AdminLoginPage adminLoginPage) {
        this.adminLoginPage = adminLoginPage;
    }

    @Given("an admin opens the back-office login page")
    public void adminOpensLoginPage() {
        adminLoginPage.open();
    }

    @When("the admin attempts to log in with username {string} and password {string}")
    public void adminAttemptsInvalidLogin(String username, String password) {
        adminLoginPage.loginWithCredentials(username, password);
    }

    @Then("access to the back-office portal should be denied")
    public void accessToPortalDenied() {
        AssertionAudit.assertElementVisibleWithAudit(
                "Login Button Remains Visible After Invalid Login",
                "Button 'Login' still displayed",
                adminLoginPage.getLoginButton()
        );
    }
}
