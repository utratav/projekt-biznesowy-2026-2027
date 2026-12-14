package pl.wawel.wycieczki.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TourApiValidationIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void postTour_rejectsMissingTitle() throws Exception {
        String body = """
                {
                  "title": "",
                  "location": "Wawel",
                  "description": "Opis",
                  "whatIsIncluded": "Bilet",
                  "date": "2026-05-20",
                  "startTime": "10:00",
                  "endTime": "12:00",
                  "maxSpots": 20,
                  "guideAvailable": true,
                  "allowedAddonCodes": ["GUIDE"]
                }
                """;

        mockMvc.perform(post("/api/tours")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("BLAD")));
    }

    @Test
    void postTour_ignoresInternalFieldsFromClient() throws Exception {
        String body = """
                {
                  "title": "Test Tour",
                  "location": "Wawel",
                  "description": "Opis",
                  "whatIsIncluded": "Bilet",
                  "date": "2026-05-20",
                  "startTime": "10:00",
                  "endTime": "12:00",
                  "maxSpots": 10,
                  "guideAvailable": false,
                  "allowedAddonCodes": [],
                  "status": "CANCELLED",
                  "availableSpots": 999,
                  "id": 123
                }
                """;

        mockMvc.perform(post("/api/tours")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OK"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/tours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].availableSpots").value(10))
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
