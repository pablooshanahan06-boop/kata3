package software.ulpgc.katas;

import software.ulpgc.katas.application.domain.Post;
import software.ulpgc.katas.infrastructure.http.HttpPostProvider;

import java.util.List;

public final class Main {
    public static void main(String[] args) {
        ServiceConfig config = ServiceConfig.fromEnvironment();
        List<Post> posts = HttpPostProvider.of(config).fetchAll();
        posts.forEach(System.out::println);
        System.out.println("Received posts: " + posts.size());
    }
}
