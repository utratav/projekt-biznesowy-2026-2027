package pl.wawel.wycieczki.exception;

/**
 * Brak zasobu (mapowany na HTTP 404).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
