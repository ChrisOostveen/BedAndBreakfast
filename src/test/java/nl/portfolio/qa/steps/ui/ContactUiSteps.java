package nl.portfolio.qa.steps.ui;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nl.portfolio.qa.ui.pages.HomePage;
import nl.portfolio.qa.utils.AssertionAudit;

public class ContactUiSteps {

    private final HomePage homePage;

    public ContactUiSteps(HomePage homePage) {
        this.homePage = homePage;
    }

    @Given("a guest opens the Shady Meadows home page")
    public void guestOpensHomePage() {
        homePage.open();
    }

    @When("the guest submits a contact inquiry from {string} with subject {string}")
    public void guestSubmitsContactInquiry(String guestName, String subject) {
        homePage.submitContactInquiry(
                guestName,
                "willem.bakker@example.nl",
                "06123456789",
                subject,
                "Hello, could you confirm availability for two adults next month?"
        );
    }

    @When("the guest submits the contact form without filling in any fields")
    public void guestSubmitsEmptyContactForm() {
        homePage.submitEmptyContactInquiry();
    }

    @Then("a confirmation message thanking {string} should be displayed")
    public void confirmationMessageDisplayed(String guestName) {
        AssertionAudit.assertElementVisibleWithAudit(
                "Contact Confirmation Heading",
                "Thanks for getting in touch " + guestName,
                homePage.getContactConfirmationHeading(guestName)
        );
    }

    @Then("validation error messages should be displayed on the contact form")
    public void validationErrorsDisplayedOnContactForm() {
        AssertionAudit.assertElementVisibleWithAudit(
                "Contact Form Validation Alert",
                "Validation error messages visible",
                homePage.getContactValidationAlert()
        );
    }

    @Then("a {string} room priced at {int} should be visible to guests")
    public void roomWithTypeAndPriceVisibleToGuests(String roomType, int price) {
        AssertionAudit.assertElementVisibleWithAudit(
                "Guest Storefront Room Card",
                roomType + " room priced at " + price,
                homePage.getRoomCardByTypeAndPrice(roomType, price)
        );
    }
}
