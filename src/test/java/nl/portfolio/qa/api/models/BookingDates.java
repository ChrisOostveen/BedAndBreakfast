package nl.portfolio.qa.api.models;

import java.time.LocalDate;

public record BookingDates(LocalDate checkin, LocalDate checkout) {
}
