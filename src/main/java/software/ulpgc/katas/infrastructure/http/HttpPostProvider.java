package software.ulpgc.katas.infrastructure.http;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.katas.ServiceConfig;
import software.ulpgc.katas.application.domain.Post;
import software.ulpgc.katas.application.ports.PostProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public final class HttpPostProvider implements PostProvider {
    private static final TypeToken<List<Post>> POST_LIST = new TypeToken<>() {};

    private final ServiceConfig config;
    private final HttpClient client;
    private final Gson gson;

    private HttpPostProvider(ServiceConfig config, HttpClient client, Gson gson) {
        this.config = config;
        this.client = client;
        this.gson = gson;
    }

    public static HttpPostProvider of(ServiceConfig config) {
        return new HttpPostProvider(config, HttpClient.newHttpClient(), new Gson());
    }

    @Override
    public List<Post> fetchAll() {
        HttpRequest request = HttpRequest.newBuilder(config.baseUrl()).GET().build();
        try {
            String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            return List.copyOf(gson.fromJson(body, POST_LIST));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
