package pl.wawel.wycieczki.controller;

import java.util.HashMap;
import java.util.Map;

/**
 * Wspolna odpowiedz JSON {"message": "..."}.
 */
public final class ApiResponses {

    private ApiResponses() {
    }

    public static Map<String, String> message(String text) {
        Map<String, String> map = new HashMap<>();
        map.put("message", text);
        return map;
    }
}
