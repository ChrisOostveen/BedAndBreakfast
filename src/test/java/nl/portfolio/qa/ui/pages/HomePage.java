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
    }

    public void submitContactInquiry(String name, String email, String phone, String subject, String message) {
        page.getByTestId("ContactName").fill(name);
        page.getByTestId("ContactEmail").fill(email);
        page.getByTestId("ContactPhone").fill(phone);
        page.getByTestId("ContactSubject").fill(subject);
        page.getByTestId("ContactDescription").fill(message);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
    }

    public Locator getContactConfirmationHeading(String guestName) {
        return page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Thanks for getting in touch " + guestName));
    }
}
