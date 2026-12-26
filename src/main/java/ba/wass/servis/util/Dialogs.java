package ba.wass.servis.util;

import ba.wass.servis.dao.DaoException;
import ba.wass.servis.service.ServiceException;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.Optional;

public final class Dialogs {

    private static Window vlasnik;

    private Dialogs() {
    }

    public static void setVlasnik(Window w) {
        vlasnik = w;
    }

    public static Window getVlasnik() {
        return vlasnik;
    }

    public static void info(String naslov, String poruka) {
        alert(Alert.AlertType.INFORMATION, naslov, poruka).showAndWait();
    }

    public static void greska(String naslov, String poruka) {
        alert(Alert.AlertType.ERROR, naslov, poruka).showAndWait();
    }

    public static void greska(Throwable e) {
        String poruka = (e instanceof ServiceException || e instanceof DaoException) && e.getMessage() != null
                ? e.getMessage()
                : "Došlo je do neočekivane greške: " + e.getMessage();
        if (!(e instanceof ServiceException)) {
            e.printStackTrace();
        }
        greska("Greška", poruka);
    }

    public static boolean potvrda(String naslov, String poruka) {
        Alert a = alert(Alert.AlertType.CONFIRMATION, naslov, poruka);
        a.getButtonTypes().setAll(new ButtonType("Da", ButtonType.OK.getButtonData()),
                new ButtonType("Ne", ButtonType.CANCEL.getButtonData()));
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get().getButtonData() == ButtonType.OK.getButtonData();
    }

    private static Alert alert(Alert.AlertType tip, String naslov, String poruka) {
        Alert a = new Alert(tip);
        a.setTitle(naslov);
        a.setHeaderText(null);
        a.setContentText(poruka);
        pripremi(a);
        return a;
    }

    public static void pripremi(Dialog<?> d) {
        if (vlasnik != null) {
            d.initOwner(vlasnik);
        }
        DialogPane pane = d.getDialogPane();
        pane.setMinWidth(420);
        if (pane.getScene() != null) {
            ThemeManager.primijeni(pane.getScene());
        }
    }

    public static Stage modalniProzor(String naslov, Parent sadrzaj) {
        Stage s = new Stage();
        s.setTitle(naslov);
        s.initModality(Modality.WINDOW_MODAL);
        if (vlasnik != null) {
            s.initOwner(vlasnik);
        }
        Scene scene = new Scene(sadrzaj);
        ThemeManager.primijeni(scene);
        s.setScene(scene);
        return s;
    }

    public static void toast(String naslov, String poruka) {
        if (vlasnik == null || !vlasnik.isShowing()) {
            return;
        }
        Label n = new Label(naslov);
        n.getStyleClass().add("toast-naslov");
        Label p = new Label(poruka);
        p.setWrapText(true);
        VBox box = new VBox(4, n, p);
        box.getStyleClass().add("toast");
        box.getStylesheets().addAll(vlasnik.getScene().getStylesheets());
        box.setPrefWidth(340);

        Popup popup = new Popup();
        popup.getContent().add(box);
        popup.setAutoHide(false);
        popup.show(vlasnik);
        popup.setX(vlasnik.getX() + vlasnik.getWidth() - 370);
        popup.setY(vlasnik.getY() + vlasnik.getHeight() - box.getHeight() - 40);

        FadeTransition fade = new FadeTransition(Duration.millis(600), box);
        fade.setFromValue(1);
        fade.setToValue(0);
        SequentialTransition t = new SequentialTransition(new PauseTransition(Duration.seconds(6)), fade);
        t.setOnFinished(e -> popup.hide());
        box.setOnMouseClicked(e -> popup.hide());
        t.play();
    }
}
