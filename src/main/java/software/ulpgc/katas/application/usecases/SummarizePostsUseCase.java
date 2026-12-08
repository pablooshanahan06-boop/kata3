package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Post;
import software.ulpgc.katas.application.domain.PostDigest;
import software.ulpgc.katas.application.domain.PostSummary;

import java.util.Comparator;
import java.util.List;

public final class SummarizePostsUseCase {
    private final int minTitleWords;

    private SummarizePostsUseCase(int minTitleWords) {
        this.minTitleWords = minTitleWords;
    }

    public static SummarizePostsUseCase of(int minTitleWords) {
        if (minTitleWords < 1) throw new IllegalArgumentException("minTitleWords must be positive");
        return new SummarizePostsUseCase(minTitleWords);
    }

    public PostSummary execute(List<Post> posts) {
        List<PostDigest> accepted = posts.stream()
                .filter(this::isWellFormed)
                .filter(post -> wordsIn(post.title()) >= minTitleWords)
                .map(this::digestOf)
                .sorted(Comparator.comparingInt(PostDigest::id))
                .toList();
        return PostSummary.of(criterion(), posts.size(), accepted);
    }

    private String criterion() {
        return "well-formed posts with at least " + minTitleWords + " words in the title";
    }

    private boolean isWellFormed(Post post) {
        return post != null
                && post.id() > 0
                && post.userId() > 0
                && !isBlank(post.title())
                && !isBlank(post.body());
    }

    private PostDigest digestOf(Post post) {
        String title = post.title().strip();
        return PostDigest.of(post.id(), post.userId(), title, wordsIn(title), wordsIn(post.body()));
    }

    private static int wordsIn(String text) {
        return isBlank(text) ? 0 : text.strip().split("\s+").length;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
