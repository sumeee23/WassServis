package ba.wass.servis.util;

import javafx.scene.Scene;
import javafx.stage.Window;

import java.util.Objects;
import java.util.prefs.Preferences;

public final class ThemeManager {

    public enum Tema { SVIJETLA, TAMNA }

    private static final Preferences PREFS = Preferences.userRoot().node("ba/wass/servis");
    private static final String KLJUC = "tema";
    private static final String APP_CSS = css("app.css");
    private static final String DARK_CSS = css("dark.css");

    private ThemeManager() {
    }

    private static String css(String naziv) {
        return Objects.requireNonNull(ThemeManager.class.getResource("/ba/wass/servis/css/" + naziv),
                "Nedostaje stil " + naziv).toExternalForm();
    }

    public static Tema getTema() {
        try {
            return Tema.valueOf(PREFS.get(KLJUC, Tema.SVIJETLA.name()));
        } catch (IllegalArgumentException e) {
            return Tema.SVIJETLA;
        }
    }

    public static void setTema(Tema tema) {
        PREFS.put(KLJUC, tema.name());
        for (Window w : Window.getWindows()) {
            if (w.getScene() != null) {
                primijeni(w.getScene());
            }
        }
    }

    public static void primijeni(Scene scene) {
        scene.getStylesheets().setAll(APP_CSS);
        if (getTema() == Tema.TAMNA) {
            scene.getStylesheets().add(DARK_CSS);
        }
    }
}
