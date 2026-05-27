package demo.memory.game;

public interface GameListener {
    void onStateChanged();
    void onMatchFound(int score, int matchedPairs);
    void onGameWon(int finalScore, int moves, int secondsUsed);
    void onGameLost(int finalScore, int moves);
}
