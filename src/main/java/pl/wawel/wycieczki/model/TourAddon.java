package pl.wawel.wycieczki.model;

/**
 * Encja domenowa: opcja dodatkowa.
 * Kod moze byc systemowy ({@link AddonCode}) albo dowolny, dodany przez administratora.
 */
public class TourAddon {

    private String code;
    private String name;
    private String description;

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
