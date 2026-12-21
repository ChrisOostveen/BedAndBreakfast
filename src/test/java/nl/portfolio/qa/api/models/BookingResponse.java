package nl.portfolio.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingResponse(
        Integer bookingid,
        int roomid,
        String firstname,
        String lastname,
        boolean depositpaid,
        BookingDates bookingdates
) {
}
