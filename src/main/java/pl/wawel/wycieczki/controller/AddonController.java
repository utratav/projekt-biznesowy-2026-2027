package pl.wawel.wycieczki.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import pl.wawel.wycieczki.dto.AddonResponse;
import pl.wawel.wycieczki.dto.AddonWriteRequest;
import pl.wawel.wycieczki.dto.MessageResponse;
import pl.wawel.wycieczki.service.AddonService;

import java.util.List;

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
    public List<AddonResponse> getAddons() {
        return addonService.getAllAddons();
    }

    @PostMapping
    public MessageResponse addAddon(@Valid @RequestBody AddonWriteRequest request) {
        return new MessageResponse(addonService.addNewAddon(request));
    }
}
