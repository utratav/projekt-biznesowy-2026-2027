package pl.wawel.wycieczki.controller;

import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.service.TourService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kontroler REST udostepniajacy endpointy dla strony internetowej (HTML + JS).
 */
@RestController
@RequestMapping("/api")
public class TourController {

    private final TourService tourService;

    public TourController(TourService tourService) {
        this.tourService = tourService;
    }

    // 1. Pobranie wszystkich wycieczek
    @GetMapping("/tours")
    public List<Tour> getTours() {
        return tourService.getAllTours();
    }

    // 2. Pobranie wszystkich opcji dodatkowych (Przewodnik, Ubezpieczenie itp.)
    @GetMapping("/addons")
    public List<TourAddon> getAddons() {
        return tourService.getAllAddons();
    }

    // 3. Pobranie wszystkich rezerwacji
    @GetMapping("/reservations")
    public List<Reservation> getReservations() {
        return tourService.getAllReservations();
    }

    // 4. Dodanie nowej wycieczki (Administrator)
    @PostMapping("/tours")
    public Map<String, String> addTour(@RequestBody Tour newTour) {
        String result = tourService.addTour(newTour);
        return createResponse(result);
    }

    // 5. Edycja wycieczki przez Administratora (np. zmiana godzin/trasy przez remont)
    @PutMapping("/tours/{id}")
    public Map<String, String> updateTour(
            @PathVariable int id,
            @RequestBody Tour updatedTour,
            @RequestParam(defaultValue = "") String reason) {
        String result = tourService.updateTour(id, updatedTour, reason);
        return createResponse(result);
    }

    // 6. Usuniecie lub odwolanie wycieczki przez Administratora (np. calkowity remont)
    @DeleteMapping("/tours/{id}")
    public Map<String, String> deleteOrCancelTour(
            @PathVariable int id,
            @RequestParam(defaultValue = "") String reason) {
        String result = tourService.deleteOrCancelTour(id, reason);
        return createResponse(result);
    }

    // 7. Dodanie nowej opcji dodatkowej do systemu (Administrator - latwa rozbudowa)
    @PostMapping("/addons")
    public Map<String, String> addAddon(@RequestBody TourAddon newAddon) {
        String result = tourService.addNewAddon(newAddon);
        return createResponse(result);
    }

    // 8. Zlozenie rezerwacji przez Klienta
    @PostMapping("/reservations")
    public Map<String, String> createReservation(@RequestBody ReservationRequest request) {
        String result = tourService.createReservation(
                request.tourId,
                request.customerName,
                request.participants,
                request.selectedAddonCodes
        );
        return createResponse(result);
    }

    // 9. Klient akceptuje zmienione warunki wycieczki (po edycji przez Admina)
    @PostMapping("/reservations/{id}/accept")
    public Map<String, String> acceptChanges(@PathVariable int id) {
        String result = tourService.acceptTourChanges(id);
        return createResponse(result);
    }

    // 10. Klient anuluje rezerwacje (sprawdza Ubezpieczenie lub wine organizatora)
    @PostMapping("/reservations/{id}/cancel")
    public Map<String, String> cancelReservation(@PathVariable int id) {
        String result = tourService.cancelReservationByCustomer(id);
        return createResponse(result);
    }

    // Pomocnicza metoda tworzaca prosta odpowiedz JSON {"message": "..."}
    private Map<String, String> createResponse(String message) {
        Map<String, String> map = new HashMap<>();
        map.put("message", message);
        return map;
    }

    // Prosta klasa pomocnicza odbierajaca dane z formularza rezerwacji
    public static class ReservationRequest {
        public int tourId;
        public String customerName;
        public int participants;
        public List<String> selectedAddonCodes;
    }
}
