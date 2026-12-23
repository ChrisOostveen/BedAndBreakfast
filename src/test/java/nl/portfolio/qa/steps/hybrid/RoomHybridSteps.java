package nl.portfolio.qa.steps.hybrid;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nl.portfolio.qa.api.clients.ApiResult;
import nl.portfolio.qa.api.clients.AuthClient;
import nl.portfolio.qa.api.clients.RoomClient;
import nl.portfolio.qa.api.models.Room;
import nl.portfolio.qa.ui.pages.AdminLoginPage;
import nl.portfolio.qa.ui.pages.AdminRoomsPage;
import nl.portfolio.qa.utils.AssertionAudit;

import static org.assertj.core.api.Assertions.assertThat;

public class RoomHybridSteps {

    private final AuthClient authClient;
    private final RoomClient roomClient;
    private final AdminLoginPage adminLoginPage;
    private final AdminRoomsPage adminRoomsPage;

    public RoomHybridSteps(
            AuthClient authClient,
            RoomClient roomClient,
            AdminLoginPage adminLoginPage,
            AdminRoomsPage adminRoomsPage
    ) {
        this.authClient = authClient;
        this.roomClient = roomClient;
        this.adminLoginPage = adminLoginPage;
        this.adminRoomsPage = adminRoomsPage;
    }

    @Given("a test room named {string} with price {int} is created via the REST API")
    public void testRoomCreatedViaApi(String roomName, int price) {
        authClient.loginAsAdmin();
        ApiResult<Room> result = roomClient.createRoom(Room.createDefault(roomName, price));
        assertThat(result.statusCode()).isIn(200, 201);
    }

    @When("the admin logs into the back-office web portal")
    public void adminLogsIntoPortal() {
        adminLoginPage.open();
        adminLoginPage.loginAsAdmin();
    }

    @Then("room {string} should be listed in the Admin rooms overview")
    public void roomListedInAdminOverview(String roomName) {
        AssertionAudit.assertElementVisibleWithAudit(
                "Admin Room Listing Row",
                "Room row containing '" + roomName + "'",
                adminRoomsPage.getRoomRowByName(roomName)
        );
    }
}
