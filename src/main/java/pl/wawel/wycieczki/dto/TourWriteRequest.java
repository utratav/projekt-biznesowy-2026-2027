package pl.wawel.wycieczki.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Dane wejsciowe do utworzenia / edycji wycieczki.
 * Celowo bez pol wewnetrznych: id, status, availableSpots, durationText, adminMessage.
 */
public class TourWriteRequest {

    @NotBlank(message = "Nazwa wycieczki jest wymagana")
    private String title;

    @NotBlank(message = "Lokalizacja jest wymagana")
    private String location;

    @NotBlank(message = "Opis jest wymagany")
    private String description;

    @NotBlank(message = "Informacja 'co zawiera' jest wymagana")
    private String whatIsIncluded;

    @NotBlank(message = "Data jest wymagana")
    private String date;

    @NotBlank(message = "Godzina rozpoczecia jest wymagana")
    private String startTime;

    @NotBlank(message = "Godzina zakonczenia jest wymagana")
    private String endTime;

    @Min(value = 1, message = "Limit miejsc musi wynosic co najmniej 1")
    private int maxSpots;

    private boolean guideAvailable;

    @NotNull(message = "Lista dodatkow nie moze byc null")
    private List<String> allowedAddonCodes = new ArrayList<>();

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

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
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
        this.allowedAddonCodes = allowedAddonCodes != null ? allowedAddonCodes : new ArrayList<>();
    }
}
