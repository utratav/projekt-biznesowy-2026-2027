using Tourism.Models;
using Tourism.Services;

namespace Tourism.Data;

public class DanePoczatkowe
{
    private readonly AtrakcjaService _atrakcje;
    private readonly OfertaService _oferty;

    public DanePoczatkowe(AtrakcjaService atrakcje, OfertaService oferty)
    {
        _atrakcje = atrakcje;
        _oferty = oferty;
    }

    public void Zaladuj()
    {
        if (_atrakcje.Lista().Count > 0)
            return;

        var dzien = new DateTime(2026, 11, 14);

        var dzwon = DodajAtrakcje(
            "Dzwon Zygmunta",
            "Największy dzwon na Wieży Zygmuntowskiej. Wejście prowadzi po schodach.",
            dzien.AddHours(10).AddMinutes(15),
            TimeSpan.FromMinutes(30),
            20,
            "schody", "punkt-widokowy");

        var smoczaJama = DodajAtrakcje(
            "Smocza Jama",
            "Jaskinia pod wzgórzem wawelskim i wyjście nad Wisłę.",
            dzien.AddHours(11),
            TimeSpan.FromMinutes(40),
            40,
            "dla-dzieci", "schody", "na-zewnatrz");

        var zbrojownia = DodajAtrakcje(
            "Zbrojownia",
            "Zbiór broni i zbroi w komnatach Zamku Królewskiego.",
            dzien.AddHours(9).AddMinutes(30),
            TimeSpan.FromMinutes(45),
            30,
            "wózek-inwalidzki");

        var apartamenty = DodajAtrakcje(
            "Prywatne Apartamenty",
            "Komnaty prywatne królów na Wawelu.",
            dzien.AddHours(11),
            TimeSpan.FromMinutes(40),
            25,
            "wózek-inwalidzki");

        var sale = DodajAtrakcje(
            "Sale Reprezentacyjne",
            "Sale państwowe, w tym Sala Poselska i głowy wawelskie.",
            dzien.AddHours(12),
            TimeSpan.FromMinutes(50),
            35,
            "wózek-inwalidzki", "przewodnik");

        DodajAtrakcje(
            "Katedra Wawelska",
            "Katedra na Wawelu, groby królewskie i ołtarz.",
            dzien.AddHours(9),
            TimeSpan.FromMinutes(60),
            50,
            "wózek-inwalidzki", "dla-dzieci");

        var dziedziniec = DodajAtrakcje(
            "Dziedziniec Arkadowy",
            "Renesansowy dziedziniec zamku, trasa na zewnątrz.",
            dzien.AddHours(8),
            TimeSpan.FromMinutes(45),
            80,
            "wózek-inwalidzki", "na-zewnatrz", "dla-dzieci");

        var komnaty = DodajOferte(
            "Komnaty",
            "Trasa po komnatach Zamku Królewskiego.",
            Element(TypElementu.Atrakcja, apartamenty.Id),
            Element(TypElementu.Atrakcja, sale.Id));

        DodajOferte(
            "Wawel Królewski",
            "Zbrojownia oraz komnaty zamku.",
            Element(TypElementu.Atrakcja, zbrojownia.Id),
            Element(TypElementu.Oferta, komnaty.Id));

        DodajOferte(
            "Legendy Wawelu",
            "Wieża Zygmuntowska i Smocza Jama.",
            Element(TypElementu.Atrakcja, dzwon.Id),
            Element(TypElementu.Atrakcja, smoczaJama.Id));

        DodajOferte(
            "Wawel bez barier",
            "Trasa dostępna dla osób poruszających się na wózku.",
            Element(TypElementu.Atrakcja, dziedziniec.Id),
            Element(TypElementu.Atrakcja, zbrojownia.Id),
            Element(TypElementu.Oferta, komnaty.Id));
    }

    private Atrakcja DodajAtrakcje(
        string nazwa,
        string opis,
        DateTime dataRozpoczecia,
        TimeSpan czasTrwania,
        int wolneMiejsca,
        params string[] tagi)
    {
        var wynik = _atrakcje.Dodaj(new AtrakcjaZapis
        {
            Nazwa = nazwa,
            Opis = opis,
            DataRozpoczecia = dataRozpoczecia,
            CzasTrwania = czasTrwania,
            WolneMiejsca = wolneMiejsca,
            Tagi = tagi.ToList()
        });

        if (!wynik.Ok || wynik.Dane is null)
            throw new InvalidOperationException(wynik.Komunikat);

        return wynik.Dane;
    }

    private Oferta DodajOferte(string nazwa, string opis, params ElementRef[] elementy)
    {
        var wynik = _oferty.Dodaj(new OfertaZapis
        {
            Nazwa = nazwa,
            Opis = opis,
            Elementy = elementy.ToList()
        });

        if (!wynik.Ok || wynik.Dane is null)
            throw new InvalidOperationException(wynik.Komunikat);

        return wynik.Dane;
    }

    private static ElementRef Element(TypElementu typ, int id) => new()
    {
        Typ = typ,
        Id = id
    };
}
