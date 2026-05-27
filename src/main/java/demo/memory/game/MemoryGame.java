package demo.memory.game;

import demo.memory.model.Card;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGame {
    private static final String[] SYMBOLS = {"★", "♥", "♣", "♦", "☀", "☂", "♫", "⚑"};

    private final List<Card> cards = new ArrayList<>();
    private final GameListener listener;
    private Card firstSelected;
    private Card secondSelected;
    private int moves;
    private int score;
    private int matchedPairs;
    private int secondsRemaining = GameConfig.GAME_SECONDS;
    private boolean boardLocked;
    private boolean finished;

    public MemoryGame(GameListener listener) {
        this.listener = listener;
        startNewGame();
    }

    public final void startNewGame() {
        cards.clear();
        for (int i = 0; i < GameConfig.PAIRS; i++) {
            cards.add(new Card(i * 2, SYMBOLS[i]));
            cards.add(new Card(i * 2 + 1, SYMBOLS[i]));
        }
        Collections.shuffle(cards);
        firstSelected = null;
        secondSelected = null;
        moves = 0;
        score = 0;
        matchedPairs = 0;
        secondsRemaining = GameConfig.GAME_SECONDS;
        boardLocked = false;
        finished = false;
        notifyStateChanged();
    }

    public void selectCard(int index) {
        if (finished || boardLocked || index < 0 || index >= cards.size()) return;
        Card selected = cards.get(index);
        if (selected.isMatched() || selected.isRevealed()) return;

        selected.setRevealed(true);
        if (firstSelected == null) {
            firstSelected = selected;
        } else {
            secondSelected = selected;
            moves++;
            evaluatePair();
        }
        notifyStateChanged();
    }

    private void evaluatePair() {
        if (firstSelected == null || secondSelected == null) return;
        if (firstSelected.getSymbol().equals(secondSelected.getSymbol())) {
            firstSelected.setMatched(true);
            secondSelected.setMatched(true);
            matchedPairs++;
            score += GameConfig.MATCH_POINTS;
            firstSelected = null;
            secondSelected = null;
            if (listener != null) listener.onMatchFound(score, matchedPairs);
            if (matchedPairs == GameConfig.PAIRS) {
                finished = true;
                int secondsUsed = GameConfig.GAME_SECONDS - secondsRemaining;
                if (listener != null) listener.onGameWon(score, moves, secondsUsed);
            }
        } else {
            score = Math.max(0, score - GameConfig.WRONG_ATTEMPT_PENALTY);
            boardLocked = true;
        }
    }

    public void hideUnmatchedSelectedCards() {
        if (firstSelected != null && !firstSelected.isMatched()) firstSelected.setRevealed(false);
        if (secondSelected != null && !secondSelected.isMatched()) secondSelected.setRevealed(false);
        firstSelected = null;
        secondSelected = null;
        boardLocked = false;
        notifyStateChanged();
    }

    public void tickOneSecond() {
        if (finished) return;
        secondsRemaining--;
        if (secondsRemaining <= 0) {
            secondsRemaining = 0;
            finished = true;
            boardLocked = true;
            if (listener != null) listener.onGameLost(score, moves);
        }
        notifyStateChanged();
    }

    private void notifyStateChanged() {
        if (listener != null) listener.onStateChanged();
    }

    public List<Card> getCards() { return Collections.unmodifiableList(cards); }
    public int getMoves() { return moves; }
    public int getScore() { return score; }
    public int getMatchedPairs() { return matchedPairs; }
    public int getSecondsRemaining() { return secondsRemaining; }
    public boolean isBoardLocked() { return boardLocked; }
    public boolean isFinished() { return finished; }
}
