package demo.memory;

import demo.memory.model.User;
import demo.memory.persistence.UserStore;
import demo.memory.ui.GameView;
import demo.memory.ui.LoginView;
import demo.memory.ui.RegisterView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MemoryApp extends Application {
    private Stage stage;
    private UserStore userStore;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.userStore = new UserStore();
        stage.setTitle("Memory Matching Game");
        stage.setMinWidth(760);
        stage.setMinHeight(620);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        LoginView view = new LoginView(userStore, this::showGame, this::showRegister);
        stage.setScene(new Scene(view.getRoot(), 760, 620));
    }

    private void showRegister() {
        RegisterView view = new RegisterView(userStore, this::showGame, this::showLogin);
        stage.setScene(new Scene(view.getRoot(), 760, 620));
    }

    private void showGame(User user) {
        GameView view = new GameView(user, userStore, this::showLogin);
        stage.setScene(new Scene(view.getRoot(), 760, 620));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
