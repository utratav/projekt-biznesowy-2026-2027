package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.dto.TourResponse;
import pl.wawel.wycieczki.dto.TourWriteRequest;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.exception.NotFoundException;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.ReservationStatus;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourStatus;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Logika katalogu wycieczek (dodawanie, edycja, odwolanie).
 */
@Service
public class TourService {

    private final InMemoryDataStore store;

    public TourService(InMemoryDataStore store) {
        this.store = store;
    }

    public List<TourResponse> getAllTours() {
        List<TourResponse> result = new ArrayList<>();
        for (Tour tour : store.getTours()) {
            result.add(TourResponse.from(tour));
        }
        return result;
    }

    public Tour findTourById(int id) {
        for (Tour tour : store.getTours()) {
            if (tour.getId() == id) {
                return tour;
            }
        }
        return null;
    }

    public String addTour(TourWriteRequest request) {
        Tour candidate = buildTourFromRequest(request);
        candidate.setAvailableSpots(candidate.getMaxSpots());
        candidate.setStatus(TourStatus.ACTIVE);
        candidate.setAdminMessage("");

        // Walidacja PRZED przydzieleniem ID (unikamy "dziur" w numeracji)
        if (!candidate.calculateDuration()) {
            throw new BusinessException("Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!");
        }

        candidate.setId(store.nextTourId());
        store.getTours().add(candidate);
        return "OK";
    }

    /**
     * Edycja wycieczki. Przy istotnej zmianie aktywne rezerwacje wymagaja akceptacji klienta.
     */
    public String updateTour(int tourId, TourWriteRequest request, String changeReason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            throw new NotFoundException("Nie znaleziono wycieczki.");
        }
        if (tour.getStatus() == TourStatus.CANCELLED) {
            throw new BusinessException("Nie mozna edytowac odwolanej wycieczki.");
        }

        requireNonBlank(request.getTitle(), "Nazwa wycieczki jest wymagana");
        requireNonBlank(request.getLocation(), "Lokalizacja jest wymagana");
        requireNonBlank(request.getDescription(), "Opis jest wymagany");
        requireNonBlank(request.getWhatIsIncluded(), "Informacja 'co zawiera' jest wymagana");
        requireNonBlank(request.getDate(), "Data jest wymagana");
        requireNonBlank(request.getStartTime(), "Godzina rozpoczecia jest wymagana");
        requireNonBlank(request.getEndTime(), "Godzina zakonczenia jest wymagana");

        if (request.getMaxSpots() <= 0) {
            throw new BusinessException("Limit miejsc musi wynosic co najmniej 1.");
        }

        int bookedSpots = tour.getMaxSpots() - tour.getAvailableSpots();
        if (request.getMaxSpots() < bookedSpots) {
            throw new BusinessException("Nie mozna ustawic limitu miejsc na " + request.getMaxSpots()
                    + ", poniewaz zajete sa juz " + bookedSpots + " miejsca.");
        }

        Tour timeCheck = new Tour();
        timeCheck.setStartTime(request.getStartTime());
        timeCheck.setEndTime(request.getEndTime());
        if (!timeCheck.calculateDuration()) {
            throw new BusinessException("Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!");
        }

        boolean importantChange = !Objects.equals(tour.getDate(), request.getDate())
                || !Objects.equals(tour.getStartTime(), request.getStartTime())
                || !Objects.equals(tour.getEndTime(), request.getEndTime())
                || !Objects.equals(tour.getTitle(), request.getTitle())
                || !Objects.equals(tour.getDescription(), request.getDescription());

        tour.setTitle(request.getTitle().trim());
        tour.setLocation(request.getLocation().trim());
        tour.setDescription(request.getDescription().trim());
        tour.setWhatIsIncluded(request.getWhatIsIncluded().trim());
        tour.setDate(request.getDate().trim());
        tour.setStartTime(request.getStartTime().trim());
        tour.setEndTime(request.getEndTime().trim());
        tour.setDurationText(timeCheck.getDurationText());
        tour.setGuideAvailable(request.isGuideAvailable());
        tour.setAllowedAddonCodes(request.getAllowedAddonCodes());
        tour.setMaxSpots(request.getMaxSpots());
        tour.setAvailableSpots(request.getMaxSpots() - bookedSpots);

        String reasonText = (changeReason != null && !changeReason.trim().isEmpty())
                ? changeReason.trim()
                : "Zmiana harmonogramu lub trasy przez organizatora.";

        if (importantChange) {
            tour.setStatus(TourStatus.MODIFIED);
            tour.setAdminMessage("Zmiana warunkow: " + reasonText);

            for (Reservation res : store.getReservations()) {
                if (res.getTourId() == tourId && res.getStatus() == ReservationStatus.CONFIRMED) {
                    res.setStatus(ReservationStatus.REQUIRES_ACCEPTANCE);
                    res.setStatusNote("UWAGA: Organizator edytowal wycieczke (" + reasonText + "). "
                            + "Nowy termin: " + tour.getDate() + " (" + tour.getStartTime() + "-" + tour.getEndTime() + "). "
                            + "Zaakceptuj nowe warunki lub zrezygnuj.");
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
            throw new NotFoundException("Nie znaleziono wycieczki.");
        }

        boolean hasAnyReservations = false;
        for (Reservation res : store.getReservations()) {
            if (res.getTourId() == tourId) {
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

        tour.setStatus(TourStatus.CANCELLED);
        tour.setAdminMessage("WYCIECZKA ODWOLANA: " + cancelReason);

        for (Reservation res : store.getReservations()) {
            if (res.getTourId() == tourId && res.getStatus() != ReservationStatus.CANCELLED_BY_USER) {
                res.setStatus(ReservationStatus.CANCELLED_BY_ADMIN);
                res.setStatusNote("Wycieczka odwolana przez organizatora! Powod: " + cancelReason);
            }
        }

        return "ODWOLANO: Na wycieczke byly juz rezerwacje. Zamiast usuniecia zmieniono jej status na ODWOLANA i poinformowano klientow.";
    }

    public void returnSpots(int tourId, int spots) {
        Tour tour = findTourById(tourId);
        if (tour != null) {
            tour.setAvailableSpots(tour.getAvailableSpots() + spots);
            if (tour.getAvailableSpots() > tour.getMaxSpots()) {
                tour.setAvailableSpots(tour.getMaxSpots());
            }
        }
    }

    private Tour buildTourFromRequest(TourWriteRequest request) {
        Tour tour = new Tour();
        tour.setTitle(request.getTitle().trim());
        tour.setLocation(request.getLocation().trim());
        tour.setDescription(request.getDescription().trim());
        tour.setWhatIsIncluded(request.getWhatIsIncluded().trim());
        tour.setDate(request.getDate().trim());
        tour.setStartTime(request.getStartTime().trim());
        tour.setEndTime(request.getEndTime().trim());
        tour.setMaxSpots(request.getMaxSpots());
        tour.setGuideAvailable(request.isGuideAvailable());
        tour.setAllowedAddonCodes(request.getAllowedAddonCodes());
        return tour;
    }

    private void requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException(message);
        }
    }
}
