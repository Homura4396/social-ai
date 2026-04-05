package com.socialai.desktop.view;

import com.socialai.desktop.ApiClient;
import com.socialai.desktop.SocialAiApp;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RegisterView extends BorderPane {

    private final TextField     usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button        registerBtn   = new Button("Register");
    private final Label         errorLabel    = new Label();

    public RegisterView() {
        setBackground(new Background(new BackgroundFill(Color.web("#27272a"), null, null)));
        setCenter(buildCard());
    }

    private VBox buildCard() {
        Label title = new Label("Create Account");
        title.setFont(Font.font("Roboto", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);

        usernameField.setPromptText("Username (3–50 characters)");
        usernameField.setMaxWidth(320);
        usernameField.setPrefHeight(40);

        passwordField.setPromptText("Password (min 6 characters)");
        passwordField.setMaxWidth(320);
        passwordField.setPrefHeight(40);

        registerBtn.setPrefWidth(320);
        registerBtn.setPrefHeight(40);
        registerBtn.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-size: 14; -fx-cursor: hand;");

        errorLabel.setTextFill(Color.SALMON);

        Hyperlink loginLink = new Hyperlink("Already have an account? Login");
        loginLink.setTextFill(Color.LIGHTBLUE);
        loginLink.setOnAction(e -> SocialAiApp.showLogin());

        registerBtn.setOnAction(e -> doRegister());

        VBox card = new VBox(16, title, usernameField, passwordField, registerBtn, errorLabel, loginLink);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(360);
        card.setPadding(new Insets(48));
        card.setStyle("-fx-background-color: #3f3f46; -fx-background-radius: 12;");
        return card;
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }
        registerBtn.setDisable(true);
        errorLabel.setText("");

        ApiClient.getInstance().register(username, password)
                .whenComplete((v, err) -> Platform.runLater(() -> {
                    registerBtn.setDisable(false);
                    if (err != null) {
                        errorLabel.setText("Registration failed. Username may already exist.");
                    } else {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Account created! Please log in.");
                        alert.showAndWait();
                        SocialAiApp.showLogin();
                    }
                }));
    }
}
