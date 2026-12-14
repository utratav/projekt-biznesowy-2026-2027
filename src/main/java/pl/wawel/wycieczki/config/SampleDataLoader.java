package pl.wawel.wycieczki.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pl.wawel.wycieczki.dto.AddonWriteRequest;
import pl.wawel.wycieczki.dto.ReservationRequest;
import pl.wawel.wycieczki.dto.TourWriteRequest;
import pl.wawel.wycieczki.model.AddonCode;
import pl.wawel.wycieczki.service.AddonService;
import pl.wawel.wycieczki.service.ReservationService;
import pl.wawel.wycieczki.service.TourService;

import java.util.Arrays;

/**
 * Laduje przykladowe dane startowe po uruchomieniu aplikacji.
 */
@Component
@Profile("!test")
public class SampleDataLoader {

    private final AddonService addonService;
    private final TourService tourService;
    private final ReservationService reservationService;

    public SampleDataLoader(AddonService addonService, TourService tourService, ReservationService reservationService) {
        this.addonService = addonService;
        this.tourService = tourService;
        this.reservationService = reservationService;
    }

    @PostConstruct
    public void load() {
        addonService.addNewAddon(addon(AddonCode.GUIDE.name(), "Przewodnik na zywo",
                "Zwiedzanie grupowe z licencjonowanym przewodnikiem zamkowym."));
        addonService.addNewAddon(addon(AddonCode.AUDIOGUIDE.name(), "Audioprzewodnik PL/EN",
                "Wypozyczenie zestawu sluchawkowego z nagraniem lektora."));
        addonService.addNewAddon(addon(AddonCode.INSURANCE.name(), "Ubezpieczenie od rezygnacji",
                "Pozwala klientowi w kazdej chwili anulowac rezerwacje z wlasnej woli."));
        addonService.addNewAddon(addon(AddonCode.VIP_PASS.name(), "Wejscie VIP bez kolejki",
                "Priorytetowe wejscie na trase bez oczekiwania przy bramie."));

        tourService.addTour(tour(
                "Reprezentacyjne Komnaty Krolewskie",
                "Krakow - Wzgorze Wawelskie",
                "Zwiedzanie sal zamkowych z oryginalnymi arrasami Zygmunta Augusta oraz Sala Senatorska.",
                "Bilet wstepu do komnat, mapa wzgorza, opieka koordynatora",
                "2026-05-20", "10:00", "12:30", 25, true,
                AddonCode.GUIDE.name(), AddonCode.AUDIOGUIDE.name(),
                AddonCode.INSURANCE.name(), AddonCode.VIP_PASS.name()
        ));

        tourService.addTour(tour(
                "Smocza Jama i Baszta Sandomierska",
                "Krakow - Wzgorze Wawelskie",
                "Trasa plenerowo-podziemna prowadzaca przez krasowa jaskinie pod wzgorzem oraz taras widokowy na baszcie.",
                "Wejscie do Smoczej Jamy, wejscie na Baszte Sandomierska",
                "2026-05-21", "13:00", "14:30", 15, false,
                AddonCode.AUDIOGUIDE.name(), AddonCode.INSURANCE.name()
        ));

        tourService.addTour(tour(
                "Skarbiec Koronny i Zbrojownia",
                "Krakow - Wzgorze Wawelskie",
                "Ekspozycja insygniow krolewskich, miecza koronacyjnego Szczerbca oraz dawnej broni rycerskiej.",
                "Wejscie do Skarbca i Zbrojowni, karta informacyjna eksponatow",
                "2026-05-22", "09:30", "11:30", 20, true,
                AddonCode.GUIDE.name(), AddonCode.INSURANCE.name(), AddonCode.VIP_PASS.name()
        ));

        ReservationRequest reservation = new ReservationRequest();
        reservation.setTourId(1);
        reservation.setCustomerName("Jan Kowalski (rezerwacja sprzed 2 msc)");
        reservation.setParticipants(2);
        reservation.setSelectedAddonCodes(Arrays.asList(AddonCode.GUIDE.name(), AddonCode.INSURANCE.name()));
        reservationService.createReservation(reservation);
    }

    private AddonWriteRequest addon(String code, String name, String description) {
        AddonWriteRequest request = new AddonWriteRequest();
        request.setCode(code);
        request.setName(name);
        request.setDescription(description);
        return request;
    }

    private TourWriteRequest tour(String title, String location, String description, String included,
                                  String date, String start, String end, int spots, boolean guide,
                                  String... addonCodes) {
        TourWriteRequest request = new TourWriteRequest();
        request.setTitle(title);
        request.setLocation(location);
        request.setDescription(description);
        request.setWhatIsIncluded(included);
        request.setDate(date);
        request.setStartTime(start);
        request.setEndTime(end);
        request.setMaxSpots(spots);
        request.setGuideAvailable(guide);
        request.setAllowedAddonCodes(Arrays.asList(addonCodes));
        return request;
    }
}
