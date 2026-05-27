package demo.memory.ui;

import demo.memory.model.User;
import demo.memory.persistence.PasswordHasher;
import demo.memory.persistence.UserStore;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView {
    private final VBox root = new VBox(14);

    public LoginView(UserStore userStore, Consumer<User> loginHandler, Runnable registerHandler) {
        Label title = new Label("Memory Matching Game");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #263238;");
        Label subtitle = new Label("Login to play and save your scores");
        subtitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #546E7A;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(280);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(280);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(130);
        Button registerButton = new Button("Create Account");
        registerButton.setPrefWidth(130);

        loginButton.setOnAction(e -> {
            User user = userStore.findByUsername(usernameField.getText());
            if (user == null) {
                messageLabel.setText("User not found.");
                return;
            }
            if (!PasswordHasher.verify(passwordField.getText(), user.getPasswordHash())) {
                messageLabel.setText("Wrong password.");
                return;
            }
            loginHandler.accept(user);
        });

        registerButton.setOnAction(e -> registerHandler.run());

        root.getChildren().addAll(title, subtitle, usernameField, passwordField, loginButton, registerButton, messageLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #E3F2FD, #FFFFFF);");
    }

    public Parent getRoot() {
        return root;
    }
}
