package com.leafvision.ui;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LeafVisionApp extends Application {

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new StackPane(), 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("css/styles.css").toExternalForm());

        scene.rootProperty().addListener((obs, oldRoot, root) ->
                root.setStyle("-fx-font-family: \"" + fontFamily() + "\";"));

        Router router = new Router(stage, scene);
        router.showLogin();

        stage.setTitle("LeafVision");
        stage.getIcons().add(createIcon(scene));
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    // La fuente por defecto de JavaFX 8 en macOS no tiene negrita ni cursiva
    private static String fontFamily() {
        String[] preferred = {"Segoe UI", "Arial"};

        for (String family : preferred) {
            if (Font.getFamilies().contains(family)) {
                return family;
            }
        }
        return "System";
    }

    // Icono de la ventana generado a partir de la hoja del logotipo
    private Image createIcon(Scene scene) {
        Node leaf = Icons.leaf(64);
        Group group = new Group(leaf);
        Scene iconScene = new Scene(group, Color.TRANSPARENT);
        iconScene.getStylesheets().addAll(scene.getStylesheets());

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return group.snapshot(params, null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
