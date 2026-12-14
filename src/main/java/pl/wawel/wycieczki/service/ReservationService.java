package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.dto.ReservationRequest;
import pl.wawel.wycieczki.dto.ReservationResponse;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.exception.NotFoundException;
import pl.wawel.wycieczki.model.AddonCode;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.ReservationStatus;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.model.TourStatus;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Logika rezerwacji: skladanie, akceptacja zmian, anulowanie.
 */
@Service
public class ReservationService {

    private final InMemoryDataStore store;
    private final TourService tourService;
    private final AddonService addonService;

    public ReservationService(InMemoryDataStore store, TourService tourService, AddonService addonService) {
        this.store = store;
        this.tourService = tourService;
        this.addonService = addonService;
    }

    public List<ReservationResponse> getAllReservations() {
        List<ReservationResponse> result = new ArrayList<>();
        for (Reservation reservation : store.getReservations()) {
            result.add(ReservationResponse.from(reservation));
        }
        return result;
    }

    public Reservation findReservationById(int id) {
        for (Reservation r : store.getReservations()) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public String createReservation(ReservationRequest request) {
        Tour tour = tourService.findTourById(request.getTourId());
        if (tour == null) {
            throw new NotFoundException("Wycieczka nie istnieje.");
        }
        if (tour.getStatus() == TourStatus.CANCELLED) {
            throw new BusinessException("Ta wycieczka zostala odwolana przez organizatora i nie mozna jej zarezerwowac.");
        }
        if (request.getCustomerName() == null || request.getCustomerName().trim().isEmpty()) {
            throw new BusinessException("Podaj imie i nazwisko.");
        }
        if (request.getParticipants() <= 0) {
            throw new BusinessException("Liczba uczestnikow musi wynosic co najmniej 1.");
        }
        if (tour.getAvailableSpots() < request.getParticipants()) {
            throw new BusinessException("Brak wystarczajacej liczby wolnych miejsc (dostepne: "
                    + tour.getAvailableSpots() + ").");
        }

        boolean withGuide = false;
        boolean hasInsurance = false;
        List<String> addonNames = new ArrayList<>();

        List<String> selectedAddonCodes = request.getSelectedAddonCodes();
        if (selectedAddonCodes != null) {
            for (String code : selectedAddonCodes) {
                if (code == null || code.trim().isEmpty()) {
                    continue;
                }
                String normalizedCode = code.trim().toUpperCase();

                if (tour.getAllowedAddonCodes() == null || !tour.getAllowedAddonCodes().contains(normalizedCode)) {
                    throw new BusinessException("Dodatek '" + normalizedCode + "' nie jest dostepny dla tej wycieczki.");
                }

                AddonCode knownCode = AddonCode.fromCode(normalizedCode);
                if (knownCode == AddonCode.GUIDE) {
                    if (!tour.isGuideAvailable()) {
                        throw new BusinessException("Dla tej wycieczki opcja z przewodnikiem jest niedostepna.");
                    }
                    withGuide = true;
                } else if (knownCode == AddonCode.INSURANCE) {
                    hasInsurance = true;
                }

                TourAddon addon = addonService.findByCode(normalizedCode);
                if (addon != null) {
                    addonNames.add(addon.getName());
                }
            }
        }

        tour.setAvailableSpots(tour.getAvailableSpots() - request.getParticipants());

        Reservation reservation = new Reservation(
                store.nextReservationId(),
                tour,
                request.getCustomerName().trim(),
                request.getParticipants(),
                withGuide,
                hasInsurance,
                addonNames
        );

        store.getReservations().add(reservation);
        return "OK";
    }

    public String acceptTourChanges(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            throw new NotFoundException("Nie znaleziono rezerwacji.");
        }
        if (res.getStatus() != ReservationStatus.REQUIRES_ACCEPTANCE) {
            throw new BusinessException("Tej rezerwacji nie da sie zaakceptowac - nie oczekuje na decyzje klienta.");
        }

        Tour tour = tourService.findTourById(res.getTourId());
        if (tour != null) {
            res.setOriginalDateAndTime(tour.getDate() + " (" + tour.getStartTime() + " - " + tour.getEndTime() + ")");
            res.setTourTitle(tour.getTitle());
        }

        res.setStatus(ReservationStatus.CONFIRMED);
        res.setStatusNote("Zaakceptowano nowe warunki wycieczki.");
        return "OK";
    }

    public String cancelReservationByCustomer(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            throw new NotFoundException("Nie znaleziono rezerwacji.");
        }

        if (res.getStatus().isCancelled()) {
            throw new BusinessException("Ta rezerwacja jest juz anulowana.");
        }

        if (res.getStatus() == ReservationStatus.REQUIRES_ACCEPTANCE) {
            res.setStatus(ReservationStatus.CANCELLED_BY_USER);
            res.setStatusNote("Klient odrzucil zmienione warunki wycieczki (bezplatna rezygnacja z winy organizatora).");
            tourService.returnSpots(res.getTourId(), res.getParticipants());
            return "OK";
        }

        if (!res.isHasInsurance()) {
            throw new BusinessException(
                    "Nie mozna anulowac potwierdzonej rezerwacji z wlasnej woli, poniewaz przy rezerwacji nie wybrano opcji 'Ubezpieczenie od rezygnacji'!");
        }

        res.setStatus(ReservationStatus.CANCELLED_BY_USER);
        res.setStatusNote("Anulowano przez klienta (wykorzystano Ubezpieczenie od rezygnacji).");
        tourService.returnSpots(res.getTourId(), res.getParticipants());
        return "OK";
    }
}
