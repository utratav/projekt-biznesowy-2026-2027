package pl.wawel.wycieczki.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wawel.wycieczki.dto.TourWriteRequest;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.exception.NotFoundException;
import pl.wawel.wycieczki.model.TourStatus;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TourServiceTest {

    private InMemoryDataStore store;
    private TourService tourService;

    @BeforeEach
    void setUp() {
        store = new InMemoryDataStore();
        tourService = new TourService(store);
    }

    @Test
    void addTour_assignsIdOnlyAfterSuccessfulValidation() {
        assertThrows(BusinessException.class, () -> tourService.addTour(validTour("12:00", "10:00")));
        assertTrue(store.getTours().isEmpty());

        // Po nieudanej walidacji pierwsze udane dodanie nadal dostaje id = 1
        tourService.addTour(validTour("10:00", "12:00"));
        assertEquals(1, store.getTours().get(0).getId());
    }

    @Test
    void addTour_success() {
        String result = tourService.addTour(validTour("10:00", "12:00"));
        assertEquals("OK", result);
        assertEquals(1, store.getTours().size());
        assertEquals(1, store.getTours().get(0).getId());
        assertEquals(TourStatus.ACTIVE, store.getTours().get(0).getStatus());
        assertEquals(20, store.getTours().get(0).getAvailableSpots());
    }

    @Test
    void updateTour_rejectsNullFieldsWithoutNpe() {
        tourService.addTour(validTour("10:00", "12:00"));

        TourWriteRequest broken = validTour("10:00", "12:00");
        broken.setTitle(null);

        assertThrows(BusinessException.class, () -> tourService.updateTour(1, broken, "test"));
        assertEquals("Komnaty", store.getTours().get(0).getTitle());
    }

    @Test
    void updateTour_notFound() {
        TourWriteRequest request = validTour("10:00", "12:00");
        assertThrows(NotFoundException.class, () -> tourService.updateTour(99, request, ""));
    }

    @Test
    void clientCannotSetInternalFieldsThroughWriteRequest() {
        TourWriteRequest request = validTour("10:00", "12:00");
        tourService.addTour(request);

        // Write request nie ma status/availableSpots - serwis ustawia je sam
        assertEquals(TourStatus.ACTIVE, store.getTours().get(0).getStatus());
        assertEquals(request.getMaxSpots(), store.getTours().get(0).getAvailableSpots());
    }

    @Test
    void getAllTours_returnsDtoCopy() {
        tourService.addTour(validTour("10:00", "12:00"));
        var responses = tourService.getAllTours();
        assertEquals(1, responses.size());
        assertEquals("Komnaty", responses.get(0).getTitle());
        assertEquals(List.of("GUIDE", "INSURANCE"), responses.get(0).getAllowedAddonCodes());
    }

    private TourWriteRequest validTour(String start, String end) {
        TourWriteRequest request = new TourWriteRequest();
        request.setTitle("Komnaty");
        request.setLocation("Wawel");
        request.setDescription("Opis");
        request.setWhatIsIncluded("Bilet");
        request.setDate("2026-05-20");
        request.setStartTime(start);
        request.setEndTime(end);
        request.setMaxSpots(20);
        request.setGuideAvailable(true);
        request.setAllowedAddonCodes(List.of("GUIDE", "INSURANCE"));
        return request;
    }
}
