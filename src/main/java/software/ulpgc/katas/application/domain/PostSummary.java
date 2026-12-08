package software.ulpgc.katas.application.domain;

import java.util.List;

public record PostSummary(String criterion, int total, int valid, int discarded, List<PostDigest> posts) {
    public PostSummary {
        posts = List.copyOf(posts);
    }

    public static PostSummary of(String criterion, int total, List<PostDigest> posts) {
        return new PostSummary(criterion, total, posts.size(), total - posts.size(), posts);
    }
}
