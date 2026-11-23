package pl.wawel.wycieczki.model;

/**
 * Dozwolone statusy wycieczki.
 * Enum zamiast String - bezpieczne porownania i brak literowek.
 */
public enum TourStatus {
    ACTIVE,
    MODIFIED,
    CANCELLED
}
