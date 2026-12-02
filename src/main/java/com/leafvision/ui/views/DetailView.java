package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.mock.MockStore;
import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class DetailView extends VBox {

    private final Router router;
    private final IdentificationResult result;

    public DetailView(Router router, IdentificationResult result) {
        this.router = router;
        this.result = result;
        getStyleClass().add("page");
        setSpacing(20);

        Label name = UiUtils.label(result.getCommonName(), "detail-name");
        Label scientific = UiUtils.label(result.getScientificName(), "scientific-large");

        VBox rows = new VBox(
                infoRow(Icons.CALENDAR, UiUtils.longDate(result.getCreatedAt())),
                infoRow(Icons.USER, result.getUsername()),
                infoRow(Icons.IMAGE, result.getImageWidth() + " × " + result.getImageHeight()),
                infoRow(Icons.CHIP, "Modelo " + result.getModelVersion()));

        VBox info = new VBox(12, new VBox(2, name, scientific),
                UiUtils.confidencePill(result.getConfidence(), true), rows);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox top = new HBox(28, UiUtils.resultImage(result, 240, 240, 12), info);
        top.setAlignment(Pos.TOP_LEFT);

        Button delete = UiUtils.button("Eliminar", Icons.TRASH, "btn", "btn-danger-outline", "btn-large");
        delete.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(delete, Priority.ALWAYS);
        delete.setOnAction(e -> confirmDelete());

        Button export = UiUtils.button("Exportar", Icons.DOWNLOAD, "btn", "btn-primary-outline", "btn-large");
        export.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(export, Priority.ALWAYS);
        export.setOnAction(e -> export());

        VBox card = new VBox(24, top, new HBox(16, delete, export));
        card.getStyleClass().add("card");

        getChildren().addAll(UiUtils.backButton("Volver al historial", router::showHistory), card);
    }

    private HBox infoRow(String icon, String text) {
        HBox row = new HBox(14, Icons.icon(icon, 20, "info-icon"), new Label(text));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("detail-row");
        return row;
    }

    private void confirmDelete() {
        ButtonType yes = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminará el análisis de " + result.getCommonName()
                + " de tu historial. Esta acción no se puede deshacer.", yes, no);
        alert.initOwner(router.getStage());
        alert.setTitle("Eliminar análisis");
        alert.setHeaderText("¿Eliminar este análisis?");

        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isPresent() && answer.get() == yes) {
            MockStore.get().delete(result);
            router.showHistory();
        }
    }

    // Exporta los datos del analisis a un archivo de texto
    private void export() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportar análisis");
        chooser.setInitialFileName(result.getCommonName().toLowerCase().replace(' ', '_')
                + "_" + result.getCreatedAt().toLocalDate() + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Texto", "*.txt"));

        File file = chooser.showSaveDialog(router.getStage());
        if (file == null) {
            return;
        }

        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            out.println("LeafVision - Resultado del análisis");
            out.println();
            out.println("Especie: " + result.getCommonName());
            out.println("Nombre científico: " + result.getScientificName());
            out.println("Confianza: " + UiUtils.percent(result.getConfidence()));
            out.println("Fecha: " + UiUtils.longDate(result.getCreatedAt()));
            out.println("Usuario: " + result.getUsername());
            out.println("Resolución: " + result.getImageWidth() + " x " + result.getImageHeight());
            out.println("Modelo: " + result.getModelVersion());
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "No se ha podido guardar el archivo.");
            alert.initOwner(router.getStage());
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }
}
