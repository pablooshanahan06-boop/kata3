package software.ulpgc.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.domain.Videogame;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GsonVideogameSerializer implements VideogameSerializer {
    private final Gson gson;

    public GsonVideogameSerializer() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    private record Metadata(int totalProcessed, int validRecords, int discardedRecords) {}
    private record JsonResponse(Metadata metadata, List<Videogame> data) {}

    @Override
    public void serialize(List<Videogame> games, int totalProcessed, int discarded, OutputStream outputStream) throws IOException {
        Metadata metadata = new Metadata(totalProcessed, games.size(), discarded);
        JsonResponse response = new JsonResponse(metadata, games);

        String json = gson.toJson(response);
        outputStream.write(json.getBytes(StandardCharsets.UTF_8));
    }
}