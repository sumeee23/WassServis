package ba.wass.servis;

import ba.wass.servis.util.Database;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.ThemeManager;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static final String NAZIV = "WassServis";

    private static Stage stage;
    private static HostServices hostServices;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        hostServices = getHostServices();
        Database.configureFromAppConfig();
        Dialogs.setVlasnik(stage);
        stage.setTitle(NAZIV + " – Wass.ba servis i instalacije");
        prikaziPrijavu();
        stage.show();
    }

    public static void prikaziPrijavu() {
        FXMLLoader loader = FxUtil.ucitaj("login.fxml");
        postaviScenu(loader.getRoot(), 960, 640);
        stage.setMaximized(false);
        stage.setMinWidth(720);
        stage.setMinHeight(560);
        stage.centerOnScreen();
    }

    public static void prikaziGlavniProzor() {
        FXMLLoader loader = FxUtil.ucitaj("main.fxml");
        postaviScenu(loader.getRoot(), 1360, 820);
        stage.setMinWidth(1100);
        stage.setMinHeight(680);
        stage.setMaximized(true);
    }

    private static void postaviScenu(Parent root, double w, double h) {
        Scene scene = new Scene(root, w, h);
        ThemeManager.primijeni(scene);
        stage.setScene(scene);
    }

    public static Stage getStage() {
        return stage;
    }

    public static void otvoriDokument(String uri) {
        if (hostServices != null) {
            hostServices.showDocument(uri);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
