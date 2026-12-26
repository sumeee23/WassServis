package ba.wass.servis.controller;

import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Validator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

public class UredjajDialogController {

    private static final String[] VRSTE = {"Toplotna pumpa", "Klima uređaj", "Kotao na pelet", "Plinski kotao",
            "Električni kotao", "Bojler", "Solarni kolektor", "Rekuperator", "Ostalo"};

    @FXML private Label naslovLabel;
    @FXML private Label kupacLabel;
    @FXML private ComboBox<String> vrstaCombo;
    @FXML private TextField proizvodjacField;
    @FXML private TextField modelField;
    @FXML private TextField serijskiField;
    @FXML private DatePicker ugradnjaPicker;
    @FXML private DatePicker garancijaPicker;
    @FXML private TextArea napomenaArea;
    @FXML private Label greskaLabel;

    private final UredjajDao uredjajDao = new UredjajDao();
    private Uredjaj uredjaj;
    private Kupac kupac;
    private Uredjaj rezultat;
    private Stage stage;

    public static Uredjaj otvori(Uredjaj postojeci, Kupac kupac) {
        FXMLLoader loader = FxUtil.ucitaj("uredjaj_dialog.fxml");
        UredjajDialogController c = loader.getController();
        c.stage = Dialogs.modalniProzor(postojeci == null ? "Novi uređaj" : "Izmjena uređaja", loader.getRoot());
        c.postavi(postojeci, kupac);
        c.stage.showAndWait();
        return c.rezultat;
    }

    @FXML
    private void initialize() {
        vrstaCombo.getItems().setAll(VRSTE);
    }

    private void postavi(Uredjaj u, Kupac k) {
        this.uredjaj = u;
        this.kupac = k;
        kupacLabel.setText("Kupac: " + (k != null ? k.getPunoIme() + ", " + k.getPunaAdresa() : u.getKupacNaziv()));
        if (u != null) {
            naslovLabel.setText("Izmjena uređaja");
            vrstaCombo.setValue(u.getVrsta());
            proizvodjacField.setText(u.getProizvodjac());
            modelField.setText(u.getModel());
            serijskiField.setText(u.getSerijskiBroj());
            ugradnjaPicker.setValue(u.getDatumUgradnje());
            garancijaPicker.setValue(u.getGarancijaDo());
            napomenaArea.setText(u.getNapomena());
        } else {
            ugradnjaPicker.setValue(LocalDate.now());
        }
    }

    @FXML
    private void onGarancija2() {
        garancijaOd(2);
    }

    @FXML
    private void onGarancija5() {
        garancijaOd(5);
    }

    private void garancijaOd(int godina) {
        LocalDate od = ugradnjaPicker.getValue() != null ? ugradnjaPicker.getValue() : LocalDate.now();
        garancijaPicker.setValue(od.plusYears(godina));
    }

    @FXML
    private void onSacuvaj() {
        String vrsta = vrstaCombo.getEditor().getText();
        if (vrsta == null || vrsta.isBlank()) {
            vrsta = vrstaCombo.getValue();
        }
        int id = uredjaj == null ? 0 : uredjaj.getId();
        Validator v = new Validator()
                .obavezno(vrsta, "Vrsta uređaja")
                .obavezno(modelField.getText(), "Model")
                .obavezno(serijskiField.getText(), "Serijski broj")
                .uslov(ugradnjaPicker.getValue() == null || garancijaPicker.getValue() == null
                        || !garancijaPicker.getValue().isBefore(ugradnjaPicker.getValue()),
                        "Garancija ne može isteći prije datuma ugradnje.")
                .uslov(ugradnjaPicker.getValue() == null || !ugradnjaPicker.getValue().isAfter(LocalDate.now()),
                        "Datum ugradnje ne može biti u budućnosti.");
        if (v.isValid() && uredjajDao.postojiSerijskiBroj(serijskiField.getText().trim(), id)) {
            v.uslov(false, "Uređaj sa serijskim brojem '" + serijskiField.getText().trim() + "' već postoji.");
        }
        if (!v.isValid()) {
            greskaLabel.setText(v.poruka());
            return;
        }
        Uredjaj u = uredjaj != null ? uredjaj : new Uredjaj();
        if (kupac != null) {
            u.setKupacId(kupac.getId());
            u.setKupacNaziv(kupac.getPunoIme());
        }
        u.setVrsta(vrsta.trim());
        u.setProizvodjac(KupacDialogController.prazno(proizvodjacField.getText()));
        u.setModel(modelField.getText().trim());
        u.setSerijskiBroj(serijskiField.getText().trim());
        u.setDatumUgradnje(ugradnjaPicker.getValue());
        u.setGarancijaDo(garancijaPicker.getValue());
        u.setNapomena(KupacDialogController.prazno(napomenaArea.getText()));
        try {
            if (uredjaj == null) {
                uredjajDao.insert(u);
            } else {
                uredjajDao.update(u);
            }
            rezultat = u;
            stage.close();
        } catch (RuntimeException e) {
            greskaLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onOdustani() {
        stage.close();
    }
}
