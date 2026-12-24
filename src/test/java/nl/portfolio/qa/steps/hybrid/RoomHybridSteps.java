package nl.portfolio.qa.steps.hybrid;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nl.portfolio.qa.api.clients.ApiResult;
import nl.portfolio.qa.api.clients.AuthClient;
import nl.portfolio.qa.api.clients.MessageClient;
import nl.portfolio.qa.api.clients.RoomClient;
import nl.portfolio.qa.api.models.Message;
import nl.portfolio.qa.api.models.Room;
import nl.portfolio.qa.context.ScenarioContext;
import nl.portfolio.qa.ui.pages.AdminLoginPage;
import nl.portfolio.qa.ui.pages.AdminRoomsPage;
import nl.portfolio.qa.utils.AssertionAudit;

import static org.assertj.core.api.Assertions.assertThat;

public class RoomHybridSteps {

    private final AuthClient authClient;
    private final RoomClient roomClient;
    private final AdminLoginPage adminLoginPage;
    private final AdminRoomsPage adminRoomsPage;
    private final MessageClient messageClient;
    private final ScenarioContext scenarioContext;

    public RoomHybridSteps(
            AuthClient authClient,
            RoomClient roomClient,
            AdminLoginPage adminLoginPage,
            AdminRoomsPage adminRoomsPage,
            MessageClient messageClient,
            ScenarioContext scenarioContext
    ) {
        this.authClient = authClient;
        this.roomClient = roomClient;
        this.adminLoginPage = adminLoginPage;
        this.adminRoomsPage = adminRoomsPage;
        this.messageClient = messageClient;
        this.scenarioContext = scenarioContext;
    }

    @Given("a test room named {string} with price {int} is created via the REST API")
    public void testRoomCreatedViaApi(String roomName, int price) {
        authClient.loginAsAdmin();
        ApiResult<Room> result = roomClient.createRoom(Room.createDefault(roomName, price));
        assertThat(result.statusCode()).isIn(200, 201);
    }

    @Given("a test room named {string} with type {string} and price {int} is created via the REST API")
    public void testRoomWithTypeAndPriceCreatedViaApi(String roomName, String roomType, int price) {
        authClient.loginAsAdmin();
        Room customRoom = new Room(
                null,
                roomName,
                roomType,
                true,
                "/images/room2.jpg",
                "Automated hybrid test suite room",
                java.util.List.of("WiFi", "TV", "Safe"),
                price
        );
        ApiResult<Room> result = roomClient.createRoom(customRoom);
        AssertionAudit.assertInWithAudit("Create Custom Room HTTP Status", java.util.List.of(200, 201), result.statusCode());
    }

    @When("the admin logs into the back-office web portal")
    public void adminLogsIntoPortal() {
        adminLoginPage.open();
        adminLoginPage.loginAsAdmin();
    }

    @When("that test room is deleted via the REST API")
    public void deleteActiveHybridRoomViaApi() {
        int roomIdToDelete = scenarioContext.getCreatedRoomIds().getLast();
        ApiResult<Void> deleteResult = roomClient.deleteRoom(roomIdToDelete);
        AssertionAudit.assertInWithAudit("Delete Room HTTP Status", java.util.List.of(200, 202, 204), deleteResult.statusCode());
        scenarioContext.getCreatedRoomIds().clear();
    }

    @When("the admin refreshes the back-office rooms overview")
    public void adminRefreshesRoomsOverview() {
        adminRoomsPage.refreshRoomsView();
    }

    @Then("room {string} should be listed in the Admin rooms overview")
    public void roomListedInAdminOverview(String roomName) {
        AssertionAudit.assertElementVisibleWithAudit(
                "Admin Room Listing Row",
                "Room row containing '" + roomName + "'",
                adminRoomsPage.getRoomRowByName(roomName)
        );
    }

    @Then("room {string} should no longer be listed in the Admin rooms overview")
    public void roomNoLongerListedInAdminOverview(String roomName) {
        AssertionAudit.assertElementHiddenWithAudit(
                "Deleted Room Hidden in Admin UI",
                "Room row '" + roomName + "' removed from DOM",
                adminRoomsPage.getRoomRowByName(roomName)
        );
    }

    @Then("the admin messages API should contain an inquiry from {string} with subject {string}")
    public void messagesApiContainsInquiry(String expectedSender, String expectedSubject) {
        authClient.loginAsAdmin();
        Message matched = messageClient.findMessageBySubject(expectedSubject);
        AssertionAudit.assertNotBlankWithAudit("Matched Message Subject", matched != null ? matched.subject() : null);
        if (matched == null) {
            return;
        }
        AssertionAudit.assertEqualsWithAudit("Inquiry Sender Name", expectedSender, matched.name());
        if (matched.messageid() != null) {
            messageClient.deleteMessage(matched.messageid());
        }
    }
}
