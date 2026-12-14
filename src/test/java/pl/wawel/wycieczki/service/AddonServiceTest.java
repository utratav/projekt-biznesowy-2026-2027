package pl.wawel.wycieczki.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wawel.wycieczki.dto.AddonWriteRequest;
import pl.wawel.wycieczki.exception.BusinessException;
import pl.wawel.wycieczki.store.InMemoryDataStore;

import static org.junit.jupiter.api.Assertions.*;

class AddonServiceTest {

    private AddonService addonService;

    @BeforeEach
    void setUp() {
        addonService = new AddonService(new InMemoryDataStore());
    }

    @Test
    void addNewAddon_normalizesCode() {
        AddonWriteRequest request = new AddonWriteRequest();
        request.setCode(" transport extra ");
        request.setName("Transport");
        request.setDescription("Bus");

        assertEquals("OK", addonService.addNewAddon(request));
        assertEquals("TRANSPORT_EXTRA", addonService.findByCode("TRANSPORT_EXTRA").getCode());
    }

    @Test
    void addNewAddon_rejectsDuplicate() {
        AddonWriteRequest request = new AddonWriteRequest();
        request.setCode("VIP");
        request.setName("VIP");
        request.setDescription("Pass");
        addonService.addNewAddon(request);

        AddonWriteRequest duplicate = new AddonWriteRequest();
        duplicate.setCode("vip");
        duplicate.setName("Inny");
        duplicate.setDescription("Inny opis");

        assertThrows(BusinessException.class, () -> addonService.addNewAddon(duplicate));
    }
}
