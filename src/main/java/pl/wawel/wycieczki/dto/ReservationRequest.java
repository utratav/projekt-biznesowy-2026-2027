package pl.wawel.wycieczki.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Dane z formularza rezerwacji (JSON z frontendu).
 */
public class ReservationRequest {

    @Min(value = 1, message = "Identyfikator wycieczki jest wymagany")
    private int tourId;

    @NotBlank(message = "Imie i nazwisko sa wymagane")
    private String customerName;

    @Min(value = 1, message = "Liczba uczestnikow musi wynosic co najmniej 1")
    private int participants;

    @NotNull(message = "Lista dodatkow nie moze byc null")
    private List<String> selectedAddonCodes = new ArrayList<>();

    public int getTourId() {
        return tourId;
    }

    public void setTourId(int tourId) {
        this.tourId = tourId;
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

    public List<String> getSelectedAddonCodes() {
        return selectedAddonCodes;
    }

    public void setSelectedAddonCodes(List<String> selectedAddonCodes) {
        this.selectedAddonCodes = selectedAddonCodes != null ? selectedAddonCodes : new ArrayList<>();
    }
}
