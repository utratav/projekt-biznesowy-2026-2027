using Tourism.Models;
using Tourism.Repositories;

namespace Tourism.Services;

public class AtrakcjaService
{
    private readonly AtrakcjaRepository _repozytorium;
    private readonly RelacjaService _relacje;

    public AtrakcjaService(AtrakcjaRepository repozytorium, RelacjaService relacje)
    {
        _repozytorium = repozytorium;
        _relacje = relacje;
    }

    public List<Atrakcja> Lista(string? tag = null)
    {
        var atrakcje = _repozytorium.Wszystkie();
        if (string.IsNullOrWhiteSpace(tag))
            return atrakcje;

        var szukany = tag.Trim();
        return atrakcje
            .Where(atrakcja => atrakcja.Tagi.Any(istniejacy =>
                istniejacy.Equals(szukany, StringComparison.OrdinalIgnoreCase)))
            .ToList();
    }

    public Atrakcja? Znajdz(int id) => _repozytorium.Znajdz(id);

    public Wynik<Atrakcja> Dodaj(AtrakcjaZapis zapis)
    {
        var blad = Waliduj(zapis);
        if (blad is not null)
            return Wynik<Atrakcja>.Blad(blad);

        var atrakcja = _repozytorium.Dodaj(Mapuj(0, zapis));
        return Wynik<Atrakcja>.Sukces(atrakcja, "Atrakcja została dodana.");
    }

    public Wynik<Atrakcja> Edytuj(int id, AtrakcjaZapis zapis)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik<Atrakcja>.Brak("Nie znaleziono atrakcji.");

        var blad = Waliduj(zapis);
        if (blad is not null)
            return Wynik<Atrakcja>.Blad(blad);

        var nowa = Mapuj(id, zapis);
        var harmonogram = _relacje.SprawdzZmianeAtrakcji(nowa);
        if (!harmonogram.Ok)
            return Wynik<Atrakcja>.Blad(harmonogram.Komunikat);

        var zapisana = _repozytorium.Zaktualizuj(nowa);
        return zapisana is null
            ? Wynik<Atrakcja>.Brak("Nie znaleziono atrakcji.")
            : Wynik<Atrakcja>.Sukces(zapisana, "Atrakcja została zaktualizowana.");
    }

    public Wynik Usun(int id)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik.Brak("Nie znaleziono atrakcji.");

        var oferty = _relacje.OfertyBezposrednioZAtrakcja(id);
        if (oferty.Count > 0)
        {
            var nazwy = string.Join(", ", oferty.Select(oferta => $"\"{oferta.Nazwa}\""));
            return Wynik.Blad($"Atrakcja jest częścią ofert: {nazwy}. Najpierw usuń ją z tych ofert.");
        }

        return _repozytorium.Usun(id)
            ? Wynik.Sukces("Atrakcja została usunięta.")
            : Wynik.Brak("Nie znaleziono atrakcji.");
    }

    private static string? Waliduj(AtrakcjaZapis zapis)
    {
        if (string.IsNullOrWhiteSpace(zapis.Nazwa))
            return "Nazwa jest wymagana.";

        if (zapis.DataRozpoczecia == default)
            return "Data rozpoczęcia jest wymagana.";

        if (zapis.CzasTrwania <= TimeSpan.Zero)
            return "Czas trwania musi być większy od zera.";

        if (zapis.WolneMiejsca < 0)
            return "Liczba wolnych miejsc nie może być ujemna.";

        return null;
    }

    private static Atrakcja Mapuj(int id, AtrakcjaZapis zapis) => new()
    {
        Id = id,
        Nazwa = zapis.Nazwa.Trim(),
        Opis = (zapis.Opis ?? "").Trim(),
        DataRozpoczecia = zapis.DataRozpoczecia,
        CzasTrwania = zapis.CzasTrwania,
        WolneMiejsca = zapis.WolneMiejsca,
        Tagi = NormalizujTagi(zapis.Tagi)
    };

    public static List<string> NormalizujTagi(List<string>? tagi) =>
        (tagi ?? [])
            .Where(tag => !string.IsNullOrWhiteSpace(tag))
            .Select(tag => tag.Trim())
            .Distinct(StringComparer.OrdinalIgnoreCase)
            .OrderBy(tag => tag, StringComparer.OrdinalIgnoreCase)
            .ToList();
}
