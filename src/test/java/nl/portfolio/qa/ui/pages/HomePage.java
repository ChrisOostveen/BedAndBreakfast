package nl.portfolio.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import nl.portfolio.qa.ui.PlaywrightManager;

public class HomePage extends BasePage {

    public HomePage(PlaywrightManager playwrightManager) {
        super(playwrightManager);
    }

    public void open() {
        navigateTo("/");
        flushActionLogToAllure("Open Home Page");
    }

    public void submitContactInquiry(String name, String email, String phone, String subject, String message) {
        fillField(page.getByTestId("ContactName"), "Contact Name [ContactName]", name);
        fillField(page.getByTestId("ContactEmail"), "Contact Email [ContactEmail]", email);
        fillField(page.getByTestId("ContactPhone"), "Contact Phone [ContactPhone]", phone);
        fillField(page.getByTestId("ContactSubject"), "Contact Subject [ContactSubject]", subject);
        fillField(page.getByTestId("ContactDescription"), "Contact Message [ContactDescription]", message);
        clickElement(
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")),
                "Button 'Submit'"
        );
        flushActionLogToAllure("Submit Contact Inquiry");
    }

    public Locator getContactConfirmationHeading(String guestName) {
        return page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Thanks for getting in touch " + guestName)
        );
    }

    public void submitEmptyContactInquiry() {
        clickElement(
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")),
                "Button 'Submit' (empty form)"
        );
        flushActionLogToAllure("Submit Empty Contact Inquiry");
    }

    public Locator getContactValidationAlert() {
        return page.locator(".alert.alert-danger").first();
    }

    public Locator getRoomCardByTypeAndPrice(String roomType, int price) {
        return page.locator("div")
                .filter(new Locator.FilterOptions().setHasText(roomType))
                .filter(new Locator.FilterOptions().setHasText(String.valueOf(price)))
                .filter(new Locator.FilterOptions().setHas(page.getByText("Book now")))
                .last();
    }
}
