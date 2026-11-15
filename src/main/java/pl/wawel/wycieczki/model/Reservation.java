package pl.wawel.wycieczki.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentujaca rezerwacje wycieczki przez uzytkownika.
 * Przechowuje tzw. Snapshot (migawke warunkow z dnia rezerwacji) oraz aktualny status.
 */
public class Reservation {

    public int id;
    public int tourId;
    public String tourTitle;
    public String customerName;
    public int participants;

    public boolean withGuide;           // Czy wybrano opcje z przewodnikiem
    public boolean hasInsurance;        // Czy wybrano dodatek: Ubezpieczenie od rezygnacji
    public List<String> selectedAddons = new ArrayList<>(); // Lista wybranych opcji dodatkowych

    // Zapamietane warunki z momentu rezerwacji (data i godziny), gdyby Admin pozniej edytowal wycieczke
    public String originalDateAndTime;

    /*
     * Mozliwe statusy rezerwacji:
     * - "CONFIRMED"            -> Potwierdzona
     * - "REQUIRES_ACCEPTANCE"  -> Admin zmienil wycieczke (np. remont) - czeka na decyzje klienta
     * - "CANCELLED_BY_ADMIN"   -> Odwolana przez organizatora (np. calkowity remont)
     * - "CANCELLED_BY_USER"    -> Anulowana przez klienta
     */
    public String status = "CONFIRMED";
    public String statusNote = "Rezerwacja aktywna i potwierdzona.";

    public Reservation() {
    }

    public Reservation(int id, Tour tour, String customerName, int participants,
                       boolean withGuide, boolean hasInsurance, List<String> selectedAddons) {
        this.id = id;
        this.tourId = tour.id;
        this.tourTitle = tour.title;
        this.customerName = customerName;
        this.participants = participants;
        this.withGuide = withGuide;
        this.hasInsurance = hasInsurance;
        this.selectedAddons = selectedAddons;
        this.originalDateAndTime = tour.date + " (" + tour.startTime + " - " + tour.endTime + ")";
        this.status = "CONFIRMED";
        this.statusNote = "Rezerwacja aktywna i potwierdzona.";
    }
}
