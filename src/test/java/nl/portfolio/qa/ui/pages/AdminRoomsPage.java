package nl.portfolio.qa.ui.pages;

import com.microsoft.playwright.Locator;
import nl.portfolio.qa.ui.PlaywrightManager;

public class AdminRoomsPage extends BasePage {

    public AdminRoomsPage(PlaywrightManager playwrightManager) {
        super(playwrightManager);
    }

    public Locator getRoomRowByName(String roomName) {
        return page.locator("[data-testid='roomlisting']").filter(
                new Locator.FilterOptions().setHasText(roomName)
        );
    }

    public void refreshRoomsView() {
        page.reload();
        recordAction("RELOAD", "/admin", page.url());
        flushActionLogToAllure("Reload Admin Rooms View");
    }
}
