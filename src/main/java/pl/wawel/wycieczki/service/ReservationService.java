package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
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

    public List<Reservation> getAllReservations() {
        return store.getReservations();
    }

    public Reservation findReservationById(int id) {
        for (Reservation r : store.getReservations()) {
            if (r.id == id) {
                return r;
            }
        }
        return null;
    }

    public String createReservation(int tourId, String customerName, int participants, List<String> selectedAddonCodes) {
        Tour tour = tourService.findTourById(tourId);
        if (tour == null) {
            return "BLAD: Wycieczka nie istnieje.";
        }
        if (tour.status == TourStatus.CANCELLED) {
            return "BLAD: Ta wycieczka zostala odwolana przez organizatora i nie mozna jej zarezerwowac.";
        }
        if (customerName == null || customerName.trim().isEmpty()) {
            return "BLAD: Podaj imie i nazwisko.";
        }
        if (participants <= 0) {
            return "BLAD: Liczba uczestnikow musi wynosic co najmniej 1.";
        }
        if (tour.availableSpots < participants) {
            return "BLAD: Brak wystarczajacej liczby wolnych miejsc (dostepne: " + tour.availableSpots + ").";
        }

        boolean withGuide = false;
        boolean hasInsurance = false;
        List<String> addonNames = new ArrayList<>();

        if (selectedAddonCodes != null) {
            for (String code : selectedAddonCodes) {
                if (code == null || code.trim().isEmpty()) {
                    continue;
                }
                String normalizedCode = code.trim().toUpperCase();

                if (tour.allowedAddonCodes == null || !tour.allowedAddonCodes.contains(normalizedCode)) {
                    return "BLAD: Dodatek '" + normalizedCode + "' nie jest dostepny dla tej wycieczki.";
                }

                AddonCode knownCode = AddonCode.fromCode(normalizedCode);
                if (knownCode == AddonCode.GUIDE) {
                    if (!tour.guideAvailable) {
                        return "BLAD: Dla tej wycieczki opcja z przewodnikiem jest niedostepna.";
                    }
                    withGuide = true;
                } else if (knownCode == AddonCode.INSURANCE) {
                    hasInsurance = true;
                }

                TourAddon addon = addonService.findByCode(normalizedCode);
                if (addon != null) {
                    addonNames.add(addon.name);
                }
            }
        }

        tour.availableSpots = tour.availableSpots - participants;

        Reservation reservation = new Reservation(
                store.nextReservationId(),
                tour,
                customerName.trim(),
                participants,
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
            return "BLAD: Nie znaleziono rezerwacji.";
        }
        if (res.status != ReservationStatus.REQUIRES_ACCEPTANCE) {
            return "BLAD: Tej rezerwacji nie da sie zaakceptowac - nie oczekuje na decyzje klienta.";
        }

        Tour tour = tourService.findTourById(res.tourId);
        if (tour != null) {
            res.originalDateAndTime = tour.date + " (" + tour.startTime + " - " + tour.endTime + ")";
            res.tourTitle = tour.title;
        }

        res.status = ReservationStatus.CONFIRMED;
        res.statusNote = "Zaakceptowano nowe warunki wycieczki.";
        return "OK";
    }

    public String cancelReservationByCustomer(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            return "BLAD: Nie znaleziono rezerwacji.";
        }

        if (res.status.isCancelled()) {
            return "BLAD: Ta rezerwacja jest juz anulowana.";
        }

        if (res.status == ReservationStatus.REQUIRES_ACCEPTANCE) {
            res.status = ReservationStatus.CANCELLED_BY_USER;
            res.statusNote = "Klient odrzucil zmienione warunki wycieczki (bezplatna rezygnacja z winy organizatora).";
            tourService.returnSpots(res.tourId, res.participants);
            return "OK";
        }

        if (!res.hasInsurance) {
            return "BLAD: Nie mozna anulowac potwierdzonej rezerwacji z wlasnej woli, poniewaz przy rezerwacji nie wybrano opcji 'Ubezpieczenie od rezygnacji'!";
        }

        res.status = ReservationStatus.CANCELLED_BY_USER;
        res.statusNote = "Anulowano przez klienta (wykorzystano Ubezpieczenie od rezygnacji).";
        tourService.returnSpots(res.tourId, res.participants);
        return "OK";
    }
}
