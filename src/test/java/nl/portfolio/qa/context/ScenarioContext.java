package nl.portfolio.qa.context;

import java.util.ArrayList;
import java.util.List;

public class ScenarioContext {

    private String authToken;
    private int lastStatusCode;
    private String lastResponseBody;
    private final List<Integer> createdBookingIds = new ArrayList<>();
    private final List<Integer> createdRoomIds = new ArrayList<>();

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public int getLastStatusCode() {
        return lastStatusCode;
    }

    public void setLastStatusCode(int lastStatusCode) {
        this.lastStatusCode = lastStatusCode;
    }

    public String getLastResponseBody() {
        return lastResponseBody;
    }

    public void setLastResponseBody(String lastResponseBody) {
        this.lastResponseBody = lastResponseBody;
    }

    public List<Integer> getCreatedBookingIds() {
        return createdBookingIds;
    }

    public void trackBookingForCleanup(int bookingId) {
        createdBookingIds.add(bookingId);
    }

    public List<Integer> getCreatedRoomIds() {
        return createdRoomIds;
    }

    public void trackRoomForCleanup(int roomId) {
        createdRoomIds.add(roomId);
    }
}
