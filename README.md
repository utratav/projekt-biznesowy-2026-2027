# Moduł wycieczek – Zamek Królewski na Wawelu

System katalogu, konfiguracji wariantów i rezerwacji wycieczek.  
Klient przegląda ofertę i rezerwuje miejsca; administrator zarządza wycieczkami oraz opcjami dodatkowymi.

Dane są trzymane **w pamięci** (bez bazy) — po restarcie wracają przykładowe dane startowe.

---

## Tech stack

| Element | Technologia |
|--------|-------------|
| Język | Java 17+ |
| Backend | Spring Boot 3.2 (`web` + `validation`) |
| API | REST + JSON + DTO |
| Frontend | HTML, CSS, JavaScript (bez frameworków) |
| Build / testy | Maven, JUnit 5, MockMvc |
| Dane | `InMemoryDataStore` (bez bazy) |

---

## Uruchomienie

**Wymagania:** Java 17+ oraz Maven (albo IntelliJ IDEA).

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
Główna klasa: `pl.wawel.wycieczki.WawelApplication`

---

## Architektura

Warstwowy modularny monolit — osobne kontrolery i serwisy per domena:

```
Przeglądarka (HTML/CSS/JS)
        │  fetch /api/...
        ▼
Kontrolery + DTO + @Valid
  TourController | AddonController | ReservationController
        │
        ▼
Serwisy (logika biznesowa)
  TourService | AddonService | ReservationService
        │
        ▼
InMemoryDataStore
        │
        ▼
Modele enkapsulowane + enumy
```

| Warstwa | Elementy | Rola |
|--------|----------|------|
| Start | `WawelApplication` | uruchomienie Spring Boot |
| API | `*Controller`, `GlobalExceptionHandler` | REST, walidacja wejścia, mapowanie błędów HTTP |
| DTO | `*WriteRequest`, `*Response`, `MessageResponse` | kontrakt API (bez pól wewnętrznych) |
| Logika | `TourService`, `AddonService`, `ReservationService` | reguły biznesowe |
| Dane | `InMemoryDataStore`, `SampleDataLoader` | stan w pamięci + dane demo |
| Model | `Tour`, `TourAddon`, `Reservation`, enumy | domena (pola prywatne) |
| UI | `static/index.html`, `app.js`, `style.css` | interfejs USER / ADMIN |

Przełącznik **Użytkownik / Administrator** działa tylko w UI (demo bez logowania).

---

## DTO, walidacja i obsługa błędów

**Wcześniej** API przyjmowało/zwracało surowe encje — klient mógł wysłać np. `status` albo `availableSpots`.

**Teraz:**
- wejście: `TourWriteRequest`, `AddonWriteRequest`, `ReservationRequest`
- wyjście: `TourResponse`, `AddonResponse`, `ReservationResponse`
- klient **nie ustawia** `id`, `status`, `availableSpots`, `durationText`, `adminMessage`
- `@Valid` + Bean Validation (`@NotBlank`, `@Min`, …)
- `GlobalExceptionHandler`:
  - błąd biznesowy → **400**
  - brak zasobu → **404**
  - błąd walidacji → **400**
- odpowiedzi mutacji: `{ "message": "OK" }` albo `{ "message": "BLAD: ..." }`
- ID wycieczki nadawane **po** walidacji godzin (bez „dziur” przy błędzie)

---

## Funkcje

### Klient
- katalog wycieczek z filtrem (z przewodnikiem / bez)
- rezerwacja z dodatkami (przewodnik, audioprzewodnik, ubezpieczenie, VIP…)
- podgląd rezerwacji i statusów
- akceptacja zmienionych warunków albo rezygnacja
- anulowanie (z zasadą ubezpieczenia)

### Administrator
- dodawanie i edycja wycieczek
- usuwanie / odwoływanie (np. remont)
- dodawanie nowych opcji dodatkowych
- podgląd wszystkich rezerwacji

---

## Reguły biznesowe

1. **Edycja wycieczki** (data, godziny, tytuł, opis)  
   → aktywne rezerwacje dostają `REQUIRES_ACCEPTANCE`  
   → klient akceptuje albo rezygnuje bez kosztów

2. **Odwołanie z istniejącymi rezerwacjami**  
   → wycieczka: `CANCELLED` (bez fizycznego usunięcia)  
   → rezerwacje: `CANCELLED_BY_ADMIN`

3. **Anulowanie przez klienta**
   - `REQUIRES_ACCEPTANCE` → zawsze wolno
   - `CONFIRMED` → tylko z dodatkiem **Ubezpieczenie od rezygnacji**

4. **Miejsca** — maleją przy rezerwacji, wracają przy anulowaniu; przy edycji limitu nie wolno zejść poniżej zajętych miejsc

5. **Dodatki** — tylko kody z `allowedAddonCodes` danej wycieczki; `GUIDE` / `INSURANCE` mają specjalną logikę (`AddonCode`)

---

## Endpointy API

| Metoda | Endpoint | Opis |
|--------|----------|------|
| `GET` | `/api/tours` | lista wycieczek (`TourResponse`) |
| `POST` | `/api/tours` | dodanie (`TourWriteRequest`) |
| `PUT` | `/api/tours/{id}` | edycja (`TourWriteRequest` + `reason`) |
| `DELETE` | `/api/tours/{id}` | usunięcie / odwołanie |
| `GET` | `/api/addons` | lista dodatków |
| `POST` | `/api/addons` | nowy dodatek (`AddonWriteRequest`) |
| `GET` | `/api/reservations` | lista rezerwacji |
| `POST` | `/api/reservations` | nowa rezerwacja (`ReservationRequest`) |
| `POST` | `/api/reservations/{id}/accept` | akceptacja zmian |
| `POST` | `/api/reservations/{id}/cancel` | anulowanie przez klienta |

---

## Enumy (zamiast porównań String)

- `TourStatus`: `ACTIVE`, `MODIFIED`, `CANCELLED`
- `ReservationStatus`: `CONFIRMED`, `REQUIRES_ACCEPTANCE`, `CANCELLED_BY_ADMIN`, `CANCELLED_BY_USER`
- `AddonCode`: `GUIDE`, `AUDIOGUIDE`, `INSURANCE`, `VIP_PASS` (+ własne kody jako String)

Walidacja godzin: `Tour.calculateDuration()` zwraca **boolean** (bez sterowania logiką tekstem `"Niepoprawny czas"`).

---

## Testy

| Klasa | Co sprawdza |
|--------|-------------|
| `TourServiceTest` | dodawanie, ID po walidacji, null-safe update, DTO |
| `AddonServiceTest` | normalizacja kodu, duplikaty |
| `ReservationServiceTest` | miejsca, dodatki, ubezpieczenie przy anulowaniu |
| `TourApiValidationIT` | `@Valid` (400) oraz ignorowanie pól wewnętrznych z JSON |

Profil `test` wyłącza `SampleDataLoader` (`@Profile("!test")`).

---

## Struktura projektu

```
src/main/java/pl/wawel/wycieczki/
  WawelApplication.java
  config/SampleDataLoader.java
  controller/
    TourController.java
    AddonController.java
    ReservationController.java
    GlobalExceptionHandler.java
  service/
    TourService.java
    AddonService.java
    ReservationService.java
  store/InMemoryDataStore.java
  dto/
    TourWriteRequest.java, TourResponse.java
    AddonWriteRequest.java, AddonResponse.java
    ReservationRequest.java, ReservationResponse.java
    MessageResponse.java
  exception/
    BusinessException.java
    NotFoundException.java
  model/
    Tour.java, TourAddon.java, Reservation.java
    TourStatus.java, ReservationStatus.java, AddonCode.java
src/main/resources/static/
  index.html, app.js, style.css
src/test/java/...
docs/mapa-modeli.html
pom.xml
README.md
```
