using System.Text.Json.Serialization;

namespace Tourism.Models;

public class Wynik
{
    public bool Ok { get; init; }
    public string Komunikat { get; init; } = "";

    [JsonIgnore]
    public bool NieZnaleziono { get; init; }

    public static Wynik Sukces(string komunikat) => new()
    {
        Ok = true,
        Komunikat = komunikat
    };

    public static Wynik Blad(string komunikat) => new()
    {
        Ok = false,
        Komunikat = komunikat
    };

    public static Wynik Brak(string komunikat) => new()
    {
        Ok = false,
        NieZnaleziono = true,
        Komunikat = komunikat
    };
}

public class Wynik<T>
{
    public bool Ok { get; init; }
    public string Komunikat { get; init; } = "";

    [JsonIgnore]
    public bool NieZnaleziono { get; init; }

    [JsonIgnore(Condition = JsonIgnoreCondition.WhenWritingNull)]
    public T? Dane { get; init; }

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

    public static Wynik<T> Brak(string komunikat) => new()
    {
        Ok = false,
        NieZnaleziono = true,
        Komunikat = komunikat
    };
}
