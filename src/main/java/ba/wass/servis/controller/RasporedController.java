package ba.wass.servis.controller;

import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RasporedController {

    public record Red(Majstor majstor, List<RadniNalog> nalozi) {
        List<RadniNalog> naDan(LocalDate dan) {
            return nalozi.stream().filter(n -> n.getTermin().toLocalDate().equals(dan)).toList();
        }
    }

    @FXML private Label sedmicaLabel;
    @FXML private TableView<Red> tabela;
    @FXML private ListView<RadniNalog> nedodijeljeniList;

    private final MajstorDao majstorDao = new MajstorDao();
    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private LocalDate ponedjeljak = LocalDate.now().with(DayOfWeek.MONDAY);

    @FXML
    private void initialize() {
        nedodijeljeniList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(RadniNalog n, boolean empty) {
                super.updateItem(n, empty);
                if (empty || n == null) {
                    setText(null);
                } else {
                    setText(n.getBroj() + " • " + n.getHitnost() + "\n" + n.getKupacNaziv() + ", " + n.getGrad()
                            + "\n" + (n.getTermin() == null ? "termin nije određen" : Formati.datumVrijeme(n.getTermin())));
                }
            }
        });
        nedodijeljeniList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                onDodijeli();
            }
        });
        ucitaj();
    }

    private void ucitaj() {
        try {
            LocalDate nedjelja = ponedjeljak.plusDays(6);
            sedmicaLabel.setText(Formati.datum(ponedjeljak) + " – " + Formati.datum(nedjelja));
            napraviKolone();
            List<RadniNalog> raspored = nalogDao.findRaspored(ponedjeljak, nedjelja);
            List<Red> redovi = new ArrayList<>();
            for (Majstor m : majstorDao.findAktivni()) {
                redovi.add(new Red(m, raspored.stream().filter(n -> Objects.equals(n.getMajstorId(), m.getId())).toList()));
            }
            tabela.getItems().setAll(redovi);
            nedodijeljeniList.getItems().setAll(
                    nalogDao.find(new RadniNalogDao.Filter(null, StatusNaloga.NOVI, null, null, null, false)));
        } catch (RuntimeException e) {
            Dialogs.greska(e);
        }
    }

    private void napraviKolone() {
        tabela.getColumns().clear();
        TableColumn<Red, Red> majstorCol = new TableColumn<>("Majstor");
        majstorCol.setPrefWidth(160);
        majstorCol.setMinWidth(140);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        majstorCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        majstorCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Red r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) {
                    setGraphic(null);
                    return;
                }
                Label ime = new Label(r.majstor().getPunoIme() + (r.majstor().isDostupan() ? "" : " (nedostupan)"));
                ime.getStyleClass().add("section-title");
                Label spec = new Label(Objects.toString(r.majstor().getSpecijalnost(), "") + "\n"
                        + Objects.toString(r.majstor().getGrad(), ""));
                spec.getStyleClass().add("muted");
                setGraphic(new VBox(2, ime, spec));
            }
        });
        tabela.getColumns().add(majstorCol);

        LocalDate danas = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate dan = ponedjeljak.plusDays(i);
            String naslov = Formati.danUSedmici(dan) + "\n" + Formati.datum(dan) + (dan.equals(danas) ? " (danas)" : "");
            TableColumn<Red, Red> col = new TableColumn<>(naslov);
            col.setPrefWidth(i >= 5 ? 90 : 120);
            col.setMinWidth(85);
            col.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
            col.setCellFactory(c -> new TableCell<>() {
                @Override
                protected void updateItem(Red r, boolean empty) {
                    super.updateItem(r, empty);
                    if (empty || r == null) {
                        setGraphic(null);
                        return;
                    }
                    VBox box = new VBox();
                    box.getStyleClass().add("raspored-cell");
                    List<RadniNalog> nalozi = r.naDan(dan);
                    if (nalozi.isEmpty()) {
                        Label slobodan = new Label(dan.getDayOfWeek().getValue() >= 6 ? "" : "slobodan");
                        slobodan.getStyleClass().add("raspored-slobodan");
                        box.getChildren().add(slobodan);
                    }
                    for (RadniNalog n : nalozi) {
                        Label l = new Label(Formati.vrijeme(n.getTermin()) + " " + n.getKupacNaziv() + ", " + n.getGrad());
                        l.getStyleClass().add("raspored-stavka");
                        l.setMaxWidth(Double.MAX_VALUE);
                        l.setTooltip(new Tooltip(n.getBroj() + " – " + n.getStatus() + "\n" + n.getOpis()));
                        box.getChildren().add(l);
                    }
                    setGraphic(box);
                }
            });
            tabela.getColumns().add(col);
        }
    }

    @FXML
    private void onPrethodna() {
        ponedjeljak = ponedjeljak.minusWeeks(1);
        ucitaj();
    }

    @FXML
    private void onSljedeca() {
        ponedjeljak = ponedjeljak.plusWeeks(1);
        ucitaj();
    }

    @FXML
    private void onDanas() {
        ponedjeljak = LocalDate.now().with(DayOfWeek.MONDAY);
        ucitaj();
    }

    @FXML
    private void onDodijeli() {
        RadniNalog n = nedodijeljeniList.getSelectionModel().getSelectedItem();
        if (n == null) {
            Dialogs.info("Dodjela naloga", "Izaberite nalog sa liste.");
            return;
        }
        if (NalogDialogController.otvori(n, null, null)) {
            ucitaj();
        }
    }
}
