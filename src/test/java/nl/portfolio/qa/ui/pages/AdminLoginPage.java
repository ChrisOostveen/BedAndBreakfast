package nl.portfolio.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import nl.portfolio.qa.config.ConfigReader;
import nl.portfolio.qa.ui.PlaywrightManager;

public class AdminLoginPage extends BasePage {

    public AdminLoginPage(PlaywrightManager playwrightManager) {
        super(playwrightManager);
    }

    public void open() {
        navigateTo("/admin");
    }

    public void loginAsAdmin() {
        fillField(page.getByPlaceholder("Enter username"), "Username [placeholder='Enter username']", ConfigReader.get("admin.username"));
        fillField(page.getByPlaceholder("Password"), "Password [placeholder='Password']", ConfigReader.get("admin.password"));
        clickElement(
                page.getByRole(AriaRole.BUTTON, new com.microsoft.playwright.Page.GetByRoleOptions().setName("Login")),
                "Button 'Login'"
        );
        flushActionLogToAllure("Admin Login");
    }

    public void loginWithCredentials(String username, String password) {
        fillField(page.getByPlaceholder("Enter username"), "Username [placeholder='Enter username']", username);
        fillField(page.getByPlaceholder("Password"), "Password [placeholder='Password']", password);
        clickElement(
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")),
                "Button 'Login'"
        );
        flushActionLogToAllure("Admin Login Attempt");
    }

    public Locator getLoginButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
    }
}
