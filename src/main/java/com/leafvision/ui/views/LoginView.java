package com.leafvision.ui.views;

import com.leafvision.ui.Router;
import com.leafvision.ui.mock.MockStore;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class LoginView extends AuthView {

    public LoginView(Router router, String message) {
        Label title = new Label("Iniciar sesión");
        title.getStyleClass().add("card-title");
        Label subtitle = new Label("Accede con tu cuenta para analizar plantas");
        subtitle.getStyleClass().add("muted");

        TextField username = new TextField();
        username.setPromptText("Nombre de usuario");
        PasswordField password = new PasswordField();
        password.setPromptText("Contraseña");

        Label info = new Label();
        info.setWrapText(true);
        info.setManaged(false);
        info.setVisible(false);

        if (message != null) {
            showMessage(info, message, "form-success");
        }

        Button login = new Button("Entrar");
        login.getStyleClass().addAll("btn", "btn-primary");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);

        login.setOnAction(e -> {
            String user = username.getText().trim();

            if (user.isEmpty() || password.getText().isEmpty()) {
                showMessage(info, "Introduce el usuario y la contraseña.", "form-error");
                return;
            }

            if (MockStore.get().login(user, password.getText())) {
                router.showHome();
            } else {
                showMessage(info, "Usuario o contraseña incorrectos.", "form-error");
                password.clear();
            }
        });

        Hyperlink register = new Hyperlink("Regístrate");
        register.setOnAction(e -> router.showRegister());
        HBox footer = new HBox(4, new Label("¿No tienes cuenta?"), register);
        footer.setAlignment(Pos.CENTER);
        footer.getStyleClass().add("auth-footer");

        form.getChildren().addAll(title, subtitle,
                field("Usuario", username),
                field("Contraseña", password),
                info, login, footer);
    }

    static void showMessage(Label label, String text, String styleClass) {
        label.setText(text);
        label.getStyleClass().removeAll("form-error", "form-success");
        label.getStyleClass().add(styleClass);
        label.setManaged(true);
        label.setVisible(true);
    }
}
