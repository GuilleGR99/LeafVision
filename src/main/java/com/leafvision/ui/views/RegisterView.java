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

public class RegisterView extends AuthView {

    public RegisterView(Router router) {
        Label title = new Label("Crear cuenta");
        title.getStyleClass().add("card-title");
        Label subtitle = new Label("Regístrate para guardar tu historial de análisis");
        subtitle.getStyleClass().add("muted");

        TextField username = new TextField();
        username.setPromptText("Entre 3 y 50 caracteres");
        PasswordField password = new PasswordField();
        password.setPromptText("Mínimo 8 caracteres");
        PasswordField repeat = new PasswordField();
        repeat.setPromptText("Repite la contraseña");

        Label error = new Label();
        error.setWrapText(true);
        error.setManaged(false);
        error.setVisible(false);

        Button create = new Button("Crear cuenta");
        create.getStyleClass().addAll("btn", "btn-primary");
        create.setMaxWidth(Double.MAX_VALUE);
        create.setDefaultButton(true);

        create.setOnAction(e -> {
            String user = username.getText().trim();
            String message = validate(user, password.getText(), repeat.getText());

            if (message == null && !MockStore.get().register(user, password.getText())) {
                message = "Ese nombre de usuario ya está en uso.";
            }

            if (message != null) {
                LoginView.showMessage(error, message, "form-error");
                return;
            }

            router.showLogin("Cuenta creada correctamente. Ya puedes iniciar sesión.");
        });

        Hyperlink login = new Hyperlink("Inicia sesión");
        login.setOnAction(e -> router.showLogin());
        HBox footer = new HBox(4, new Label("¿Ya tienes cuenta?"), login);
        footer.setAlignment(Pos.CENTER);
        footer.getStyleClass().add("auth-footer");

        form.getChildren().addAll(title, subtitle,
                field("Usuario", username),
                field("Contraseña", password),
                field("Repetir contraseña", repeat),
                error, create, footer);
    }

    // Mismas reglas que se aplicaran en el servicio de usuarios
    private String validate(String user, String password, String repeat) {
        if (user.length() < 3 || user.length() > 50) {
            return "El usuario debe tener entre 3 y 50 caracteres.";
        }
        if (password.length() < 8 || password.length() > 128) {
            return "La contraseña debe tener entre 8 y 128 caracteres.";
        }
        if (!password.equals(repeat)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }
}
