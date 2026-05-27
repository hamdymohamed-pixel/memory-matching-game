package demo.memory.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScoreEntry implements Serializable, Comparable<ScoreEntry> {
    private static final long serialVersionUID = 1L;
    private final int score;
    private final int moves;
    private final int secondsUsed;
    private final String timestamp;

    public ScoreEntry(int score, int moves, int secondsUsed) {
        this.score = score;
        this.moves = moves;
        this.secondsUsed = secondsUsed;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public int getScore() { return score; }
    public int getMoves() { return moves; }
    public int getSecondsUsed() { return secondsUsed; }
    public String getTimestamp() { return timestamp; }

    @Override
    public int compareTo(ScoreEntry other) {
        int byScore = Integer.compare(other.score, this.score);
        if (byScore != 0) return byScore;
        int byMoves = Integer.compare(this.moves, other.moves);
        if (byMoves != 0) return byMoves;
        return Integer.compare(this.secondsUsed, other.secondsUsed);
    }
}
