// Prosty skrypt komunikujacy strone HTML z backendem w Javie (Spring Boot)

let toursData = [];
let addonsData = [];
let reservationsData = [];

// Po zaladowaniu strony pobieramy dane z backendu
window.onload = function () {
    loadAllData();
};

// Pobranie wycieczek, dodatkow i rezerwacji z REST API
async function loadAllData() {
    const toursRes = await fetch('/api/tours');
    toursData = await toursRes.json();

    const addonsRes = await fetch('/api/addons');
    addonsData = await addonsRes.json();

    const resRes = await fetch('/api/reservations');
    reservationsData = await resRes.json();

    renderTours();
    renderUserReservations();
    renderAdminSection();
}

// Przelaczanie widoku: Uzytkownik (USER) <-> Administrator (ADMIN)
function switchRole(role) {
    const userView = document.getElementById('user-view');
    const adminView = document.getElementById('admin-view');
    const btnUser = document.getElementById('btn-role-user');
    const btnAdmin = document.getElementById('btn-role-admin');

    if (role === 'USER') {
        userView.classList.remove('hidden');
        adminView.classList.add('hidden');
        btnUser.classList.add('active');
        btnAdmin.classList.remove('active');
    } else {
        userView.classList.add('hidden');
        adminView.classList.remove('hidden');
        btnUser.classList.remove('active');
        btnAdmin.classList.add('active');
    }
}

// Wyswietlanie komunikatu na gorze strony
function showMessage(text) {
    const box = document.getElementById('alert-box');
    box.innerText = text;
    box.classList.remove('hidden');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

// =========================================================================
// WIDOK UZYTKOWNIKA: KATALOG WYCIECZEK I REZERWACJA
// =========================================================================

function renderTours() {
    const container = document.getElementById('tours-list');
    container.innerHTML = '';

    // Sprawdzamy zaznaczony filtr przewodnika
    const filterValue = document.querySelector('input[name="guideFilter"]:checked').value;

    for (let i = 0; i < toursData.length; i++) {
        const tour = toursData[i];

        if (filterValue === 'WITH_GUIDE' && !tour.guideAvailable) continue;
        if (filterValue === 'WITHOUT_GUIDE' && tour.guideAvailable) continue;

        let statusBadge = '<span class="badge badge-active">Aktywna</span>';
        if (tour.status === 'MODIFIED') {
            statusBadge = '<span class="badge badge-modified">Zmienione warunki</span>';
        } else if (tour.status === 'CANCELLED') {
            statusBadge = '<span class="badge badge-cancelled">Odwołana (np. remont)</span>';
        }

        let guideBadge = tour.guideAvailable
            ? '<span class="badge badge-guide">🗣️ Możliwy przewodnik</span>'
            : '<span class="badge badge-noguide">🚶 Zwiedzanie bez przewodnika</span>';

        let adminNoticeHtml = '';
        if (tour.adminMessage && tour.adminMessage !== '') {
            adminNoticeHtml = '<p style="color:#b02a37; font-weight:bold; margin-top:6px;">⚠️ ' + tour.adminMessage + '</p>';
        }

        let actionBtnHtml = '';
        if (tour.status !== 'CANCELLED' && tour.availableSpots > 0) {
            actionBtnHtml = '<button class="btn btn-primary" style="margin-top:12px;" onclick="openBookingPanel(' + tour.id + ')">Wybierz opcje i zarezerwuj</button>';
        } else {
            actionBtnHtml = '<button class="btn btn-secondary" style="margin-top:12px;" disabled>Niedostępna</button>';
        }

        const card = document.createElement('div');
        card.className = 'tour-card ' + (tour.status === 'CANCELLED' ? 'cancelled' : '');
        card.innerHTML =
            '<div>' +
                statusBadge + guideBadge +
                '<h3>' + tour.title + '</h3>' +
                '<div class="tour-meta">📍 ' + tour.location + '</div>' +
                '<div class="tour-meta">📅 Data: <strong>' + tour.date + '</strong> | ⏰ Godziny: <strong>' + tour.startTime + ' – ' + tour.endTime + '</strong> (' + tour.durationText + ')</div>' +
                '<div class="tour-meta">👥 Wolne miejsca: <strong>' + tour.availableSpots + ' / ' + tour.maxSpots + '</strong></div>' +
                '<p style="margin-top:8px; font-size:14px;">' + tour.description + '</p>' +
                '<p class="muted" style="margin-top:6px;"><strong>Co zawiera:</strong> ' + tour.whatIsIncluded + '</p>' +
                adminNoticeHtml +
            '</div>' +
            actionBtnHtml;

        container.appendChild(card);
    }
}

// Otwarcie formularza rezerwacji z suwakami dla wybranej wycieczki
function openBookingPanel(tourId) {
    let selectedTour = null;
    for (let i = 0; i < toursData.length; i++) {
        if (toursData[i].id === tourId) {
            selectedTour = toursData[i];
            break;
        }
    }
    if (!selectedTour) return;

    document.getElementById('booking-tour-id').value = selectedTour.id;
    document.getElementById('booking-tour-title').innerText = 'Rezerwacja: ' + selectedTour.title;
    document.getElementById('booking-tour-info').innerText =
        'Termin: ' + selectedTour.date + ' (' + selectedTour.startTime + ' - ' + selectedTour.endTime + ', czas trwania: ' + selectedTour.durationText + ')';

    const addonsListDiv = document.getElementById('booking-addons-list');
    addonsListDiv.innerHTML = '';

    // Wyswietlamy suwaki dla wszystkich opcji dozwolonych w tej wycieczce
    for (let i = 0; i < addonsData.length; i++) {
        const addon = addonsData[i];

        if (selectedTour.allowedAddonCodes.includes(addon.code)) {
            const label = document.createElement('label');
            label.className = 'addon-item';
            label.innerHTML =
                '<input type="checkbox" name="bookingAddon" value="' + addon.code + '">' +
                '<div>' +
                    '<strong>' + addon.name + '</strong>' +
                    '<div class="muted">' + addon.description + '</div>' +
                '</div>';
            addonsListDiv.appendChild(label);
        }
    }

    const panel = document.getElementById('booking-panel');
    panel.classList.remove('hidden');
    panel.scrollIntoView({ behavior: 'smooth' });
}

function closeBookingPanel() {
    document.getElementById('booking-panel').classList.add('hidden');
}

// Wyslanie rezerwacji do backendu
async function submitReservation() {
    const tourId = parseInt(document.getElementById('booking-tour-id').value);
    const customerName = document.getElementById('booking-customer-name').value;
    const participants = parseInt(document.getElementById('booking-participants').value);

    const checkboxes = document.querySelectorAll('input[name="bookingAddon"]:checked');
    const selectedAddonCodes = [];
    for (let i = 0; i < checkboxes.length; i++) {
        selectedAddonCodes.push(checkboxes[i].value);
    }

    const response = await fetch('/api/reservations', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            tourId: tourId,
            customerName: customerName,
            participants: participants,
            selectedAddonCodes: selectedAddonCodes
        })
    });

    const data = await response.json();
    if (data.message === 'OK') {
        showMessage('Pomyślnie zarezerwowano wycieczkę!');
        closeBookingPanel();
        document.getElementById('booking-customer-name').value = '';
        loadAllData();
    } else {
        showMessage(data.message);
    }
}

// Wyswietlanie listy rezerwacji po stronie Klienta
function renderUserReservations() {
    const container = document.getElementById('user-reservations-list');
    container.innerHTML = '';

    if (reservationsData.length === 0) {
        container.innerHTML = '<p class="muted">Brak złożonych rezerwacji.</p>';
        return;
    }

    for (let i = 0; i < reservationsData.length; i++) {
        const res = reservationsData[i];

        let itemClass = 'reservation-item';
        if (res.status === 'REQUIRES_ACCEPTANCE') itemClass += ' warn';
        if (res.status === 'CANCELLED_BY_ADMIN' || res.status === 'CANCELLED_BY_USER') itemClass += ' cancelled';

        const addonsText = res.selectedAddons.length > 0 ? res.selectedAddons.join(', ') : 'Brak dodatków (wariant podstawowy)';

        // Przyciski zaleznie od statusu rezerwacji
        let actionsHtml = '';
        if (res.status === 'REQUIRES_ACCEPTANCE') {
            actionsHtml =
                '<div class="form-actions">' +
                    '<button class="btn btn-success" onclick="acceptChanges(' + res.id + ')">Akceptuję nowe warunki</button>' +
                    '<button class="btn btn-danger" onclick="cancelReservation(' + res.id + ')">Odrzucam zmiany i rezygnuję</button>' +
                '</div>';
        } else if (res.status === 'CONFIRMED') {
            actionsHtml =
                '<div class="form-actions">' +
                    '<button class="btn btn-danger" onclick="cancelReservation(' + res.id + ')">Anuluj rezerwację (wymaga Ubezpieczenia)</button>' +
                '</div>';
        }

        const div = document.createElement('div');
        div.className = itemClass;
        div.innerHTML =
            '<strong>Rezerwacja #' + res.id + ' – ' + res.tourTitle + '</strong>' +
            '<div class="tour-meta">Klient: <strong>' + res.customerName + '</strong> | Liczba osób: <strong>' + res.participants + '</strong></div>' +
            '<div class="tour-meta">Zapamiętany termin z dnia rezerwacji: ' + res.originalDateAndTime + '</div>' +
            '<div class="tour-meta">Wybrane opcje dodatkowe: <strong>' + addonsText + '</strong></div>' +
            '<div style="margin-top:6px;"><strong>Status:</strong> ' + res.statusNote + '</div>' +
            actionsHtml;

        container.appendChild(div);
    }
}

async function acceptChanges(reservationId) {
    const response = await fetch('/api/reservations/' + reservationId + '/accept', { method: 'POST' });
    const data = await response.json();
    showMessage(data.message === 'OK' ? 'Zaakceptowano nowe warunki wycieczki!' : data.message);
    loadAllData();
}

async function cancelReservation(reservationId) {
    const response = await fetch('/api/reservations/' + reservationId + '/cancel', { method: 'POST' });
    const data = await response.json();
    showMessage(data.message === 'OK' ? 'Rezerwacja została anulowana.' : data.message);
    loadAllData();
}

// =========================================================================
// WIDOK ADMINISTRATORA: ZARZADZANIE WYCIECZKAMI I ROZBUDOWA OPCJI
// =========================================================================

function renderAdminSection() {
    // 1. Checkboxy z dostepnymi dodatkami w formularzu wycieczki
    const checkboxesDiv = document.getElementById('admin-addons-checkboxes');
    checkboxesDiv.innerHTML = '';

    const addonsListUl = document.getElementById('admin-existing-addons');
    addonsListUl.innerHTML = '';

    for (let i = 0; i < addonsData.length; i++) {
        const addon = addonsData[i];

        checkboxesDiv.innerHTML +=
            '<label class="switch-row">' +
                '<input type="checkbox" name="adminTourAddon" value="' + addon.code + '" checked> ' +
                addon.name + ' (' + addon.code + ')' +
            '</label>';

        addonsListUl.innerHTML +=
            '<li><strong>' + addon.name + '</strong> [' + addon.code + '] – ' + addon.description + '</li>';
    }

    // 2. Lista wycieczek dla Administratora (z przyciskami Edytuj / Odwolaj z powodu remontu)
    const tableDiv = document.getElementById('admin-tours-table');
    tableDiv.innerHTML = '';

    for (let i = 0; i < toursData.length; i++) {
        const t = toursData[i];
        const row = document.createElement('div');
        row.className = 'reservation-item';
        row.innerHTML =
            '<strong>#' + t.id + ' ' + t.title + '</strong> (' + t.status + ')' +
            '<div class="tour-meta">Termin: ' + t.date + ' | Godziny: ' + t.startTime + ' - ' + t.endTime + ' (' + t.durationText + ') | Wolne miejsca: ' + t.availableSpots + '/' + t.maxSpots + '</div>' +
            '<div class="form-actions">' +
                '<button class="btn btn-secondary" onclick="fillAdminFormForEdit(' + t.id + ')">✏️ Edytuj (np. zmiana godzin / częściowy remont)</button>' +
                '<button class="btn btn-danger" onclick="cancelOrDeleteTourByAdmin(' + t.id + ')">🚫 Usuń / Odwołaj wycieczkę (np. remont)</button>' +
            '</div>';
        tableDiv.appendChild(row);
    }

    // 3. Podglad wszystkich rezerwacji dla Admina
    const adminResDiv = document.getElementById('admin-reservations-list');
    adminResDiv.innerHTML = '';
    for (let i = 0; i < reservationsData.length; i++) {
        const r = reservationsData[i];
        adminResDiv.innerHTML +=
            '<div class="tour-meta" style="padding:6px 0; border-bottom:1px solid #eee;">' +
                '<strong>#' + r.id + '</strong> | Klient: <strong>' + r.customerName + '</strong> | Wycieczka: ' + r.tourTitle +
                ' | Osób: ' + r.participants + ' | Status: <strong>' + r.status + '</strong> (' + r.statusNote + ')' +
            '</div>';
    }
}

// Wypelnienie formularza Admina danymi edytowanej wycieczki
function fillAdminFormForEdit(tourId) {
    let tour = null;
    for (let i = 0; i < toursData.length; i++) {
        if (toursData[i].id === tourId) {
            tour = toursData[i];
            break;
        }
    }
    if (!tour) return;

    document.getElementById('admin-form-title').innerText = 'Edycja wycieczki #' + tour.id + ': ' + tour.title;
    document.getElementById('admin-tour-id').value = tour.id;
    document.getElementById('admin-title').value = tour.title;
    document.getElementById('admin-location').value = tour.location;
    document.getElementById('admin-description').value = tour.description;
    document.getElementById('admin-included').value = tour.whatIsIncluded;
    document.getElementById('admin-date').value = tour.date;
    document.getElementById('admin-start').value = tour.startTime;
    document.getElementById('admin-end').value = tour.endTime;
    document.getElementById('admin-spots').value = tour.maxSpots;
    document.getElementById('admin-guide-available').checked = tour.guideAvailable;

    // Ustawienie checkboxow dodatkow
    const checkboxes = document.querySelectorAll('input[name="adminTourAddon"]');
    for (let i = 0; i < checkboxes.length; i++) {
        checkboxes[i].checked = tour.allowedAddonCodes.includes(checkboxes[i].value);
    }

    document.getElementById('admin-reason-box').classList.remove('hidden');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetAdminForm() {
    document.getElementById('admin-form-title').innerText = 'Dodaj nową wycieczkę';
    document.getElementById('admin-tour-id').value = '';
    document.getElementById('admin-title').value = '';
    document.getElementById('admin-description').value = '';
    document.getElementById('admin-included').value = '';
    document.getElementById('admin-edit-reason').value = '';
    document.getElementById('admin-reason-box').classList.add('hidden');
}

// Zapisanie nowej lub edytowanej wycieczki przez Admina
async function saveTourFromAdmin() {
    const idValue = document.getElementById('admin-tour-id').value;
    const checkboxes = document.querySelectorAll('input[name="adminTourAddon"]:checked');
    const allowedCodes = [];
    for (let i = 0; i < checkboxes.length; i++) {
        allowedCodes.push(checkboxes[i].value);
    }

    const tourPayload = {
        title: document.getElementById('admin-title').value,
        location: document.getElementById('admin-location').value,
        description: document.getElementById('admin-description').value,
        whatIsIncluded: document.getElementById('admin-included').value,
        date: document.getElementById('admin-date').value,
        startTime: document.getElementById('admin-start').value,
        endTime: document.getElementById('admin-end').value,
        maxSpots: parseInt(document.getElementById('admin-spots').value),
        guideAvailable: document.getElementById('admin-guide-available').checked,
        allowedAddonCodes: allowedCodes
    };

    let url = '/api/tours';
    let method = 'POST';

    if (idValue !== '') {
        const reason = encodeURIComponent(document.getElementById('admin-edit-reason').value);
        url = '/api/tours/' + idValue + '?reason=' + reason;
        method = 'PUT';
    }

    const response = await fetch(url, {
        method: method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(tourPayload)
    });

    const data = await response.json();
    if (data.message === 'OK') {
        showMessage(idValue === '' ? 'Dodano nową wycieczkę!' : 'Zaktualizowano wycieczkę (klienci z aktywną rezerwacją otrzymali prośbę o akceptację zmian).');
        resetAdminForm();
        loadAllData();
    } else {
        showMessage(data.message);
    }
}

// Usuniecie lub odwolanie wycieczki (np. z powodu remontu)
async function cancelOrDeleteTourByAdmin(tourId) {
    const reason = prompt('Podaj powód odwołania / usunięcia wycieczki (np. Nagły remont Komnat Królewskich):', 'Nagły remont Komnat Królewskich');
    if (reason === null) return;

    const response = await fetch('/api/tours/' + tourId + '?reason=' + encodeURIComponent(reason), {
        method: 'DELETE'
    });

    const data = await response.json();
    showMessage(data.message);
    loadAllData();
}

// Dodanie nowej opcji / dodatku przez Admina (pokaz latwej rozbudowy)
async function addNewAddon() {
    const code = document.getElementById('addon-code').value;
    const name = document.getElementById('addon-name').value;
    const description = document.getElementById('addon-desc').value;

    const response = await fetch('/api/addons', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ code: code, name: name, description: description })
    });

    const data = await response.json();
    if (data.message === 'OK') {
        showMessage('Dodano nową opcję dodatkową do systemu! Możesz ją teraz przypisać do wycieczek.');
        document.getElementById('addon-code').value = '';
        document.getElementById('addon-name').value = '';
        document.getElementById('addon-desc').value = '';
        loadAllData();
    } else {
        showMessage(data.message);
    }
}
