using System.Globalization;
using Tourism.Models;
using Tourism.Services;

namespace Tourism;

public class MenuAplikacji
{
    private readonly AtrakcjaService _atrakcje;
    private readonly OfertaService _oferty;
    private readonly CultureInfo _kultura = CultureInfo.GetCultureInfo("pl-PL");

    public MenuAplikacji(AtrakcjaService atrakcje, OfertaService oferty)
    {
        _atrakcje = atrakcje;
        _oferty = oferty;
    }

    public void Uruchom()
    {
        while (true)
        {
            Wyczysc();
            Console.WriteLine("Wawel");
            Console.WriteLine("Dane są w pamięci do zamknięcia programu.");
            Console.WriteLine();
            Console.WriteLine("1. Wyświetl atrakcje");
            Console.WriteLine("2. Pokaż atrakcję");
            Console.WriteLine("3. Dodaj i zapisz atrakcję");
            Console.WriteLine("4. Edytuj atrakcję");
            Console.WriteLine("5. Usuń atrakcję");
            Console.WriteLine("6. Wyświetl oferty");
            Console.WriteLine("0. Zakończ");
            Console.WriteLine();

            var wybor = Czytaj("Wybór: ");
            if (wybor is null)
                return;

            var kontynuuj = wybor.Trim() switch
            {
                "1" => PokazListe(),
                "2" => PokazJedna(),
                "3" => Dodaj(),
                "4" => Edytuj(),
                "5" => Usun(),
                "6" => PokazOferty(),
                "0" => false,
                _ => NieznanyWybor()
            };

            if (!kontynuuj)
                return;
        }
    }

    private bool PokazListe()
    {
        var lista = _atrakcje.Lista();
        if (lista.Count == 0)
            Console.WriteLine("Brak atrakcji.");
        else
            WypiszAtrakcje(lista);

        return Czekaj();
    }

    private bool PokazJedna()
    {
        if (CzytajId("Id atrakcji: ") is not int id)
            return Czekaj();

        var atrakcja = _atrakcje.Znajdz(id);
        if (atrakcja is null)
        {
            Console.WriteLine("Nie znaleziono atrakcji.");
            return Czekaj();
        }

        Console.WriteLine($"{atrakcja.Id}. {atrakcja.Nazwa}");
        Console.WriteLine($"Opis: {atrakcja.Opis}");
        Console.WriteLine($"Start: {atrakcja.DataRozpoczecia.ToString("dd.MM.yyyy HH:mm", _kultura)}");
        Console.WriteLine($"Koniec: {atrakcja.Koniec.ToString("dd.MM.yyyy HH:mm", _kultura)}");
        Console.WriteLine($"Czas trwania: {atrakcja.CzasTrwania:hh\\:mm}");
        Console.WriteLine($"Wolne miejsca: {atrakcja.WolneMiejsca}");
        Console.WriteLine($"Tagi: {string.Join(", ", atrakcja.Tagi)}");
        return Czekaj();
    }

    private bool Dodaj()
    {
        if (CzytajZapis(null) is not AtrakcjaZapis zapis)
            return Czekaj();

        var wynik = _atrakcje.Dodaj(zapis);
        Console.WriteLine(wynik.Komunikat);
        if (wynik.Ok && wynik.Dane is not null)
            Console.WriteLine($"Zapisano z id {wynik.Dane.Id}.");

        return Czekaj();
    }

    private bool Edytuj()
    {
        if (CzytajId("Id atrakcji: ") is not int id)
            return Czekaj();

        var atrakcja = _atrakcje.Znajdz(id);
        if (atrakcja is null)
        {
            Console.WriteLine("Nie znaleziono atrakcji.");
            return Czekaj();
        }

        Console.WriteLine("Enter zostawia dotychczasową wartość.");
        if (CzytajZapis(atrakcja) is not AtrakcjaZapis zapis)
            return Czekaj();

        var wynik = _atrakcje.Edytuj(id, zapis);
        Console.WriteLine(wynik.Komunikat);
        return Czekaj();
    }

    private bool Usun()
    {
        if (CzytajId("Id atrakcji: ") is not int id)
            return Czekaj();

        var atrakcja = _atrakcje.Znajdz(id);
        if (atrakcja is null)
        {
            Console.WriteLine("Nie znaleziono atrakcji.");
            return Czekaj();
        }

        var potwierdzenie = Czytaj($"Usunąć \"{atrakcja.Nazwa}\"? (t/n): ");
        if (potwierdzenie is null)
            return false;

        if (!potwierdzenie.Trim().Equals("t", StringComparison.OrdinalIgnoreCase))
        {
            Console.WriteLine("Anulowano.");
            return Czekaj();
        }

        Console.WriteLine(_atrakcje.Usun(id).Komunikat);
        return Czekaj();
    }

    private bool PokazOferty()
    {
        var podsumowania = _oferty.Podsumowania();
        if (podsumowania.Count == 0)
        {
            Console.WriteLine("Brak ofert.");
            return Czekaj();
        }

        foreach (var podsumowanie in podsumowania)
        {
            Console.WriteLine();
            Console.WriteLine($"{podsumowanie.Id}. {podsumowanie.Nazwa}");
            Console.WriteLine($"  {podsumowanie.Opis}");
            Console.WriteLine($"  tagi: {string.Join(", ", podsumowanie.Tagi)}");

            var drzewo = _oferty.Rozwin(podsumowanie.Id);
            if (drzewo is not null)
                WypiszDrzewo(drzewo, 1);

            var lista = _oferty.Splaszcz(podsumowanie.Id);
            if (lista is null)
                continue;

            Console.WriteLine("  kolejność zwiedzania:");
            foreach (var atrakcja in lista.Atrakcje)
                Console.WriteLine($"    {Godziny(atrakcja)}  {atrakcja.Nazwa}");
        }

        return Czekaj();
    }

    private bool NieznanyWybor()
    {
        Console.WriteLine("Nie ma takiej pozycji.");
        return Czekaj();
    }

    private AtrakcjaZapis? CzytajZapis(Atrakcja? obecna)
    {
        var nazwa = CzytajPole("Nazwa", obecna?.Nazwa);
        if (nazwa is null)
            return null;

        var opis = CzytajPole("Opis", obecna?.Opis);
        if (opis is null)
            return null;

        var data = CzytajDate(obecna?.DataRozpoczecia);
        if (data is null)
            return null;

        var minuty = CzytajMinuty(obecna is null ? null : (int)obecna.CzasTrwania.TotalMinutes);
        if (minuty is null)
            return null;

        var miejsca = CzytajMiejsca(obecna?.WolneMiejsca);
        if (miejsca is null)
            return null;

        var tagi = CzytajTagi(obecna?.Tagi);
        if (tagi is null)
            return null;

        return new AtrakcjaZapis
        {
            Nazwa = nazwa,
            Opis = opis,
            DataRozpoczecia = data.Value,
            CzasTrwania = TimeSpan.FromMinutes(minuty.Value),
            WolneMiejsca = miejsca.Value,
            Tagi = tagi
        };
    }

    private string? CzytajPole(string etykieta, string? aktualna)
    {
        var podpowiedz = string.IsNullOrEmpty(aktualna) ? "" : $" [{aktualna}]";
        var tekst = Czytaj($"{etykieta}{podpowiedz}: ");
        if (tekst is null)
            return null;

        if (string.IsNullOrWhiteSpace(tekst))
            return aktualna ?? "";

        return tekst.Trim();
    }

    private DateTime? CzytajDate(DateTime? aktualna)
    {
        var podpowiedz = aktualna is null
            ? ""
            : $" [{aktualna.Value.ToString("dd.MM.yyyy HH:mm", _kultura)}]";

        var tekst = Czytaj($"Data i godzina (dd.MM.yyyy HH:mm){podpowiedz}: ");
        if (tekst is null)
            return null;

        if (string.IsNullOrWhiteSpace(tekst))
        {
            if (aktualna is not null)
                return aktualna;

            Console.WriteLine("Data jest wymagana.");
            return null;
        }

        if (DateTime.TryParseExact(
                tekst.Trim(),
                ["dd.MM.yyyy HH:mm", "d.M.yyyy H:mm", "yyyy-MM-dd HH:mm"],
                _kultura,
                DateTimeStyles.None,
                out var data))
            return data;

        Console.WriteLine("Niepoprawna data. Użyj formatu dd.MM.yyyy HH:mm.");
        return null;
    }

    private int? CzytajMinuty(int? aktualne)
    {
        var podpowiedz = aktualne is null ? "" : $" [{aktualne}]";
        var tekst = Czytaj($"Czas trwania w minutach{podpowiedz}: ");
        if (tekst is null)
            return null;

        if (string.IsNullOrWhiteSpace(tekst))
        {
            if (aktualne is not null)
                return aktualne;

            Console.WriteLine("Czas trwania jest wymagany.");
            return null;
        }

        if (int.TryParse(tekst.Trim(), out var minuty) && minuty > 0)
            return minuty;

        Console.WriteLine("Podaj dodatnią liczbę minut.");
        return null;
    }

    private int? CzytajMiejsca(int? aktualne)
    {
        var podpowiedz = aktualne is null ? "" : $" [{aktualne}]";
        var tekst = Czytaj($"Wolne miejsca{podpowiedz}: ");
        if (tekst is null)
            return null;

        if (string.IsNullOrWhiteSpace(tekst))
        {
            if (aktualne is not null)
                return aktualne;

            Console.WriteLine("Liczba miejsc jest wymagana.");
            return null;
        }

        if (int.TryParse(tekst.Trim(), out var miejsca) && miejsca >= 0)
            return miejsca;

        Console.WriteLine("Podaj liczbę miejsc, zero lub więcej.");
        return null;
    }

    private List<string>? CzytajTagi(List<string>? aktualne)
    {
        var podpowiedz = aktualne is null || aktualne.Count == 0
            ? ""
            : $" [{string.Join(", ", aktualne)}]";

        var tekst = Czytaj($"Tagi po przecinku{podpowiedz}: ");
        if (tekst is null)
            return null;

        if (string.IsNullOrWhiteSpace(tekst))
            return aktualne ?? [];

        return tekst.Split(',', StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries).ToList();
    }

    private int? CzytajId(string etykieta)
    {
        var tekst = Czytaj(etykieta);
        if (tekst is null)
            return null;

        if (int.TryParse(tekst.Trim(), out var id))
            return id;

        Console.WriteLine("Podaj numer id.");
        return null;
    }

    private void WypiszAtrakcje(List<Atrakcja> lista)
    {
        foreach (var atrakcja in lista)
        {
            Console.WriteLine($"{atrakcja.Id}. {atrakcja.Nazwa}  {Godziny(atrakcja)}  miejsca: {atrakcja.WolneMiejsca}");
            Console.WriteLine($"   tagi: {string.Join(", ", atrakcja.Tagi)}");
        }
    }

    private void WypiszDrzewo(WidokOferty wezel, int poziom)
    {
        var wciecie = new string(' ', poziom * 2);
        foreach (var atrakcja in wezel.Atrakcje)
            Console.WriteLine($"{wciecie}- {atrakcja.Nazwa}  {Godziny(atrakcja)}");

        foreach (var podoferta in wezel.Podoferty)
        {
            Console.WriteLine($"{wciecie}+ {podoferta.Nazwa}");
            WypiszDrzewo(podoferta, poziom + 1);
        }
    }

    private string Godziny(Atrakcja atrakcja) =>
        $"{atrakcja.DataRozpoczecia.ToString("HH:mm", _kultura)}–{atrakcja.Koniec.ToString("HH:mm", _kultura)}";

    private static string? Czytaj(string etykieta)
    {
        Console.Write(etykieta);
        return Console.ReadLine();
    }

    private static bool Czekaj()
    {
        Console.WriteLine();
        Console.Write("Enter, aby wrócić do menu...");
        return Console.ReadLine() is not null;
    }

    private static void Wyczysc()
    {
        try
        {
            Console.Clear();
        }
        catch (IOException)
        {
            Console.WriteLine();
        }
    }
}
