package pl.wawel.wycieczki.model;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentujaca pojedyncza wycieczke.
 */
public class Tour {

    public int id;
    public String title;
    public String location;
    public String description;
    public String whatIsIncluded;
    public String date;
    public String startTime;
    public String endTime;
    public String durationText;

    public int maxSpots;
    public int availableSpots;
    public boolean guideAvailable;

    public List<String> allowedAddonCodes = new ArrayList<>();

    public TourStatus status = TourStatus.ACTIVE;
    public String adminMessage = "";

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
        this.status = TourStatus.ACTIVE;
        this.adminMessage = "";
        this.calculateDuration();
    }

    /**
     * Wylicza czas trwania wycieczki.
     * @return true gdy godziny sa poprawne (koniec po starcie), false w przeciwnym razie
     */
    public boolean calculateDuration() {
        try {
            LocalTime start = LocalTime.parse(this.startTime);
            LocalTime end = LocalTime.parse(this.endTime);
            long totalMinutes = Duration.between(start, end).toMinutes();

            if (totalMinutes <= 0) {
                this.durationText = "";
                return false;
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
            return true;
        } catch (Exception e) {
            this.durationText = "";
            return false;
        }
    }
}
