package demo.memory.game;

public final class GameConfig {
    public static final int ROWS = 4;
    public static final int COLUMNS = 4;
    public static final int TOTAL_CARDS = ROWS * COLUMNS;
    public static final int PAIRS = TOTAL_CARDS / 2;
    public static final int GAME_SECONDS = 120;
    public static final int MATCH_POINTS = 10;
    public static final int WRONG_ATTEMPT_PENALTY = 1;

    private GameConfig() { }
}
