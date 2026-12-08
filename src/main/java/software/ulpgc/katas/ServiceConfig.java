package software.ulpgc.katas;

import java.net.URI;

public record ServiceConfig(URI baseUrl) {
    public static final String DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com/posts";
    public static final String BASE_URL_VARIABLE = "SERVICE_BASE_URL";

    public static ServiceConfig of(URI baseUrl) {
        return new ServiceConfig(baseUrl);
    }

    public static ServiceConfig fromEnvironment() {
        String value = System.getenv(BASE_URL_VARIABLE);
        return of(URI.create(value == null || value.isBlank() ? DEFAULT_BASE_URL : value.strip()));
    }
}
