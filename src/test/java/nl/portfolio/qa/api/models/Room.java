package nl.portfolio.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Room(
        Integer      roomid,
        String       roomName,
        String       type,
        boolean      accessible,
        String       image,
        String       description,
        List<String> features,
        int          roomPrice
) {
    public static Room createDefault(String roomName, int price) {
        return new Room(
                null,
                roomName,
                "Double",
                true,
                "/images/room2.jpg",
                "Automated test room created via RestClient",
                List.of("WiFi", "TV", "Safe"),
                price
        );
    }
}
