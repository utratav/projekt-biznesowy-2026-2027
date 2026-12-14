package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.dto.AddonResponse;
import pl.wawel.wycieczki.dto.AddonWriteRequest;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Logika dodatkow / opcji do wycieczek.
 */
@Service
public class AddonService {

    private final InMemoryDataStore store;

    public AddonService(InMemoryDataStore store) {
        this.store = store;
    }

    public List<AddonResponse> getAllAddons() {
        List<AddonResponse> result = new ArrayList<>();
        for (TourAddon addon : store.getAddons()) {
            result.add(AddonResponse.from(addon));
        }
        return result;
    }

    public TourAddon findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TourAddon addon : store.getAddons()) {
            if (code.equals(addon.getCode())) {
                return addon;
            }
        }
        return null;
    }

    public String addNewAddon(AddonWriteRequest request) {
        String normalizedCode = request.getCode().trim().toUpperCase().replace(" ", "_");
        if (normalizedCode.isEmpty()) {
            throw new BusinessException("Kod dodatku nie moze byc pusty.");
        }
        if (findByCode(normalizedCode) != null) {
            throw new BusinessException("Dodatek o takim kodzie juz istnieje.");
        }

        TourAddon addon = new TourAddon(
                normalizedCode,
                request.getName().trim(),
                request.getDescription().trim()
        );
        store.getAddons().add(addon);
        return "OK";
    }
}
