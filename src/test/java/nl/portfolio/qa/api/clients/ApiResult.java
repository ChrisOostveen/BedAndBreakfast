package nl.portfolio.qa.api.clients;

public record ApiResult<T>(int statusCode, String rawBody, T body) {
}
