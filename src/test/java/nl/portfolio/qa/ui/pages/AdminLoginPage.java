package nl.portfolio.qa.ui.pages;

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
        page.getByPlaceholder("Enter username").fill(ConfigReader.get("admin.username"));
        page.getByPlaceholder("Password").fill(ConfigReader.get("admin.password"));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }
}
