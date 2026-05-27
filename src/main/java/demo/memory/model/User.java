package demo.memory.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_SCORES = 5;

    private final String fullName;
    private final String studentId;
    private final String username;
    private final String passwordHash;
    private final List<ScoreEntry> highScores = new ArrayList<>();

    public User(String fullName, String studentId, String username, String passwordHash) {
        this.fullName = fullName;
        this.studentId = studentId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getFullName() { return fullName; }
    public String getStudentId() { return studentId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }

    public List<ScoreEntry> getHighScores() {
        return Collections.unmodifiableList(highScores);
    }

    public void addScore(ScoreEntry scoreEntry) {
        highScores.add(scoreEntry);
        Collections.sort(highScores);
        while (highScores.size() > MAX_SCORES) {
            highScores.remove(highScores.size() - 1);
        }
    }
}
