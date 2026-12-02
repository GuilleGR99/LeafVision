package com.leafvision.ui.views;

import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.mock.MockClassifier;
import com.leafvision.ui.model.PredictionResponse;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.File;

public class LoadingView extends VBox {

    private static final int STEPS = 50;

    private final Timeline timeline;

    public LoadingView(Router router, File file) {
        getStyleClass().add("page");
        setSpacing(20);

        Image image = new Image(file.toURI().toString());

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.getStyleClass().add("loading-indicator");
        spinner.setMaxSize(44, 44);
        spinner.setPrefSize(44, 44);

        Label title = UiUtils.label("Analizando imagen…", "card-title");
        Label text = UiUtils.label("Procesando la imagen con el modelo de visión artificial", "muted");
        text.setWrapText(true);

        ProgressBar bar = new ProgressBar(0);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label percent = UiUtils.label("0 %", "progress-label");
        HBox progress = new HBox(12, bar, percent);
        progress.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(14, spinner, title, text, progress);
        info.setAlignment(Pos.CENTER_LEFT);
        info.setMaxWidth(380);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox content = new HBox(32, UiUtils.coverImage(image, 260, 260, 12), info);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getStyleClass().add("card");

        // Simulacion del tiempo de respuesta del servidor
        timeline = new Timeline(new KeyFrame(Duration.millis(50), e -> {
            double value = Math.min(1, bar.getProgress() + 1.0 / STEPS);
            bar.setProgress(value);
            percent.setText(Math.round(value * 100) + " %");
        }));
        timeline.setCycleCount(STEPS);
        timeline.setOnFinished(e -> {
            PredictionResponse response = MockClassifier.classify(
                    file, (int) image.getWidth(), (int) image.getHeight());

            if (response.isSuccess()) {
                router.showResult(response.getResult());
            } else {
                router.showError(file, response.getErrorCode(), response.getMessage());
            }
        });

        getChildren().addAll(UiUtils.backButton("Volver", () -> {
            timeline.stop();
            router.showAnalyze();
        }), content);

        timeline.play();
    }
}
