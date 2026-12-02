package com.leafvision.ui.views;

import com.leafvision.ui.Icons;
import com.leafvision.ui.Router;
import com.leafvision.ui.UiUtils;
import com.leafvision.ui.mock.MockStore;
import com.leafvision.ui.model.IdentificationResult;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class HomeView extends ScrollPane {

    public HomeView(Router router) {
        getStyleClass().add("page-scroll");
        setFitToWidth(true);

        MockStore store = MockStore.get();
        List<IdentificationResult> history = store.getHistory();

        Label title = UiUtils.label("Hola, " + store.getCurrentUser(), "page-title");
        Label subtitle = UiUtils.label("¿Qué planta quieres identificar hoy?", "page-subtitle");

        // Bloque principal con acceso directo al analisis
        Label heroTitle = UiUtils.label("Identifica una planta", "hero-title");
        Label heroText = UiUtils.label("Selecciona una foto JPG o PNG de una sola planta y el "
                + "modelo te dirá de qué especie se trata.", "hero-text");
        heroText.setWrapText(true);
        Button analyze = UiUtils.button("Analizar imagen", Icons.CAMERA, "btn", "btn-light");
        analyze.setOnAction(e -> router.showAnalyze());

        VBox heroInfo = new VBox(10, heroTitle, heroText, analyze);
        HBox.setHgrow(heroInfo, Priority.ALWAYS);
        HBox hero = new HBox(24, heroInfo, Icons.leaf(96));
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.getStyleClass().add("hero");

        // Resumen
        String average = "—";
        String last = "—";
        if (!history.isEmpty()) {
            double sum = 0;
            for (IdentificationResult item : history) {
                sum += item.getConfidence();
            }
            average = UiUtils.percent(sum / history.size());
            last = history.get(0).getCommonName();
        }

        HBox stats = new HBox(16,
                stat(Icons.HISTORY, String.valueOf(history.size()), "Análisis guardados"),
                stat(Icons.CHECK_CIRCLE, average, "Confianza media"),
                stat(Icons.IMAGE, last, "Última identificación"));

        // Ultimos analisis
        Label recentTitle = UiUtils.label("Últimos análisis", "section-title");
        Hyperlink all = new Hyperlink("Ver historial");
        all.setOnAction(e -> router.showHistory());
        HBox recentHeader = new HBox(recentTitle, UiUtils.spacer(), all);
        recentHeader.setAlignment(Pos.CENTER_LEFT);

        VBox recent = new VBox(12, recentHeader);
        recent.getStyleClass().add("card");

        if (history.isEmpty()) {
            recent.getChildren().add(UiUtils.label(
                    "Todavía no has guardado ningún análisis.", "muted"));
        } else {
            recent.getChildren().add(new HistoryTable(
                    history.subList(0, Math.min(3, history.size())), router::showDetail));
        }

        VBox page = new VBox(20, new VBox(4, title, subtitle), hero, stats, recent);
        page.getStyleClass().add("page");
        setContent(page);
    }

    private HBox stat(String icon, String value, String text) {
        VBox texts = new VBox(2, UiUtils.label(value, "stat-value"), UiUtils.label(text, "muted"));
        HBox box = new HBox(14, Icons.icon(icon, 26, "stat-icon"), texts);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().addAll("card", "stat-card");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }
}
