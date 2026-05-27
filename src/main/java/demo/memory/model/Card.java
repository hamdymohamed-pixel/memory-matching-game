package demo.memory.model;

public class Card {
    private final int id;
    private final String symbol;
    private boolean revealed;
    private boolean matched;

    public Card(int id, String symbol) {
        this.id = id;
        this.symbol = symbol;
    }

    public int getId() { return id; }
    public String getSymbol() { return symbol; }
    public boolean isRevealed() { return revealed; }
    public boolean isMatched() { return matched; }
    public void setRevealed(boolean revealed) { this.revealed = revealed; }
    public void setMatched(boolean matched) { this.matched = matched; }
}
