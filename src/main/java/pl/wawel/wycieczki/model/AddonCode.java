package pl.wawel.wycieczki.model;

/**
 * Kody dodatkow majace specjalne znaczenie w logice biznesowej.
 * Nowe dodatki dodane przez admina moga miec dowolny kod (String) -
 * jesli nie sa na tej liscie, nie wlaczaaja regul GUIDE / INSURANCE.
 */
public enum AddonCode {
    GUIDE,
    AUDIOGUIDE,
    INSURANCE,
    VIP_PASS;

    /**
     * Parsuje kod dodatku do enuma.
     * @return wartosc enuma albo null, gdy to dowolny / nowy kod spoza listy systemowej
     */
    public static AddonCode fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        try {
            return AddonCode.valueOf(code.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
