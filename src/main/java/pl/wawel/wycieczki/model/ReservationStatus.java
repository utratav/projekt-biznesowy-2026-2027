package pl.wawel.wycieczki.model;

/**
 * Dozwolone statusy rezerwacji.
 * Enum zamiast String - bezpieczne porownania i brak literowek.
 */
public enum ReservationStatus {
    CONFIRMED,
    REQUIRES_ACCEPTANCE,
    CANCELLED_BY_ADMIN,
    CANCELLED_BY_USER;

    public boolean isCancelled() {
        return this == CANCELLED_BY_ADMIN || this == CANCELLED_BY_USER;
    }
}
