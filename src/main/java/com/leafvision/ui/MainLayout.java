package com.leafvision.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

// Estructura comun: menu lateral a la izquierda y contenido a la derecha
public class MainLayout extends BorderPane {

    public enum Section {
        HOME, ANALYZE, HISTORY, PROFILE
    }

    private final Map<Section, Button> menuButtons = new EnumMap<>(Section.class);
    private final StackPane content = new StackPane();

    public MainLayout(Router router) {
        getStyleClass().add("main-layout");

        setLeft(createSidebar(router));

        content.getStyleClass().add("content");
        StackPane center = new StackPane(createLeaves(), content);
        center.getStyleClass().add("content-area");
        setCenter(center);
    }

    public void setContent(Node view, Section section) {
        content.getChildren().setAll(view);

        for (Map.Entry<Section, Button> entry : menuButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("active");
            if (entry.getKey() == section) {
                entry.getValue().getStyleClass().add("active");
            }
        }
    }

    private VBox createSidebar(Router router) {
        Label title = new Label("LeafVision");
        title.getStyleClass().add("brand-title");
        Label subtitle = new Label("Identificación de\nEspecies Vegetales");
        subtitle.getStyleClass().add("brand-subtitle");

        HBox brand = new HBox(10, Icons.leaf(34), new VBox(2, title, subtitle));
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("brand");

        Button home = menuButton("Inicio", Icons.HOME, Section.HOME);
        home.setOnAction(e -> router.showHome());
        Button analyze = menuButton("Analizar", Icons.CAMERA, Section.ANALYZE);
        analyze.setOnAction(e -> router.showAnalyze());
        Button history = menuButton("Historial", Icons.HISTORY, Section.HISTORY);
        history.setOnAction(e -> router.showHistory());
        Button profile = menuButton("Perfil", Icons.USER, Section.PROFILE);
        profile.setOnAction(e -> router.showProfile());

        VBox menu = new VBox(6, home, analyze, history, profile);

        Button logout = new Button("Cerrar sesión");
        logout.setGraphic(Icons.icon(Icons.LOGOUT, 20));
        logout.getStyleClass().add("menu-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> router.logout());

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        VBox sidebar = new VBox(28, brand, menu, space, logout);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button menuButton(String text, String icon, Section section) {
        Button button = new Button(text);
        button.setGraphic(Icons.icon(icon, 20));
        button.getStyleClass().add("menu-button");
        button.setMaxWidth(Double.MAX_VALUE);
        menuButtons.put(section, button);
        return button;
    }

    // Hojas decorativas en la esquina superior derecha
    private Pane createLeaves() {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        Node big = Icons.decorativeLeaf(90, -20, 0.35);
        Node medium = Icons.decorativeLeaf(64, 35, 0.25);
        Node small = Icons.decorativeLeaf(46, -65, 0.22);
        pane.getChildren().addAll(big, medium, small);

        pane.widthProperty().addListener((obs, oldW, w) -> {
            double width = w.doubleValue();
            big.relocate(width - 120, -6);
            medium.relocate(width - 190, 10);
            small.relocate(width - 70, 58);
        });

        return pane;
    }
}
