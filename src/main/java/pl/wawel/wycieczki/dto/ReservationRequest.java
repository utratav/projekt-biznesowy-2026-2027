package pl.wawel.wycieczki.dto;

import java.util.List;

/**
 * Dane z formularza rezerwacji (JSON z frontendu).
 */
public class ReservationRequest {
    public int tourId;
    public String customerName;
    public int participants;
    public List<String> selectedAddonCodes;
}
