package com.leafvision.ui.views;

import com.leafvision.ui.Icons;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// Base para las pantallas de inicio de sesion y registro
public abstract class AuthView extends HBox {

    protected final VBox form = new VBox(14);

    protected AuthView() {
        getStyleClass().add("auth-view");

        Label title = new Label("LeafVision");
        title.getStyleClass().add("auth-brand-title");
        Label subtitle = new Label("Identificación de Especies Vegetales");
        subtitle.getStyleClass().add("auth-brand-subtitle");
        Label text = new Label("Fotografía una planta y descubre de qué especie se trata "
                + "gracias a un modelo de visión artificial.");
        text.getStyleClass().add("auth-brand-text");
        text.setWrapText(true);

        VBox brand = new VBox(14, Icons.leaf(72), title, subtitle, text);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setMaxWidth(340);

        StackPane left = new StackPane(brand);
        left.getStyleClass().add("auth-side");
        left.setPrefWidth(440);
        left.setMinWidth(380);

        form.getStyleClass().addAll("card", "auth-card");
        form.setMaxWidth(380);
        form.setMinWidth(340);
        form.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane right = new StackPane(form);
        right.getStyleClass().add("auth-main");
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(left, right);
    }

    protected Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    protected VBox field(String text, javafx.scene.Node input) {
        return new VBox(6, fieldLabel(text), input);
    }
}
