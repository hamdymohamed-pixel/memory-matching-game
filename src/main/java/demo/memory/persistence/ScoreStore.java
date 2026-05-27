package demo.memory.persistence;

import demo.memory.model.ScoreEntry;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScoreStore {
    private static final int MAX_SCORES = 5;
    private final Path dataFile;

    public ScoreStore() {
        Path folder = Path.of(System.getProperty("user.home"), ".memory-matching-game");
        this.dataFile = folder.resolve("scores.dat");
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create score folder", e);
        }
    }

    public List<ScoreEntry> loadScores() {
        if (!Files.exists(dataFile)) return new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(dataFile))) {
            Object object = input.readObject();
            if (object instanceof List<?>) {
                List<?> rawList = (List<?>) object;
                List<ScoreEntry> scores = new ArrayList<>();
                for (Object item : rawList) {
                    if (item instanceof ScoreEntry) scores.add((ScoreEntry) item);
                }
                Collections.sort(scores);
                return scores;
            }
        } catch (IOException | ClassNotFoundException ignored) {
            return new ArrayList<>();
        }
        return new ArrayList<>();
    }

    public void saveScore(ScoreEntry entry) {
        List<ScoreEntry> scores = loadScores();
        scores.add(entry);
        Collections.sort(scores);
        while (scores.size() > MAX_SCORES) scores.remove(scores.size() - 1);
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(dataFile))) {
            output.writeObject(scores);
        } catch (IOException e) {
            throw new RuntimeException("Cannot save score", e);
        }
    }
}
