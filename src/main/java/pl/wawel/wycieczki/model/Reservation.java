package pl.wawel.wycieczki.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentujaca rezerwacje.
 */
public class Reservation {

    public int id;
    public int tourId;
    public String tourTitle;
    public String customerName;
    public int participants;

    public boolean withGuide;
    public boolean hasInsurance;
    public List<String> selectedAddons = new ArrayList<>();

    public String originalDateAndTime;

    public ReservationStatus status = ReservationStatus.CONFIRMED;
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
        this.status = ReservationStatus.CONFIRMED;
        this.statusNote = "Rezerwacja aktywna i potwierdzona.";
    }
}
