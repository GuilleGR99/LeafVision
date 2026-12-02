package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.mock.MockStore;
import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class HistoryView extends VBox {

    public HistoryView(Router router) {
        getStyleClass().add("page");
        setSpacing(20);

        List<IdentificationResult> history = MockStore.get().getHistory();

        VBox card = new VBox();
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);

        if (history.isEmpty()) {
            Button analyze = UiUtils.button("Analizar una planta", Icons.CAMERA, "btn", "btn-primary");
            analyze.setOnAction(e -> router.showAnalyze());

            VBox empty = new VBox(12, Icons.icon(Icons.HISTORY, 48, "empty-icon"),
                    UiUtils.label("Tu historial está vacío", "card-title"),
                    UiUtils.label("Los análisis que guardes aparecerán aquí.", "muted"),
                    analyze);
            empty.setAlignment(Pos.CENTER);
            VBox.setVgrow(empty, Priority.ALWAYS);
            card.getChildren().add(empty);
        } else {
            ScrollPane scroll = new ScrollPane(new HistoryTable(history, router::showDetail));
            scroll.setFitToWidth(true);
            scroll.getStyleClass().add("page-scroll");
            VBox.setVgrow(scroll, Priority.ALWAYS);
            card.getChildren().add(scroll);
        }

        getChildren().addAll(UiUtils.backButton("Volver", router::showHome), card);
    }
}
