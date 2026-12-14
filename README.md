# Moduł wycieczek – Zamek Królewski na Wawelu

Prosty system katalogu, konfiguracji wariantów i rezerwacji wycieczek.  
Klient przegląda ofertę i rezerwuje miejsca; administrator zarządza wycieczkami oraz opcjami dodatkowymi.

---

## Tech stack

| Element | Technologia |
|--------|-------------|
| Język | Java 17+ |
| Backend | Spring Boot 3.2 (`spring-boot-starter-web`) |
| API | REST + JSON |
| Frontend | HTML, CSS, JavaScript (bez frameworków) |
| Build | Maven |
| Dane | w pamięci (bez bazy danych) |

Po restarcie aplikacji dane startowe wracają do stanu początkowego.

---

## Uruchomienie

**Wymagania:** Java 17+ oraz Maven (albo uruchomienie z IntelliJ IDEA).

```bash
mvn spring-boot:run
```

albo:

```bash
mvn package
java -jar target/modul-wycieczek-1.0.0.jar
```

Testy:

```bash
mvn test
```

Aplikacja: [http://localhost:8080](http://localhost:8080)

Główna klasa startowa: `pl.wawel.wycieczki.WawelApplication`.

### Jakość API
- **DTO** na wejściu/wyjściu (`TourWriteRequest`, `AddonWriteRequest`, `*Response`) — klient nie ustawia `status` / `availableSpots` / `id`
- **`@Valid`** + Bean Validation
- **`GlobalExceptionHandler`** — błędy biznesowe 400, brak zasobu 404, walidacja 400
- Modele z **enkapsulacją** (pola prywatne + gettery/settery)
- ID wycieczki nadawane **po** walidacji godzin

---

## Architektura

```
Przeglądarka (HTML/CSS/JS)
        │  fetch /api/...
        ▼
Kontrolery (REST):
  TourController | AddonController | ReservationController
        │
        ▼
Serwisy:
  TourService | AddonService | ReservationService
        │
        ▼
InMemoryDataStore  ← wspólne dane w pamięci
        │
        ▼
Modele + enumy (Tour, Reservation, TourAddon, statusy, AddonCode)
```

| Warstwa | Pliki | Rola |
|--------|--------|------|
| Start | `WawelApplication.java` | uruchomienie Spring Boot |
| API | `TourController`, `AddonController`, `ReservationController` | endpointy REST per domena |
| Logika | `TourService`, `AddonService`, `ReservationService` | reguły biznesowe |
| Dane | `InMemoryDataStore` | wspólne listy w pamięci |
| Startowe dane | `SampleDataLoader` | przykładowe wycieczki i rezerwacja |
| Model | `Tour`, `TourAddon`, `Reservation`, enumy | struktury danych |
| UI | `static/index.html`, `app.js`, `style.css` | interfejs użytkownika |

Przełącznik **Użytkownik / Administrator** działa tylko w UI (demo bez logowania).  
Adresy API (`/api/tours`, `/api/addons`, `/api/reservations`) bez zmian dla frontendu.

---

## Funkcje

### Klient
- katalog wycieczek z filtrem (z przewodnikiem / bez)
- rezerwacja z wyborem dodatków (np. przewodnik, audioprzewodnik, ubezpieczenie, VIP)
- podgląd własnych rezerwacji i statusów
- akceptacja zmienionych warunków albo rezygnacja
- anulowanie rezerwacji (z zasadą ubezpieczenia)

### Administrator
- dodawanie i edycja wycieczek
- usuwanie / odwoływanie wycieczki (np. remont)
- dodawanie nowych opcji dodatkowych (łatwa rozbudowa)
- podgląd wszystkich rezerwacji

---

## Reguły biznesowe

1. **Edycja wycieczki przez admina** (data, godziny, tytuł, opis)  
   → aktywne rezerwacje przechodzą w status `REQUIRES_ACCEPTANCE`.  
   Klient musi zaakceptować nowe warunki albo zrezygnować bez kosztów.

2. **Odwołanie wycieczki z istniejącymi rezerwacjami**  
   → wycieczka nie jest usuwana z listy, dostaje status `CANCELLED`,  
   a rezerwacje status `CANCELLED_BY_ADMIN`.

3. **Anulowanie przez klienta**
   - po zmianie warunków (`REQUIRES_ACCEPTANCE`) → zawsze dozwolone
   - przy potwierdzonej rezerwacji (`CONFIRMED`) → tylko z dodatkiem **Ubezpieczenie od rezygnacji**

4. **Miejsca**  
   Przy rezerwacji maleją, przy anulowaniu wracają.  
   Przy edycji limitu nie można zejść poniżej już zajętych miejsc.

5. **Dodatki**  
   Przy rezerwacji dozwolone są tylko kody z listy `allowedAddonCodes` danej wycieczki.

---

## Główne endpointy API

| Metoda | Endpoint | Opis |
|--------|----------|------|
| `GET` | `/api/tours` | lista wycieczek |
| `POST` | `/api/tours` | dodanie wycieczki |
| `PUT` | `/api/tours/{id}` | edycja wycieczki |
| `DELETE` | `/api/tours/{id}` | usunięcie / odwołanie |
| `GET` | `/api/addons` | lista dodatków |
| `POST` | `/api/addons` | nowy dodatek |
| `GET` | `/api/reservations` | lista rezerwacji |
| `POST` | `/api/reservations` | nowa rezerwacja |
| `POST` | `/api/reservations/{id}/accept` | akceptacja zmian |
| `POST` | `/api/reservations/{id}/cancel` | anulowanie przez klienta |

Odpowiedzi operacji zwracają JSON w formie: `{ "message": "..." }`.

---

## Statusy (enum, nie String)

Statusy są typami wyliczeniowymi — bezpieczniejsze niż porównywanie napisów:

- `TourStatus`: `ACTIVE`, `MODIFIED`, `CANCELLED`
- `ReservationStatus`: `CONFIRMED`, `REQUIRES_ACCEPTANCE`, `CANCELLED_BY_ADMIN`, `CANCELLED_BY_USER`
- `AddonCode`: systemowe kody z logiką biznesową (`GUIDE`, `INSURANCE`, …); admin może dodać też własny kod (String)

W JSON API trafiają jako nazwy enumów (np. `"CANCELLED"`), więc frontend działa bez zmian.

---

## Struktura projektu (skrót)

```
src/main/java/pl/wawel/wycieczki/
  WawelApplication.java
  config/SampleDataLoader.java
  controller/
    TourController.java
    AddonController.java
    ReservationController.java
    ApiResponses.java
  service/
    TourService.java
    AddonService.java
    ReservationService.java
  store/InMemoryDataStore.java
  dto/ReservationRequest.java
  model/  (Tour, TourAddon, Reservation, enumy)
src/main/resources/static/
  index.html
  app.js
  style.css
pom.xml
```
