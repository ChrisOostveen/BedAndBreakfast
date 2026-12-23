package nl.portfolio.qa.ui.pages;

import com.microsoft.playwright.Page;
import nl.portfolio.qa.ui.PlaywrightManager;

public abstract class BasePage {

    protected final Page page;

    protected BasePage(PlaywrightManager playwrightManager) {
        this.page = playwrightManager.getPage();
    }

    protected void navigateTo(String relativePath) {
        page.navigate(relativePath);
    }
}
