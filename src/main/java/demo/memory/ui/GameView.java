package demo.memory.ui;

import demo.memory.game.GameConfig;
import demo.memory.game.GameListener;
import demo.memory.game.MemoryGame;
import demo.memory.model.Card;
import demo.memory.model.ScoreEntry;
import demo.memory.model.User;
import demo.memory.persistence.UserStore;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class GameView implements GameListener {
    private final User user;
    private final UserStore userStore;
    private final Runnable logoutHandler;
    private final BorderPane root = new BorderPane();
    private final GridPane grid = new GridPane();
    private final List<Button> cardButtons = new ArrayList<>();
    private final Label playerLabel = new Label();
    private final Label scoreLabel = new Label();
    private final Label movesLabel = new Label();
    private final Label pairsLabel = new Label();
    private final Label timerLabel = new Label();
    private final ProgressBar timerBar = new ProgressBar(1.0);
    private final TextArea highScoresArea = new TextArea();
    private MemoryGame game;
    private Timeline timer;

    public GameView(User user, UserStore userStore, Runnable logoutHandler) {
        this.user = user;
        this.userStore = userStore;
        this.logoutHandler = logoutHandler;
        buildLayout();
        startNewGame();
    }

    public Parent getRoot() { return root; }

    private void buildLayout() {
        Label title = new Label("Memory Matching Game");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #263238;");
        playerLabel.setText("Player: " + user.getFullName() + " (" + user.getStudentId() + ")");
        playerLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #455A64;");

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(20));
        createCardButtons();

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(e -> startNewGame());

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> {
            stopTimer();
            logoutHandler.run();
        });

        highScoresArea.setEditable(false);
        highScoresArea.setFocusTraversable(false);
        highScoresArea.setPrefRowCount(8);
        highScoresArea.setPrefColumnCount(25);

        VBox sidePanel = new VBox(14, title, playerLabel, scoreLabel, movesLabel, pairsLabel,
                timerLabel, timerBar, new HBox(10, newGameButton, logoutButton),
                new Label("My Top Scores"), highScoresArea);
        sidePanel.setPadding(new Insets(20));
        sidePanel.setAlignment(Pos.TOP_LEFT);
        sidePanel.setStyle("-fx-background-color: #ECEFF1;");

        root.setCenter(grid);
        root.setRight(sidePanel);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #FAFAFA, #E3F2FD);");
    }

    private void createCardButtons() {
        cardButtons.clear();
        for (int i = 0; i < GameConfig.TOTAL_CARDS; i++) {
            Button button = new Button("?");
            button.setPrefSize(100, 100);
            button.setStyle(hiddenStyle());
            final int index = i;
            button.setOnAction(e -> handleCardClick(index));
            cardButtons.add(button);
            grid.add(button, i % GameConfig.COLUMNS, i / GameConfig.COLUMNS);
        }
    }

    private void handleCardClick(int index) {
        if (game == null || game.isBoardLocked()) return;
        game.selectCard(index);
        updateCardButtons();
        if (game.isBoardLocked()) {
            PauseTransition pause = new PauseTransition(Duration.seconds(0.75));
            pause.setOnFinished(e -> game.hideUnmatchedSelectedCards());
            pause.play();
        }
    }

    private void startNewGame() {
        stopTimer();
        game = new MemoryGame(this);
        updateCardButtons();
        refreshLabels();
        refreshHighScores();
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> game.tickOneSecond()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void updateCardButtons() {
        List<Card> cards = game.getCards();
        for (int i = 0; i < cardButtons.size(); i++) {
            Card card = cards.get(i);
            Button button = cardButtons.get(i);
            if (card.isMatched()) {
                button.setText(card.getSymbol());
                button.setStyle(matchedStyle());
                button.setDisable(true);
            } else if (card.isRevealed()) {
                button.setText(card.getSymbol());
                button.setStyle(revealedStyle());
                button.setDisable(false);
            } else {
                button.setText("?");
                button.setStyle(hiddenStyle());
                button.setDisable(game.isBoardLocked() || game.isFinished());
            }
        }
    }

    private void refreshLabels() {
        if (game == null) {
            scoreLabel.setText("Score: 0");
            movesLabel.setText("Moves: 0");
            pairsLabel.setText("Matched Pairs: 0 / 8");
            timerLabel.setText("Time Left: 120s");
            timerBar.setProgress(1.0);
            return;
        }

        scoreLabel.setText("Score: " + game.getScore());
        movesLabel.setText("Moves: " + game.getMoves());
        pairsLabel.setText("Matched Pairs: " + game.getMatchedPairs() + " / 8");
        timerLabel.setText("Time Left: " + game.getSecondsRemaining() + "s");
        timerBar.setProgress(game.getSecondsRemaining() / 120.0);
    }
    private void refreshHighScores() {
        List<ScoreEntry> scores = user.getHighScores();
        if (scores.isEmpty()) {
            highScoresArea.setText("No saved scores for this user yet.");
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            ScoreEntry s = scores.get(i);
            builder.append(i + 1).append(". Score: ").append(s.getScore())
                    .append(" | Moves: ").append(s.getMoves())
                    .append(" | Time: ").append(s.getSecondsUsed()).append("s\n")
                    .append("   ").append(s.getTimestamp()).append("\n");
        }
        highScoresArea.setText(builder.toString());
    }

    @Override
    public void onStateChanged() {
        refreshLabels();

        if (game == null) {
            return;
        }

        updateCardButtons();
    }

    @Override
    public void onMatchFound(int score, int matchedPairs) {
        refreshLabels();
    }

    @Override
    public void onGameWon(int finalScore, int moves, int secondsUsed) {
        stopTimer();
        user.addScore(new ScoreEntry(finalScore, moves, secondsUsed));
        userStore.save(user);
        refreshHighScores();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("You Won");
        alert.setHeaderText("Congratulations!");
        alert.setContentText("Final score: " + finalScore + "\nMoves: " + moves + "\nTime used: " + secondsUsed + " seconds");
        alert.showAndWait();
    }

    @Override
    public void onGameLost(int finalScore, int moves) {
        stopTimer();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Time is over");
        alert.setContentText("Final score: " + finalScore + "\nMoves: " + moves);
        alert.showAndWait();
    }

    private String hiddenStyle() {
        return "-fx-font-size: 34px; -fx-font-weight: bold; -fx-background-color: #455A64; -fx-text-fill: white; -fx-background-radius: 12;";
    }

    private String revealedStyle() {
        return "-fx-font-size: 34px; -fx-font-weight: bold; -fx-background-color: #FFF9C4; -fx-text-fill: #263238; -fx-background-radius: 12;";
    }

    private String matchedStyle() {
        return "-fx-font-size: 34px; -fx-font-weight: bold; -fx-background-color: #A5D6A7; -fx-text-fill: #1B5E20; -fx-background-radius: 12;";
    }
}
