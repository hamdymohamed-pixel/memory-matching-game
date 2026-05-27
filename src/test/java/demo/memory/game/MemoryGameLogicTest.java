package demo.memory.game;

import demo.memory.model.Card;
import demo.memory.model.ScoreEntry;
import demo.memory.model.User;
import demo.memory.persistence.PasswordHasher;
import demo.memory.persistence.UserStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryGameLogicTest {
    private static class TestListener implements GameListener {
        boolean won;
        boolean lost;
        int lastScore;
        @Override public void onStateChanged() { }
        @Override public void onMatchFound(int score, int matchedPairs) { lastScore = score; }
        @Override public void onGameWon(int finalScore, int moves, int secondsUsed) { won = true; lastScore = finalScore; }
        @Override public void onGameLost(int finalScore, int moves) { lost = true; lastScore = finalScore; }
    }

    public static void main(String[] args) throws Exception {
        testGameInitialization();
        testWinningAllPairs();
        testTimerLoss();
        testPasswordHashing();
        testUserStorePersistence();
        System.out.println("All Memory Matching Game tests passed.");
    }

    private static void testGameInitialization() {
        MemoryGame game = new MemoryGame(new TestListener());
        assertTrue(game.getCards().size() == GameConfig.TOTAL_CARDS, "Card count must be 16.");
        assertTrue(game.getMatchedPairs() == 0, "Matched pairs must start at 0.");
        assertTrue(game.getSecondsRemaining() == GameConfig.GAME_SECONDS, "Timer must start from config value.");
    }

    private static void testWinningAllPairs() {
        TestListener listener = new TestListener();
        MemoryGame game = new MemoryGame(listener);
        Map<String, Integer> firstIndexBySymbol = new HashMap<>();
        for (int i = 0; i < game.getCards().size(); i++) {
            Card card = game.getCards().get(i);
            Integer first = firstIndexBySymbol.get(card.getSymbol());
            if (first == null) {
                firstIndexBySymbol.put(card.getSymbol(), i);
            } else {
                game.selectCard(first);
                game.selectCard(i);
            }
        }
        assertTrue(listener.won, "Game should be won after all pairs are matched.");
        assertTrue(game.isFinished(), "Game should be finished after winning.");
        assertTrue(game.getScore() == GameConfig.PAIRS * GameConfig.MATCH_POINTS, "Score should reward all pairs.");
    }

    private static void testTimerLoss() {
        TestListener listener = new TestListener();
        MemoryGame game = new MemoryGame(listener);
        for (int i = 0; i < GameConfig.GAME_SECONDS; i++) game.tickOneSecond();
        assertTrue(listener.lost, "Game should be lost when timer reaches zero.");
        assertTrue(game.isFinished(), "Game should be finished after timer loss.");
    }

    private static void testPasswordHashing() {
        String hash = PasswordHasher.hash("1234");
        assertTrue(PasswordHasher.verify("1234", hash), "Correct password must verify.");
        assertTrue(!PasswordHasher.verify("0000", hash), "Wrong password must not verify.");
    }

    private static void testUserStorePersistence() throws Exception {
        Path tempHome = Files.createTempDirectory("memory-game-test-home");
        System.setProperty("user.home", tempHome.toString());
        UserStore store = new UserStore();
        User user = new User("Ibrahim Hamdy", "22040102158", "ibrahim", PasswordHasher.hash("1234"));
        user.addScore(new ScoreEntry(80, 8, 45));
        store.save(user);
        User loaded = store.findByUsername("IBRAHIM");
        assertTrue(loaded != null, "Saved user must load by normalized username.");
        assertTrue(loaded.getHighScores().size() == 1, "User high score must be saved.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
