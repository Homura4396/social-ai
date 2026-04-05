package com.socialai.desktop.view;

import com.socialai.desktop.AppState;
import com.socialai.desktop.SocialAiApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainView extends BorderPane {

    private final StackPane contentArea = new StackPane();

    public MainView() {
        setTop(buildNavBar());
        setCenter(contentArea);
        showLanding();
    }

    // ── Navigation bar ────────────────────────────────────────────────────────

    private HBox buildNavBar() {
        Label logo = new Label("Social AI");
        logo.setFont(Font.font("Roboto", FontWeight.BOLD, 22));
        logo.setTextFill(Color.WHITE);

        Button homeBtn       = navButton("Home",       () -> showLanding());
        Button collectionBtn = navButton("Collection", () -> showCollection());
        Button jobsBtn       = navButton("Job Tracker",() -> showJobTracker());

        Label userLabel = new Label("👤 " + AppState.getInstance().getUsername());
        userLabel.setTextFill(Color.LIGHTGRAY);
        userLabel.setFont(Font.font(13));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #f87171; -fx-cursor: hand; -fx-font-size: 13;");
        logoutBtn.setOnAction(e -> {
            AppState.getInstance().logout();
            SocialAiApp.showLogin();
        });

        HBox left  = new HBox(24, logo, homeBtn, collectionBtn, jobsBtn);
        left.setAlignment(Pos.CENTER_LEFT);
        HBox right = new HBox(16, userLabel, logoutBtn);
        right.setAlignment(Pos.CENTER_RIGHT);

        HBox nav = new HBox();
        nav.setPadding(new Insets(0, 24, 0, 24));
        nav.setPrefHeight(60);
        nav.setAlignment(Pos.CENTER);
        nav.setBackground(new Background(new BackgroundFill(Color.web("#1e1e2e"), null, null)));

        HBox.setHgrow(left, Priority.ALWAYS);
        nav.getChildren().addAll(left, right);
        return nav;
    }

    private Button navButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 14;");
        btn.setOnAction(e -> action.run());
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #3b3b5c; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 14; -fx-background-radius: 6;"));
        btn.setOnMouseExited (e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 14;"));
        return btn;
    }

    // ── Content switching ─────────────────────────────────────────────────────

    public void showLanding()    { contentArea.getChildren().setAll(new LandingView()); }
    public void showCollection() { contentArea.getChildren().setAll(new CollectionView()); }
    public void showJobTracker() { contentArea.getChildren().setAll(new JobTrackerView()); }
}
