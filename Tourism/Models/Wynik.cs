namespace Tourism.Models;

public class Wynik<T>
{
    public bool Ok { get; init; }
    public string Komunikat { get; init; } = "";
    public T? Dane { get; init; }

    public static Wynik<T> Sukces(string komunikat) => new()
    {
        Ok = true,
        Komunikat = komunikat
    };

    public static Wynik<T> Sukces(T dane, string komunikat) => new()
    {
        Ok = true,
        Komunikat = komunikat,
        Dane = dane
    };

    public static Wynik<T> Blad(string komunikat) => new()
    {
        Ok = false,
        Komunikat = komunikat
    };
}
