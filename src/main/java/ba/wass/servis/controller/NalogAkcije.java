package ba.wass.servis.controller;

import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.dao.UtroseniDioDao;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.model.UtroseniDio;
import ba.wass.servis.service.NalogService;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.FxUtil;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.stream.Collectors;

final class NalogAkcije {

    private NalogAkcije() {
    }

    static void historijaUredjaja(Integer uredjajId) {
        if (uredjajId == null) {
            Dialogs.info("Historija uređaja", "Nalog nije vezan za uređaj.");
            return;
        }
        Uredjaj u = new UredjajDao().findById(uredjajId).orElse(null);
        List<RadniNalog> historija = new RadniNalogDao().findHistorijaUredjaja(uredjajId);
        UtroseniDioDao utroseniDao = new UtroseniDioDao();

        TableView<RadniNalog> t = new TableView<>();
        TableColumn<RadniNalog, String> broj = new TableColumn<>("Nalog");
        FxUtil.tekst(broj, RadniNalog::getBroj);
        TableColumn<RadniNalog, String> datum = new TableColumn<>("Datum");
        FxUtil.tekst(datum, n -> Formati.datum(n.getZavrseno() != null ? n.getZavrseno().toLocalDate()
                : n.getTermin() != null ? n.getTermin().toLocalDate() : n.getKreiran().toLocalDate()));
        TableColumn<RadniNalog, String> tip = new TableColumn<>("Tip");
        FxUtil.tekst(tip, n -> n.getTip().getNaziv());
        TableColumn<RadniNalog, String> status = new TableColumn<>("Status");
        FxUtil.tekst(status, n -> n.getStatus().getNaziv());
        TableColumn<RadniNalog, String> majstor = new TableColumn<>("Majstor");
        FxUtil.tekst(majstor, RadniNalog::getMajstorNaziv);
        TableColumn<RadniNalog, String> opis = new TableColumn<>("Problem → urađeno");
        FxUtil.tekst(opis, n -> n.getOpis() + (n.getIzvjestaj() == null ? "" : "  →  " + n.getIzvjestaj()));
        opis.setPrefWidth(420);
        t.getColumns().addAll(List.of(broj, datum, tip, status, majstor, opis));
        t.getItems().setAll(historija);
        t.setPrefSize(940, 300);
        FxUtil.prazanTekst(t, "Na ovom uređaju još nije bilo servisa.");

        TextArea detalji = new TextArea();
        detalji.setEditable(false);
        detalji.setWrapText(true);
        detalji.setPrefRowCount(5);
        t.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n == null) {
                detalji.clear();
                return;
            }
            String dijelovi = utroseniDao.findByNalog(n.getId()).stream()
                    .map(d -> d.getKolicina() + " " + d.getJedinica() + " × " + d.getNaziv())
                    .collect(Collectors.joining(", "));
            detalji.setText(opisNaloga(n) + (dijelovi.isEmpty() ? "" : "\nUtrošeni dijelovi: " + dijelovi));
        });

        Label naslov = new Label(u == null ? "Uređaj" : u.getOpis() + " – " + u.getKupacNaziv());
        naslov.getStyleClass().add("section-title");
        Label garancija = new Label(u == null ? "" : "Ugrađen: " + Formati.datum(u.getDatumUgradnje())
                + "   •   Garancija do: " + Formati.datum(u.getGarancijaDo()) + " (" + u.statusGarancije(java.time.LocalDate.now()) + ")");
        garancija.getStyleClass().add("muted");

        Dialog<Void> d = new Dialog<>();
        d.setTitle("Historija servisa uređaja");
        d.getDialogPane().setContent(new VBox(10, naslov, garancija, t, detalji));
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Dialogs.pripremi(d);
        d.showAndWait();
    }

    static boolean ocjenaKupca(RadniNalog n) {
        Slider slider = new Slider(1, 5, n.getOcjena() == null ? 5 : n.getOcjena());
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        TextArea komentar = new TextArea(n.getKomentarKupca());
        komentar.setPromptText("Komentar kupca (opciono)");
        komentar.setWrapText(true);
        komentar.setPrefRowCount(3);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Ocjena kupca – " + n.getBroj());
        Label info = new Label("Kupac: " + n.getKupacNaziv() + ", tel. " + FxUtil.nvl(n.getKupacTelefon())
                + "\nMajstor: " + FxUtil.nvl(n.getMajstorNaziv()));
        d.getDialogPane().setContent(new VBox(10, info, new Label("Ocjena (1 – 5):"), slider, komentar));
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Dialogs.pripremi(d);
        if (d.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            try {
                new NalogService().ocijeni(n.getId(), (int) Math.round(slider.getValue()), komentar.getText());
                return true;
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
        return false;
    }

    static String opisNaloga(RadniNalog n) {
        StringBuilder sb = new StringBuilder();
        sb.append(n.getBroj()).append(" • ").append(n.getTip()).append(" • ").append(n.getStatus())
                .append(" • hitnost: ").append(n.getHitnost()).append('\n');
        sb.append("Kupac: ").append(n.getKupacNaziv()).append(", ").append(n.getPunaAdresa())
                .append(", tel. ").append(FxUtil.nvl(n.getKupacTelefon())).append('\n');
        if (n.getUredjajOpis() != null) {
            sb.append("Uređaj: ").append(n.getUredjajOpis()).append('\n');
        }
        sb.append("Termin: ").append(n.getTermin() == null ? "nije određen" : Formati.datumVrijeme(n.getTermin()))
                .append("   Majstor: ").append(n.getMajstorNaziv() == null ? "nije dodijeljen" : n.getMajstorNaziv()).append('\n');
        sb.append("Problem: ").append(n.getOpis()).append('\n');
        if (n.getIzvjestaj() != null) {
            sb.append("Izvještaj majstora: ").append(n.getIzvjestaj()).append(" (trajanje: ")
                    .append(Formati.trajanje(n.getTrajanjeMin())).append(", završeno ")
                    .append(Formati.datumVrijeme(n.getZavrseno())).append(")\n");
        }
        if (n.getOcjena() != null) {
            sb.append("Ocjena kupca: ").append(n.getOcjena()).append("/5");
            if (n.getKomentarKupca() != null) {
                sb.append(" – \"").append(n.getKomentarKupca()).append('"');
            }
            sb.append('\n');
        }
        return sb.toString().trim();
    }

    static String dijeloviTekst(List<UtroseniDio> dijelovi) {
        return dijelovi.stream()
                .map(d -> d.getKolicina() + " " + d.getJedinica() + " × " + d.getSifra() + " " + d.getNaziv()
                        + " (" + Formati.novac(d.getIznos()) + ")")
                .collect(Collectors.joining("\n"));
    }
}
