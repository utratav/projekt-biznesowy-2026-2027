package pl.wawel.wycieczki.service;

import org.springframework.stereotype.Service;
import pl.wawel.wycieczki.model.TourAddon;
import pl.wawel.wycieczki.store.InMemoryDataStore;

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

    public List<TourAddon> getAllAddons() {
        return store.getAddons();
    }

    public TourAddon findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TourAddon addon : store.getAddons()) {
            if (code.equals(addon.code)) {
                return addon;
            }
        }
        return null;
    }

    public String addNewAddon(TourAddon newAddon) {
        if (newAddon.code == null || newAddon.code.trim().isEmpty()) {
            return "BLAD: Kod dodatku nie moze byc pusty.";
        }
        newAddon.code = newAddon.code.trim().toUpperCase().replace(" ", "_");

        if (findByCode(newAddon.code) != null) {
            return "BLAD: Dodatek o takim kodzie juz istnieje.";
        }
        store.getAddons().add(newAddon);
        return "OK";
    }
}
