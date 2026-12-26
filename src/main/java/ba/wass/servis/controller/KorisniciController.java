package ba.wass.servis.controller;

import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.service.AuthService;
import ba.wass.servis.service.KorisnikService;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class KorisniciController {

    @FXML private TextField pretragaField;
    @FXML private TableView<Korisnik> tabela;
    @FXML private TableColumn<Korisnik, String> imeCol;
    @FXML private TableColumn<Korisnik, String> korisnickoCol;
    @FXML private TableColumn<Korisnik, String> ulogaCol;
    @FXML private TableColumn<Korisnik, String> emailCol;
    @FXML private TableColumn<Korisnik, String> telefonCol;
    @FXML private TableColumn<Korisnik, String> aktivanCol;
    @FXML private Label formaNaslov;
    @FXML private TextField imeField;
    @FXML private TextField prezimeField;
    @FXML private TextField korisnickoField;
    @FXML private ComboBox<Uloga> ulogaCombo;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;
    @FXML private CheckBox aktivanCheck;
    @FXML private VBox majstorBox;
    @FXML private TextField specijalnostField;
    @FXML private TextField gradField;
    @FXML private VBox lozinkaBox;
    @FXML private Label lozinkaNaslov;
    @FXML private PasswordField lozinkaField;
    @FXML private PasswordField potvrdaField;
    @FXML private Label greskaLabel;
    @FXML private Button obrisiButton;
    @FXML private Button resetButton;

    private final KorisnikDao korisnikDao = new KorisnikDao();
    private final MajstorDao majstorDao = new MajstorDao();
    private final KorisnikService korisnikService = new KorisnikService();
    private Korisnik izabrani;

    @FXML
    private void initialize() {
        FxUtil.tekst(imeCol, Korisnik::getPunoIme);
        FxUtil.tekst(korisnickoCol, Korisnik::getKorisnickoIme);
        FxUtil.tekst(ulogaCol, k -> k.getUloga().getNaziv());
        FxUtil.tekst(emailCol, Korisnik::getEmail);
        FxUtil.tekst(telefonCol, Korisnik::getTelefon);
        FxUtil.tekst(aktivanCol, k -> k.isAktivan() ? "Aktivan" : "Deaktiviran");
        ulogaCombo.getItems().setAll(Uloga.values());
        ulogaCombo.valueProperty().addListener((obs, o, n) -> {
            majstorBox.setVisible(n == Uloga.MAJSTOR);
            majstorBox.setManaged(n == Uloga.MAJSTOR);
        });
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) prikazi(n);
        });
        ucitaj();
        onNovi();
    }

    private void ucitaj() {
        try {
            String p = pretragaField.getText();
            tabela.getItems().setAll(p == null || p.isBlank() ? korisnikDao.findAll() : korisnikDao.search(p));
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    private void prikazi(Korisnik k) {
        izabrani = k;
        greskaLabel.setText("");
        formaNaslov.setText("Izmjena: " + k.getPunoIme());
        imeField.setText(k.getIme());
        prezimeField.setText(k.getPrezime());
        korisnickoField.setText(k.getKorisnickoIme());
        ulogaCombo.setValue(k.getUloga());
        emailField.setText(k.getEmail());
        telefonField.setText(k.getTelefon());
        aktivanCheck.setSelected(k.isAktivan());
        specijalnostField.clear();
        gradField.clear();
        if (k.getUloga() == Uloga.MAJSTOR) {
            majstorDao.findByKorisnikId(k.getId()).ifPresent(m -> {
                specijalnostField.setText(m.getSpecijalnost());
                gradField.setText(m.getGrad());
            });
        }
        lozinkaBox.setVisible(false);
        lozinkaBox.setManaged(false);
        obrisiButton.setDisable(false);
        resetButton.setDisable(false);
    }

    @FXML
    private void onPretraga() {
        ucitaj();
    }

    @FXML
    private void onNovi() {
        izabrani = null;
        tabela.getSelectionModel().clearSelection();
        formaNaslov.setText("Novi korisnik");
        greskaLabel.setText("");
        for (TextField f : new TextField[]{imeField, prezimeField, korisnickoField, emailField, telefonField,
                specijalnostField, gradField, lozinkaField, potvrdaField}) {
            f.clear();
        }
        ulogaCombo.setValue(Uloga.MAJSTOR);
        aktivanCheck.setSelected(true);
        lozinkaBox.setVisible(true);
        lozinkaBox.setManaged(true);
        obrisiButton.setDisable(true);
        resetButton.setDisable(true);
        imeField.requestFocus();
    }

    @FXML
    private void onSacuvaj() {
        Korisnik k = izabrani != null ? izabrani : new Korisnik();
        k.setIme(imeField.getText() == null ? null : imeField.getText().trim());
        k.setPrezime(prezimeField.getText() == null ? null : prezimeField.getText().trim());
        k.setKorisnickoIme(korisnickoField.getText() == null ? null : korisnickoField.getText().trim());
        k.setUloga(ulogaCombo.getValue());
        k.setEmail(KupacDialogController.prazno(emailField.getText()));
        k.setTelefon(KupacDialogController.prazno(telefonField.getText()));
        k.setAktivan(aktivanCheck.isSelected());

        Majstor m = null;
        if (k.getUloga() == Uloga.MAJSTOR) {
            m = new Majstor();
            m.setSpecijalnost(KupacDialogController.prazno(specijalnostField.getText()));
            m.setGrad(KupacDialogController.prazno(gradField.getText()));
            m.setDostupan(true);
        }
        try {
            if (izabrani == null) {
                if (!lozinkaField.getText().equals(potvrdaField.getText())) {
                    greskaLabel.setText("Lozinka i potvrda se ne podudaraju.");
                    return;
                }
                korisnikService.kreiraj(k, lozinkaField.getText(), m);
                Dialogs.info("Korisnik kreiran", "Korisnik " + k.getKorisnickoIme() + " je kreiran.");
            } else {
                if (m != null) {
                    final Majstor novi = m;
                    majstorDao.findByKorisnikId(izabrani.getId()).ifPresent(postojeci -> novi.setDostupan(postojeci.isDostupan()));
                }
                korisnikService.azuriraj(k, m);
            }
            ucitaj();
            onNovi();
        } catch (RuntimeException e) {
            greskaLabel.setText(e.getMessage());
            if (izabrani != null) {
                korisnikDao.findById(izabrani.getId()).ifPresent(this::prikazi);
            }
        }
    }

    @FXML
    private void onObrisi() {
        if (izabrani == null) return;
        if (!Dialogs.potvrda("Brisanje korisnika", "Obrisati korisnika " + izabrani.getPunoIme()
                + "?\nPreporuka: umjesto brisanja korisnika deaktivirajte, da ostane historija rada.")) {
            return;
        }
        try {
            korisnikService.obrisi(izabrani, Session.getKorisnik());
            ucitaj();
            onNovi();
        } catch (RuntimeException e) {
            Dialogs.greska("Brisanje nije moguće", e.getMessage()
                    + (e.getMessage() != null && e.getMessage().contains("koriste") ? "\nDeaktivirajte korisnika umjesto brisanja." : ""));
        }
    }

    @FXML
    private void onResetLozinke() {
        if (izabrani == null) return;
        PasswordField nova = new PasswordField();
        PasswordField potvrda = new PasswordField();
        nova.setPromptText("Nova lozinka");
        potvrda.setPromptText("Potvrda");
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> d = new javafx.scene.control.Dialog<>();
        d.setTitle("Nova lozinka za " + izabrani.getKorisnickoIme());
        d.getDialogPane().setContent(new VBox(8, new Label("Unesite novu lozinku za korisnika " + izabrani.getPunoIme() + ":"),
                nova, potvrda));
        d.getDialogPane().getButtonTypes().addAll(javafx.scene.control.ButtonType.OK, javafx.scene.control.ButtonType.CANCEL);
        Dialogs.pripremi(d);
        if (d.showAndWait().filter(b -> b == javafx.scene.control.ButtonType.OK).isPresent()) {
            try {
                new AuthService().postaviLozinku(izabrani.getId(), nova.getText(), potvrda.getText());
                Dialogs.info("Lozinka postavljena", "Nova lozinka je sačuvana. Proslijedite je korisniku lično.");
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
    }
}
