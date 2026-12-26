package ba.wass.servis.controller;

import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.FxUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class KupciController {

    @FXML private TextField pretragaField;
    @FXML private TableView<Kupac> kupciTabela;
    @FXML private TableColumn<Kupac, String> imeCol;
    @FXML private TableColumn<Kupac, String> telefonCol;
    @FXML private TableColumn<Kupac, String> adresaCol;
    @FXML private TableColumn<Kupac, String> gradCol;
    @FXML private Label kupacNaslov;
    @FXML private Label kupacDetalji;
    @FXML private TableView<Uredjaj> uredjajiTabela;
    @FXML private TableColumn<Uredjaj, String> vrstaCol;
    @FXML private TableColumn<Uredjaj, String> modelCol;
    @FXML private TableColumn<Uredjaj, String> snCol;
    @FXML private TableColumn<Uredjaj, LocalDate> ugradnjaCol;
    @FXML private TableColumn<Uredjaj, LocalDate> garancijaCol;
    @FXML private TableColumn<Uredjaj, String> garStatusCol;
    @FXML private Button izmijeniKupcaButton;
    @FXML private Button obrisiKupcaButton;
    @FXML private Button noviUredjajButton;
    @FXML private Button izmijeniUredjajButton;
    @FXML private Button obrisiUredjajButton;
    @FXML private Button historijaButton;
    @FXML private Button noviNalogButton;

    private final KupacDao kupacDao = new KupacDao();
    private final UredjajDao uredjajDao = new UredjajDao();
    private final RadniNalogDao nalogDao = new RadniNalogDao();

    @FXML
    private void initialize() {
        FxUtil.tekst(imeCol, Kupac::getPunoIme);
        FxUtil.tekst(telefonCol, Kupac::getTelefon);
        FxUtil.tekst(adresaCol, Kupac::getAdresa);
        FxUtil.tekst(gradCol, Kupac::getGrad);
        FxUtil.tekst(vrstaCol, Uredjaj::getVrsta);
        FxUtil.tekst(modelCol, u -> FxUtil.nvl(u.getProizvodjac()) + " " + u.getModel());
        FxUtil.tekst(snCol, Uredjaj::getSerijskiBroj);
        FxUtil.formatirano(ugradnjaCol, Uredjaj::getDatumUgradnje, Formati::datum);
        FxUtil.formatirano(garancijaCol, Uredjaj::getGarancijaDo, Formati::datum);
        FxUtil.tekst(garStatusCol, u -> u.statusGarancije(LocalDate.now()));
        FxUtil.prazanTekst(kupciTabela, "Nema kupaca.");
        FxUtil.prazanTekst(uredjajiTabela, "Kupac nema evidentiranih uređaja.");

        kupciTabela.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> prikaziKupca(n));
        uredjajiTabela.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> osvjeziDugmad());
        kupciTabela.setRowFactory(tv -> {
            TableRow<Kupac> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !r.isEmpty()) onIzmijeniKupca();
            });
            return r;
        });
        uredjajiTabela.setRowFactory(tv -> {
            TableRow<Uredjaj> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !r.isEmpty()) onHistorija();
            });
            return r;
        });
        ucitajKupce(null);
    }

    public void izaberiKupca(int kupacId) {
        kupciTabela.getItems().stream().filter(k -> k.getId() == kupacId).findFirst().ifPresent(k -> {
            kupciTabela.getSelectionModel().select(k);
            kupciTabela.scrollTo(k);
        });
    }

    private void ucitajKupce(Integer izabraniId) {
        try {
            String p = pretragaField.getText();
            kupciTabela.getItems().setAll(p == null || p.isBlank() ? kupacDao.findAll() : kupacDao.search(p));
            if (izabraniId != null) {
                izaberiKupca(izabraniId);
            }
            prikaziKupca(kupciTabela.getSelectionModel().getSelectedItem());
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    private void prikaziKupca(Kupac k) {
        if (k == null) {
            kupacNaslov.setText("Izaberite kupca");
            kupacDetalji.setText("");
            uredjajiTabela.getItems().clear();
        } else {
            kupacNaslov.setText(k.getPunoIme());
            int brojNaloga = nalogDao.countKupca(k.getId());
            kupacDetalji.setText(k.getPunaAdresa() + "   •   tel. " + k.getTelefon()
                    + (k.getEmail() == null ? "" : "   •   " + k.getEmail())
                    + "\nBroj naloga: " + brojNaloga
                    + (k.getNapomena() == null ? "" : "\nNapomena: " + k.getNapomena()));
            uredjajiTabela.getItems().setAll(uredjajDao.findByKupac(k.getId()));
        }
        osvjeziDugmad();
    }

    private void osvjeziDugmad() {
        boolean kupac = kupciTabela.getSelectionModel().getSelectedItem() != null;
        boolean uredjaj = uredjajiTabela.getSelectionModel().getSelectedItem() != null;
        izmijeniKupcaButton.setDisable(!kupac);
        obrisiKupcaButton.setDisable(!kupac);
        noviUredjajButton.setDisable(!kupac);
        noviNalogButton.setDisable(!kupac);
        izmijeniUredjajButton.setDisable(!uredjaj);
        obrisiUredjajButton.setDisable(!uredjaj);
        historijaButton.setDisable(!uredjaj);
    }

    @FXML
    private void onPretraga() {
        ucitajKupce(null);
    }

    @FXML
    private void onNoviKupac() {
        Kupac k = KupacDialogController.otvori(null);
        if (k != null) {
            pretragaField.clear();
            ucitajKupce(k.getId());
        }
    }

    @FXML
    private void onIzmijeniKupca() {
        Kupac k = kupciTabela.getSelectionModel().getSelectedItem();
        if (k != null && KupacDialogController.otvori(k) != null) {
            ucitajKupce(k.getId());
        }
    }

    @FXML
    private void onObrisiKupca() {
        Kupac k = kupciTabela.getSelectionModel().getSelectedItem();
        if (k == null) return;
        if (nalogDao.countKupca(k.getId()) > 0) {
            Dialogs.info("Brisanje nije moguće", "Kupac " + k.getPunoIme()
                    + " ima radne naloge. Kupci s historijom servisa se ne brišu.");
            return;
        }
        if (Dialogs.potvrda("Brisanje kupca", "Obrisati kupca " + k.getPunoIme() + " i sve njegove uređaje?")) {
            try {
                kupacDao.delete(k.getId());
                ucitajKupce(null);
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
    }

    @FXML
    private void onNoviUredjaj() {
        Kupac k = kupciTabela.getSelectionModel().getSelectedItem();
        if (k != null && UredjajDialogController.otvori(null, k) != null) {
            prikaziKupca(k);
        }
    }

    @FXML
    private void onIzmijeniUredjaj() {
        Uredjaj u = uredjajiTabela.getSelectionModel().getSelectedItem();
        if (u != null && UredjajDialogController.otvori(u, kupciTabela.getSelectionModel().getSelectedItem()) != null) {
            prikaziKupca(kupciTabela.getSelectionModel().getSelectedItem());
        }
    }

    @FXML
    private void onObrisiUredjaj() {
        Uredjaj u = uredjajiTabela.getSelectionModel().getSelectedItem();
        if (u != null && Dialogs.potvrda("Brisanje uređaja", "Obrisati uređaj " + u.getOpis()
                + "?\nNalozi ostaju sačuvani, ali bez veze s uređajem.")) {
            try {
                uredjajDao.delete(u.getId());
                prikaziKupca(kupciTabela.getSelectionModel().getSelectedItem());
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
    }

    @FXML
    private void onHistorija() {
        Uredjaj u = uredjajiTabela.getSelectionModel().getSelectedItem();
        if (u != null) {
            NalogAkcije.historijaUredjaja(u.getId());
        }
    }

    @FXML
    private void onNoviNalog() {
        Kupac k = kupciTabela.getSelectionModel().getSelectedItem();
        if (k != null && NalogDialogController.otvori(null, k, uredjajiTabela.getSelectionModel().getSelectedItem())) {
            Dialogs.info("Nalog otvoren", "Radni nalog je kreiran. Pregled je na ekranu \"Radni nalozi\".");
        }
    }
}
