package software.ulpgc;

import software.ulpgc.domain.Videogame;
import software.ulpgc.io.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("--- Iteración 3: Fichero TSV a Fichero JSON (output.json) ---");

        File inputFile = new File("videogames.tsv");
        File outputFile = new File("output.json");

        try (InputStream is = new FileInputStream(inputFile);
             OutputStream os = new FileOutputStream(outputFile)) {

            VideogameLoader loader = new StreamVideogameLoader(is, TsvVideogameDeserializer.create());
            List<Videogame> games = loader.load();

            VideogameSerializer serializer = new GsonVideogameSerializer();
            serializer.serialize(games, loader.getTotalReadCount(), loader.getDiscardedCount(), os);

            System.out.println("Proceso completado. Archivo '" + outputFile.getName() + "' generado con éxito.");
        }
    }
}