package nl.portfolio.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import nl.portfolio.qa.ui.PlaywrightManager;

import java.util.ArrayList;
import java.util.List;

public abstract class BasePage {

    protected final Page page;
    private final List<String> stepActionLog = new ArrayList<>();

    protected BasePage(PlaywrightManager playwrightManager) {
        this.page = playwrightManager.getPage();
    }

    protected void navigateTo(String relativePath) {
        page.navigate(relativePath);
        recordAction("NAVIGATE", relativePath, page.url());
    }

    protected void fillField(Locator locator, String fieldLabel, String value) {
        locator.fill(value);
        String actualValue = locator.inputValue();
        String displayValue = fieldLabel.toLowerCase().contains("password") ? "***" : actualValue;
        recordAction("FILL", fieldLabel, "entered='" + displayValue + "'");
    }

    protected void clickElement(Locator locator, String elementLabel) {
        locator.click();
        recordAction("CLICK", elementLabel, "url=" + page.url());
    }

    protected void recordAction(String action, String target, String detail) {
        stepActionLog.add(String.format("%-8s | %-28s | %s", action, target, detail));
    }

    public void flushActionLogToAllure(String stepTitle) {
        if (stepActionLog.isEmpty()) {
            return;
        }
        String transcript = String.join(System.lineSeparator(), stepActionLog);
        Allure.addAttachment("UI Actions: " + stepTitle, "text/plain", transcript);
        stepActionLog.clear();
    }
}
