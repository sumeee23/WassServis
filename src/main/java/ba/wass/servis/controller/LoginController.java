package ba.wass.servis.controller;

import ba.wass.servis.Main;
import ba.wass.servis.service.AuthService;
import ba.wass.servis.service.DatabaseInitializer;
import ba.wass.servis.service.ServiceException;
import ba.wass.servis.util.AppConfig;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.Dialogs;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class LoginController {

    @FXML private TextField korisnickoImeField;
    @FXML private PasswordField lozinkaField;
    @FXML private Label greskaLabel;
    @FXML private Label statusLabel;
    @FXML private Button prijavaButton;
    @FXML private Button ponoviButton;
    @FXML private ProgressIndicator progress;

    private final AuthService authService = new AuthService();
    private static boolean bazaSpremna;

    @FXML
    private void initialize() {
        if (bazaSpremna) {
            postaviStatus("Baza je spremna.", false);
        } else {
            pripremiBazu();
        }
        Platform.runLater(() -> korisnickoImeField.requestFocus());
    }

    private void pripremiBazu() {
        prijavaButton.setDisable(true);
        ponoviButton.setVisible(false);
        progress.setVisible(true);
        statusLabel.getStyleClass().remove("error-label");
        statusLabel.setText("Povezivanje s bazom...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                Database.testirajKonekciju();
                return DatabaseInitializer.inicijalizuj(AppConfig.getBoolean(AppConfig.DEMO_DATA, true));
            }
        };
        task.setOnSucceeded(e -> {
            bazaSpremna = true;
            prijavaButton.setDisable(false);
            if (Boolean.TRUE.equals(task.getValue())) {
                postaviStatus("Kreirana je nova baza s početnim podacima. Prva prijava: admin / admin123 "
                        + "(promijenite lozinku nakon prijave).", false);
            } else {
                postaviStatus("Baza je spremna.", false);
            }
        });
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            postaviStatus("Nije moguće povezati se s bazom: " + (ex == null ? "" : ex.getMessage())
                    + "\nProvjerite da li je MySQL pokrenut i podešavanja u \"Postavke baze\".", true);
            ponoviButton.setVisible(true);
        });
        Thread t = new Thread(task, "db-init");
        t.setDaemon(true);
        t.start();
    }

    private void postaviStatus(String tekst, boolean greska) {
        progress.setVisible(false);
        progress.setManaged(false);
        statusLabel.setText(tekst);
        statusLabel.getStyleClass().remove("error-label");
        if (greska) {
            statusLabel.getStyleClass().add("error-label");
        }
    }

    @FXML
    private void onPrijava() {
        if (prijavaButton.isDisabled()) {
            return;
        }
        try {
            authService.prijava(korisnickoImeField.getText(), lozinkaField.getText());
            Main.prikaziGlavniProzor();
        } catch (ServiceException e) {
            prikaziGresku(e.getMessage());
            lozinkaField.clear();
            lozinkaField.requestFocus();
        } catch (RuntimeException e) {
            prikaziGresku("Greška pri prijavi: " + e.getMessage());
        }
    }

    private void prikaziGresku(String poruka) {
        greskaLabel.setText(poruka);
        greskaLabel.setVisible(true);
        greskaLabel.setManaged(true);
    }

    @FXML
    private void onPonovo() {
        progress.setManaged(true);
        pripremiBazu();
    }

    @FXML
    private void onPostavkeBaze() {
        TextField url = new TextField(AppConfig.get(AppConfig.DB_URL, ""));
        url.setPrefColumnCount(40);
        TextField user = new TextField(AppConfig.get(AppConfig.DB_USER, "root"));
        PasswordField pass = new PasswordField();
        pass.setText(AppConfig.get(AppConfig.DB_PASSWORD, ""));

        GridPane g = new GridPane();
        g.getStyleClass().add("form-grid");
        g.addRow(0, new Label("JDBC URL"), url);
        g.addRow(1, new Label("Korisnik"), user);
        g.addRow(2, new Label("Lozinka"), pass);
        Label info = new Label("Podešavanja se čuvaju u " + AppConfig.getUserFile());
        info.getStyleClass().add("muted");
        info.setWrapText(true);
        g.add(info, 0, 3, 2, 1);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Postavke baze podataka");
        d.getDialogPane().setContent(g);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Dialogs.pripremi(d);
        if (d.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            try {
                AppConfig.sacuvajKonekciju(url.getText().trim(), user.getText().trim(), pass.getText());
                Database.configureFromAppConfig();
                bazaSpremna = false;
                progress.setManaged(true);
                pripremiBazu();
            } catch (IOException e) {
                Dialogs.greska("Greška", "Podešavanja nisu sačuvana: " + e.getMessage());
            }
        }
    }
}
