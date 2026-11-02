# Tourism — moduł Wawel

Program konsolowy do zwiedzania Wawelu. Nie uruchamia serwera, nie nasłuchuje na localhost i nie zwraca JSON. Po starcie pokazuje menu: lista atrakcji, podgląd jednej, dodanie i zapis, edycja, usunięcie oraz podgląd ofert.

Nie ma bazy danych, płatności ani cen. Dane żyją w pamięci procesu i znikają po jego zakończeniu. Przy każdym uruchomieniu ładowany jest ten sam przykładowy dzień: **14 listopada 2026**.

## Uruchomienie

Wymagany jest [.NET 10](https://dotnet.microsoft.com/download).

Z katalogu projektu (`Tourism`, tam gdzie leży `Tourism.csproj`):

```powershell
dotnet run
```

Z katalogu głównego repozytorium:

```powershell
dotnet run --project Tourism
```

W terminalu pojawia się menu. Pozycje wybiera się cyfrą i Enter. Nowa atrakcja pyta o nazwę, opis, datę w formacie `dd.MM.yyyy HH:mm`, czas w minutach, liczbę miejsc i tagi po przecinku. Zapis jest w pamięci tego uruchomienia. Przy edycji sam Enter zostawia dotychczasową wartość.

## Z czego składa się program

| Katalog | Rola |
| --- | --- |
| `Tourism/Models` | Atrakcja, oferta, referencja do elementu, wynik operacji, widoki drzewa i listy |
| `Tourism/Repositories` | Słowniki w pamięci. Kluczem jest `id`, wartością kopia obiektu |
| `Tourism/Services` | Zwykłe klasy C#: walidacja, rozwijanie ofert, sprawdzanie godzin. Nie są to usługi sieciowe |
| `Tourism/Data/DanePoczatkowe.cs` | Przykładowy Wawel |
| `Tourism/Program.cs` | Tworzy obiekty przez `new` i uruchamia menu |
| `Tourism/MenuAplikacji.cs` | Menu w konsoli |

`Program` składa obiekty ręcznie:

```csharp
var repozytoriumAtrakcji = new AtrakcjaRepository();
var repozytoriumOfert = new OfertaRepository();
var relacje = new RelacjaService(repozytoriumAtrakcji, repozytoriumOfert);
var atrakcje = new AtrakcjaService(repozytoriumAtrakcji, relacje);
var oferty = new OfertaService(repozytoriumOfert, relacje);

new DanePoczatkowe(atrakcje, oferty).Zaladuj();
```

Oferta nie kopiuje atrakcji. Trzyma listę referencji `ElementRef` z polami `Typ` (`Atrakcja` albo `Oferta`) i `Id`.

## Model

### Atrakcja

Najmniejszy element trasy.

| Pole | Znaczenie |
| --- | --- |
| `Id` | Nadawane przez repozytorium |
| `Nazwa`, `Opis` | Nazwa i krótki opis |
| `DataRozpoczecia` | Data i godzina rozpoczęcia |
| `CzasTrwania` | Jak długo trwa zwiedzanie |
| `Koniec` | Wyliczane: rozpoczęcie + czas trwania |
| `WolneMiejsca` | Liczba miejsc, zero lub więcej |
| `Tagi` | Lista napisów, porównywana bez względu na wielkość liter |

### Oferta

Kontener. Może zawierać atrakcje i inne oferty.

```text
Wawel Królewski
├── atrakcja: Zbrojownia
└── oferta: Komnaty
    ├── atrakcja: Prywatne Apartamenty
    └── atrakcja: Sale Reprezentacyjne
```

`OfertaService.Rozwin` buduje takie drzewo. `OfertaService.Splaszcz` zbiera wszystkie atrakcje z podofert do jednej listy, bez duplikatów, posortowanej godziną rozpoczęcia.

### Wynik

Operacje dodawania, edycji i usuwania zwracają `Wynik<T>`:

| Pole | Znaczenie |
| --- | --- |
| `Ok` | Czy operacja się udała |
| `Komunikat` | Opis sukcesu albo powód odrzucenia |
| `Dane` | Utworzony albo zmieniony obiekt |

## Dane startowe

| Id | Atrakcja | Godziny | Miejsca | Tagi |
| --- | --- | --- | --- | --- |
| 1 | Dzwon Zygmunta | 10:15–10:45 | 20 | `schody`, `punkt-widokowy` |
| 2 | Smocza Jama | 11:00–11:40 | 40 | `dla-dzieci`, `schody`, `na-zewnatrz` |
| 3 | Zbrojownia | 09:30–10:15 | 30 | `wózek-inwalidzki` |
| 4 | Prywatne Apartamenty | 11:00–11:40 | 25 | `wózek-inwalidzki` |
| 5 | Sale Reprezentacyjne | 12:00–12:50 | 35 | `wózek-inwalidzki`, `przewodnik` |
| 6 | Katedra Wawelska | 09:00–10:00 | 50 | `wózek-inwalidzki`, `dla-dzieci` |
| 7 | Dziedziniec Arkadowy | 08:00–08:45 | 80 | `wózek-inwalidzki`, `na-zewnatrz`, `dla-dzieci` |

| Id | Oferta | Skład |
| --- | --- | --- |
| 1 | Komnaty | atrakcje 4 i 5 |
| 2 | Wawel Królewski | atrakcja 3 oraz oferta 1 |
| 3 | Legendy Wawelu | atrakcje 1 i 2 |
| 4 | Wawel bez barier | atrakcje 7 i 3 oraz oferta 1 |

Tagi zebrane na ofercie są sumą tagów atrakcji w całym drzewie. `wózek-inwalidzki` przy ofercie znaczy, że tag występuje gdzieś na trasie, nie że każda atrakcja jest dostępna dla wózka.

## Zasady zapisu

Logika siedzi w `AtrakcjaService` i `OfertaService`. To samo dodawanie da się wywołać z kodu:

```csharp
var wynik = atrakcje.Dodaj(new Atrakcja
{
    Nazwa = "Skarbiec",
    Opis = "Insygnia koronacyjne i zabytki sakralne.",
    DataRozpoczecia = new DateTime(2026, 11, 14, 13, 0, 0),
    CzasTrwania = TimeSpan.FromMinutes(40),
    WolneMiejsca = 15,
    Tagi = ["wózek-inwalidzki", "przewodnik"]
});
```

Nowa oferta wskazuje istniejące identyfikatory:

```csharp
var wynikOferty = oferty.Dodaj(new Oferta
{
    Nazwa = "Popołudnie na Wawelu",
    Opis = "Sale reprezentacyjne i skarbiec.",
    Elementy =
    [
        new ElementRef { Typ = TypElementu.Atrakcja, Id = 5 },
        new ElementRef { Typ = TypElementu.Atrakcja, Id = wynik.Dane!.Id }
    ]
});
```

Przy zapisie obowiązują te reguły:

- Nazwa atrakcji i oferty jest wymagana.
- Data rozpoczęcia jest wymagana, czas trwania musi być większy od zera, liczba miejsc nie może być ujemna.
- Tagi są przycinane, puste wpisy znikają, powtórzenia są usuwane.
- Każdy element oferty musi istnieć. Nie można dwa razy wstawić tego samego elementu do jednej oferty.
- Oferta nie może zawierać samej siebie, także pośrednio przez inne oferty.
- Atrakcje w całej ofercie, po rozwinięciu podofert, nie mogą nachodzić na siebie. Godzina zakończenia jednej może być godziną rozpoczęcia następnej.
- Ta sama atrakcja osiągnięta dwiema ścieżkami liczy się raz i nie koliduje sama ze sobą.
- Zmiana godzin atrakcji jest odrzucana, gdy psuje harmonogram którejkolwiek istniejącej oferty.
- Nie można usunąć atrakcji, która jest wpisana do oferty.

Odczyt:

```csharp
atrakcje.Lista();
atrakcje.Znajdz(3);
oferty.Wszystkie();
oferty.Rozwin(2);
oferty.Splaszcz(2);
```

Edycja i usuwanie atrakcji: `atrakcje.Edytuj`, `atrakcje.Usun`.

## Struktura projektu

```text
Tourism.slnx
Tourism/
  Program.cs
  Tourism.csproj
  Models/
  Repositories/
  Services/
  Data/DanePoczatkowe.cs
```

Repozytoria przy zapisie i odczycie zwracają kopie, więc zmiana odebranego obiektu nie zmienia pamięci. Katalogi `bin`, `obj` i `.vs` są wyłączone w `.gitignore`.
