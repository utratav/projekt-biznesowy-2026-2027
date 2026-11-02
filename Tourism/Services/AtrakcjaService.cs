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

    public List<Atrakcja> Lista() => _repozytorium.Wszystkie();

    public Atrakcja? Znajdz(int id) => _repozytorium.Znajdz(id);

    public Wynik<Atrakcja> Dodaj(Atrakcja dane)
    {
        var blad = Waliduj(dane);
        if (blad is not null)
            return Wynik<Atrakcja>.Blad(blad);

        var atrakcja = _repozytorium.Dodaj(Normalizuj(dane));
        return Wynik<Atrakcja>.Sukces(atrakcja, "Atrakcja została dodana.");
    }

    public Wynik<Atrakcja> Edytuj(int id, Atrakcja dane)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik<Atrakcja>.Blad("Nie znaleziono atrakcji.");

        var blad = Waliduj(dane);
        if (blad is not null)
            return Wynik<Atrakcja>.Blad(blad);

        var nowa = Normalizuj(dane);
        nowa.Id = id;
        var konflikt = _relacje.SprawdzZmianeAtrakcji(nowa);
        if (konflikt is not null)
            return Wynik<Atrakcja>.Blad(konflikt);

        var zapisana = _repozytorium.Zaktualizuj(nowa);
        return zapisana is null
            ? Wynik<Atrakcja>.Blad("Nie znaleziono atrakcji.")
            : Wynik<Atrakcja>.Sukces(zapisana, "Atrakcja została zaktualizowana.");
    }

    public Wynik<Atrakcja> Usun(int id)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik<Atrakcja>.Blad("Nie znaleziono atrakcji.");

        var oferty = _relacje.OfertyZAtrakcja(id);
        if (oferty.Count > 0)
        {
            var nazwy = string.Join(", ", oferty.Select(oferta => $"\"{oferta.Nazwa}\""));
            return Wynik<Atrakcja>.Blad($"Atrakcja jest częścią ofert: {nazwy}. Najpierw usuń ją z tych ofert.");
        }

        return _repozytorium.Usun(id)
            ? Wynik<Atrakcja>.Sukces("Atrakcja została usunięta.")
            : Wynik<Atrakcja>.Blad("Nie znaleziono atrakcji.");
    }

    private static string? Waliduj(Atrakcja dane)
    {
        if (string.IsNullOrWhiteSpace(dane.Nazwa))
            return "Nazwa jest wymagana.";

        if (dane.DataRozpoczecia == default)
            return "Data rozpoczęcia jest wymagana.";

        if (dane.CzasTrwania <= TimeSpan.Zero)
            return "Czas trwania musi być większy od zera.";

        if (dane.WolneMiejsca < 0)
            return "Liczba wolnych miejsc nie może być ujemna.";

        return null;
    }

    private static Atrakcja Normalizuj(Atrakcja dane) => new()
    {
        Nazwa = dane.Nazwa.Trim(),
        Opis = (dane.Opis ?? "").Trim(),
        DataRozpoczecia = dane.DataRozpoczecia,
        CzasTrwania = dane.CzasTrwania,
        WolneMiejsca = dane.WolneMiejsca,
        Tagi = (dane.Tagi ?? [])
            .Where(tag => !string.IsNullOrWhiteSpace(tag))
            .Select(tag => tag.Trim())
            .Distinct(StringComparer.OrdinalIgnoreCase)
            .OrderBy(tag => tag, StringComparer.OrdinalIgnoreCase)
            .ToList()
    };
}
