package software.ulpgc.io;

import software.ulpgc.domain.Videogame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class StreamVideogameLoader implements VideogameLoader {
    private final InputStream inputStream;
    private final VideogameDeserializer deserializer;
    private int discardedCount = 0;
    private int totalReadCount = 0;

    public StreamVideogameLoader(InputStream inputStream, VideogameDeserializer deserializer) {
        this.inputStream = inputStream;
        this.deserializer = deserializer;
    }

    @Override
    public List<Videogame> load() throws IOException {
        List<Videogame> games = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

        String line = reader.readLine(); // Omite la cabecera

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            totalReadCount++;
            var videogame = deserializer.deserialize(line);
            if (videogame.isPresent()) {
                games.add(videogame.get());
            } else {
                discardedCount++;
            }
        }
        return games;
    }

    @Override
    public int getDiscardedCount() { return discardedCount; }

    @Override
    public int getTotalReadCount() { return totalReadCount; }
}