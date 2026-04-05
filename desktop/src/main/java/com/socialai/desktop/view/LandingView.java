package com.socialai.desktop.view;

import com.socialai.desktop.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.ByteArrayInputStream;

public class LandingView extends ScrollPane {

    private final TextField  promptField   = new TextField();
    private final Button     generateBtn   = new Button("Generate ▶");
    private final Button     uploadBtn     = new Button("⬆ Upload to Collection");
    private final Label      statusLabel   = new Label();
    private final ImageView  previewImage  = new ImageView();
    private final ProgressIndicator spinner = new ProgressIndicator();

    private byte[] generatedBytes;

    public LandingView() {
        setFitToWidth(true);
        setFitToHeight(true);
        setContent(buildContent());
        setStyle("-fx-background: #27272a; -fx-background-color: #27272a;");
    }

    private VBox buildContent() {
        Label title = new Label("Social AI");
        title.setFont(Font.font("Roboto", FontWeight.BOLD, 64));
        title.setTextFill(Color.WHITE);

        Label sub = new Label("Unleash Creativity, Share Memories\nWhere AI Meets Your Imagination!");
        sub.setFont(Font.font(16));
        sub.setTextFill(Color.LIGHTGRAY);
        sub.setTextAlignment(TextAlignment.CENTER);
        sub.setWrapText(true);

        promptField.setPromptText("Enter a detailed description of the photo you want to create...");
        promptField.setPrefWidth(600);
        promptField.setPrefHeight(44);
        promptField.setStyle("-fx-font-size: 14;");

        generateBtn.setPrefHeight(44);
        generateBtn.setPrefWidth(130);
        generateBtn.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-size: 14; -fx-cursor: hand;");
        generateBtn.setOnAction(e -> doGenerate());

        HBox inputRow = new HBox(8, promptField, generateBtn);
        inputRow.setAlignment(Pos.CENTER);
        inputRow.setMaxWidth(760);

        spinner.setVisible(false);
        spinner.setPrefSize(60, 60);

        statusLabel.setTextFill(Color.SALMON);

        previewImage.setFitWidth(512);
        previewImage.setFitHeight(512);
        previewImage.setPreserveRatio(true);
        previewImage.setVisible(false);
        previewImage.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 20, 0, 0, 4);");

        uploadBtn.setVisible(false);
        uploadBtn.setPrefHeight(40);
        uploadBtn.setStyle("-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-size: 14; -fx-cursor: hand;");
        uploadBtn.setOnAction(e -> doUpload());

        VBox content = new VBox(24, title, sub, inputRow, spinner, statusLabel, previewImage, uploadBtn);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(80, 24, 40, 24));
        content.setBackground(new Background(new BackgroundFill(Color.web("#27272a"), null, null)));
        content.setMinHeight(700);
        return content;
    }

    private void doGenerate() {
        String prompt = promptField.getText().trim();
        if (prompt.isEmpty()) { statusLabel.setText("Please enter a description."); return; }

        generateBtn.setDisable(true);
        spinner.setVisible(true);
        previewImage.setVisible(false);
        uploadBtn.setVisible(false);
        statusLabel.setText("");

        ApiClient.getInstance().generateImage(prompt)
                .whenComplete((bytes, err) -> Platform.runLater(() -> {
                    generateBtn.setDisable(false);
                    spinner.setVisible(false);
                    if (err != null) {
                        statusLabel.setText("Generation failed. Please try again.");
                    } else {
                        generatedBytes = bytes;
                        Image img = new Image(new ByteArrayInputStream(bytes));
                        previewImage.setImage(img);
                        previewImage.setVisible(true);
                        uploadBtn.setVisible(true);
                    }
                }));
    }

    private void doUpload() {
        if (generatedBytes == null) return;
        uploadBtn.setDisable(true);
        statusLabel.setText("");

        ApiClient.getInstance()
                .uploadPost("AI generated image", generatedBytes, "generated.png", "image/png")
                .whenComplete((post, err) -> Platform.runLater(() -> {
                    uploadBtn.setDisable(false);
                    if (err != null) {
                        statusLabel.setText("Upload failed.");
                    } else {
                        statusLabel.setTextFill(Color.LIGHTGREEN);
                        statusLabel.setText("Uploaded to Collection!");
                    }
                }));
    }
}
