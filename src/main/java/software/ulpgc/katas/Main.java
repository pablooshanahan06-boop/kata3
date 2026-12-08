package software.ulpgc.katas;

import software.ulpgc.katas.application.domain.PostSummary;
import software.ulpgc.katas.application.usecases.SummarizePostsUseCase;
import software.ulpgc.katas.infrastructure.http.HttpPostProvider;
import software.ulpgc.katas.infrastructure.io.JsonFileSummaryWriter;

import java.nio.file.Path;

public final class Main {
    private static final Path OUTPUT = Path.of("output.json");
    private static final int MIN_TITLE_WORDS = 5;

    public static void main(String[] args) {
        ServiceConfig config = ServiceConfig.fromEnvironment();
        PostSummary summary = SummarizePostsUseCase.of(MIN_TITLE_WORDS)
                .execute(HttpPostProvider.of(config).fetchAll());
        JsonFileSummaryWriter.of(OUTPUT).write(summary);
        System.out.printf("Total: %d | Valid: %d | Discarded: %d -> %s%n",
                summary.total(), summary.valid(), summary.discarded(), OUTPUT.toAbsolutePath());
    }
}
