package nl.portfolio.qa.api.clients;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import nl.portfolio.qa.config.ConfigReader;
import nl.portfolio.qa.context.ScenarioContext;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

public abstract class BaseApiClient {

    protected final RestClient restClient;
    protected final ScenarioContext scenarioContext;
    protected final ObjectMapper objectMapper;

    protected BaseApiClient(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        this.restClient = RestClient.builder()
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .baseUrl(ConfigReader.getBaseUrl())
                .defaultHeader("Accept", MediaType.ALL_VALUE)
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, (request, response) -> {
                    // Allow 4xx responses to flow through for negative API assertions
                })
                .build();
    }

    protected <T> ApiResult<T> post(String uri, Object body, Class<T> responseType) {
        byte[] payload = toJson(body).getBytes(StandardCharsets.UTF_8);
        ResponseEntity<String> response = restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(String.class);
        return toApiResult(response, responseType);
    }

    protected <T> ApiResult<T> postWithAuth(String uri, Object body, Class<T> responseType) {
        byte[] payload = toJson(body).getBytes(StandardCharsets.UTF_8);
        ResponseEntity<String> response = restClient.post()
                .uri(uri)
                .header("Cookie", "token=" + scenarioContext.getAuthToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(String.class);
        return toApiResult(response, responseType);
    }

    protected <T> ApiResult<T> get(String uri, Class<T> responseType) {
        ResponseEntity<String> response = restClient.get()
                .uri(uri)
                .retrieve()
                .toEntity(String.class);
        return toApiResult(response, responseType);
    }

    protected <T> ApiResult<T> getWithAuth(String uri, Class<T> responseType) {
        ResponseEntity<String> response = restClient.get()
                .uri(uri)
                .header("Cookie", "token=" + scenarioContext.getAuthToken())
                .retrieve()
                .toEntity(String.class);
        return toApiResult(response, responseType);
    }

    protected ApiResult<Void> deleteWithAuth(String uri) {
        ResponseEntity<String> response = restClient.delete()
                .uri(uri)
                .header("Cookie", "token=" + scenarioContext.getAuthToken())
                .retrieve()
                .toEntity(String.class);
        return toApiResult(response, Void.class);
    }

    protected String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize payload to JSON", e);
        }
    }

    protected <T> ApiResult<T> toApiResult(ResponseEntity<String> response, Class<T> responseType) {
        int status = response.getStatusCode().value();
        String rawBody = response.getBody() != null ? response.getBody() : "";

        scenarioContext.setLastStatusCode(status);
        scenarioContext.setLastResponseBody(rawBody);

        T parsed = null;
        if (response.getStatusCode().is2xxSuccessful() && !rawBody.isBlank() && responseType != Void.class) {
            try {
                parsed = objectMapper.readValue(rawBody, responseType);
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize response into " + responseType.getSimpleName() + ": " + rawBody, e);
            }
        }
        return new ApiResult<>(status, rawBody, parsed);
    }
}
