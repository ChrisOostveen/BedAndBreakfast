package nl.portfolio.qa.api.models;

public record BookingRequest(
        int roomid,
        String firstname,
        String lastname,
        boolean depositpaid,
        BookingDates bookingdates,
        String email,
        String phone
) {
}
