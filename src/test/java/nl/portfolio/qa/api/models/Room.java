package nl.portfolio.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Room(
        Integer      roomid,
        String       roomname,
        String       type,
        boolean      accessible,
        String       image,
        String       description,
        List<String> features,
        int          roomprice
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
