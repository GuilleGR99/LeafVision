package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

// Tabla del historial (cabecera + una fila por analisis)
public class HistoryTable extends VBox {

    public HistoryTable(List<IdentificationResult> items,
                        Consumer<IdentificationResult> onSelect) {
        getStyleClass().add("history-table");

        GridPane header = row();
        header.getStyleClass().add("history-header");
        header.add(UiUtils.label("Imagen", "history-header-label"), 0, 0);
        header.add(UiUtils.label("Especie", "history-header-label"), 1, 0);
        header.add(UiUtils.label("Confianza", "history-header-label"), 2, 0);
        header.add(UiUtils.label("Fecha", "history-header-label"), 3, 0);
        getChildren().add(header);

        for (IdentificationResult item : items) {
            getChildren().add(itemRow(item, onSelect));
        }
    }

    private GridPane itemRow(IdentificationResult item,
                             Consumer<IdentificationResult> onSelect) {
        GridPane row = row();
        row.getStyleClass().add("history-row");

        Label name = UiUtils.label(item.getCommonName(), "history-name");
        Label scientific = UiUtils.label(item.getScientificName(), "scientific-small");
        VBox species = new VBox(2, name, scientific);
        species.setAlignment(Pos.CENTER_LEFT);

        row.add(UiUtils.resultImage(item, 64, 50, 6), 0, 0);
        row.add(species, 1, 0);
        row.add(UiUtils.confidencePill(item.getConfidence(), false), 2, 0);
        row.add(UiUtils.label(UiUtils.shortDate(item.getCreatedAt()), "history-date"), 3, 0);
        row.add(Icons.icon(Icons.CHEVRON_RIGHT, 20, "chevron"), 4, 0);

        row.setOnMouseClicked(e -> onSelect.accept(item));
        return row;
    }

    private GridPane row() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setAlignment(Pos.CENTER_LEFT);

        ColumnConstraints image = new ColumnConstraints(76);
        ColumnConstraints species = new ColumnConstraints();
        species.setHgrow(Priority.ALWAYS);
        species.setMinWidth(160);
        ColumnConstraints confidence = new ColumnConstraints(110);
        ColumnConstraints date = new ColumnConstraints(150);
        ColumnConstraints arrow = new ColumnConstraints(24);
        arrow.setHalignment(HPos.RIGHT);

        grid.getColumnConstraints().addAll(image, species, confidence, date, arrow);
        return grid;
    }
}
