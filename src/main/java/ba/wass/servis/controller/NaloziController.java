package ba.wass.servis.controller;

import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UtroseniDioDao;
import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.UtroseniDio;
import ba.wass.servis.service.NalogService;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.FxUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.util.List;

public class NaloziController {

    @FXML private TextField pretragaField;
    @FXML private ComboBox<StatusNaloga> statusCombo;
    @FXML private DatePicker odPicker;
    @FXML private DatePicker doPicker;
    @FXML private CheckBox otvoreniCheck;
    @FXML private TableView<RadniNalog> tabela;
    @FXML private TableColumn<RadniNalog, String> brojCol;
    @FXML private TableColumn<RadniNalog, StatusNaloga> statusCol;
    @FXML private TableColumn<RadniNalog, Hitnost> hitnostCol;
    @FXML private TableColumn<RadniNalog, String> tipCol;
    @FXML private TableColumn<RadniNalog, String> kupacCol;
    @FXML private TableColumn<RadniNalog, String> adresaCol;
    @FXML private TableColumn<RadniNalog, String> uredjajCol;
    @FXML private TableColumn<RadniNalog, LocalDateTime> terminCol;
    @FXML private TableColumn<RadniNalog, String> majstorCol;
    @FXML private TableColumn<RadniNalog, Integer> ocjenaCol;
    @FXML private TextArea detaljiArea;
    @FXML private Button izmijeniButton;
    @FXML private Button otkaziButton;
    @FXML private Button ocjenaButton;
    @FXML private Button historijaButton;
    @FXML private Label brojLabel;

    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final UtroseniDioDao utroseniDao = new UtroseniDioDao();
    private final NalogService nalogService = new NalogService();

    @FXML
    private void initialize() {
        statusCombo.getItems().add(null);
        statusCombo.getItems().addAll(StatusNaloga.values());
        statusCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(StatusNaloga s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty || s == null ? "Svi statusi" : s.getNaziv());
            }
        });
        statusCombo.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(StatusNaloga s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty ? null : s == null ? "Svi statusi" : s.getNaziv());
            }
        });
        otvoreniCheck.setSelected(true);

        FxUtil.tekst(brojCol, RadniNalog::getBroj);
        FxUtil.statusKolona(statusCol, RadniNalog::getStatus);
        FxUtil.hitnostKolona(hitnostCol, RadniNalog::getHitnost);
        FxUtil.tekst(tipCol, n -> n.getTip().getNaziv());
        FxUtil.tekst(kupacCol, RadniNalog::getKupacNaziv);
        FxUtil.tekst(adresaCol, RadniNalog::getPunaAdresa);
        FxUtil.tekst(uredjajCol, RadniNalog::getUredjajOpis);
        FxUtil.formatirano(terminCol, RadniNalog::getTermin, Formati::datumVrijeme);
        FxUtil.tekst(majstorCol, n -> n.getMajstorNaziv() == null ? "— nije dodijeljen —" : n.getMajstorNaziv());
        FxUtil.vrijednost(ocjenaCol, RadniNalog::getOcjena);
        FxUtil.prazanTekst(tabela, "Nema naloga za zadane filtere.");

        tabela.setRowFactory(tv -> {
            TableRow<RadniNalog> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    onIzmijeni();
                }
            });
            return row;
        });
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> prikaziDetalje(n));
        ucitaj();
    }

    public void postaviPretragu(String pojam) {
        pretragaField.setText(pojam);
        otvoreniCheck.setSelected(false);
        ucitaj();
    }

    private void ucitaj() {
        try {
            Integer izabran = tabela.getSelectionModel().getSelectedItem() == null ? null
                    : tabela.getSelectionModel().getSelectedItem().getId();
            List<RadniNalog> nalozi = nalogDao.find(new RadniNalogDao.Filter(pretragaField.getText(), statusCombo.getValue(),
                    null, odPicker.getValue(), doPicker.getValue(), otvoreniCheck.isSelected()));
            tabela.getItems().setAll(nalozi);
            brojLabel.setText("Prikazano naloga: " + nalozi.size());
            if (izabran != null) {
                nalozi.stream().filter(n -> n.getId() == izabran).findFirst()
                        .ifPresent(n -> tabela.getSelectionModel().select(n));
            }
            prikaziDetalje(tabela.getSelectionModel().getSelectedItem());
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    private void prikaziDetalje(RadniNalog n) {
        boolean ima = n != null;
        izmijeniButton.setDisable(!ima || !n.getStatus().isOtvoren());
        otkaziButton.setDisable(!ima || !n.getStatus().mozePreciU(StatusNaloga.OTKAZAN));
        ocjenaButton.setDisable(!ima || n.getStatus() != StatusNaloga.ZAVRSEN);
        historijaButton.setDisable(!ima || n.getUredjajId() == null);
        if (!ima) {
            detaljiArea.setText("Izaberite nalog iz tabele. Dvostruki klik otvara izmjenu i dodjelu majstoru.");
            return;
        }
        List<UtroseniDio> dijelovi = utroseniDao.findByNalog(n.getId());
        detaljiArea.setText(NalogAkcije.opisNaloga(n)
                + (dijelovi.isEmpty() ? "" : "\n\nUtrošeni dijelovi:\n" + NalogAkcije.dijeloviTekst(dijelovi)));
    }

    private RadniNalog izabrani() {
        return tabela.getSelectionModel().getSelectedItem();
    }

    @FXML
    private void onFiltriraj() {
        ucitaj();
    }

    @FXML
    private void onPonisti() {
        pretragaField.clear();
        statusCombo.setValue(null);
        odPicker.setValue(null);
        doPicker.setValue(null);
        otvoreniCheck.setSelected(true);
        ucitaj();
    }

    @FXML
    private void onNovi() {
        if (NalogDialogController.otvori(null, null, null)) {
            ucitaj();
        }
    }

    @FXML
    private void onIzmijeni() {
        RadniNalog n = izabrani();
        if (n == null) {
            return;
        }
        if (!n.getStatus().isOtvoren()) {
            Dialogs.info("Nalog zatvoren", "Završen ili otkazan nalog se ne može mijenjati.");
            return;
        }
        if (NalogDialogController.otvori(n, null, null)) {
            ucitaj();
        }
    }

    @FXML
    private void onOtkazi() {
        RadniNalog n = izabrani();
        if (n != null && Dialogs.potvrda("Otkazivanje naloga", "Da li sigurno želite otkazati nalog " + n.getBroj() + "?")) {
            try {
                nalogService.otkazi(n.getId());
                ucitaj();
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
    }

    @FXML
    private void onOcjena() {
        RadniNalog n = izabrani();
        if (n != null && NalogAkcije.ocjenaKupca(n)) {
            ucitaj();
        }
    }

    @FXML
    private void onHistorija() {
        RadniNalog n = izabrani();
        if (n != null) {
            NalogAkcije.historijaUredjaja(n.getUredjajId());
        }
    }
}
