package pl.wawel.wycieczki.model;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentujaca pojedyncza wycieczke w katalogu (np. po Wawelu).
 */
public class Tour {

    public int id;
    public String title;            // Nazwa wycieczki
    public String location;         // Miasto / miejsce (np. Krakow - Wawel)
    public String description;      // Opis wycieczki
    public String whatIsIncluded;   // Co zawiera wycieczka
    public String date;             // Data wycieczki (np. "2026-05-15")
    public String startTime;        // Godzina rozpoczecia (np. "10:00")
    public String endTime;          // Godzina zakonczenia (np. "12:30")
    public String durationText;     // Wyliczony czas trwania (np. "2 godz. 30 min")

    public int maxSpots;            // Pula wszystkich miejsc
    public int availableSpots;      // Pozostale wolne miejsca
    public boolean guideAvailable;  // Czy dla tej wycieczki dostepny jest wariant z przewodnikiem

    // Lista kodow dodatkow dostepnych dla tej wycieczki (np. "GUIDE", "INSURANCE", "AUDIOGUIDE")
    public List<String> allowedAddonCodes = new ArrayList<>();

    // Status wycieczki: "ACTIVE" (Aktywna), "MODIFIED" (Zmieniona przez Admina), "CANCELLED" (Odwolana np. remont)
    public String status = "ACTIVE";
    public String adminMessage = ""; // Komunikat od administratora (np. powod remontu lub zmiany godzin)

    public Tour() {
    }

    public Tour(int id, String title, String location, String description, String whatIsIncluded,
                String date, String startTime, String endTime, int maxSpots,
                boolean guideAvailable, List<String> allowedAddonCodes) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.description = description;
        this.whatIsIncluded = whatIsIncluded;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxSpots = maxSpots;
        this.availableSpots = maxSpots;
        this.guideAvailable = guideAvailable;
        this.allowedAddonCodes = allowedAddonCodes;
        this.status = "ACTIVE";
        this.adminMessage = "";
        this.calculateDuration();
    }

    /**
     * Prosta metoda biznesowa wyliczajaca czas trwania wycieczki na podstawie godzin "od - do".
     */
    public void calculateDuration() {
        try {
            LocalTime start = LocalTime.parse(this.startTime);
            LocalTime end = LocalTime.parse(this.endTime);
            long totalMinutes = Duration.between(start, end).toMinutes();

            if (totalMinutes <= 0) {
                this.durationText = "Niepoprawny czas";
                return;
            }

            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;

            if (hours > 0 && minutes > 0) {
                this.durationText = hours + " godz. " + minutes + " min";
            } else if (hours > 0) {
                this.durationText = hours + " godz.";
            } else {
                this.durationText = minutes + " min";
            }
        } catch (Exception e) {
            this.durationText = "Brak danych";
        }
    }
}
