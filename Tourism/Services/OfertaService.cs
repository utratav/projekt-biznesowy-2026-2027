using Tourism.Models;
using Tourism.Repositories;

namespace Tourism.Services;

public class OfertaService
{
    private readonly OfertaRepository _repozytorium;
    private readonly RelacjaService _relacje;

    public OfertaService(OfertaRepository repozytorium, RelacjaService relacje)
    {
        _repozytorium = repozytorium;
        _relacje = relacje;
    }

    public List<Oferta> Lista() => _repozytorium.Wszystkie();

    public Oferta? Znajdz(int id) => _repozytorium.Znajdz(id);

    public List<PodsumowanieOferty> Podsumowania(string? tag = null)
    {
        var szukany = tag?.Trim();
        var podsumowania = new List<PodsumowanieOferty>();

        foreach (var oferta in _repozytorium.Wszystkie())
        {
            var plaska = _relacje.Splaszcz(oferta.Id);
            if (plaska is null)
                continue;

            if (!string.IsNullOrWhiteSpace(szukany) &&
                !plaska.Tagi.Any(istniejacy => istniejacy.Equals(szukany, StringComparison.OrdinalIgnoreCase)))
                continue;

            podsumowania.Add(new PodsumowanieOferty
            {
                Id = oferta.Id,
                Nazwa = oferta.Nazwa,
                Opis = oferta.Opis,
                Tagi = plaska.Tagi,
                LiczbaAtrakcji = plaska.Atrakcje.Count
            });
        }

        return podsumowania;
    }

    public WidokOferty? Rozwin(int id) => _relacje.Rozwin(id);

    public WidokPlaski? Splaszcz(int id) => _relacje.Splaszcz(id);

    public Wynik<Oferta> Dodaj(OfertaZapis zapis)
    {
        var blad = Waliduj(zapis);
        if (blad is not null)
            return Wynik<Oferta>.Blad(blad);

        var spojnosc = _relacje.SprawdzSpojnosc(idOferty: null, zapis.Elementy);
        if (!spojnosc.Ok)
            return Wynik<Oferta>.Blad(spojnosc.Komunikat);

        var oferta = _repozytorium.Dodaj(Mapuj(0, zapis));
        return Wynik<Oferta>.Sukces(oferta, "Oferta została dodana.");
    }

    public Wynik<Oferta> Edytuj(int id, OfertaZapis zapis)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik<Oferta>.Brak("Nie znaleziono oferty.");

        var blad = Waliduj(zapis);
        if (blad is not null)
            return Wynik<Oferta>.Blad(blad);

        var spojnosc = _relacje.SprawdzSpojnosc(id, zapis.Elementy);
        if (!spojnosc.Ok)
            return Wynik<Oferta>.Blad(spojnosc.Komunikat);

        var zapisana = _repozytorium.Zaktualizuj(Mapuj(id, zapis));
        return zapisana is null
            ? Wynik<Oferta>.Brak("Nie znaleziono oferty.")
            : Wynik<Oferta>.Sukces(zapisana, "Oferta została zaktualizowana.");
    }

    public Wynik Usun(int id)
    {
        if (_repozytorium.Znajdz(id) is null)
            return Wynik.Brak("Nie znaleziono oferty.");

        var rodzice = _relacje.OfertyBezposrednioZOferta(id);
        if (rodzice.Count > 0)
        {
            var nazwy = string.Join(", ", rodzice.Select(oferta => $"\"{oferta.Nazwa}\""));
            return Wynik.Blad($"Oferta jest częścią innych ofert: {nazwy}. Najpierw odepnij ją od nich.");
        }

        return _repozytorium.Usun(id)
            ? Wynik.Sukces("Oferta została usunięta.")
            : Wynik.Brak("Nie znaleziono oferty.");
    }

    private static string? Waliduj(OfertaZapis zapis)
    {
        if (string.IsNullOrWhiteSpace(zapis.Nazwa))
            return "Nazwa jest wymagana.";

        return null;
    }

    private static Oferta Mapuj(int id, OfertaZapis zapis) => new()
    {
        Id = id,
        Nazwa = zapis.Nazwa.Trim(),
        Opis = (zapis.Opis ?? "").Trim(),
        Elementy = (zapis.Elementy ?? [])
            .Select(element => new ElementRef { Typ = element.Typ, Id = element.Id })
            .ToList()
    };
}
