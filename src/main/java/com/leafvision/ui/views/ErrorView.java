package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.io.File;

public class ErrorView extends VBox {

    public ErrorView(Router router, File file, String code, String message) {
        getStyleClass().add("page");
        setSpacing(20);

        Label title = UiUtils.label("No se ha podido analizar la imagen", "error-title");
        Label text = UiUtils.label("Ha ocurrido un error al procesar la imagen. Inténtalo de "
                + "nuevo más tarde o selecciona otra imagen.", "error-text");
        text.setWrapText(true);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setMaxWidth(420);

        Label details = UiUtils.label("Código: " + code + "\n" + message, "error-details");
        details.setWrapText(true);
        details.setManaged(false);
        details.setVisible(false);

        Button toggle = new Button("Ver detalles");
        toggle.setGraphic(Icons.icon(Icons.ARROW_RIGHT, 16));
        toggle.setContentDisplay(ContentDisplay.RIGHT);
        toggle.getStyleClass().addAll("btn", "btn-danger-outline");
        toggle.setOnAction(e -> {
            boolean show = !details.isVisible();
            details.setVisible(show);
            details.setManaged(show);
            toggle.setText(show ? "Ocultar detalles" : "Ver detalles");
        });

        Button retry = UiUtils.button("Reintentar", Icons.REFRESH, "btn", "btn-primary");
        retry.setOnAction(e -> router.showLoading(file));

        Button other = UiUtils.button("Seleccionar otra imagen", Icons.IMAGE, "btn", "btn-secondary");
        other.setOnAction(e -> router.showAnalyze());

        HBox buttons = new HBox(12, retry, other);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(16, Icons.icon(Icons.X_CIRCLE, 64, "error-icon"),
                title, text, toggle, details, buttons);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().addAll("card", "error-card");

        getChildren().addAll(UiUtils.backButton("Volver", router::showAnalyze), card);
    }
}
