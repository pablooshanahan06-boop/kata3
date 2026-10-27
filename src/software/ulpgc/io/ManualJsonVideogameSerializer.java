package software.ulpgc.io;

import software.ulpgc.domain.Videogame;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ManualJsonVideogameSerializer implements VideogameSerializer {

    @Override
    public void serialize(List<Videogame> games, int totalProcessed, int discarded, OutputStream outputStream) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"metadata\": {\n");
        json.append("    \"totalProcessed\": ").append(totalProcessed).append(",\n");
        json.append("    \"validRecords\": ").append(games.size()).append(",\n");
        json.append("    \"discardedRecords\": ").append(discarded).append("\n");
        json.append("  },\n");
        json.append("  \"data\": [\n");

        for (int i = 0; i < games.size(); i++) {
            Videogame g = games.get(i);
            json.append("    {\n");
            json.append("      \"title\": \"").append(g.title()).append("\",\n");
            json.append("      \"platform\": \"").append(g.platform()).append("\",\n");
            json.append("      \"releaseYear\": ").append(g.releaseYear()).append("\n");
            json.append("    }").append(i < games.size() - 1 ? ",\n" : "\n");
        }

        json.append("  ]\n");
        json.append("}\n");

        outputStream.write(json.toString().getBytes(StandardCharsets.UTF_8));
    }
}