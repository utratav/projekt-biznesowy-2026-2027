package pl.wawel.wycieczki.model;

/**
 * Opcja dodatkowa do wycieczki.
 * Kod moze byc systemowy ({@link AddonCode}) albo dowolny, dodany przez administratora.
 */
public class TourAddon {

    public String code;
    public String name;
    public String description;

    public TourAddon() {
    }

    public TourAddon(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public TourAddon(AddonCode code, String name, String description) {
        this(code.name(), name, description);
    }
}
