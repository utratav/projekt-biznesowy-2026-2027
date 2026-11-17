package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Warstwa logiki biznesowej (Service).
 * Przechowuje dane w pamieci (bez bazy danych) i realizuje wszystkie reguly biznesowe.
 */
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

    /**
     * Dane startowe w pamieci - przykladowe dodatki i wycieczki po Wawelu.
     */
    private void initSampleData() {
        // 1. Dodajemy dostepne w systemie opcje dodatkowe (latwa rozbudowa)
        addons.add(new TourAddon("GUIDE", "Przewodnik na zywo",
                "Zwiedzanie grupowe z licencjonowanym przewodnikiem zamkowym."));
        addons.add(new TourAddon("AUDIOGUIDE", "Audioprzewodnik PL/EN",
                "Wypozyczenie zestawu sluchawkowego z nagraniem lektora."));
        addons.add(new TourAddon("INSURANCE", "Ubezpieczenie od rezygnacji",
                "Pozwala klientowi w kazdej chwili anulowac rezerwacje z wlasnej woli."));
        addons.add(new TourAddon("VIP_PASS", "Wejscie VIP bez kolejki",
                "Priorytetowe wejscie na trase bez oczekiwania przy bramie."));

        // 2. Dodajemy przykladowe wycieczki po Wawelu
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

        // 3. Jedna gotowa rezerwacja na start (zeby od razu moc przetestowac np. remont / edycje przez Admina)
        createReservation(t1.id, "Jan Kowalski (rezerwacja sprzed 2 msc)", 2,
                Arrays.asList("GUIDE", "INSURANCE"));
    }

    // =========================================================================
    // POBIERANIE DANYCH
    // =========================================================================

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

    // =========================================================================
    // LOGIKA ADMINISTRATORA: DODAWANIE, EDYCJA (REMONT) I ODWOLYWANIE WYCIECZEK
    // =========================================================================

    /**
     * Dodanie nowej opcji / dodatku do systemu (np. nowe ubezpieczenie, transport itp.).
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
     * Dodanie nowej wycieczki przez Administratora.
     */
    public String addTour(Tour newTour) {
        newTour.id = nextTourId++;
        newTour.availableSpots = newTour.maxSpots;
        newTour.status = "ACTIVE";
        newTour.calculateDuration();

        if ("Niepoprawny czas".equals(newTour.durationText)) {
            return "BLAD: Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!";
        }

        tours.add(newTour);
        return "OK";
    }

    /**
     * Edycja istniejacej wycieczki przez Administratora.
     * REGULA BIZNESOWA: Jesli na wycieczke sa juz zapisani klienci, a Admin zmienia termin,
     * godziny lub program (np. z powodu czesciowego remontu), istniejace rezerwacje
     * przechodza w stan "REQUIRES_ACCEPTANCE" (wymagaja akceptacji lub bezkosztowej rezygnacji klienta).
     */
    public String updateTour(int tourId, Tour updatedData, String changeReason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Nie znaleziono wycieczki.";
        }

        // Walidacja limitu miejsc PRZED mutacja wycieczki
        if (updatedData.maxSpots <= 0) {
            return "BLAD: Limit miejsc musi wynosic co najmniej 1.";
        }
        int bookedSpots = tour.maxSpots - tour.availableSpots;
        if (updatedData.maxSpots < bookedSpots) {
            return "BLAD: Nie mozna ustawic limitu miejsc na " + updatedData.maxSpots
                    + ", poniewaz zajete sa juz " + bookedSpots + " miejsca.";
        }

        // Walidacja godzin na tymczasowym obiekcie - bez psucia aktualnych danych przy bledzie
        Tour timeCheck = new Tour();
        timeCheck.startTime = updatedData.startTime;
        timeCheck.endTime = updatedData.endTime;
        timeCheck.calculateDuration();
        if ("Niepoprawny czas".equals(timeCheck.durationText) || "Brak danych".equals(timeCheck.durationText)) {
            return "BLAD: Godzina zakonczenia musi byc pozniejsza niz godzina rozpoczecia!";
        }

        // Sprawdzamy, czy zmienily sie istotne warunki (data, godziny lub opis/trasa)
        boolean importantChange = !tour.date.equals(updatedData.date)
                || !tour.startTime.equals(updatedData.startTime)
                || !tour.endTime.equals(updatedData.endTime)
                || !tour.title.equals(updatedData.title)
                || !tour.description.equals(updatedData.description);

        // Aktualizujemy pola wycieczki dopiero po przejsciu walidacji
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

        // Jesli zaszla istotna zmiana, powiadamiamy wszystkich klientow z aktywna rezerwacja
        if (importantChange) {
            tour.status = "MODIFIED";
            tour.adminMessage = "Zmiana warunkow: " + reasonText;

            for (Reservation res : reservations) {
                if (res.tourId == tourId && "CONFIRMED".equals(res.status)) {
                    res.status = "REQUIRES_ACCEPTANCE";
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
     * REGULA BIZNESOWA:
     * 1. Jesli nikt nie zarezerwowal wycieczki -> usuwamy ja calkowicie z listy.
     * 2. Jesli ktos juz zarezerwowal wycieczke (np. 2 miesiace wczesniej) -> NIE WOLNO jej usunac!
     *    Zmieniamy jej status na "CANCELLED" (Odwolana), a rezerwacjom klientow ustawiamy
     *    status "CANCELLED_BY_ADMIN" z podaniem powodu (np. Remont zamku).
     */
    public String deleteOrCancelTour(int tourId, String reason) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Nie znaleziono wycieczki.";
        }

        // Sprawdzamy, czy istnieja jakiekolwiek rezerwacje na te wycieczke
        boolean hasAnyReservations = false;
        for (Reservation res : reservations) {
            if (res.tourId == tourId) {
                hasAnyReservations = true;
                break;
            }
        }

        // Przypadek 1: Brak rezerwacji -> mozna bezpiecznie usunac z listy
        if (!hasAnyReservations) {
            tours.remove(tour);
            return "USUNIETO: Wycieczka nie miala rezerwacji, wiec zostala usunieta.";
        }

        // Przypadek 2: Sa rezerwacje -> blokujemy fizyczne usuniecie, odwolujemy wycieczke
        String cancelReason = (reason != null && !reason.trim().isEmpty())
                ? reason.trim()
                : "Wypadl nagly remont / przyczyny techniczne.";

        tour.status = "CANCELLED";
        tour.adminMessage = "WYCIECZKA ODWOLANA: " + cancelReason;

        for (Reservation res : reservations) {
            if (res.tourId == tourId && !"CANCELLED_BY_USER".equals(res.status)) {
                res.status = "CANCELLED_BY_ADMIN";
                res.statusNote = "Wycieczka odwolana przez organizatora! Powod: " + cancelReason;
            }
        }

        return "ODWOLANO: Na wycieczke byly juz rezerwacje. Zamiast usuniecia zmieniono jej status na ODWOLANA i poinformowano klientow.";
    }

    // =========================================================================
    // LOGIKA KLIENTA: REZERWACJA, AKCEPTACJA ZMIAN I ANULOWANIE (UBEZPIECZENIE)
    // =========================================================================

    /**
     * Rezerwacja wycieczki przez klienta wraz z wybranymi opcjami dodatkowymi (suwakami).
     */
    public String createReservation(int tourId, String customerName, int participants, List<String> selectedAddonCodes) {
        Tour tour = findTourById(tourId);
        if (tour == null) {
            return "BLAD: Wycieczka nie istnieje.";
        }
        if ("CANCELLED".equals(tour.status)) {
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

                // Pobieramy czytelna nazwe dodatku
                for (TourAddon addon : addons) {
                    if (addon.code.equals(normalizedCode)) {
                        addonNames.add(addon.name);
                        break;
                    }
                }
            }
        }

        // Zmniejszamy liczbe wolnych miejsc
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
     * Klient akceptuje nowe warunki wycieczki po tym, jak Admin zmienil jej termin/program (np. przez remont).
     */
    public String acceptTourChanges(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            return "BLAD: Nie znaleziono rezerwacji.";
        }
        if (!"REQUIRES_ACCEPTANCE".equals(res.status)) {
            return "BLAD: Tej rezerwacji nie da sie zaakceptowac - nie oczekuje na decyzje klienta.";
        }

        Tour tour = findTourById(res.tourId);
        if (tour != null) {
            res.originalDateAndTime = tour.date + " (" + tour.startTime + " - " + tour.endTime + ")";
            res.tourTitle = tour.title;
        }

        res.status = "CONFIRMED";
        res.statusNote = "Zaakceptowano nowe warunki wycieczki.";
        return "OK";
    }

    /**
     * Anulowanie rezerwacji przez Klienta.
     * REGULA BIZNESOWA:
     * 1. Jesli Admin zmienil warunki wycieczki (status "REQUIRES_ACCEPTANCE", np. remont) ->
     *    klient ma prawo zrezygnowac ZAWSZE (nawet bez ubezpieczenia!).
     * 2. Jesli wycieczka odbywa sie normalnie ("CONFIRMED"), a klient sam chce zrezygnowac ->
     *    sprawdzamy, czy wybral suwak "Ubezpieczenie od rezygnacji" (hasInsurance).
     */
    public String cancelReservationByCustomer(int reservationId) {
        Reservation res = findReservationById(reservationId);
        if (res == null) {
            return "BLAD: Nie znaleziono rezerwacji.";
        }

        if ("CANCELLED_BY_USER".equals(res.status) || "CANCELLED_BY_ADMIN".equals(res.status)) {
            return "BLAD: Ta rezerwacja jest juz anulowana.";
        }

        // Przypadek 1: Organizator zmienil warunki (np. remont) -> rezygnacja dozwolona bez ubezpieczenia
        if ("REQUIRES_ACCEPTANCE".equals(res.status)) {
            res.status = "CANCELLED_BY_USER";
            res.statusNote = "Klient odrzucil zmienione warunki wycieczki (bezplatna rezygnacja z winy organizatora).";
            returnSpotsToTour(res.tourId, res.participants);
            return "OK";
        }

        // Przypadek 2: Klient rezygnuje z wlasnej woli -> wymagane Ubezpieczenie od rezygnacji
        if (!res.hasInsurance) {
            return "BLAD: Nie mozna anulowac potwierdzonej rezerwacji z wlasnej woli, poniewaz przy rezerwacji nie wybrano opcji 'Ubezpieczenie od rezygnacji'!";
        }

        res.status = "CANCELLED_BY_USER";
        res.statusNote = "Anulowano przez klienta (wykorzystano Ubezpieczenie od rezygnacji).";
        returnSpotsToTour(res.tourId, res.participants);
        return "OK";
    }

    /**
     * Pomocnicza metoda zwracajaca zwolnione miejsca do puli wycieczki.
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
