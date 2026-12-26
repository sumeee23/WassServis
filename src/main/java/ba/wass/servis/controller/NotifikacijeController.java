package ba.wass.servis.controller;

import ba.wass.servis.dao.NotifikacijaDao;
import ba.wass.servis.model.Notifikacija;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import java.time.LocalDateTime;

public class NotifikacijeController {

    @FXML private CheckBox neprocitaneCheck;
    @FXML private TableView<Notifikacija> tabela;
    @FXML private TableColumn<Notifikacija, LocalDateTime> vrijemeCol;
    @FXML private TableColumn<Notifikacija, String> tipCol;
    @FXML private TableColumn<Notifikacija, String> porukaCol;

    private final NotifikacijaDao dao = new NotifikacijaDao();

    @FXML
    private void initialize() {
        FxUtil.formatirano(vrijemeCol, Notifikacija::getKreirana, Formati::datumVrijeme);
        FxUtil.tekst(tipCol, n -> n.getTip().getNaziv());
        FxUtil.tekst(porukaCol, Notifikacija::getPoruka);
        FxUtil.prazanTekst(tabela, "Nema notifikacija.");
        tabela.setRowFactory(tv -> {
            TableRow<Notifikacija> row = new TableRow<>() {
                @Override
                protected void updateItem(Notifikacija n, boolean empty) {
                    super.updateItem(n, empty);
                    getStyleClass().remove("neprocitana");
                    if (!empty && n != null && !n.isProcitana()) {
                        getStyleClass().add("neprocitana");
                    }
                }
            };
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) onProcitano();
            });
            return row;
        });
        ucitaj();
    }

    private void ucitaj() {
        try {
            tabela.getItems().setAll(dao.findZaKorisnika(Session.getKorisnik(), neprocitaneCheck.isSelected()));
            if (MainController.get() != null) {
                MainController.get().osvjeziBrojNotifikacija();
            }
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    @FXML
    private void onOsvjezi() {
        ucitaj();
    }

    @FXML
    private void onProcitano() {
        Notifikacija n = tabela.getSelectionModel().getSelectedItem();
        if (n != null && !n.isProcitana()) {
            dao.oznaciProcitanu(n.getId());
            ucitaj();
        }
    }

    @FXML
    private void onSveProcitane() {
        dao.oznaciSveProcitane(Session.getKorisnik());
        ucitaj();
    }
}
