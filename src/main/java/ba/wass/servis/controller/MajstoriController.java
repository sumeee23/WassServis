package ba.wass.servis.controller;

import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MajstoriController {

    @FXML private TableView<Majstor> tabela;
    @FXML private TableColumn<Majstor, String> imeCol;
    @FXML private TableColumn<Majstor, String> telefonCol;
    @FXML private TableColumn<Majstor, String> specijalnostCol;
    @FXML private TableColumn<Majstor, String> gradCol;
    @FXML private TableColumn<Majstor, String> dostupanCol;
    @FXML private TableColumn<Majstor, Integer> otvoreniCol;
    @FXML private TableColumn<Majstor, String> aktivanCol;
    @FXML private Label formaNaslov;
    @FXML private ComboBox<String> specijalnostCombo;
    @FXML private ComboBox<String> gradCombo;
    @FXML private CheckBox dostupanCheck;
    @FXML private Label greskaLabel;
    @FXML private Button sacuvajButton;

    private final MajstorDao majstorDao = new MajstorDao();
    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final Map<Integer, Integer> otvoreni = new HashMap<>();

    @FXML
    private void initialize() {
        FxUtil.tekst(imeCol, Majstor::getPunoIme);
        FxUtil.tekst(telefonCol, Majstor::getTelefon);
        FxUtil.tekst(specijalnostCol, Majstor::getSpecijalnost);
        FxUtil.tekst(gradCol, Majstor::getGrad);
        FxUtil.tekst(dostupanCol, m -> m.isDostupan() ? "Da" : "Ne");
        FxUtil.vrijednost(otvoreniCol, m -> otvoreni.getOrDefault(m.getId(), 0));
        FxUtil.tekst(aktivanCol, m -> m.isAktivan() ? "Da" : "Deaktiviran");
        specijalnostCombo.getItems().setAll("Toplotne pumpe", "Klima uređaji", "Kotlovi i centralno grijanje",
                "Solarni sistemi i bojleri", "Elektro instalacije", "Opći servis");
        gradCombo.getItems().setAll("Zenica", "Sarajevo", "Kakanj", "Visoko", "Travnik", "Vitez", "Tuzla");
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> prikazi(n));
        ucitaj(null);
    }

    private void ucitaj(Integer izabraniId) {
        try {
            otvoreni.clear();
            var majstori = majstorDao.findAll();
            for (Majstor m : majstori) {
                otvoreni.put(m.getId(), nalogDao.findOtvoreniZaMajstora(m.getId()).size());
            }
            tabela.getItems().setAll(majstori);
            if (izabraniId != null) {
                majstori.stream().filter(m -> m.getId() == izabraniId).findFirst()
                        .ifPresent(m -> tabela.getSelectionModel().select(m));
            }
            prikazi(tabela.getSelectionModel().getSelectedItem());
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    private void prikazi(Majstor m) {
        greskaLabel.setText("");
        boolean ima = m != null;
        sacuvajButton.setDisable(!ima);
        specijalnostCombo.setDisable(!ima);
        gradCombo.setDisable(!ima);
        dostupanCheck.setDisable(!ima);
        if (!ima) {
            formaNaslov.setText("Izaberite majstora");
            return;
        }
        formaNaslov.setText(m.getPunoIme());
        specijalnostCombo.setValue(m.getSpecijalnost());
        gradCombo.setValue(m.getGrad());
        dostupanCheck.setSelected(m.isDostupan());
    }

    @FXML
    private void onSacuvaj() {
        Majstor m = tabela.getSelectionModel().getSelectedItem();
        if (m == null) return;
        m.setSpecijalnost(tekst(specijalnostCombo));
        m.setGrad(tekst(gradCombo));
        m.setDostupan(dostupanCheck.isSelected());
        try {
            majstorDao.update(m);
            ucitaj(m.getId());
        } catch (RuntimeException e) {
            greskaLabel.setText(e.getMessage());
        }
    }

    private static String tekst(ComboBox<String> c) {
        String t = c.getEditor().getText();
        if (t == null || t.isBlank()) {
            t = c.getValue();
        }
        return t == null || t.isBlank() ? null : Objects.requireNonNull(t).trim();
    }
}
