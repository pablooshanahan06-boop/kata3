package software.ulpgc.katas.infrastructure.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.katas.ServiceConfig;
import software.ulpgc.katas.application.domain.Post;
import software.ulpgc.katas.application.ports.PostProvider;
import software.ulpgc.katas.application.ports.ServiceCommunicationException;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class HttpPostProvider implements PostProvider {
    private static final int HTTP_OK = 200;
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
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).create();
        return new HttpPostProvider(config, client, gson);
    }

    @Override
    public List<Post> fetchAll() {
        HttpResponse<String> response = send(requestFor());
        if (response.statusCode() != HTTP_OK) {
            throw ServiceCommunicationException.httpError(config.baseUrl(), response.statusCode());
        }
        return parse(response.body());
    }

    private HttpRequest requestFor() {
        return HttpRequest.newBuilder(config.baseUrl())
                .timeout(config.requestTimeout())
                .header("Accept", "application/json")
                .GET()
                .build();
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, bodyOnlyWhenOk());
        } catch (HttpConnectTimeoutException e) {
            throw ServiceCommunicationException.timeout(config.baseUrl(), config.connectTimeout(), e);
        } catch (HttpTimeoutException e) {
            throw ServiceCommunicationException.timeout(config.baseUrl(), config.requestTimeout(), e);
        } catch (IOException e) {
            throw ServiceCommunicationException.connectionFailure(config.baseUrl(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ServiceCommunicationException.connectionFailure(config.baseUrl(), e);
        }
    }

    private static HttpResponse.BodyHandler<String> bodyOnlyWhenOk() {
        return info -> info.statusCode() == HTTP_OK
                ? HttpResponse.BodySubscribers.ofString(StandardCharsets.UTF_8)
                : HttpResponse.BodySubscribers.replacing(null);
    }

    private List<Post> parse(String body) {
        try {
            List<Post> posts = gson.fromJson(body, POST_LIST);
            if (posts == null) throw ServiceCommunicationException.malformedResponse(config.baseUrl(), null);
            return posts.stream().filter(post -> post != null).toList();
        } catch (JsonParseException e) {
            throw ServiceCommunicationException.malformedResponse(config.baseUrl(), e);
        }
    }
}
