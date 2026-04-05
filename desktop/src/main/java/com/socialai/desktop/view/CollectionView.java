package com.socialai.desktop.view;

import com.socialai.desktop.ApiClient;
import com.socialai.desktop.model.Post;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

public class CollectionView extends BorderPane {

    private final TextField       searchField  = new TextField();
    private final ComboBox<String> searchType  = new ComboBox<>();
    private final FlowPane        imageGrid    = new FlowPane(8, 8);
    private final VBox            videoList    = new VBox(12);
    private final Label           statusLabel  = new Label();
    private List<Post>            currentPosts = List.of();

    public CollectionView() {
        setTop(buildToolbar());
        TabPane tabs = buildTabs();
        setCenter(tabs);
        fetchPosts(null, null);
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private VBox buildToolbar() {
        searchField.setPromptText("Search...");
        searchField.setPrefWidth(260);
        searchField.setPrefHeight(36);

        searchType.getItems().addAll("All", "By User", "By Keyword");
        searchType.setValue("All");
        searchType.setPrefHeight(36);

        Button searchBtn = new Button("Search");
        styleBtn(searchBtn, "#6366f1");
        searchBtn.setOnAction(e -> doSearch());

        Button uploadBtn = new Button("⬆ Upload");
        styleBtn(uploadBtn, "#22c55e");
        uploadBtn.setOnAction(e -> doUpload());

        statusLabel.setTextFill(Color.SALMON);

        HBox toolbar = new HBox(10, searchType, searchField, searchBtn, uploadBtn, statusLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12, 16, 8, 16));

        VBox top = new VBox(toolbar);
        top.setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");
        return top;
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private TabPane buildTabs() {
        imageGrid.setPadding(new Insets(12));

        ScrollPane imageScroll = new ScrollPane(imageGrid);
        imageScroll.setFitToWidth(true);

        videoList.setPadding(new Insets(12));
        ScrollPane videoScroll = new ScrollPane(videoList);
        videoScroll.setFitToWidth(true);

        Tab imgTab   = new Tab("Images", imageScroll);
        Tab videoTab = new Tab("Videos", videoScroll);
        imgTab.setClosable(false);
        videoTab.setClosable(false);

        TabPane tabs = new TabPane(imgTab, videoTab);
        return tabs;
    }

    // ── Fetch & render ────────────────────────────────────────────────────────

    private void fetchPosts(String user, String keyword) {
        statusLabel.setText("");
        ApiClient.getInstance().searchPosts(user, keyword)
                .whenComplete((posts, err) -> Platform.runLater(() -> {
                    if (err != null) { statusLabel.setText("Failed to load posts."); return; }
                    currentPosts = posts;
                    renderImages(posts.stream().filter(p -> "image".equals(p.getType())).toList());
                    renderVideos(posts.stream().filter(p -> "video".equals(p.getType())).toList());
                }));
    }

    private void renderImages(List<Post> images) {
        imageGrid.getChildren().clear();
        if (images.isEmpty()) {
            imageGrid.getChildren().add(new Label("No images."));
            return;
        }
        for (Post post : images) {
            String url = ApiClient.BASE_URL + post.getUrl();
            Image  img = new Image(url, 150, 150, true, true, true);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(150);
            iv.setFitHeight(150);
            iv.setPreserveRatio(false);

            StackPane tile = new StackPane(iv);
            tile.setStyle("-fx-cursor: hand; -fx-border-color: #ddd; -fx-border-width: 1;");
            tile.setPrefSize(150, 150);
            tile.setOnMouseClicked(e -> openImageDetail(post, img));
            imageGrid.getChildren().add(tile);
        }
    }

    private void renderVideos(List<Post> videos) {
        videoList.getChildren().clear();
        if (videos.isEmpty()) {
            videoList.getChildren().add(new Label("No videos."));
            return;
        }
        for (Post post : videos) {
            String uri = ApiClient.BASE_URL + post.getUrl();
            try {
                Media       media  = new Media(uri);
                MediaPlayer player = new MediaPlayer(media);
                MediaView   mv     = new MediaView(player);
                mv.setFitWidth(480);
                mv.setFitHeight(270);
                mv.setPreserveRatio(true);

                Button playBtn  = new Button("▶ Play");
                Button pauseBtn = new Button("⏸ Pause");
                Button delBtn   = new Button("🗑 Delete");
                styleBtn(playBtn,  "#6366f1");
                styleBtn(pauseBtn, "#f59e0b");
                styleBtn(delBtn,   "#ef4444");

                playBtn .setOnAction(e -> player.play());
                pauseBtn.setOnAction(e -> player.pause());
                delBtn  .setOnAction(e -> doDeletePost(post));

                Label caption = new Label(post.getUser() + ": " + post.getMessage());
                caption.setStyle("-fx-font-size: 12; -fx-text-fill: #555;");

                HBox controls = new HBox(8, playBtn, pauseBtn, delBtn);
                VBox card = new VBox(8, mv, caption, controls);
                card.setPadding(new Insets(8));
                card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-background-radius: 8; -fx-border-radius: 8;");
                videoList.getChildren().add(card);
            } catch (Exception ex) {
                Label err = new Label("Cannot play: " + post.getUrl());
                videoList.getChildren().add(err);
            }
        }
    }

    // ── Image detail dialog ───────────────────────────────────────────────────

    private void openImageDetail(Post post, Image img) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(post.getUser() + ": " + post.getMessage());

        ImageView full = new ImageView(img);
        full.setFitWidth(600);
        full.setFitHeight(600);
        full.setPreserveRatio(true);

        Label caption = new Label(post.getUser() + ": " + post.getMessage());

        Button delBtn = new Button("🗑 Delete Image");
        styleBtn(delBtn, "#ef4444");
        delBtn.setOnAction(e -> { doDeletePost(post); dialog.close(); });

        Button closeBtn = new Button("Close");
        closeBtn.setOnAction(e -> dialog.close());

        HBox btnRow = new HBox(12, delBtn, closeBtn);
        btnRow.setAlignment(Pos.CENTER);

        VBox layout = new VBox(12, full, caption, btnRow);
        layout.setPadding(new Insets(16));
        layout.setAlignment(Pos.CENTER);

        dialog.setScene(new Scene(layout));
        dialog.showAndWait();
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void doSearch() {
        String type    = searchType.getValue();
        String keyword = searchField.getText().trim();
        if ("By User".equals(type))    fetchPosts(keyword, null);
        else if ("By Keyword".equals(type)) fetchPosts(null, keyword);
        else fetchPosts(null, null);
    }

    private void doUpload() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Image or Video");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif"),
                new FileChooser.ExtensionFilter("Videos", "*.mp4", "*.mov", "*.avi")
        );
        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file == null) return;

        TextInputDialog msgDialog = new TextInputDialog("My post");
        msgDialog.setHeaderText("Add a caption:");
        String message = msgDialog.showAndWait().orElse("").trim();
        if (message.isEmpty()) message = file.getName();

        String finalMessage = message;
        try {
            byte[] bytes       = Files.readAllBytes(file.toPath());
            String contentType = detectContentType(file.getName());
            statusLabel.setTextFill(Color.GRAY);
            statusLabel.setText("Uploading...");
            ApiClient.getInstance().uploadPost(finalMessage, bytes, file.getName(), contentType)
                    .whenComplete((post, err) -> Platform.runLater(() -> {
                        if (err != null) { statusLabel.setTextFill(Color.SALMON); statusLabel.setText("Upload failed."); }
                        else { statusLabel.setTextFill(Color.GREEN); statusLabel.setText("Uploaded!"); fetchPosts(null, null); }
                    }));
        } catch (Exception ex) {
            statusLabel.setText("Could not read file.");
        }
    }

    private void doDeletePost(Post post) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete this post?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                ApiClient.getInstance().deletePost(post.getId())
                        .whenComplete((v, err) -> Platform.runLater(() -> {
                            if (err != null) statusLabel.setText("Delete failed.");
                            else fetchPosts(null, null);
                        }));
            }
        });
    }

    // ── Util ──────────────────────────────────────────────────────────────────

    private void styleBtn(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 13;");
    }

    private String detectContentType(String name) {
        name = name.toLowerCase();
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".png"))  return "image/png";
        if (name.endsWith(".gif"))  return "image/gif";
        if (name.endsWith(".mp4"))  return "video/mp4";
        if (name.endsWith(".mov"))  return "video/quicktime";
        return "application/octet-stream";
    }
}
