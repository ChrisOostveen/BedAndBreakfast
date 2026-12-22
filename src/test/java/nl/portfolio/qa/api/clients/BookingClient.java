package nl.portfolio.qa.api.clients;

import nl.portfolio.qa.api.models.BookingRequest;
import nl.portfolio.qa.api.models.BookingResponse;
import nl.portfolio.qa.context.ScenarioContext;

public class BookingClient extends BaseApiClient {

    public BookingClient(ScenarioContext scenarioContext) {
        super(scenarioContext);
    }

    public ApiResult<BookingResponse> createBooking(BookingRequest request) {
        ApiResult<BookingResponse> result = post("/api/booking", request, BookingResponse.class);
        if (result.body() != null && result.body().bookingid() != null) {
            scenarioContext.trackBookingForCleanup(result.body().bookingid());
        }
        return result;
    }

    public ApiResult<BookingResponse> getBooking(int bookingId) {
        return getWithAuth("/api/booking/" + bookingId, BookingResponse.class);
    }

    public ApiResult<Void> deleteBooking(int bookingId) {
        return deleteWithAuth("/api/booking/" + bookingId);
    }
}
