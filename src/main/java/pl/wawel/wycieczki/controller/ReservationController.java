package pl.wawel.wycieczki.controller;

import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.dto.ReservationRequest;
import pl.wawel.wycieczki.model.Reservation;
import pl.wawel.wycieczki.service.ReservationService;

import java.util.List;
import java.util.Map;

/**
 * REST API rezerwacji.
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<Reservation> getReservations() {
        return reservationService.getAllReservations();
    }

    @PostMapping
    public Map<String, String> createReservation(@RequestBody ReservationRequest request) {
        return ApiResponses.message(reservationService.createReservation(
                request.tourId,
                request.customerName,
                request.participants,
                request.selectedAddonCodes
        ));
    }

    @PostMapping("/{id}/accept")
    public Map<String, String> acceptChanges(@PathVariable int id) {
        return ApiResponses.message(reservationService.acceptTourChanges(id));
    }

    @PostMapping("/{id}/cancel")
    public Map<String, String> cancelReservation(@PathVariable int id) {
        return ApiResponses.message(reservationService.cancelReservationByCustomer(id));
    }
}
