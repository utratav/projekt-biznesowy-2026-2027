package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.ReservationStatus;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourStatus;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.List;

/**
 * Logika katalogu wycieczek (dodawanie, edycja, odwolanie).
 */
@Service
public class TourService {

    private final InMemoryDataStore store;

    public TourService(InMemoryDataStore store) {
        this.store = store;
    }

    public List<Tour> getAllTours() {
        return store.getTours();
    }

    public Tour findTourById(int id) {
        for (Tour tour : store.getTours()) {
            if (tour.id == id) {
                return tour;
            }
        }
        return null;
    }

    public String addTour(Tour newTour) {
        newTour.id = store.nextTourId();
        newTour.availableSpots = newTour.maxSpots;
        newTour.status = TourStatus.ACTIVE;
        if (!newTour.calculateDuration()) {
            return "BLAD: Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!";
        }

        store.getTours().add(newTour);
        return "OK";
    }

    /**
     * Edycja wycieczki. Przy istotnej zmianie aktywne rezerwacje wymagaja akceptacji klienta.
     */
    public String updateTour(int tourId, Tour updatedData, String changeReason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Nie znaleziono wycieczki.";
        }

        if (updatedData.maxSpots <= 0) {
            return "BLAD: Limit miejsc musi wynosic co najmniej 1.";
        }
        int bookedSpots = tour.maxSpots - tour.availableSpots;
        if (updatedData.maxSpots < bookedSpots) {
            return "BLAD: Nie mozna ustawic limitu miejsc na " + updatedData.maxSpots
                    + ", poniewaz zajete sa juz " + bookedSpots + " miejsca.";
        }

        Tour timeCheck = new Tour();
        timeCheck.startTime = updatedData.startTime;
        timeCheck.endTime = updatedData.endTime;
        if (!timeCheck.calculateDuration()) {
            return "BLAD: Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!";
        }

        boolean importantChange = !tour.date.equals(updatedData.date)
                || !tour.startTime.equals(updatedData.startTime)
                || !tour.endTime.equals(updatedData.endTime)
                || !tour.title.equals(updatedData.title)
                || !tour.description.equals(updatedData.description);

        tour.title = updatedData.title;
        tour.location = updatedData.location;
        tour.description = updatedData.description;
        tour.whatIsIncluded = updatedData.whatIsIncluded;
        tour.date = updatedData.date;
        tour.startTime = updatedData.startTime;
        tour.endTime = updatedData.endTime;
        tour.durationText = timeCheck.durationText;
        tour.guideAvailable = updatedData.guideAvailable;
        tour.allowedAddonCodes = updatedData.allowedAddonCodes;
        tour.maxSpots = updatedData.maxSpots;
        tour.availableSpots = updatedData.maxSpots - bookedSpots;

        String reasonText = (changeReason != null && !changeReason.trim().isEmpty())
                ? changeReason.trim()
                : "Zmiana harmonogramu lub trasy przez organizatora.";

        if (importantChange) {
            tour.status = TourStatus.MODIFIED;
            tour.adminMessage = "Zmiana warunkow: " + reasonText;

            for (Reservation res : store.getReservations()) {
                if (res.tourId == tourId && res.status == ReservationStatus.CONFIRMED) {
                    res.status = ReservationStatus.REQUIRES_ACCEPTANCE;
                    res.statusNote = "UWAGA: Organizator edytowal wycieczke (" + reasonText + "). "
                            + "Nowy termin: " + tour.date + " (" + tour.startTime + "-" + tour.endTime + "). "
                            + "Zaakceptuj nowe warunki lub zrezygnuj.";
                }
            }
        }

        return "OK";
    }

    /**
     * Usuniecie (gdy brak rezerwacji) albo odwolanie wycieczki (gdy sa rezerwacje).
     */
    public String deleteOrCancelTour(int tourId, String reason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Nie znaleziono wycieczki.";
        }

        boolean hasAnyReservations = false;
        for (Reservation res : store.getReservations()) {
            if (res.tourId == tourId) {
                hasAnyReservations = true;
                break;
            }
        }

        if (!hasAnyReservations) {
            store.getTours().remove(tour);
            return "USUNIETO: Wycieczka nie miala rezerwacji, wiec zostala usunieta.";
        }

        String cancelReason = (reason != null && !reason.trim().isEmpty())
                ? reason.trim()
                : "Wypadl nagly remont / przyczyny techniczne.";

        tour.status = TourStatus.CANCELLED;
        tour.adminMessage = "WYCIECZKA ODWOLANA: " + cancelReason;

        for (Reservation res : store.getReservations()) {
            if (res.tourId == tourId && res.status != ReservationStatus.CANCELLED_BY_USER) {
                res.status = ReservationStatus.CANCELLED_BY_ADMIN;
                res.statusNote = "Wycieczka odwolana przez organizatora! Powod: " + cancelReason;
            }
        }

        return "ODWOLANO: Na wycieczke byly juz rezerwacje. Zamiast usuniecia zmieniono jej status na ODWOLANA i poinformowano klientow.";
    }

    public void returnSpots(int tourId, int spots) {
        Tour tour = findTourById(tourId);
        if (tour != null) {
            tour.availableSpots = tour.availableSpots + spots;
            if (tour.availableSpots > tour.maxSpots) {
                tour.availableSpots = tour.maxSpots;
            }
        }
    }
}
