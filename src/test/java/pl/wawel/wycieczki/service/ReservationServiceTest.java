package pl.wawel.wycieczki.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wawel.wycieczki.dto.AddonWriteRequest;
import pl.wawel.wycieczki.dto.ReservationRequest;
import pl.wawel.wycieczki.dto.TourWriteRequest;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.model.ReservationStatus;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private InMemoryDataStore store;
    private TourService tourService;
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        store = new InMemoryDataStore();
        tourService = new TourService(store);
        AddonService addonService = new AddonService(store);
        reservationService = new ReservationService(store, tourService, addonService);

        addonService.addNewAddon(addon("GUIDE", "Przewodnik", "Opis"));
        addonService.addNewAddon(addon("INSURANCE", "Ubezpieczenie", "Opis"));
        tourService.addTour(tour());
    }

    @Test
    void createReservation_decreasesAvailableSpots() {
        ReservationRequest request = reservation(2, List.of("GUIDE", "INSURANCE"));
        assertEquals("OK", reservationService.createReservation(request));
        assertEquals(18, store.getTours().get(0).getAvailableSpots());
        assertTrue(store.getReservations().get(0).isHasInsurance());
        assertTrue(store.getReservations().get(0).isWithGuide());
    }

    @Test
    void createReservation_rejectsUnavailableAddon() {
        ReservationRequest request = reservation(1, List.of("VIP_PASS"));
        assertThrows(BusinessException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void cancelWithoutInsurance_fails() {
        reservationService.createReservation(reservation(1, List.of("GUIDE")));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.cancelReservationByCustomer(1));
        assertTrue(ex.getMessage().contains("Ubezpieczenie"));
        assertEquals(ReservationStatus.CONFIRMED, store.getReservations().get(0).getStatus());
    }

    @Test
    void cancelWithInsurance_returnsSpots() {
        reservationService.createReservation(reservation(3, List.of("INSURANCE")));
        assertEquals(17, store.getTours().get(0).getAvailableSpots());

        assertEquals("OK", reservationService.cancelReservationByCustomer(1));
        assertEquals(ReservationStatus.CANCELLED_BY_USER, store.getReservations().get(0).getStatus());
        assertEquals(20, store.getTours().get(0).getAvailableSpots());
    }

    private AddonWriteRequest addon(String code, String name, String description) {
        AddonWriteRequest request = new AddonWriteRequest();
        request.setCode(code);
        request.setName(name);
        request.setDescription(description);
        return request;
    }

    private TourWriteRequest tour() {
        TourWriteRequest request = new TourWriteRequest();
        request.setTitle("Komnaty");
        request.setLocation("Wawel");
        request.setDescription("Opis");
        request.setWhatIsIncluded("Bilet");
        request.setDate("2026-05-20");
        request.setStartTime("10:00");
        request.setEndTime("12:00");
        request.setMaxSpots(20);
        request.setGuideAvailable(true);
        request.setAllowedAddonCodes(List.of("GUIDE", "INSURANCE"));
        return request;
    }

    private ReservationRequest reservation(int participants, List<String> addons) {
        ReservationRequest request = new ReservationRequest();
        request.setTourId(1);
        request.setCustomerName("Anna Nowak");
        request.setParticipants(participants);
        request.setSelectedAddonCodes(addons);
        return request;
    }
}
