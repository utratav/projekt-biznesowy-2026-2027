package pl.wawel.wycieczki.store;

import org.springframework.stereotype.Component;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;

import java.util.ArrayList;
import java.util.List;

/**
 * Wspolny magazyn danych w pamieci - jeden dla calej aplikacji.
 * Serwisy korzystaja z tych samych list, bez duplikowania stanu.
 */
@Component
public class InMemoryDataStore {

    private final List<Tour> tours = new ArrayList<>();
    private final List<TourAddon> addons = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    private int nextTourId = 1;
    private int nextReservationId = 1;

    public List<Tour> getTours() {
        return tours;
    }

    public List<TourAddon> getAddons() {
        return addons;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public int nextTourId() {
        return nextTourId++;
    }

    public int nextReservationId() {
        return nextReservationId++;
    }
}
