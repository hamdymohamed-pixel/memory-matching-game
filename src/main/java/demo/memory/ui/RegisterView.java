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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RegisterView {
    private final VBox root = new VBox(12);

    public RegisterView(UserStore userStore, Consumer<User> registrationHandler, Runnable backHandler) {
        Label title = new Label("Create New Account");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #263238;");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        TextField studentIdField = new TextField();
        studentIdField.setPromptText("Student ID");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");

        for (TextField field : new TextField[]{fullNameField, studentIdField, usernameField, passwordField, confirmField}) {
            field.setMaxWidth(300);
        }

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");

        Button saveButton = new Button("Register");
        Button backButton = new Button("Back");
        HBox buttons = new HBox(10, saveButton, backButton);
        buttons.setAlignment(Pos.CENTER);

        saveButton.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String studentId = studentIdField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();

            if (fullName.isBlank() || studentId.isBlank() || username.isBlank() || password.isBlank()) {
                messageLabel.setText("Please fill in all fields.");
                return;
            }
            if (!password.equals(confirm)) {
                messageLabel.setText("Passwords do not match.");
                return;
            }
            if (password.length() < 4) {
                messageLabel.setText("Password must be at least 4 characters.");
                return;
            }
            if (userStore.usernameExists(username)) {
                messageLabel.setText("Username already exists.");
                return;
            }

            User user = new User(fullName, studentId, username, PasswordHasher.hash(password));
            userStore.save(user);
            registrationHandler.accept(user);
        });

        backButton.setOnAction(e -> backHandler.run());

        root.getChildren().addAll(title, fullNameField, studentIdField, usernameField, passwordField, confirmField, buttons, messageLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #FFFFFF, #E3F2FD);");
    }

    public Parent getRoot() {
        return root;
    }
}
