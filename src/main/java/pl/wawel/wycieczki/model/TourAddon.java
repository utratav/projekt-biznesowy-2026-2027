package pl.wawel.wycieczki.model;

/**
 * Klasa reprezentujaca opcje dodatkowa (dodatek do wycieczki),
 * np. Przewodnik, Audioprzewodnik, Ubezpieczenie od rezygnacji.
 */
public class TourAddon {

    public String code;        //"GUIDE", "INSURANCE", "AUDIOGUIDE"
    public String name;        // nazwa
    public String description; // opis

    public TourAddon() {
    }

    public TourAddon(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
