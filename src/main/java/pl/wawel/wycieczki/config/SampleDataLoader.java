package pl.wawel.wycieczki.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import pl.wawel.wycieczki.model.AddonCode;
import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.service.AddonService;
import pl.wawel.wycieczki.service.ReservationService;
import pl.wawel.wycieczki.service.TourService;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Laduje przykladowe dane startowe po uruchomieniu aplikacji.
 */
@Component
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
        addonService.addNewAddon(new TourAddon(AddonCode.GUIDE, "Przewodnik na zywo",
                "Zwiedzanie grupowe z licencjonowanym przewodnikiem zamkowym."));
        addonService.addNewAddon(new TourAddon(AddonCode.AUDIOGUIDE, "Audioprzewodnik PL/EN",
                "Wypozyczenie zestawu sluchawkowego z nagraniem lektora."));
        addonService.addNewAddon(new TourAddon(AddonCode.INSURANCE, "Ubezpieczenie od rezygnacji",
                "Pozwala klientowi w kazdej chwili anulowac rezerwacje z wlasnej woli."));
        addonService.addNewAddon(new TourAddon(AddonCode.VIP_PASS, "Wejscie VIP bez kolejki",
                "Priorytetowe wejscie na trase bez oczekiwania przy bramie."));

        Tour t1 = new Tour(
                0,
                "Reprezentacyjne Komnaty Krolewskie",
                "Krakow - Wzgorze Wawelskie",
                "Zwiedzanie sal zamkowych z oryginalnymi arrasami Zygmunta Augusta oraz Sala Senatorska.",
                "Bilet wstepu do komnat, mapa wzgorza, opieka koordynatora",
                "2026-05-20",
                "10:00",
                "12:30",
                25,
                true,
                new ArrayList<>(Arrays.asList(
                        AddonCode.GUIDE.name(),
                        AddonCode.AUDIOGUIDE.name(),
                        AddonCode.INSURANCE.name(),
                        AddonCode.VIP_PASS.name()))
        );

        Tour t2 = new Tour(
                0,
                "Smocza Jama i Baszta Sandomierska",
                "Krakow - Wzgorze Wawelskie",
                "Trasa plenerowo-podziemna prowadzaca przez krasowa jaskinie pod wzgorzem oraz taras widokowy na baszcie.",
                "Wejscie do Smoczej Jamy, wejscie na Baszte Sandomierska",
                "2026-05-21",
                "13:00",
                "14:30",
                15,
                false,
                new ArrayList<>(Arrays.asList(
                        AddonCode.AUDIOGUIDE.name(),
                        AddonCode.INSURANCE.name()))
        );

        Tour t3 = new Tour(
                0,
                "Skarbiec Koronny i Zbrojownia",
                "Krakow - Wzgorze Wawelskie",
                "Ekspozycja insygniow krolewskich, miecza koronacyjnego Szczerbca oraz dawnej broni rycerskiej.",
                "Wejscie do Skarbca i Zbrojowni, karta informacyjna eksponatow",
                "2026-05-22",
                "09:30",
                "11:30",
                20,
                true,
                new ArrayList<>(Arrays.asList(
                        AddonCode.GUIDE.name(),
                        AddonCode.INSURANCE.name(),
                        AddonCode.VIP_PASS.name()))
        );

        tourService.addTour(t1);
        tourService.addTour(t2);
        tourService.addTour(t3);

        reservationService.createReservation(
                t1.id,
                "Jan Kowalski (rezerwacja sprzed 2 msc)",
                2,
                Arrays.asList(AddonCode.GUIDE.name(), AddonCode.INSURANCE.name())
        );
    }
}
