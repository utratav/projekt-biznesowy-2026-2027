package pl.wawel.wycieczki.controller;

import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.service.AddonService;

import java.util.List;
import java.util.Map;

/**
 * REST API dodatkow / opcji do wycieczek.
 */
@RestController
@RequestMapping("/api/addons")
public class AddonController {

    private final AddonService addonService;

    public AddonController(AddonService addonService) {
        this.addonService = addonService;
    }

    @GetMapping
    public List<TourAddon> getAddons() {
        return addonService.getAllAddons();
    }

    @PostMapping
    public Map<String, String> addAddon(@RequestBody TourAddon newAddon) {
        return ApiResponses.message(addonService.addNewAddon(newAddon));
    }
}
