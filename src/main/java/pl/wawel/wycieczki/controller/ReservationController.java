package pl.wawel.wycieczki.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.dto.MessageResponse;
import pl.wawel.wycieczki.dto.ReservationRequest;
import pl.wawel.wycieczki.dto.ReservationResponse;
import pl.wawel.wycieczki.service.ReservationService;

import java.util.List;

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
    public List<ReservationResponse> getReservations() {
        return reservationService.getAllReservations();
    }

    @PostMapping
    public MessageResponse createReservation(@Valid @RequestBody ReservationRequest request) {
        return new MessageResponse(reservationService.createReservation(request));
    }

    @PostMapping("/{id}/accept")
    public MessageResponse acceptChanges(@PathVariable int id) {
        return new MessageResponse(reservationService.acceptTourChanges(id));
    }

    @PostMapping("/{id}/cancel")
    public MessageResponse cancelReservation(@PathVariable int id) {
        return new MessageResponse(reservationService.cancelReservationByCustomer(id));
    }
}
