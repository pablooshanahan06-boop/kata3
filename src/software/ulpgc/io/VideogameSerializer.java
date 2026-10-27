package software.ulpgc.io;

import software.ulpgc.domain.Videogame;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public interface VideogameSerializer {
    void serialize(List<Videogame> games, int totalProcessed, int discarded, OutputStream outputStream) throws IOException;
}