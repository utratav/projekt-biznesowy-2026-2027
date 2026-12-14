package pl.wawel.wycieczki.dto;

/**
 * Prosta odpowiedz operacji mutujacej: {"message": "..."}.
 */
public class MessageResponse {

    private final String message;

    public MessageResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
