package nl.portfolio.qa.api.clients;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import nl.portfolio.qa.api.models.Message;
import nl.portfolio.qa.context.ScenarioContext;

import java.util.List;

public class MessageClient extends BaseApiClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record MessagesListResponse(List<Message> messages) {
    }

    public MessageClient(ScenarioContext scenarioContext) {
        super(scenarioContext);
    }

    public Message findMessageBySubject(String subject) {
        ApiResult<MessagesListResponse> result = getWithAuth("/api/message", MessagesListResponse.class);
        if (result.body() == null || result.body().messages() == null) {
            return null;
        }
        return result.body().messages().stream()
                .filter(m -> subject.equals(m.subject()))
                .findFirst()
                .orElse(null);
    }

    public void deleteMessage(int messageId) {
        deleteWithAuth("/api/message/" + messageId);
    }
}
