package ba.wass.servis.controller;

import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Validator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class KupacDialogController {

    @FXML private Label naslovLabel;
    @FXML private TextField imeField;
    @FXML private TextField prezimeField;
    @FXML private TextField telefonField;
    @FXML private TextField emailField;
    @FXML private TextField adresaField;
    @FXML private TextField gradField;
    @FXML private TextArea napomenaArea;
    @FXML private Label greskaLabel;

    private final KupacDao kupacDao = new KupacDao();
    private Kupac kupac;
    private Kupac rezultat;
    private Stage stage;

    public static Kupac otvori(Kupac postojeci) {
        FXMLLoader loader = FxUtil.ucitaj("kupac_dialog.fxml");
        KupacDialogController c = loader.getController();
        c.stage = Dialogs.modalniProzor(postojeci == null ? "Novi kupac" : "Izmjena kupca", loader.getRoot());
        c.postavi(postojeci);
        c.stage.showAndWait();
        return c.rezultat;
    }

    private void postavi(Kupac k) {
        this.kupac = k;
        if (k != null) {
            naslovLabel.setText("Izmjena kupca");
            imeField.setText(k.getIme());
            prezimeField.setText(k.getPrezime());
            telefonField.setText(k.getTelefon());
            emailField.setText(k.getEmail());
            adresaField.setText(k.getAdresa());
            gradField.setText(k.getGrad());
            napomenaArea.setText(k.getNapomena());
        } else {
            gradField.setText("Zenica");
        }
    }

    @FXML
    private void onSacuvaj() {
        Validator v = new Validator()
                .obavezno(imeField.getText(), "Ime")
                .obavezno(prezimeField.getText(), "Prezime")
                .obavezno(telefonField.getText(), "Telefon")
                .telefon(telefonField.getText(), "Telefon")
                .email(emailField.getText(), "E-mail")
                .obavezno(adresaField.getText(), "Adresa")
                .obavezno(gradField.getText(), "Grad")
                .maxDuzina(napomenaArea.getText(), 500, "Napomena");
        if (!v.isValid()) {
            greskaLabel.setText(v.poruka());
            return;
        }
        Kupac k = kupac != null ? kupac : new Kupac();
        k.setIme(imeField.getText().trim());
        k.setPrezime(prezimeField.getText().trim());
        k.setTelefon(telefonField.getText().trim());
        k.setEmail(prazno(emailField.getText()));
        k.setAdresa(adresaField.getText().trim());
        k.setGrad(gradField.getText().trim());
        k.setNapomena(prazno(napomenaArea.getText()));
        try {
            if (kupac == null) {
                kupacDao.insert(k);
            } else {
                kupacDao.update(k);
            }
            rezultat = k;
            stage.close();
        } catch (RuntimeException e) {
            greskaLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onOdustani() {
        stage.close();
    }

    static String prazno(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
