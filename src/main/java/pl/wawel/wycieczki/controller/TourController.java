package pl.wawel.wycieczki.controller;

import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.service.TourService;

import java.util.List;
import java.util.Map;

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
    public List<Tour> getTours() {
        return tourService.getAllTours();
    }

    @PostMapping
    public Map<String, String> addTour(@RequestBody Tour newTour) {
        return ApiResponses.message(tourService.addTour(newTour));
    }

    @PutMapping("/{id}")
    public Map<String, String> updateTour(
            @PathVariable int id,
            @RequestBody Tour updatedTour,
            @RequestParam(defaultValue = "") String reason) {
        return ApiResponses.message(tourService.updateTour(id, updatedTour, reason));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteOrCancelTour(
            @PathVariable int id,
            @RequestParam(defaultValue = "") String reason) {
        return ApiResponses.message(tourService.deleteOrCancelTour(id, reason));
    }
}
