package nl.portfolio.qa.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import nl.portfolio.qa.api.clients.AuthClient;
import nl.portfolio.qa.api.clients.BookingClient;
import nl.portfolio.qa.api.clients.RoomClient;
import nl.portfolio.qa.context.ScenarioContext;
import nl.portfolio.qa.ui.PlaywrightManager;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

public class TestHooks {

    private final ScenarioContext scenarioContext;
    private final PlaywrightManager playwrightManager;
    private final AuthClient authClient;
    private final BookingClient bookingClient;
    private final RoomClient roomClient;

    public TestHooks(
            ScenarioContext scenarioContext,
            PlaywrightManager playwrightManager,
            AuthClient authClient,
            BookingClient bookingClient,
            RoomClient roomClient
    ) {
        this.scenarioContext = scenarioContext;
        this.playwrightManager = playwrightManager;
        this.authClient = authClient;
        this.bookingClient = bookingClient;
        this.roomClient = roomClient;
    }

    @After(order = 20)
    public void captureFailureDiagnostics(Scenario scenario) {
        if (!scenario.isFailed()) {
            return;
        }

        if (scenarioContext.getLastResponseBody() != null && !scenarioContext.getLastResponseBody().isBlank()) {
            Allure.addAttachment(
                    "Last API Response (HTTP " + scenarioContext.getLastStatusCode() + ")",
                    "application/json",
                    scenarioContext.getLastResponseBody()
            );
        }

        if (scenario.getSourceTagNames().contains("@ui") || scenario.getSourceTagNames().contains("@hybrid")) {
            byte[] screenshot = playwrightManager.takeScreenshot();
            if (screenshot.length > 0) {
                Allure.addAttachment("Failure Screenshot", "image/png", new ByteArrayInputStream(screenshot), ".png");
            }
        }
    }

    @After(order = 10)
    public void cleanUpTestData() {
        boolean hasDataToClean = !scenarioContext.getCreatedBookingIds().isEmpty()
                || !scenarioContext.getCreatedRoomIds().isEmpty();

        if (!hasDataToClean) {
            return;
        }

        if (scenarioContext.getAuthToken() == null) {
            authClient.loginAsAdmin();
        }

        for (Integer bookingId : scenarioContext.getCreatedBookingIds()) {
            bookingClient.deleteBooking(bookingId);
        }

        for (Integer roomId : scenarioContext.getCreatedRoomIds()) {
            roomClient.deleteRoom(roomId);
        }
    }

    @After(order = 5)
    public void tearDownBrowser(Scenario scenario) {
        String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9-_]", "_");
        Path tracePath = Paths.get("traces", safeName + ".zip");
        playwrightManager.stopBrowser(scenario.isFailed(), tracePath);
    }
}
