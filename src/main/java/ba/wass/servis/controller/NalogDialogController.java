package ba.wass.servis.controller;

import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.TipNaloga;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.service.NalogService;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class NalogDialogController {

    @FXML private Label naslovLabel;
    @FXML private TextField kupacFilterField;
    @FXML private ComboBox<Kupac> kupacCombo;
    @FXML private ComboBox<Uredjaj> uredjajCombo;
    @FXML private ComboBox<TipNaloga> tipCombo;
    @FXML private ComboBox<Hitnost> hitnostCombo;
    @FXML private TextArea opisArea;
    @FXML private DatePicker datumPicker;
    @FXML private ComboBox<String> vrijemeCombo;
    @FXML private ComboBox<Majstor> majstorCombo;
    @FXML private Label zauzetostLabel;
    @FXML private ListView<String> zauzetostList;
    @FXML private Label slobodniLabel;
    @FXML private Label greskaLabel;

    private final KupacDao kupacDao = new KupacDao();
    private final UredjajDao uredjajDao = new UredjajDao();
    private final MajstorDao majstorDao = new MajstorDao();
    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final NalogService nalogService = new NalogService();

    private final ObservableList<Kupac> sviKupci = FXCollections.observableArrayList();
    private FilteredList<Kupac> filtriraniKupci;
    private RadniNalog nalog;
    private boolean sacuvano;
    private Stage stage;

    public static boolean otvori(RadniNalog postojeci, Kupac kupac, Uredjaj uredjaj) {
        FXMLLoader loader = FxUtil.ucitaj("nalog_dialog.fxml");
        NalogDialogController c = loader.getController();
        c.stage = Dialogs.modalniProzor(postojeci == null ? "Novi radni nalog" : "Izmjena naloga " + postojeci.getBroj(),
                loader.getRoot());
        c.postavi(postojeci, kupac, uredjaj);
        c.stage.showAndWait();
        return c.sacuvano;
    }

    @FXML
    private void initialize() {
        tipCombo.getItems().setAll(TipNaloga.values());
        hitnostCombo.getItems().setAll(Hitnost.values());
        tipCombo.setValue(TipNaloga.KVAR);
        hitnostCombo.setValue(Hitnost.NORMALNA);
        for (int h = 7; h <= 19; h++) {
            vrijemeCombo.getItems().addAll(String.format("%02d:00", h), String.format("%02d:30", h));
        }

        sviKupci.setAll(kupacDao.findAll());
        filtriraniKupci = new FilteredList<>(sviKupci, k -> true);
        kupacCombo.setItems(filtriraniKupci);
        kupacFilterField.textProperty().addListener((obs, o, n) -> {
            String p = n == null ? "" : n.trim().toLowerCase();
            Kupac izabran = kupacCombo.getValue();
            filtriraniKupci.setPredicate(k -> p.isEmpty()
                    || (k.getPunoIme() + " " + k.getTelefon() + " " + k.getGrad() + " " + k.getAdresa()).toLowerCase().contains(p));
            if (izabran != null && filtriraniKupci.contains(izabran)) {
                kupacCombo.setValue(izabran);
            } else if (filtriraniKupci.size() == 1) {
                kupacCombo.setValue(filtriraniKupci.getFirst());
            }
            if (!p.isEmpty()) {
                kupacCombo.show();
            }
        });
        kupacCombo.valueProperty().addListener((obs, o, n) -> ucitajUredjaje(n, null));

        majstorCombo.getItems().setAll(majstorDao.findAktivni());
        majstorCombo.valueProperty().addListener((obs, o, n) -> osvjeziZauzetost());
        datumPicker.valueProperty().addListener((obs, o, n) -> osvjeziZauzetost());
    }

    private void postavi(RadniNalog postojeci, Kupac kupac, Uredjaj uredjaj) {
        this.nalog = postojeci;
        if (postojeci == null) {
            naslovLabel.setText("Novi radni nalog");
            datumPicker.setValue(LocalDate.now().plusDays(1));
            vrijemeCombo.setValue("09:00");
            if (kupac != null) {
                kupacCombo.setValue(sviKupci.stream().filter(k -> k.getId() == kupac.getId()).findFirst().orElse(null));
                ucitajUredjaje(kupacCombo.getValue(), uredjaj == null ? null : uredjaj.getId());
            }
        } else {
            naslovLabel.setText("Izmjena naloga " + postojeci.getBroj());
            kupacCombo.setValue(sviKupci.stream().filter(k -> k.getId() == postojeci.getKupacId()).findFirst().orElse(null));
            ucitajUredjaje(kupacCombo.getValue(), postojeci.getUredjajId());
            tipCombo.setValue(postojeci.getTip());
            hitnostCombo.setValue(postojeci.getHitnost());
            opisArea.setText(postojeci.getOpis());
            if (postojeci.getTermin() != null) {
                datumPicker.setValue(postojeci.getTermin().toLocalDate());
                vrijemeCombo.setValue(Formati.vrijeme(postojeci.getTermin()));
            } else {
                datumPicker.setValue(null);
                vrijemeCombo.setValue(null);
            }
            if (postojeci.getMajstorId() != null) {
                Majstor m = majstorCombo.getItems().stream()
                        .filter(x -> x.getId() == postojeci.getMajstorId()).findFirst()
                        .orElseGet(() -> majstorDao.findById(postojeci.getMajstorId()).orElse(null));
                if (m != null && !majstorCombo.getItems().contains(m)) {
                    majstorCombo.getItems().add(m);
                }
                majstorCombo.setValue(m);
            }
        }
        osvjeziZauzetost();
    }

    private void ucitajUredjaje(Kupac k, Integer izabraniId) {
        if (k == null) {
            uredjajCombo.getItems().clear();
            return;
        }
        List<Uredjaj> uredjaji = uredjajDao.findByKupac(k.getId());
        uredjajCombo.getItems().setAll(uredjaji);
        if (izabraniId != null) {
            uredjaji.stream().filter(u -> u.getId() == izabraniId).findFirst().ifPresent(uredjajCombo::setValue);
        } else if (uredjaji.size() == 1) {
            uredjajCombo.setValue(uredjaji.getFirst());
        }
    }

    private void osvjeziZauzetost() {
        LocalDate dan = datumPicker.getValue();
        Majstor m = majstorCombo.getValue();
        zauzetostList.getItems().clear();
        if (dan == null) {
            zauzetostLabel.setText("Izaberite datum termina.");
            slobodniLabel.setText("");
            return;
        }
        if (m == null) {
            zauzetostLabel.setText("Izaberite majstora za " + Formati.datum(dan) + ".");
        } else {
            List<RadniNalog> obaveze = nalogDao.findZaMajstoraNaDan(m.getId(), dan).stream()
                    .filter(n -> nalog == null || n.getId() != nalog.getId()).toList();
            String dostupnost = m.isDostupan() ? "" : " – OZNAČEN KAO NEDOSTUPAN";
            zauzetostLabel.setText(m.getPunoIme() + ", " + Formati.danUSedmici(dan) + " " + Formati.datum(dan)
                    + ": " + (obaveze.isEmpty() ? "slobodan" : obaveze.size() + " nalog(a)") + dostupnost);
            for (RadniNalog n : obaveze) {
                zauzetostList.getItems().add(Formati.vrijeme(n.getTermin()) + "  " + n.getBroj() + " – " + n.getKupacNaziv()
                        + ", " + n.getGrad() + " (" + n.getStatus() + ")");
            }
        }
        List<RadniNalog> rasporedDana = nalogDao.findRaspored(dan, dan);
        String slobodni = majstorCombo.getItems().stream()
                .filter(Majstor::isDostupan)
                .filter(x -> rasporedDana.stream().noneMatch(n -> Objects.equals(n.getMajstorId(), x.getId())))
                .map(Majstor::getPunoIme)
                .collect(Collectors.joining(", "));
        slobodniLabel.setText(slobodni.isEmpty() ? "Nema potpuno slobodnih majstora." : slobodni);
    }

    @FXML
    private void onNoviKupac() {
        Kupac k = KupacDialogController.otvori(null);
        if (k != null) {
            sviKupci.add(k);
            kupacFilterField.clear();
            kupacCombo.setValue(k);
        }
    }

    @FXML
    private void onNoviUredjaj() {
        Kupac k = kupacCombo.getValue();
        if (k == null) {
            greskaLabel.setText("Prvo izaberite kupca.");
            return;
        }
        Uredjaj u = UredjajDialogController.otvori(null, k);
        if (u != null) {
            ucitajUredjaje(k, u.getId());
        }
    }

    @FXML
    private void onUkloniUredjaj() {
        uredjajCombo.setValue(null);
    }

    @FXML
    private void onUkloniMajstora() {
        majstorCombo.setValue(null);
    }

    @FXML
    private void onOdustani() {
        stage.close();
    }

    @FXML
    private void onSacuvaj() {
        try {
            RadniNalog n = nalog != null ? nalog : new RadniNalog();
            Kupac k = kupacCombo.getValue();
            n.setKupacId(k == null ? 0 : k.getId());
            n.setUredjajId(uredjajCombo.getValue() == null ? null : uredjajCombo.getValue().getId());
            n.setTip(tipCombo.getValue());
            n.setHitnost(hitnostCombo.getValue());
            n.setOpis(opisArea.getText() == null ? null : opisArea.getText().trim());
            n.setTermin(procitajTermin());
            n.setMajstorId(majstorCombo.getValue() == null ? null : majstorCombo.getValue().getId());

            if (nalog == null) {
                nalogService.kreiraj(n, Session.getKorisnikId());
            } else {
                nalogService.azuriraj(n);
            }
            sacuvano = true;
            stage.close();
        } catch (IllegalArgumentException e) {
            greskaLabel.setText(e.getMessage());
        } catch (RuntimeException e) {
            greskaLabel.setText(e.getMessage());
        }
    }

    private LocalDateTime procitajTermin() {
        LocalDate d = datumPicker.getValue();
        String v = vrijemeCombo.getEditor().getText();
        if (v == null || v.isBlank()) {
            v = vrijemeCombo.getValue();
        }
        if (d == null) {
            if (v != null && !v.isBlank()) {
                throw new IllegalArgumentException("Unesite datum termina.");
            }
            return null;
        }
        if (v == null || v.isBlank()) {
            return d.atTime(9, 0);
        }
        try {
            String t = v.trim().replace('.', ':');
            if (t.matches("\\d{1,2}")) {
                t = t + ":00";
            }
            if (t.matches("\\d:\\d{2}")) {
                t = "0" + t;
            }
            return d.atTime(LocalTime.parse(t));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Vrijeme termina mora biti u formatu hh:mm (npr. 09:30).");
        }
    }
}
