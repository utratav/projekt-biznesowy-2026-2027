using System.Globalization;
using Tourism.Models;
using Tourism.Repositories;

namespace Tourism.Services;

public class RelacjaService
{
    private readonly AtrakcjaRepository _atrakcje;
    private readonly OfertaRepository _oferty;

    public RelacjaService(AtrakcjaRepository atrakcje, OfertaRepository oferty)
    {
        _atrakcje = atrakcje;
        _oferty = oferty;
    }

    public Wynik SprawdzSpojnosc(int? idOferty, IReadOnlyList<ElementRef>? elementy)
    {
        elementy ??= [];

        if (elementy.GroupBy(element => (element.Typ, element.Id)).Any(grupa => grupa.Count() > 1))
            return Wynik.Blad("Oferta zawiera powtórzony element.");

        var stos = new HashSet<int>();
        if (idOferty is int id)
            stos.Add(id);

        var zebrane = new Dictionary<int, Atrakcja>();
        var blad = ZbierzAtrakcje(elementy, stos, zebrane, zamiennik: null);
        if (blad is not null)
            return Wynik.Blad(blad);

        var konflikt = ZnajdzNakladanie(zebrane.Values);
        if (konflikt is not null)
            return Wynik.Blad(konflikt);

        return Wynik.Sukces("Harmonogram oferty jest spójny.");
    }

    public Wynik SprawdzZmianeAtrakcji(Atrakcja nowa)
    {
        foreach (var oferta in _oferty.Wszystkie())
        {
            var zebrane = new Dictionary<int, Atrakcja>();
            var blad = ZbierzAtrakcje(
                oferta.Elementy,
                new HashSet<int> { oferta.Id },
                zebrane,
                nowa);

            if (blad is not null)
                return Wynik.Blad($"Oferta \"{oferta.Nazwa}\" jest niespójna: {blad}");

            if (!zebrane.ContainsKey(nowa.Id))
                continue;

            var konflikt = ZnajdzNakladanie(zebrane.Values);
            if (konflikt is not null)
                return Wynik.Blad($"Zmiana psuje harmonogram oferty \"{oferta.Nazwa}\": {konflikt}");
        }

        return Wynik.Sukces("Harmonogram pozostaje spójny.");
    }

    public List<Oferta> OfertyBezposrednioZAtrakcja(int atrakcjaId) =>
        _oferty.Wszystkie()
            .Where(oferta => oferta.Elementy.Any(element =>
                element.Typ == TypElementu.Atrakcja && element.Id == atrakcjaId))
            .ToList();

    public List<Oferta> OfertyBezposrednioZOferta(int ofertaId) =>
        _oferty.Wszystkie()
            .Where(oferta => oferta.Elementy.Any(element =>
                element.Typ == TypElementu.Oferta && element.Id == ofertaId))
            .ToList();

    public WidokOferty? Rozwin(int id)
    {
        var widok = RozwinWezel(id, new HashSet<int>());
        return widok;
    }

    public WidokPlaski? Splaszcz(int id)
    {
        var oferta = _oferty.Znajdz(id);
        if (oferta is null)
            return null;

        var zebrane = new Dictionary<int, Atrakcja>();
        ZbierzAtrakcje(oferta.Elementy, new HashSet<int> { oferta.Id }, zebrane, zamiennik: null);

        var atrakcje = zebrane.Values
            .OrderBy(atrakcja => atrakcja.DataRozpoczecia)
            .ThenBy(atrakcja => atrakcja.Id)
            .ToList();

        return new WidokPlaski
        {
            Id = oferta.Id,
            Nazwa = oferta.Nazwa,
            Opis = oferta.Opis,
            Atrakcje = atrakcje,
            Tagi = ZbierzTagi(atrakcje)
        };
    }

    private WidokOferty? RozwinWezel(int id, HashSet<int> stos)
    {
        if (!stos.Add(id))
            return null;

        var oferta = _oferty.Znajdz(id);
        if (oferta is null)
        {
            stos.Remove(id);
            return null;
        }

        var widok = new WidokOferty
        {
            Id = oferta.Id,
            Nazwa = oferta.Nazwa,
            Opis = oferta.Opis
        };

        foreach (var element in oferta.Elementy)
        {
            if (element.Typ == TypElementu.Atrakcja)
            {
                var atrakcja = _atrakcje.Znajdz(element.Id);
                if (atrakcja is not null)
                    widok.Atrakcje.Add(atrakcja);
                continue;
            }

            var podoferta = RozwinWezel(element.Id, stos);
            if (podoferta is not null)
                widok.Podoferty.Add(podoferta);
        }

        stos.Remove(id);
        widok.Tagi = ZbierzTagi(ZbierzAtrakcjeZWidoku(widok));
        return widok;
    }

    private static List<Atrakcja> ZbierzAtrakcjeZWidoku(WidokOferty widok)
    {
        var atrakcje = new List<Atrakcja>(widok.Atrakcje);
        foreach (var podoferta in widok.Podoferty)
            atrakcje.AddRange(ZbierzAtrakcjeZWidoku(podoferta));
        return atrakcje;
    }

    private string? ZbierzAtrakcje(
        IReadOnlyList<ElementRef> elementy,
        HashSet<int> stosOfert,
        Dictionary<int, Atrakcja> zebrane,
        Atrakcja? zamiennik)
    {
        foreach (var element in elementy)
        {
            if (!Enum.IsDefined(element.Typ))
                return "Nieznany typ elementu.";

            if (element.Typ == TypElementu.Atrakcja)
            {
                Atrakcja? atrakcja = zamiennik is not null && element.Id == zamiennik.Id
                    ? zamiennik
                    : _atrakcje.Znajdz(element.Id);

                if (atrakcja is null)
                    return $"Nie znaleziono atrakcji o id {element.Id}.";

                zebrane[atrakcja.Id] = atrakcja;
                continue;
            }

            if (!stosOfert.Add(element.Id))
                return "Powiązania ofert tworzą cykl.";

            var oferta = _oferty.Znajdz(element.Id);
            if (oferta is null)
            {
                stosOfert.Remove(element.Id);
                return $"Nie znaleziono oferty o id {element.Id}.";
            }

            var blad = ZbierzAtrakcje(oferta.Elementy, stosOfert, zebrane, zamiennik);
            stosOfert.Remove(element.Id);
            if (blad is not null)
                return blad;
        }

        return null;
    }

    private static string? ZnajdzNakladanie(IEnumerable<Atrakcja> atrakcje)
    {
        var lista = atrakcje.OrderBy(atrakcja => atrakcja.DataRozpoczecia).ThenBy(atrakcja => atrakcja.Id).ToList();

        for (var i = 1; i < lista.Count; i++)
        {
            var poprzednia = lista[i - 1];
            var biezaca = lista[i];
            if (biezaca.DataRozpoczecia < poprzednia.Koniec)
            {
                return $"Atrakcje nachodzą na siebie czasowo: \"{poprzednia.Nazwa}\" ({Formatuj(poprzednia)}) i \"{biezaca.Nazwa}\" ({Formatuj(biezaca)}).";
            }
        }

        return null;
    }

    private static List<string> ZbierzTagi(IEnumerable<Atrakcja> atrakcje) =>
        atrakcje
            .SelectMany(atrakcja => atrakcja.Tagi)
            .Distinct(StringComparer.OrdinalIgnoreCase)
            .OrderBy(tag => tag, StringComparer.OrdinalIgnoreCase)
            .ToList();

    private static string Formatuj(Atrakcja atrakcja)
    {
        var kultura = CultureInfo.GetCultureInfo("pl-PL");
        return $"{atrakcja.DataRozpoczecia.ToString("dd.MM.yyyy HH:mm", kultura)}–{atrakcja.Koniec.ToString("HH:mm", kultura)}";
    }
}
