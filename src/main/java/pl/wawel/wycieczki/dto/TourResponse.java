package pl.wawel.wycieczki.dto;

import pl.wawel.wycieczki.model.Tour;
import pl.wawel.wycieczki.model.TourStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Bezpieczna reprezentacja wycieczki zwracana do klienta API.
 */
public class TourResponse {

    private int id;
    private String title;
    private String location;
    private String description;
    private String whatIsIncluded;
    private String date;
    private String startTime;
    private String endTime;
    private String durationText;
    private int maxSpots;
    private int availableSpots;
    private boolean guideAvailable;
    private List<String> allowedAddonCodes = new ArrayList<>();
    private TourStatus status;
    private String adminMessage;

    public static TourResponse from(Tour tour) {
        TourResponse r = new TourResponse();
        r.id = tour.getId();
        r.title = tour.getTitle();
        r.location = tour.getLocation();
        r.description = tour.getDescription();
        r.whatIsIncluded = tour.getWhatIsIncluded();
        r.date = tour.getDate();
        r.startTime = tour.getStartTime();
        r.endTime = tour.getEndTime();
        r.durationText = tour.getDurationText();
        r.maxSpots = tour.getMaxSpots();
        r.availableSpots = tour.getAvailableSpots();
        r.guideAvailable = tour.isGuideAvailable();
        r.allowedAddonCodes = new ArrayList<>(tour.getAllowedAddonCodes());
        r.status = tour.getStatus();
        r.adminMessage = tour.getAdminMessage();
        return r;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getWhatIsIncluded() {
        return whatIsIncluded;
    }

    public String getDate() {
        return date;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getDurationText() {
        return durationText;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public int getAvailableSpots() {
        return availableSpots;
    }

    public boolean isGuideAvailable() {
        return guideAvailable;
    }

    public List<String> getAllowedAddonCodes() {
        return allowedAddonCodes;
    }

    public TourStatus getStatus() {
        return status;
    }

    public String getAdminMessage() {
        return adminMessage;
    }
}
