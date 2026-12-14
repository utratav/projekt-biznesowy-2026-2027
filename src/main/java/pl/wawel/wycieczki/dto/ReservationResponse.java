package pl.wawel.wycieczki.dto;

import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.ReservationStatus;

import java.util.ArrayList;
import java.util.List;

public class ReservationResponse {

    private int id;
    private int tourId;
    private String tourTitle;
    private String customerName;
    private int participants;
    private boolean withGuide;
    private boolean hasInsurance;
    private List<String> selectedAddons = new ArrayList<>();
    private String originalDateAndTime;
    private ReservationStatus status;
    private String statusNote;

    public static ReservationResponse from(Reservation reservation) {
        ReservationResponse r = new ReservationResponse();
        r.id = reservation.getId();
        r.tourId = reservation.getTourId();
        r.tourTitle = reservation.getTourTitle();
        r.customerName = reservation.getCustomerName();
        r.participants = reservation.getParticipants();
        r.withGuide = reservation.isWithGuide();
        r.hasInsurance = reservation.isHasInsurance();
        r.selectedAddons = new ArrayList<>(reservation.getSelectedAddons());
        r.originalDateAndTime = reservation.getOriginalDateAndTime();
        r.status = reservation.getStatus();
        r.statusNote = reservation.getStatusNote();
        return r;
    }

    public int getId() {
        return id;
    }

    public int getTourId() {
        return tourId;
    }

    public String getTourTitle() {
        return tourTitle;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getParticipants() {
        return participants;
    }

    public boolean isWithGuide() {
        return withGuide;
    }

    public boolean isHasInsurance() {
        return hasInsurance;
    }

    public List<String> getSelectedAddons() {
        return selectedAddons;
    }

    public String getOriginalDateAndTime() {
        return originalDateAndTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getStatusNote() {
        return statusNote;
    }
}
