package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.ReservationStatus;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.model.TourStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class TourService {

    private final List<Tour> tours = new ArrayList<>();
    private final List<TourAddon> addons = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    private int nextTourId = 1;
    private int nextReservationId = 1;

    public TourService() {
        initSampleData();
    }

    private void initSampleData() {
        //dane poczatkowe
        addons.add(new TourAddon("GUIDE", "Przewodnik na zywo",
                "Zwiedzanie grupowe z licencjonowanym przewodnikiem zamkowym."));
        addons.add(new TourAddon("AUDIOGUIDE", "Audioprzewodnik PL/EN",
                "Wypozyczenie zestawu sluchawkowego z nagraniem lektora."));
        addons.add(new TourAddon("INSURANCE", "Ubezpieczenie od rezygnacji",
                "Pozwala klientowi w kazdej chwili anulowac rezerwacje z wlasnej woli."));
        addons.add(new TourAddon("VIP_PASS", "Wejscie VIP bez kolejki",
                "Priorytetowe wejscie na trase bez oczekiwania przy bramie."));

        Tour t1 = new Tour(
                nextTourId++,
                "Reprezentacyjne Komnaty Krolewskie",
                "Krakow - Wzgorze Wawelskie",
                "Zwiedzanie sal zamkowych z oryginalnymi arrasami Zygmunta Augusta oraz Sala Senatorska.",
                "Bilet wstepu do komnat, mapa wzgorza, opieka koordynatora",
                "2026-05-20",
                "10:00",
                "12:30",
                25,
                true,
                new ArrayList<>(Arrays.asList("GUIDE", "AUDIOGUIDE", "INSURANCE", "VIP_PASS"))
        );

        Tour t2 = new Tour(
                nextTourId++,
                "Smocza Jama i Baszta Sandomierska",
                "Krakow - Wzgorze Wawelskie",
                "Trasa plenerowo-podziemna prowadzaca przez krasowa jaskinie pod wzgorzem oraz taras widokowy na baszcie.",
                "Wejscie do Smoczej Jamy, wejscie na Baszte Sandomierska",
                "2026-05-21",
                "13:00",
                "14:30",
                15,
                false,
                new ArrayList<>(Arrays.asList("AUDIOGUIDE", "INSURANCE"))
        );

        Tour t3 = new Tour(
                nextTourId++,
                "Skarbiec Koronny i Zbrojownia",
                "Krakow - Wzgorze Wawelskie",
                "Ekspozycja insygniow krolewskich, miecza koronacyjnego Szczerbca oraz dawnej broni rycerskiej.",
                "Wejscie do Skarbca i Zbrojowni, karta informacyjna eksponatow",
                "2026-05-22",
                "09:30",
                "11:30",
                20,
                true,
                new ArrayList<>(Arrays.asList("GUIDE", "INSURANCE", "VIP_PASS"))
        );

        tours.add(t1);
        tours.add(t2);
        tours.add(t3);

        createReservation(t1.id, "Jan Kowalski (rezerwacja sprzed 2 msc)", 2,
                Arrays.asList("GUIDE", "INSURANCE"));
    }

    // POBIERANIE DANYCH
    public List<Tour> getAllTours() {
        return tours;
    }

    public List<TourAddon> getAllAddons() {
        return addons;
    }

    public List<Reservation> getAllReservations() {
        return reservations;
    }

    public Tour findTourById(int id) {
        for (Tour tour : tours) {
            if (tour.id == id) {
                return tour;
            }
        }
        return null;
    }

    public Reservation findReservationById(int id) {
        for (Reservation r : reservations) {
            if (r.id == id) {
                return r;
            }
        }
        return null;
    }

    //LOGIKA ADMINISTRATORA
    /**
     * Dodanie nowej opcji
     */
    public String addNewAddon(TourAddon newAddon) {
        if (newAddon.code == null || newAddon.code.trim().isEmpty()) {
            return "BLAD: Kod dodatku nie moze byc pusty.";
        }
        newAddon.code = newAddon.code.trim().toUpperCase().replace(" ", "_");

        for (TourAddon existing : addons) {
            if (existing.code.equals(newAddon.code)) {
                return "BLAD: Dodatek o takim kodzie juz istnieje.";
            }
        }
        addons.add(newAddon);
        return "OK";
    }

    /**
     * Dodanie nowej wycieczki
     */
    public String addTour(Tour newTour) {
        newTour.id = nextTourId++;
        newTour.availableSpots = newTour.maxSpots;
        newTour.status = TourStatus.ACTIVE;
        newTour.calculateDuration();

        if ("Niepoprawny czas".equals(newTour.durationText)) {
            return "BLAD: Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!";
        }

        tours.add(newTour);
        return "OK";
    }

    /**
     * Edycja istniejacej wycieczki przez Administratora.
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
        timeCheck.calculateDuration();
        if ("Niepoprawny czas".equals(timeCheck.durationText) || "Brak danych".equals(timeCheck.durationText)) {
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

        //powiadamiamy wszystkich klientow z aktywna rezerwacja
        if (importantChange) {
            tour.status = TourStatus.MODIFIED;
            tour.adminMessage = "Zmiana warunkow: " + reasonText;

            for (Reservation res : reservations) {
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
     * Usuwanie lub odwolywanie wycieczki przez Administratora (np. z powodu remontu).
     * Jesli nikt nie zarezerwowal wycieczki -> usuwamy ja calkowicie z listy.
     * Jesli ktos juz zarezerwowal wycieczke (np. 2 miesiace wczesniej) -> NIE WOLNO jej usunac!
     */
    public String deleteOrCancelTour(int tourId, String reason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Nie znaleziono wycieczki.";
        }

        //Sprawdzanie rezerwacji
        boolean hasAnyReservations = false;
        for (Reservation res : reservations) {
            if (res.tourId == tourId) {
                hasAnyReservations = true;
                break;
            }
        }

        //Brak rezerwacji
        if (!hasAnyReservations) {
            tours.remove(tour);
            return "USUNIETO: Wycieczka nie miala rezerwacji, wiec zostala usunieta.";
        }

        //Sa rezerwacje - odwolujemy wycieczke
        String cancelReason = (reason != null && !reason.trim().isEmpty())
                ? reason.trim()
                : "Wypadl nagly remont / przyczyny techniczne.";

        tour.status = TourStatus.CANCELLED;
        tour.adminMessage = "WYCIECZKA ODWOLANA: " + cancelReason;

        for (Reservation res : reservations) {
            if (res.tourId == tourId && res.status != ReservationStatus.CANCELLED_BY_USER) {
                res.status = ReservationStatus.CANCELLED_BY_ADMIN;
                res.statusNote = "Wycieczka odwolana przez organizatora! Powod: " + cancelReason;
            }
        }

        return "ODWOLANO: Na wycieczke byly juz rezerwacje. Zamiast usuniecia zmieniono jej status na ODWOLANA i poinformowano klientow.";
    }
    //LOGIKA KLIENTA
    /**
     * Rezerwacja wycieczki
     */
    public String createReservation(int tourId, String customerName, int participants, List<String> selectedAddonCodes) {
        Tour tour = findTourById(tourId);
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

                if ("GUIDE".equals(normalizedCode)) {
                    if (!tour.guideAvailable) {
                        return "BLAD: Dla tej wycieczki opcja z przewodnikiem jest niedostepna.";
                    }
                    withGuide = true;
                }
                if ("INSURANCE".equals(normalizedCode)) {
                    hasInsurance = true;
                }

                for (TourAddon addon : addons) {
                    if (addon.code.equals(normalizedCode)) {
                        addonNames.add(addon.name);
                        break;
                    }
                }
            }
        }

        tour.availableSpots = tour.availableSpots - participants;

        Reservation reservation = new Reservation(
                nextReservationId++,
                tour,
                customerName.trim(),
                participants,
                withGuide,
                hasInsurance,
                addonNames
        );

        reservations.add(reservation);
        return "OK";
    }

    /**
     * Akceptacja nowych warunkow wycieczki po tym, jak zmieniiono jej termin
     */
    public String acceptTourChanges(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            return "BLAD: Nie znaleziono rezerwacji.";
        }
        if (res.status != ReservationStatus.REQUIRES_ACCEPTANCE) {
            return "BLAD: Tej rezerwacji nie da sie zaakceptowac - nie oczekuje na decyzje klienta.";
        }

        Tour tour = findTourById(res.tourId);
        if (tour != null) {
            res.originalDateAndTime = tour.date + " (" + tour.startTime + " - " + tour.endTime + ")";
            res.tourTitle = tour.title;
        }

        res.status = ReservationStatus.CONFIRMED;
        res.statusNote = "Zaakceptowano nowe warunki wycieczki.";
        return "OK";
    }

    /**
     * Anulowanie rezerwacji przez Klienta.
     * 1. Jesli Admin zmienil warunki wycieczki klient ma prawo zrezygnowac zawsze.
     * 2. Jesli wycieczka odbywa sie normalnie, a klient sam chce zrezygnowac sprawdzamy,
     * czy wybral Ubezpieczenie od rezygnacji
     */
    public String cancelReservationByCustomer(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            return "BLAD: Nie znaleziono rezerwacji.";
        }

        if (res.status.isCancelled()) {
            return "BLAD: Ta rezerwacja jest juz anulowana.";
        }

        //Organizator zmienil warunki - rezygnacja dozwolona bez ubezpieczenia
        if (res.status == ReservationStatus.REQUIRES_ACCEPTANCE) {
            res.status = ReservationStatus.CANCELLED_BY_USER;
            res.statusNote = "Klient odrzucil zmienione warunki wycieczki (bezplatna rezygnacja z winy organizatora).";
            returnSpotsToTour(res.tourId, res.participants);
            return "OK";
        }

        //Klient rezygnuje z wlasnej woli - wymagane Ubezpieczenie od rezygnacji
        if (!res.hasInsurance) {
            return "BLAD: Nie mozna anulowac potwierdzonej rezerwacji z wlasnej woli, poniewaz przy rezerwacji nie wybrano opcji 'Ubezpieczenie od rezygnacji'!";
        }

        res.status = ReservationStatus.CANCELLED_BY_USER;
        res.statusNote = "Anulowano przez klienta (wykorzystano Ubezpieczenie od rezygnacji).";
        returnSpotsToTour(res.tourId, res.participants);
        return "OK";
    }

    /**
     * metoda zwracajaca zwolnione miejsca do puli wycieczki.
     */
    private void returnSpotsToTour(int tourId, int spots) {
        Tour tour = findTourById(tourId);
        if (tour != null) {
            tour.availableSpots = tour.availableSpots + spots;
            if (tour.availableSpots > tour.maxSpots) {
                tour.availableSpots = tour.maxSpots;
            }
        }
    }
}
