package software.ulpgc.io;

import software.ulpgc.domain.Videogame;
import java.util.Optional;

public class TsvVideogameDeserializer implements VideogameDeserializer {

    public static TsvVideogameDeserializer create() {
        return new TsvVideogameDeserializer();
    }

    @Override
    public Optional<Videogame> deserialize(String line) {
        String[] fields = line.split("\t");
        if (fields.length < 3) return Optional.empty();

        try {
            String title = fields[0].trim();
            String platform = fields[1].trim();
            int releaseYear = Integer.parseInt(fields[2].trim());
            return Optional.of(new Videogame(title, platform, releaseYear));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}