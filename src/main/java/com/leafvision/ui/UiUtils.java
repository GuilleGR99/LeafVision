package com.leafvision.ui;

import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class UiUtils {

    public static final Locale SPANISH = new Locale("es", "ES");

    // Por debajo de este valor se avisa de baja confianza
    public static final double LOW_CONFIDENCE = 0.70;

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", SPANISH);
    private static final DateTimeFormatter LONG_DATE =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy, HH:mm", SPANISH);

    private UiUtils() {
    }

    public static String percent(double confidence) {
        return String.format(SPANISH, "%.1f %%", confidence * 100);
    }

    public static String shortDate(LocalDateTime date) {
        return SHORT_DATE.format(date).replace(".", "");
    }

    public static String longDate(LocalDateTime date) {
        return LONG_DATE.format(date);
    }

    public static String fileSize(long bytes) {
        if (bytes < 1024 * 1024) {
            return String.format(SPANISH, "%.0f KB", bytes / 1024.0);
        }
        return String.format(SPANISH, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    public static boolean isLowConfidence(double confidence) {
        return confidence < LOW_CONFIDENCE;
    }

    public static Label confidencePill(double confidence, boolean withText) {
        String text = withText ? "Confianza: " + percent(confidence) : percent(confidence);
        Label pill = new Label(text);
        pill.getStyleClass().add("pill");
        pill.getStyleClass().add(isLowConfidence(confidence) ? "pill-warning" : "pill-success");
        return pill;
    }

    public static Button button(String text, String iconPath, String... styleClasses) {
        Button button = new Button(text);
        if (iconPath != null) {
            button.setGraphic(Icons.icon(iconPath, 18));
        }
        button.getStyleClass().addAll(styleClasses);
        return button;
    }

    // Boton "<- Volver" de la cabecera
    public static Button backButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setGraphic(Icons.icon(Icons.ARROW_LEFT, 20));
        button.getStyleClass().add("back-button");
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    public static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    // Imagen recortada para rellenar el hueco, con esquinas redondeadas
    public static Node coverImage(Image image, double width, double height, double radius) {
        ImageView view = new ImageView(image);
        view.setSmooth(true);
        view.setFitWidth(width);
        view.setFitHeight(height);

        double imgW = image.getWidth();
        double imgH = image.getHeight();
        double scale = Math.max(width / imgW, height / imgH);
        double viewW = width / scale;
        double viewH = height / scale;
        view.setViewport(new Rectangle2D((imgW - viewW) / 2, (imgH - viewH) / 2, viewW, viewH));

        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        view.setClip(clip);
        return view;
    }

    // Imagen del analisis o, si no hay archivo, un recuadro con una hoja
    public static Node resultImage(IdentificationResult result, double width,
                                   double height, double radius) {
        File file = result.getImageFile();

        if (file != null && file.exists()) {
            Image image = new Image(file.toURI().toString());
            if (!image.isError()) {
                return coverImage(image, width, height, radius);
            }
        }

        return placeholder(width, height, radius);
    }

    public static Node placeholder(double width, double height, double radius) {
        StackPane box = new StackPane(Icons.leaf(Math.min(width, height) * 0.45));
        box.getStyleClass().add("image-placeholder");
        box.setMinSize(width, height);
        box.setPrefSize(width, height);
        box.setMaxSize(width, height);
        box.setStyle("-fx-background-radius: " + radius + ";");
        return box;
    }
}
