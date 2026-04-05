package com.socialai.desktop;

import com.socialai.desktop.view.LoginView;
import com.socialai.desktop.view.MainView;
import com.socialai.desktop.view.RegisterView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SocialAiApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Social AI");
        stage.setWidth(1200);
        stage.setHeight(800);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        showLogin();
        stage.show();
    }

    public static void showLogin() {
        primaryStage.setScene(new Scene(new LoginView(), 1200, 800));
    }

    public static void showRegister() {
        primaryStage.setScene(new Scene(new RegisterView(), 1200, 800));
    }

    public static void showMain() {
        primaryStage.setScene(new Scene(new MainView(), 1200, 800));
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    public static void main(String[] args) {
        launch(args);
    }
}
