package software.ulpgc.katas.infrastructure.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.katas.application.domain.PostSummary;
import software.ulpgc.katas.application.ports.SummaryWriter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonFileSummaryWriter implements SummaryWriter {
    private final Path target;
    private final Gson gson;

    private JsonFileSummaryWriter(Path target, Gson gson) {
        this.target = target;
        this.gson = gson;
    }

    public static JsonFileSummaryWriter of(Path target) {
        return new JsonFileSummaryWriter(target, new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create());
    }

    @Override
    public void write(PostSummary summary) {
        try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            gson.toJson(summary, writer);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to write " + target, e);
        }
    }
}
