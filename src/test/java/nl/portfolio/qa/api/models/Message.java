package nl.portfolio.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Message(
        Integer messageid,
        String name,
        String email,
        String phone,
        String subject,
        String description
) {
}
