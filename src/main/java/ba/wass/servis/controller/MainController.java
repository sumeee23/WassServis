package ba.wass.servis.controller;

import ba.wass.servis.Main;
import ba.wass.servis.dao.NotifikacijaDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Notifikacija;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.service.AuthService;
import ba.wass.servis.service.NotifikacijaService;
import ba.wass.servis.util.Dialogs;
import ba.wass.servis.util.FxUtil;
import ba.wass.servis.util.Session;
import ba.wass.servis.util.ThemeManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MainController {

    private static MainController instanca;

    @FXML private VBox navBox;
    @FXML private Label ulogaLabel;
    @FXML private Label verzijaLabel;
    @FXML private Label naslovLabel;
    @FXML private Label badgeLabel;
    @FXML private MenuButton korisnikMenu;
    @FXML private MenuItem temaItem;
    @FXML private StackPane contentPane;

    private final ToggleGroup navGroup = new ToggleGroup();
    private final Map<Ekran, ToggleButton> navDugmad = new EnumMap<>(Ekran.class);
    private final NotifikacijaDao notifikacijaDao = new NotifikacijaDao();
    private Timeline notifTimer;
    private int zadnjaNotifikacijaId;

    @FXML
    private void initialize() {
        instanca = this;
        Korisnik k = Session.getKorisnik();
        ulogaLabel.setText(k.getUloga().getNaziv());
        korisnikMenu.setText(k.getPunoIme());
        String verzija = Main.class.getPackage().getImplementationVersion();
        verzijaLabel.setText("Verzija " + (verzija == null ? "razvojna" : verzija));
        osvjeziTekstTeme();

        for (Ekran e : Ekran.values()) {
            if (e.dozvoljen(k.getUloga())) {
                ToggleButton b = new ToggleButton(e.getNaslov());
                b.getStyleClass().add("nav-button");
                b.setMaxWidth(Double.MAX_VALUE);
                b.setToggleGroup(navGroup);
                b.setOnAction(ev -> {
                    b.setSelected(true);
                    prikazi(e);
                });
                navBox.getChildren().add(b);
                navDugmad.put(e, b);
            }
        }

        prikazi(Ekran.pocetni(k.getUloga()));
        pokreniNotifikacije(k);
    }

    public static MainController get() {
        return instanca;
    }

    public <T> T prikazi(Ekran ekran) {
        return prikazi(ekran, null);
    }

    @SuppressWarnings("unchecked")
    public <T> T prikazi(Ekran ekran, Consumer<T> priprema) {
        if (!ekran.dozvoljen(Session.getKorisnik().getUloga())) {
            Dialogs.greska("Pristup odbijen", "Nemate pravo pristupa ekranu: " + ekran.getNaslov());
            return null;
        }
        try {
            FXMLLoader loader = FxUtil.ucitaj(ekran.getFxml());
            T controller = loader.getController();
            if (priprema != null && controller != null) {
                priprema.accept(controller);
            }
            Node view = loader.getRoot();
            contentPane.getChildren().setAll(view);
            naslovLabel.setText(ekran.getNaslov());
            ToggleButton b = navDugmad.get(ekran);
            if (b != null) {
                b.setSelected(true);
            } else if (navGroup.getSelectedToggle() != null) {
                navGroup.getSelectedToggle().setSelected(false);
            }
            return (T) controller;
        } catch (RuntimeException e) {
            Dialogs.greska(e.getCause() != null ? e.getCause() : e);
            return null;
        }
    }

    private void pokreniNotifikacije(Korisnik k) {
        zadnjaNotifikacijaId = notifikacijaDao.maxNeprocitanaId(k);
        osvjeziBrojNotifikacija();
        if (k.getUloga() != Uloga.MAJSTOR) {
            Task<Void> provjera = new Task<>() {
                @Override
                protected Void call() {
                    NotifikacijaService s = new NotifikacijaService();
                    s.provjeriGarancije(LocalDate.now());
                    s.provjeriSveZalihe(LocalDate.now());
                    return null;
                }
            };
            provjera.setOnSucceeded(e -> provjeriNove());
            provjera.setOnFailed(e -> provjera.getException().printStackTrace());
            Thread t = new Thread(provjera, "notif-provjera");
            t.setDaemon(true);
            t.start();
        } else {
            Platform.runLater(this::provjeriNove);
        }
        notifTimer = new Timeline(new KeyFrame(Duration.seconds(30), e -> provjeriNove()));
        notifTimer.setCycleCount(Timeline.INDEFINITE);
        notifTimer.play();
    }

    private void provjeriNove() {
        Korisnik k = Session.getKorisnik();
        if (k == null) {
            return;
        }
        try {
            List<Notifikacija> neprocitane = notifikacijaDao.findZaKorisnika(k, true);
            List<Notifikacija> nove = neprocitane.stream().filter(n -> n.getId() > zadnjaNotifikacijaId).toList();
            if (!nove.isEmpty()) {
                Notifikacija prva = nove.getFirst();
                String naslov = nove.size() == 1 ? prva.getTip().getNaziv() : nove.size() + " nove notifikacije";
                Dialogs.toast(naslov, prva.getPoruka());
                zadnjaNotifikacijaId = nove.stream().mapToInt(Notifikacija::getId).max().orElse(zadnjaNotifikacijaId);
            } else if (zadnjaNotifikacijaId == 0 && !neprocitane.isEmpty()) {
                zadnjaNotifikacijaId = neprocitane.getFirst().getId();
            }
            postaviBadge(neprocitane.size());
        } catch (RuntimeException e) {
            System.err.println("Provjera notifikacija nije uspjela: " + e.getMessage());
        }
    }

    public void osvjeziBrojNotifikacija() {
        try {
            postaviBadge(notifikacijaDao.countNeprocitane(Session.getKorisnik()));
        } catch (RuntimeException e) {
            System.err.println("Broj notifikacija nije dostupan: " + e.getMessage());
        }
    }

    private void postaviBadge(int broj) {
        badgeLabel.setText(String.valueOf(broj));
        badgeLabel.setVisible(broj > 0);
        badgeLabel.setManaged(broj > 0);
    }

    @FXML
    private void onNotifikacije() {
        prikazi(Ekran.NOTIFIKACIJE);
    }

    @FXML
    private void onTema() {
        ThemeManager.setTema(ThemeManager.getTema() == ThemeManager.Tema.TAMNA
                ? ThemeManager.Tema.SVIJETLA : ThemeManager.Tema.TAMNA);
        osvjeziTekstTeme();
    }

    public void osvjeziTekstTeme() {
        temaItem.setText(ThemeManager.getTema() == ThemeManager.Tema.TAMNA ? "Svijetla tema" : "Tamna tema");
    }

    @FXML
    private void onPromjenaLozinke() {
        PasswordField stara = new PasswordField();
        PasswordField nova = new PasswordField();
        PasswordField potvrda = new PasswordField();
        GridPane g = new GridPane();
        g.getStyleClass().add("form-grid");
        g.addRow(0, new Label("Trenutna lozinka"), stara);
        g.addRow(1, new Label("Nova lozinka"), nova);
        g.addRow(2, new Label("Potvrda nove lozinke"), potvrda);
        Label napomena = new Label("Najmanje 8 znakova, barem jedno slovo i jedan broj.");
        napomena.getStyleClass().add("muted");
        g.add(napomena, 0, 3, 2, 1);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Promjena lozinke");
        d.getDialogPane().setContent(g);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Dialogs.pripremi(d);
        Platform.runLater(stara::requestFocus);
        if (d.showAndWait().filter(b -> b == ButtonType.OK).isPresent()) {
            try {
                new AuthService().promijeniLozinku(Session.getKorisnik(), stara.getText(), nova.getText(), potvrda.getText());
                Dialogs.info("Lozinka promijenjena", "Vaša lozinka je uspješno promijenjena.");
            } catch (RuntimeException e) {
                Dialogs.greska(e);
            }
        }
    }

    @FXML
    private void onOdjava() {
        if (notifTimer != null) {
            notifTimer.stop();
        }
        new AuthService().odjava();
        instanca = null;
        Main.prikaziPrijavu();
    }
}
