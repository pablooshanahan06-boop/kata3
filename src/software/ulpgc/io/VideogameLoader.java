package software.ulpgc.io;

import software.ulpgc.domain.Videogame;
import java.io.IOException;
import java.util.List;

public interface VideogameLoader {
    List<Videogame> load() throws IOException;
    int getDiscardedCount();
    int getTotalReadCount();
}