package ba.wass.servis.util;

import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.StatusNaloga;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;
import java.util.function.Function;

public final class FxUtil {

    private FxUtil() {
    }

    public static FXMLLoader ucitaj(String fxml) {
        URL url = Objects.requireNonNull(FxUtil.class.getResource("/ba/wass/servis/view/" + fxml), "Nedostaje FXML: " + fxml);
        FXMLLoader loader = new FXMLLoader(url);
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Greška pri učitavanju ekrana " + fxml, e);
        }
        return loader;
    }

    public static <S> void tekst(TableColumn<S, String> kolona, Function<S, String> vrijednost) {
        kolona.setCellValueFactory(c -> new SimpleStringProperty(nvl(vrijednost.apply(c.getValue()))));
    }

    public static <S, T> void vrijednost(TableColumn<S, T> kolona, Function<S, T> vrijednost) {
        kolona.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(vrijednost.apply(c.getValue())));
    }

    public static <S, T> void formatirano(TableColumn<S, T> kolona, Function<S, T> vrijednost, Function<T, String> format) {
        vrijednost(kolona, vrijednost);
        kolona.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : format.apply(item));
            }
        });
    }

    public static <S> void statusKolona(TableColumn<S, StatusNaloga> kolona, Function<S, StatusNaloga> vrijednost) {
        vrijednost(kolona, vrijednost);
        kolona.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(StatusNaloga s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) {
                    setGraphic(null);
                } else {
                    Label l = new Label(s.getNaziv());
                    l.getStyleClass().addAll("status-chip", "status-" + s.name());
                    setGraphic(l);
                }
                setText(null);
            }
        });
    }

    public static <S> void hitnostKolona(TableColumn<S, Hitnost> kolona, Function<S, Hitnost> vrijednost) {
        vrijednost(kolona, vrijednost);
        kolona.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Hitnost h, boolean empty) {
                super.updateItem(h, empty);
                getStyleClass().removeIf(cls -> cls.startsWith("hitnost-"));
                if (empty || h == null) {
                    setText(null);
                } else {
                    setText(h.getNaziv());
                    getStyleClass().add("hitnost-" + h.name());
                }
            }
        });
    }

    public static void prazanTekst(TableView<?> t, String tekst) {
        Label l = new Label(tekst);
        l.getStyleClass().add("muted");
        t.setPlaceholder(l);
    }

    public static File sacuvajKao(String naslov, String predlozenNaziv, String opis, String ekstenzija) {
        FileChooser fc = new FileChooser();
        fc.setTitle(naslov);
        fc.setInitialFileName(predlozenNaziv);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(opis, "*." + ekstenzija));
        File home = new File(System.getProperty("user.home"), "Documents");
        if (home.isDirectory()) {
            fc.setInitialDirectory(home);
        }
        return fc.showSaveDialog(Dialogs.getVlasnik());
    }

    public static void otvoriFajl(File f) {
        try {
            ba.wass.servis.Main.otvoriDokument(f.toURI().toString());
        } catch (Exception e) {
            Dialogs.info("PDF sačuvan", "Fajl je sačuvan: " + f.getAbsolutePath());
        }
    }

    public static void potvrdiSpinner(javafx.scene.control.Spinner<Integer> s) {
        if (!s.isEditable()) {
            return;
        }
        try {
            Integer v = s.getValueFactory().getConverter().fromString(s.getEditor().getText().trim());
            if (v != null) {
                s.getValueFactory().setValue(v);
            }
        } catch (RuntimeException e) {
            s.getEditor().setText(String.valueOf(s.getValue()));
        }
    }

    public static String nvl(String s) {
        return s == null ? "" : s;
    }
}
