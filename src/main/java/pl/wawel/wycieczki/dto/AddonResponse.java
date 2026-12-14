package pl.wawel.wycieczki.dto;

import pl.wawel.wycieczki.model.TourAddon;

public class AddonResponse {

    private String code;
    private String name;
    private String description;

    public static AddonResponse from(TourAddon addon) {
        AddonResponse r = new AddonResponse();
        r.code = addon.getCode();
        r.name = addon.getName();
        r.description = addon.getDescription();
        return r;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
