package software.ulpgc.io;

import software.ulpgc.domain.Videogame;
import java.util.Optional;

public interface VideogameDeserializer {
    Optional<Videogame> deserialize(String line);
}