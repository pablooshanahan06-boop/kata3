package software.ulpgc;

import software.ulpgc.domain.Videogame;
import software.ulpgc.io.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("--- Iteración 1: Fichero a Consola (Serialización Manual) ---");

        File file = new File("videogames.tsv");

        try (InputStream is = new FileInputStream(file)) {
            StreamVideogameLoader loader = new StreamVideogameLoader(is, TsvVideogameDeserializer.create());
            List<Videogame> games = loader.load();

            VideogameSerializer serializer = new ManualJsonVideogameSerializer();
            serializer.serialize(games, loader.getTotalReadCount(), loader.getDiscardedCount(), System.out);
        }
    }
}