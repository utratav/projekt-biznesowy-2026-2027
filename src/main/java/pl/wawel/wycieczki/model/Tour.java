package pl.wawel.wycieczki.model;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Encja domenowa: wycieczka.
 */
public class Tour {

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

    private TourStatus status = TourStatus.ACTIVE;
    private String adminMessage = "";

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
        this.allowedAddonCodes = allowedAddonCodes != null ? new ArrayList<>(allowedAddonCodes) : new ArrayList<>();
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWhatIsIncluded() {
        return whatIsIncluded;
    }

    public void setWhatIsIncluded(String whatIsIncluded) {
        this.whatIsIncluded = whatIsIncluded;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getDurationText() {
        return durationText;
    }

    public void setDurationText(String durationText) {
        this.durationText = durationText;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public int getAvailableSpots() {
        return availableSpots;
    }

    public void setAvailableSpots(int availableSpots) {
        this.availableSpots = availableSpots;
    }

    public boolean isGuideAvailable() {
        return guideAvailable;
    }

    public void setGuideAvailable(boolean guideAvailable) {
        this.guideAvailable = guideAvailable;
    }

    public List<String> getAllowedAddonCodes() {
        return allowedAddonCodes;
    }

    public void setAllowedAddonCodes(List<String> allowedAddonCodes) {
        this.allowedAddonCodes = allowedAddonCodes != null ? new ArrayList<>(allowedAddonCodes) : new ArrayList<>();
    }

    public TourStatus getStatus() {
        return status;
    }

    public void setStatus(TourStatus status) {
        this.status = status;
    }

    public String getAdminMessage() {
        return adminMessage;
    }

    public void setAdminMessage(String adminMessage) {
        this.adminMessage = adminMessage != null ? adminMessage : "";
    }
}
