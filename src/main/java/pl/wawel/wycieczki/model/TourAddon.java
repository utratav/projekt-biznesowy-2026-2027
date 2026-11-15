package pl.wawel.wycieczki.model;

/**
 * Klasa reprezentujaca opcje dodatkowa (dodatek do wycieczki),
 * np. Przewodnik, Audioprzewodnik, Ubezpieczenie od rezygnacji.
 * Pozwala na latwa rozbudowe systemu o nowe opcje bez zmiany kodu wycieczki.
 */
public class TourAddon {

    public String code;        // np. "GUIDE", "INSURANCE", "AUDIOGUIDE"
    public String name;        // np. "Ubezpieczenie od rezygnacji"
    public String description; // opis co daje ten dodatek w logice biznesowej

    public TourAddon() {
    }

    public TourAddon(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
