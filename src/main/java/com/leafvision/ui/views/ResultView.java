package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.mock.MockStore;
import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ResultView extends VBox {

    public ResultView(Router router, IdentificationResult result) {
        getStyleClass().add("page");
        setSpacing(20);

        boolean low = UiUtils.isLowConfidence(result.getConfidence());

        HBox badge;
        if (low) {
            badge = new HBox(8, Icons.icon(Icons.ALERT, 18, "warning-icon"),
                    UiUtils.label("Identificación con baja confianza", "badge-warning"));
        } else {
            badge = new HBox(8, Icons.icon(Icons.CHECK_CIRCLE, 18, "success-icon"),
                    UiUtils.label("Planta identificada", "badge-success"));
        }
        badge.setAlignment(Pos.CENTER_LEFT);

        Label name = UiUtils.label(result.getCommonName(), "result-name");
        Label scientific = UiUtils.label(result.getScientificName(), "scientific");

        VBox info = new VBox(10, badge, new VBox(2, name, scientific),
                UiUtils.confidencePill(result.getConfidence(), true));

        if (low) {
            Label warning = UiUtils.label("La predicción no es concluyente. La imagen podría "
                    + "corresponder a esta especie, pero se recomienda capturar otra foto "
                    + "con mayor calidad.", "muted");
            warning.setWrapText(true);
            info.getChildren().add(warning);
        }
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox top = new HBox(28, UiUtils.resultImage(result, 240, 240, 12), info);
        top.setAlignment(Pos.TOP_LEFT);

        VBox card = new VBox(22, top);
        card.getStyleClass().add("card");

        if (!low) {
            Label description = UiUtils.label(result.getDescription(), "description");
            description.setWrapText(true);
            card.getChildren().add(description);
        }

        Button save = UiUtils.button(low ? "Guardar resultado" : "Guardar en historial",
                Icons.BOOKMARK, "btn", "btn-secondary");
        save.setOnAction(e -> {
            MockStore.get().save(result);
            markSaved(save);
        });
        if (MockStore.get().isSaved(result)) {
            markSaved(save);
        }

        Button other;
        if (low) {
            other = UiUtils.button("Intentar de nuevo", Icons.CAMERA, "btn", "btn-primary");
        } else {
            other = UiUtils.button("Nueva imagen", Icons.CAMERA, "btn", "btn-secondary");
        }
        other.setOnAction(e -> router.showAnalyze());

        HBox buttons = low ? new HBox(12, other, save) : new HBox(12, save, other);
        card.getChildren().add(buttons);

        getChildren().addAll(UiUtils.backButton("Volver", router::showAnalyze), card);
    }

    private void markSaved(Button button) {
        button.setText("Guardado en historial");
        button.setGraphic(Icons.icon(Icons.CHECK, 18));
        button.setDisable(true);
    }
}
