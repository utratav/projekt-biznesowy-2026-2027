package pl.wawel.wycieczki.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.dto.MessageResponse;
import pl.wawel.wycieczki.dto.TourResponse;
import pl.wawel.wycieczki.dto.TourWriteRequest;
import pl.wawel.wycieczki.service.TourService;

import java.util.List;

/**
 * REST API wycieczek.
 */
@RestController
@RequestMapping("/api/tours")
public class TourController {

    private final TourService tourService;

    public TourController(TourService tourService) {
        this.tourService = tourService;
    }

    @GetMapping
    public List<TourResponse> getTours() {
        return tourService.getAllTours();
    }

    @PostMapping
    public MessageResponse addTour(@Valid @RequestBody TourWriteRequest request) {
        return new MessageResponse(tourService.addTour(request));
    }

    @PutMapping("/{id}")
    public MessageResponse updateTour(
            @PathVariable int id,
            @Valid @RequestBody TourWriteRequest request,
            @RequestParam(defaultValue = "") String reason) {
        return new MessageResponse(tourService.updateTour(id, request, reason));
    }

    @DeleteMapping("/{id}")
    public MessageResponse deleteOrCancelTour(
            @PathVariable int id,
            @RequestParam(defaultValue = "") String reason) {
        return new MessageResponse(tourService.deleteOrCancelTour(id, reason));
    }
}
