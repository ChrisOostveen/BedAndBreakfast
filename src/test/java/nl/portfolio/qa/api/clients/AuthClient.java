package nl.portfolio.qa.api.clients;

import nl.portfolio.qa.api.models.AuthRequest;
import nl.portfolio.qa.api.models.AuthResponse;
import nl.portfolio.qa.config.ConfigReader;
import nl.portfolio.qa.context.ScenarioContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;


import java.util.List;

public class AuthClient extends BaseApiClient {

    public AuthClient(ScenarioContext scenarioContext) {
        super(scenarioContext);
    }

    public ApiResult<AuthResponse> login(String username, String password) {
        byte[] payload = toJson(new AuthRequest(username, password)).getBytes(StandardCharsets.UTF_8);

        ResponseEntity<String> response = restClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(String.class);

        ApiResult<AuthResponse> result = toApiResult(
                "POST",
                "/api/auth/login",
                toJson(new AuthRequest(username, password)),
                response,
                AuthResponse.class);

        String token = extractTokenFromSetCookie(response.getHeaders());
        if (token == null && result.body() != null) {
            token = result.body().token();
        }
        if (token != null) {
            scenarioContext.setAuthToken(token);
        }
        return result;
    }

    public ApiResult<AuthResponse> loginAsAdmin() {
        return login(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }

    private String extractTokenFromSetCookie(HttpHeaders headers) {
        List<String> cookies = headers.get(HttpHeaders.SET_COOKIE);
        if (cookies == null) {
            return null;
        }
        for (String cookie : cookies) {
            if (cookie.startsWith("token=")) {
                return cookie.substring("token=".length()).split(";")[0];
            }
        }
        return null;
    }
}
