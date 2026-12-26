package ba.wass.servis.controller;

import ba.wass.servis.util.Database;
import ba.wass.servis.util.Session;
import ba.wass.servis.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;

public class PostavkeController {

    @FXML private RadioButton svijetlaRadio;
    @FXML private RadioButton tamnaRadio;
    @FXML private Label konekcijaLabel;

    @FXML
    private void initialize() {
        boolean tamna = ThemeManager.getTema() == ThemeManager.Tema.TAMNA;
        tamnaRadio.setSelected(tamna);
        svijetlaRadio.setSelected(!tamna);
        String url = Database.getUrl() == null ? "" : Database.getUrl().replaceAll("\\?.*$", "");
        konekcijaLabel.setText("Konekcija: " + url + "\nPrijavljeni korisnik: " + Session.getKorisnik().getPunoIme()
                + " (" + Session.getKorisnik().getUloga() + ")");
    }

    @FXML
    private void onTema() {
        ThemeManager.setTema(tamnaRadio.isSelected() ? ThemeManager.Tema.TAMNA : ThemeManager.Tema.SVIJETLA);
        if (MainController.get() != null) {
            MainController.get().osvjeziTekstTeme();
        }
    }

}
