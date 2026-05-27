package demo.memory.persistence;

import demo.memory.model.User;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserStore {
    private final Path dataFile;

    public UserStore() {
        Path folder = Path.of(System.getProperty("user.home"), ".memory-matching-game");
        this.dataFile = folder.resolve("users.dat");
        try {
            Files.createDirectories(folder);
            if (!Files.exists(dataFile)) saveUsers(new ArrayList<>());
        } catch (IOException e) {
            throw new RuntimeException("Cannot initialize user storage", e);
        }
    }

    public User findByUsername(String username) {
        String normalized = normalize(username);
        for (User user : loadUsers()) {
            if (normalize(user.getUsername()).equals(normalized)) return user;
        }
        return null;
    }

    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    public void save(User user) {
        List<User> users = loadUsers();
        String normalized = normalize(user.getUsername());
        for (int i = 0; i < users.size(); i++) {
            if (normalize(users.get(i).getUsername()).equals(normalized)) {
                users.set(i, user);
                saveUsers(users);
                return;
            }
        }
        users.add(user);
        saveUsers(users);
    }

    public List<User> loadUsers() {
        if (!Files.exists(dataFile)) return new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(dataFile))) {
            Object object = input.readObject();
            if (object instanceof List<?>) {
                List<User> users = new ArrayList<>();
                for (Object item : (List<?>) object) {
                    if (item instanceof User) users.add((User) item);
                }
                return users;
            }
        } catch (IOException | ClassNotFoundException ignored) {
            return new ArrayList<>();
        }
        return new ArrayList<>();
    }

    private void saveUsers(List<User> users) {
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(dataFile))) {
            output.writeObject(users);
        } catch (IOException e) {
            throw new RuntimeException("Cannot save users", e);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
