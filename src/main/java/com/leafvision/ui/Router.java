package com.leafvision.ui;

import com.leafvision.ui.mock.MockStore;
import com.leafvision.ui.model.IdentificationResult;
import com.leafvision.ui.views.AnalyzeView;
import com.leafvision.ui.views.DetailView;
import com.leafvision.ui.views.ErrorView;
import com.leafvision.ui.views.HistoryView;
import com.leafvision.ui.views.HomeView;
import com.leafvision.ui.views.LoadingView;
import com.leafvision.ui.views.LoginView;
import com.leafvision.ui.views.ProfileView;
import com.leafvision.ui.views.RegisterView;
import com.leafvision.ui.views.ResultView;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;

// Se encarga de cambiar entre las distintas vistas de la aplicacion
public class Router {

    private final Stage stage;
    private final Scene scene;
    private MainLayout layout;

    public Router(Stage stage, Scene scene) {
        this.stage = stage;
        this.scene = scene;
    }

    public Stage getStage() {
        return stage;
    }

    public void showLogin() {
        showLogin(null);
    }

    public void showLogin(String message) {
        layout = null;
        scene.setRoot(new LoginView(this, message));
    }

    public void showRegister() {
        scene.setRoot(new RegisterView(this));
    }

    public void showHome() {
        show(new HomeView(this), MainLayout.Section.HOME);
    }

    public void showAnalyze() {
        show(new AnalyzeView(this), MainLayout.Section.ANALYZE);
    }

    public void showLoading(File image) {
        show(new LoadingView(this, image), MainLayout.Section.ANALYZE);
    }

    public void showResult(IdentificationResult result) {
        show(new ResultView(this, result), MainLayout.Section.ANALYZE);
    }

    public void showError(File image, String code, String message) {
        show(new ErrorView(this, image, code, message), MainLayout.Section.ANALYZE);
    }

    public void showHistory() {
        show(new HistoryView(this), MainLayout.Section.HISTORY);
    }

    public void showDetail(IdentificationResult result) {
        show(new DetailView(this, result), MainLayout.Section.HISTORY);
    }

    public void showProfile() {
        show(new ProfileView(this), MainLayout.Section.PROFILE);
    }

    public void logout() {
        MockStore.get().logout();
        showLogin();
    }

    private void show(javafx.scene.Node view, MainLayout.Section section) {
        if (layout == null) {
            layout = new MainLayout(this);
            scene.setRoot(layout);
        }
        layout.setContent(view, section);
    }
}
