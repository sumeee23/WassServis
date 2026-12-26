package ba.wass.servis.model;

import java.util.EnumSet;
import java.util.Set;

public enum StatusNaloga {
    NOVI("Novi"),
    DODIJELJEN("Dodijeljen"),
    U_RADU("U radu"),
    ZAVRSEN("Završen"),
    OTKAZAN("Otkazan");

    private final String naziv;

    StatusNaloga(String naziv) {
        this.naziv = naziv;
    }

    public String getNaziv() {
        return naziv;
    }

    public Set<StatusNaloga> sljedeci() {
        return switch (this) {
            case NOVI -> EnumSet.of(DODIJELJEN, OTKAZAN);
            case DODIJELJEN -> EnumSet.of(DODIJELJEN, U_RADU, OTKAZAN);
            case U_RADU -> EnumSet.of(ZAVRSEN, OTKAZAN);
            case ZAVRSEN, OTKAZAN -> EnumSet.noneOf(StatusNaloga.class);
        };
    }

    public boolean mozePreciU(StatusNaloga novi) {
        return sljedeci().contains(novi);
    }

    public boolean isOtvoren() {
        return this != ZAVRSEN && this != OTKAZAN;
    }

    @Override
    public String toString() {
        return naziv;
    }
}
