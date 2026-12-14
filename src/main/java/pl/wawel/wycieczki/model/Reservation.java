package pl.wawel.wycieczki.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Encja domenowa: rezerwacja.
 */
public class Reservation {

    private int id;
    private int tourId;
    private String tourTitle;
    private String customerName;
    private int participants;

    private boolean withGuide;
    private boolean hasInsurance;
    private List<String> selectedAddons = new ArrayList<>();

    private String originalDateAndTime;

    private ReservationStatus status = ReservationStatus.CONFIRMED;
    private String statusNote = "Rezerwacja aktywna i potwierdzona.";

    public Reservation() {
    }

    public Reservation(int id, Tour tour, String customerName, int participants,
                       boolean withGuide, boolean hasInsurance, List<String> selectedAddons) {
        this.id = id;
        this.tourId = tour.getId();
        this.tourTitle = tour.getTitle();
        this.customerName = customerName;
        this.participants = participants;
        this.withGuide = withGuide;
        this.hasInsurance = hasInsurance;
        this.selectedAddons = selectedAddons != null ? new ArrayList<>(selectedAddons) : new ArrayList<>();
        this.originalDateAndTime = tour.getDate() + " (" + tour.getStartTime() + " - " + tour.getEndTime() + ")";
        this.status = ReservationStatus.CONFIRMED;
        this.statusNote = "Rezerwacja aktywna i potwierdzona.";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTourId() {
        return tourId;
    }

    public void setTourId(int tourId) {
        this.tourId = tourId;
    }

    public String getTourTitle() {
        return tourTitle;
    }

    public void setTourTitle(String tourTitle) {
        this.tourTitle = tourTitle;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getParticipants() {
        return participants;
    }

    public void setParticipants(int participants) {
        this.participants = participants;
    }

    public boolean isWithGuide() {
        return withGuide;
    }

    public void setWithGuide(boolean withGuide) {
        this.withGuide = withGuide;
    }

    public boolean isHasInsurance() {
        return hasInsurance;
    }

    public void setHasInsurance(boolean hasInsurance) {
        this.hasInsurance = hasInsurance;
    }

    public List<String> getSelectedAddons() {
        return selectedAddons;
    }

    public void setSelectedAddons(List<String> selectedAddons) {
        this.selectedAddons = selectedAddons != null ? new ArrayList<>(selectedAddons) : new ArrayList<>();
    }

    public String getOriginalDateAndTime() {
        return originalDateAndTime;
    }

    public void setOriginalDateAndTime(String originalDateAndTime) {
        this.originalDateAndTime = originalDateAndTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getStatusNote() {
        return statusNote;
    }

    public void setStatusNote(String statusNote) {
        this.statusNote = statusNote;
    }
}
