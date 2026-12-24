package nl.portfolio.qa.steps.api;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nl.portfolio.qa.api.clients.ApiResult;
import nl.portfolio.qa.api.clients.AuthClient;
import nl.portfolio.qa.api.clients.BookingClient;
import nl.portfolio.qa.api.clients.RoomClient;
import nl.portfolio.qa.api.models.BookingDates;
import nl.portfolio.qa.api.models.BookingRequest;
import nl.portfolio.qa.api.models.Room;
import nl.portfolio.qa.context.ScenarioContext;
import nl.portfolio.qa.utils.AssertionAudit;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

public class BookingApiSteps {

    private final ScenarioContext scenarioContext;
    private final AuthClient authClient;
    private final RoomClient roomClient;
    private final BookingClient bookingClient;

    private int activeRoomId;
    private LocalDate existingCheckIn;
    private LocalDate existingCheckOut;

    public BookingApiSteps(
            ScenarioContext scenarioContext,
            AuthClient authClient,
            RoomClient roomClient,
            BookingClient bookingClient
    ) {
        this.scenarioContext = scenarioContext;
        this.authClient = authClient;
        this.roomClient = roomClient;
        this.bookingClient = bookingClient;
    }

    @Given("an authenticated admin has created a test room")
    public void authenticatedAdminCreatesTestRoom() {
        authClient.loginAsAdmin();
        String uniqueRoomNumber = String.valueOf(ThreadLocalRandom.current().nextInt(500, 999));
        ApiResult<Room> roomResult = roomClient.createRoom(Room.createDefault(uniqueRoomNumber, 150));

        assertThat(roomResult.statusCode())
                .as("Create room failed. Response body: %s", roomResult.rawBody())
                .isIn(200, 201);
        assertThat(roomResult.body()).isNotNull();
        this.activeRoomId = roomResult.body().roomid();
        AssertionAudit.assertInWithAudit("Create Room HTTP Status", java.util.List.of(200, 201), roomResult.statusCode());
    }

    @Given("a booking exists for that room from {int} days from now for {int} nights")
    public void bookingExistsForRoom(int daysFromNow, int nights) {
        this.existingCheckIn = LocalDate.now().plusDays(daysFromNow);
        this.existingCheckOut = existingCheckIn.plusDays(nights);

        BookingRequest request = new BookingRequest(
                activeRoomId,
                "Jan",
                "de Vries",
                true,
                new BookingDates(existingCheckIn, existingCheckOut),
                "jan.devries@example.nl",
                "06123456789"
        );

        var bookingResult = bookingClient.createBooking(request);
        assertThat(bookingResult.statusCode()).isIn(200, 201);
        AssertionAudit.assertInWithAudit("Create Room HTTP Status", java.util.List.of(200, 201), bookingResult.statusCode());
    }

    @When("the admin logs in via API with valid credentials")
    public void adminLogsInWithValidCredentials() {
        authClient.loginAsAdmin();
    }

    @When("a guest attempts to book the same room for overlapping dates")
    public void guestAttemptsOverlappingBooking() {
        BookingRequest overlappingRequest = new BookingRequest(
                activeRoomId,
                "Sanne",
                "Bakker",
                false,
                new BookingDates(existingCheckIn.plusDays(1), existingCheckOut.plusDays(1)),
                "sanne.bakker@example.nl",
                "06987654321"
        );

        bookingClient.createBooking(overlappingRequest);
    }

    @When("a guest submits a booking with missing firstname and invalid email")
    public void guestSubmitsInvalidBooking() {
        BookingRequest invalidRequest = new BookingRequest(
                activeRoomId,
                "",
                "de Vries",
                false,
                new BookingDates(LocalDate.now().plusDays(15), LocalDate.now().plusDays(17)),
                "not-an-email",
                "123"
        );
        bookingClient.createBooking(invalidRequest);
    }

    @Then("the API response status code should be {int}")
    public void verifyStatusCode(int expectedStatusCode) {
        AssertionAudit.assertEqualsWithAudit(
                "HTTP Status Code",
                expectedStatusCode,
                scenarioContext.getLastStatusCode()
        );
    }

    @Then("an authentication token should be returned")
    public void verifyAuthTokenReturned() {
        AssertionAudit.assertNotBlankWithAudit(
                "Admin Auth Token",
                scenarioContext.getAuthToken()
        );
    }
}
