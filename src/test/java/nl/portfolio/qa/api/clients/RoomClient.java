package nl.portfolio.qa.api.clients;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nl.portfolio.qa.api.models.Room;
import nl.portfolio.qa.context.ScenarioContext;

import java.util.List;

public class RoomClient extends BaseApiClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RoomsListResponse(List<Room> rooms) {
    }

    public RoomClient(ScenarioContext scenarioContext) {
        super(scenarioContext);
    }

    public ApiResult<Room> createRoom(Room roomRequest) {
        ApiResult<Room> result = postWithAuth("/api/room", roomRequest, Room.class);

        if (result.statusCode() >= 200 && result.statusCode() < 300) {
            Room created = result.body();
            if (created == null || created.roomid() == null) {
                created = findRoomByName(roomRequest.roomName());
            }
            if (created != null && created.roomid() != null) {
                scenarioContext.trackRoomForCleanup(created.roomid());
                return new ApiResult<>(result.statusCode(), result.rawBody(), created);
            }
        }
        return result;
    }

    public Room findRoomByName(String roomName) {
        ApiResult<RoomsListResponse> listResult = get("/api/room", RoomsListResponse.class);
        if (listResult.body() == null || listResult.body().rooms() == null) {
            return null;
        }
        return listResult.body().rooms().stream()
                .filter(r -> roomName.equals(r.roomName()))
                .findFirst()
                .orElse(null);
    }

    public ApiResult<Room> getRoom(int roomId) {
        return get("/api/room/" + roomId, Room.class);
    }

    public ApiResult<Void> deleteRoom(int roomId) {
        return deleteWithAuth("/api/room/" + roomId);
    }
}
