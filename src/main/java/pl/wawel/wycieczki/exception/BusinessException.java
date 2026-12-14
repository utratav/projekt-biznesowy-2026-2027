package pl.wawel.wycieczki.exception;

/**
 * Blad reguly biznesowej / walidacji domenowej (mapowany na HTTP 400).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
