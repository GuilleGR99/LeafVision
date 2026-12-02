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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProfileView extends VBox {

    public ProfileView(Router router) {
        getStyleClass().add("page");
        setSpacing(20);

        MockStore store = MockStore.get();
        String user = store.getCurrentUser();
        List<IdentificationResult> history = store.getHistory();

        Label initial = new Label(user.substring(0, 1).toUpperCase());
        initial.getStyleClass().add("avatar-text");
        StackPane avatar = new StackPane(initial);
        avatar.getStyleClass().add("avatar");

        String since = store.getRegistrationDate()
                .format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", UiUtils.SPANISH));

        VBox names = new VBox(4, UiUtils.label(user, "detail-name"),
                UiUtils.label("Miembro desde el " + since, "muted"));

        HBox header = new HBox(20, avatar, names);
        header.setAlignment(Pos.CENTER_LEFT);

        int high = 0;
        for (IdentificationResult item : history) {
            if (!UiUtils.isLowConfidence(item.getConfidence())) {
                high++;
            }
        }

        HBox stats = new HBox(16,
                stat(String.valueOf(history.size()), "Análisis guardados"),
                stat(String.valueOf(high), "Con confianza alta"),
                stat(String.valueOf(history.size() - high), "Con confianza baja"));

        Button logout = UiUtils.button("Cerrar sesión", Icons.LOGOUT, "btn", "btn-danger-outline");
        logout.setOnAction(e -> router.logout());

        VBox card = new VBox(24, header, stats, logout);
        card.getStyleClass().add("card");

        getChildren().addAll(new VBox(4, UiUtils.label("Perfil", "page-title"),
                UiUtils.label("Información de tu cuenta", "page-subtitle")), card);
    }

    private VBox stat(String value, String text) {
        VBox box = new VBox(2, UiUtils.label(value, "stat-value"), UiUtils.label(text, "muted"));
        box.getStyleClass().add("stat-box");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }
}
