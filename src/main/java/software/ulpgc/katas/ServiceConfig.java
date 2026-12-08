package software.ulpgc.katas;

import java.net.URI;
import java.time.Duration;
import java.util.Set;

public record ServiceConfig(URI baseUrl, Duration connectTimeout, Duration requestTimeout) {
    public static final String DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com/posts";
    public static final String BASE_URL_VARIABLE = "SERVICE_BASE_URL";
    public static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(5);
    public static final Duration DEFAULT_REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final Set<String> SUPPORTED_SCHEMES = Set.of("http", "https");

    public ServiceConfig {
        if (baseUrl == null || baseUrl.getHost() == null || !SUPPORTED_SCHEMES.contains(baseUrl.getScheme())) {
            throw new IllegalArgumentException("Invalid service URL: " + baseUrl + " (expected http(s)://host/...)");
        }
        if (connectTimeout.isNegative() || connectTimeout.isZero() || requestTimeout.isNegative() || requestTimeout.isZero()) {
            throw new IllegalArgumentException("Timeouts must be positive");
        }
    }

    public static ServiceConfig of(URI baseUrl, Duration connectTimeout, Duration requestTimeout) {
        return new ServiceConfig(baseUrl, connectTimeout, requestTimeout);
    }

    public static ServiceConfig fromEnvironment() {
        String value = System.getenv(BASE_URL_VARIABLE);
        String url = value == null || value.isBlank() ? DEFAULT_BASE_URL : value.strip();
        try {
            return of(URI.create(url), DEFAULT_CONNECT_TIMEOUT, DEFAULT_REQUEST_TIMEOUT);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid " + BASE_URL_VARIABLE + " value '" + url + "': " + e.getMessage(), e);
        }
    }
}
