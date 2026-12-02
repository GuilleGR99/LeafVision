package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.ImageValidator;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

public class AnalyzeView extends VBox {

    private final Router router;
    private final VBox card = new VBox();
    private final Label error = new Label();

    public AnalyzeView(Router router) {
        this.router = router;
        getStyleClass().add("page");
        setSpacing(20);

        Label title = UiUtils.label("Analizar imagen", "page-title");
        Label subtitle = UiUtils.label("Selecciona o arrastra una foto de la planta que quieres identificar",
                "page-subtitle");

        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);

        error.getStyleClass().add("form-error");
        error.setWrapText(true);

        getChildren().addAll(new VBox(4, title, subtitle), card);
        showDropZone();
    }

    // Estado inicial: zona para soltar o seleccionar la imagen
    private void showDropZone() {
        Label text = UiUtils.label("Arrastra una imagen aquí", "drop-title");
        Label or = UiUtils.label("o elige una de estas opciones", "muted");

        Button select = UiUtils.button("Seleccionar imagen", Icons.IMAGE, "btn", "btn-primary");
        select.setOnAction(e -> chooseFile());

        Button camera = UiUtils.button("Usar cámara", Icons.CAMERA, "btn", "btn-secondary");
        camera.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.initOwner(router.getStage());
            alert.setTitle("Cámara");
            alert.setHeaderText(null);
            alert.setContentText("La captura con cámara todavía no está disponible.");
            alert.showAndWait();
        });

        HBox buttons = new HBox(12, select, camera);
        buttons.setAlignment(Pos.CENTER);

        Label hint = UiUtils.label("Formatos JPG o PNG · Tamaño máximo 10 MB", "hint");

        VBox drop = new VBox(12, Icons.icon(Icons.UPLOAD, 44, "drop-icon"), text, or, buttons, hint);
        drop.setAlignment(Pos.CENTER);
        drop.getStyleClass().add("drop-zone");
        VBox.setVgrow(drop, Priority.ALWAYS);

        drop.setOnDragOver(this::onDragOver);
        drop.setOnDragEntered(e -> drop.getStyleClass().add("drag-over"));
        drop.setOnDragExited(e -> drop.getStyleClass().remove("drag-over"));
        drop.setOnDragDropped(e -> {
            boolean ok = e.getDragboard().hasFiles();
            if (ok) {
                loadFile(e.getDragboard().getFiles().get(0));
            }
            e.setDropCompleted(ok);
            e.consume();
        });

        card.getChildren().setAll(drop);
        if (error.getText() != null && !error.getText().isEmpty()) {
            card.getChildren().add(error);
        }
        card.setSpacing(12);
    }

    // Estado con la imagen elegida antes de enviarla
    private void showPreview(File file, Image image) {
        Label name = UiUtils.label(file.getName(), "preview-name");
        name.setWrapText(true);

        VBox details = new VBox(10,
                UiUtils.label("Imagen seleccionada", "badge-success"),
                name,
                infoLine(Icons.IMAGE, (int) image.getWidth() + " × " + (int) image.getHeight() + " px"),
                infoLine(Icons.DOWNLOAD, UiUtils.fileSize(file.length())));

        Label tip = UiUtils.label("Comprueba que la planta se ve con claridad y que solo "
                + "aparece una especie en la foto.", "muted");
        tip.setWrapText(true);

        Button analyze = UiUtils.button("Analizar", Icons.ARROW_RIGHT, "btn", "btn-primary");
        analyze.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        analyze.setOnAction(e -> router.showLoading(file));

        Button change = UiUtils.button("Cambiar imagen", Icons.REFRESH, "btn", "btn-secondary");
        change.setOnAction(e -> chooseFile());

        HBox buttons = new HBox(12, analyze, change);

        VBox info = new VBox(18, details, tip, buttons);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox content = new HBox(28, UiUtils.coverImage(image, 320, 300, 12), info);
        content.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().setAll(content);
    }

    private HBox infoLine(String icon, String text) {
        HBox line = new HBox(10, Icons.icon(icon, 18, "info-icon"), new Label(text));
        line.setAlignment(Pos.CENTER_LEFT);
        line.getStyleClass().add("info-line");
        return line;
    }

    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (JPG, PNG)", "*.jpg", "*.jpeg", "*.png",
                        "*.JPG", "*.JPEG", "*.PNG"));

        File file = chooser.showOpenDialog(router.getStage());
        if (file != null) {
            loadFile(file);
        }
    }

    private void loadFile(File file) {
        String message = ImageValidator.validate(file);

        if (message != null) {
            error.setText(message);
            showDropZone();
            return;
        }

        error.setText("");
        showPreview(file, new Image(file.toURI().toString()));
    }

    private void onDragOver(DragEvent e) {
        if (e.getDragboard().hasFiles()) {
            e.acceptTransferModes(TransferMode.COPY);
        }
        e.consume();
    }
}
