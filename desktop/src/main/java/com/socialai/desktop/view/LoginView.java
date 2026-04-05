package com.socialai.desktop.view;

import com.socialai.desktop.ApiClient;
import com.socialai.desktop.AppState;
import com.socialai.desktop.SocialAiApp;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginView extends BorderPane {

    private final TextField     usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button        loginBtn      = new Button("Login");
    private final Label         errorLabel    = new Label();

    public LoginView() {
        setBackground(new Background(new BackgroundFill(Color.web("#27272a"), null, null)));

        VBox card = buildCard();
        setCenter(card);
    }

    private VBox buildCard() {
        Label title = new Label("Social AI");
        title.setFont(Font.font("Roboto", FontWeight.BOLD, 48));
        title.setTextFill(Color.WHITE);

        Label sub = new Label("Unleash Creativity, Share Memories");
        sub.setFont(Font.font(16));
        sub.setTextFill(Color.LIGHTGRAY);

        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(320);
        usernameField.setPrefHeight(40);

        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(320);
        passwordField.setPrefHeight(40);

        loginBtn.setPrefWidth(320);
        loginBtn.setPrefHeight(40);
        loginBtn.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-size: 14; -fx-cursor: hand;");

        errorLabel.setTextFill(Color.SALMON);

        Hyperlink registerLink = new Hyperlink("Don't have an account? Register");
        registerLink.setTextFill(Color.LIGHTBLUE);
        registerLink.setOnAction(e -> SocialAiApp.showRegister());

        loginBtn.setOnAction(e -> doLogin());
        passwordField.setOnAction(e -> doLogin());

        VBox card = new VBox(16, title, sub, usernameField, passwordField, loginBtn, errorLabel, registerLink);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(360);
        card.setPadding(new Insets(48));
        card.setStyle("-fx-background-color: #3f3f46; -fx-background-radius: 12;");
        return card;
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }
        loginBtn.setDisable(true);
        errorLabel.setText("");

        ApiClient.getInstance().login(username, password)
                .whenComplete((token, err) -> Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    if (err != null) {
                        errorLabel.setText("Login failed. Check credentials.");
                    } else {
                        AppState.getInstance().setToken(token);
                        AppState.getInstance().setUsername(username);
                        SocialAiApp.showMain();
                    }
                }));
    }
}
