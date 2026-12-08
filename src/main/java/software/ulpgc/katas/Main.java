package software.ulpgc.katas;

import software.ulpgc.katas.application.domain.PostSummary;
import software.ulpgc.katas.application.ports.ServiceCommunicationException;
import software.ulpgc.katas.application.usecases.SummarizePostsUseCase;
import software.ulpgc.katas.infrastructure.http.HttpPostProvider;
import software.ulpgc.katas.infrastructure.io.JsonFileSummaryWriter;

import java.io.UncheckedIOException;
import java.nio.file.Path;

public final class Main {
    private static final Path OUTPUT = Path.of("output.json");
    private static final int MIN_TITLE_WORDS = 5;

    public static void main(String[] args) {
        int exitCode = run();
        if (exitCode != 0) System.exit(exitCode);
    }

    private static int run() {
        try {
            ServiceConfig config = ServiceConfig.fromEnvironment();
            System.out.println("GET " + config.baseUrl());
            PostSummary summary = SummarizePostsUseCase.of(MIN_TITLE_WORDS)
                    .execute(HttpPostProvider.of(config).fetchAll());
            JsonFileSummaryWriter.of(OUTPUT).write(summary);
            System.out.printf("OK. Total: %d | Valid: %d | Discarded: %d -> %s%n",
                    summary.total(), summary.valid(), summary.discarded(), OUTPUT.toAbsolutePath());
            return 0;
        } catch (ServiceCommunicationException e) {
            System.err.printf("[%s] %s (%s)%n", e.reason(), e.getMessage(), e.endpoint());
            return 1;
        } catch (IllegalArgumentException e) {
            System.err.println("[CONFIGURATION] " + e.getMessage());
            return 2;
        } catch (UncheckedIOException e) {
            System.err.println("[OUTPUT] " + e.getMessage());
            return 3;
        }
    }
}
