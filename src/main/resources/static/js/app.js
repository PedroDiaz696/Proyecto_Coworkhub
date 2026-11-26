const $ = selector => document.querySelector(selector);
let user = null;
let selection = null; //sala y horario elegidos para reservar

const STATUS = {PENDING: 'Pendiente', CONFIRMED: 'Confirmada', COMPLETED: 'Completada', CANCELLED: 'Cancelada'};
const money = value => '$ ' + Number(value).toLocaleString('es-CO');
const dateTime = value => value.replace('T', ' ').slice(0, 16);
const isStaff = () => user.rol !== 'MEMBER';

function showMessage(text, type = 'ok') {
    const box = $('#message');
    box.textContent = text;
    box.className = type;
    box.hidden = false;
}

//ejecuta una accion y muestra el error si falla
async function run(action) {
    $('#message').hidden = true;
    try {
        await action();
    } catch (error) {
        if (error.status === 401 && user) {
            logout();
        }
        showMessage(error.message, 'error');
    }
}

function onSubmit(formId, handler) {
    $(formId).addEventListener('submit', event => {
        event.preventDefault(); //evita que la pagina se recargue
        const data = Object.fromEntries(new FormData(event.target));
        run(() => handler(data, event.target));
    });
}

function button(label, action, secondary) {
    const element = document.createElement('button');
    element.type = 'button';
    element.textContent = label;
    if (secondary) element.className = 'secondary';
    element.addEventListener('click', () => run(action));
    return element;
}

//arma las tablas con textContent, asi ningun dato se interpreta como HTML
function renderTable(container, headers, rows) {
    container.replaceChildren();
    if (rows.length === 0) {
        container.textContent = 'No hay resultados.';
        return;
    }
    const table = document.createElement('table');
    const head = table.createTHead().insertRow();
    headers.forEach(text => head.appendChild(document.createElement('th')).textContent = text);
    const body = table.createTBody();
    rows.forEach(cells => {
        const row = body.insertRow();
        cells.forEach(cell => {
            const td = row.insertCell();
            if (Array.isArray(cell)) td.append(...cell);
            else td.textContent = cell;
        });
    });
    const wrapper = document.createElement('div');
    wrapper.className = 'table-wrapper';
    wrapper.appendChild(table);
    container.appendChild(wrapper);
}

function fillSelect(select, items, label) {
    select.replaceChildren(...items.map(item => new Option(label(item), item.id)));
}

// ---------- sesion ----------

onSubmit('#login-form', async (data, form) => {
    const result = await api.post('/auth/login', data);
    api.setToken(result.token);
    form.reset();
    await start();
});

function logout() {
    api.setToken(null);
    user = null;
    location.reload();
}

$('#logout').addEventListener('click', logout);

async function start() {
    user = await api.get('/auth/perfil');
    $('#login-view').hidden = true;
    $('#app-view').hidden = false;
    $('#session').hidden = false;
    $('#who').textContent = user.usuario + ' (' + user.rol + ') ';
    //oculta lo que es solo para ADMIN y RECEPTIONIST
    document.querySelectorAll('.staff').forEach(e => e.hidden = !isStaff());

    const today = new Date().toLocaleDateString('en-CA'); //formato yyyy-MM-dd
    $('#search-form [name=fecha]').value = today;
    $('#consumption-form [name=mes]').value = today.slice(0, 7);

    const [locations, services] = await Promise.all([api.get('/api/sedes'), api.get('/api/servicios-adicionales')]);
    fillSelect($('#search-form [name=sedeId]'), locations, l => l.nombre + ' - ' + l.ciudad);
    renderServices(services);

    if (isStaff()) {
        await loadMemberOptions();
        fillSelect($('#member-form [name=planId]'), await api.get('/api/planes'), p => p.nombre);
    }
    openTab('rooms');
}

async function loadMemberOptions() {
    const members = await api.get('/api/miembros');
    ['#booking-form', '#consumption-form'].forEach(form =>
        fillSelect($(form + ' [name=miembroId]'), members, m => m.nombreCompleto));
}

// ---------- pestañas ----------

function openTab(name) {
    document.querySelectorAll('.tab').forEach(tab => tab.hidden = tab.id !== name);
    document.querySelectorAll('#tabs button').forEach(b => b.classList.toggle('active', b.dataset.tab === name));
    if (name === 'bookings') run(loadBookings);
    if (name === 'members') run(loadMembers);
}

document.querySelectorAll('#tabs button').forEach(b => b.addEventListener('click', () => {
    $('#message').hidden = true;
    openTab(b.dataset.tab);
}));

// ---------- disponibilidad y reserva ----------

function renderServices(services) {
    services.forEach(service => {
        const label = document.createElement('label');
        label.textContent = service.nombre + ' ' + money(service.precioUnitario);
        const input = document.createElement('input');
        input.type = 'number';
        input.min = '0';
        input.value = '0';
        input.dataset.service = service.id;
        label.appendChild(input);
        $('#services').appendChild(label);
    });
}

async function searchRooms() {
    const data = Object.fromEntries(new FormData($('#search-form')));
    const query = new URLSearchParams(Object.entries(data).filter(([, value]) => value !== ''));
    const rooms = await api.get('/api/disponibilidad?' + query);
    $('#booking-card').hidden = true;
    renderTable($('#results'), ['Sala', 'Capacidad', 'Tarifa por hora', 'Equipamiento', ''], rooms.map(room => [
        room.nombre, room.capacidad, money(room.tarifaPorHora),
        room.equipamiento.map(e => e.nombre).join(', '),
        [button('Reservar', () => {
            selection = {salaId: room.id, inicio: data.fecha + 'T' + data.horaInicio,
                fin: data.fecha + 'T' + data.horaFin};
            $('#booking-title').textContent = 'Reservar ' + room.nombre + ' el ' + data.fecha
                + ' de ' + data.horaInicio + ' a ' + data.horaFin;
            $('#booking-card').hidden = false;
        })]
    ]));
}

onSubmit('#search-form', searchRooms);

onSubmit('#booking-form', async data => {
    const servicios = [...document.querySelectorAll('[data-service]')]
        .filter(input => Number(input.value) > 0)
        .map(input => ({servicioId: Number(input.dataset.service), cantidad: Number(input.value)}));
    const booking = await api.post('/api/reservas', {
        ...selection,
        miembroId: isStaff() ? Number(data.miembroId) : user.miembroId,
        asistentes: Number(data.asistentes),
        servicios
    });
    await searchRooms();
    showMessage('Reserva creada. Costo total: ' + money(booking.costoTotal));
});

// ---------- reservas ----------

async function loadBookings() {
    const query = isStaff()
        ? 'estado=' + $('#filter-form [name=estado]').value
        : 'miembroId=' + user.miembroId;
    const bookings = await api.get('/api/reservas?' + query);

    const action = (booking, name, label, secondary) => button(label, async () => {
        const result = await api.post('/api/reservas/' + booking.id + '/' + name);
        await loadBookings();
        showMessage(name === 'cancelar'
            ? 'Reserva cancelada. Cargo: ' + money(result.cargoCancelacion)
            : 'Reserva actualizada.');
    }, secondary);

    renderTable($('#booking-list'), ['#', 'Sala', 'Miembro', 'Inicio', 'Fin', 'Estado', 'Total', ''],
        bookings.map(b => {
            const buttons = [];
            if (isStaff() && b.estado === 'PENDING') buttons.push(action(b, 'confirmar', 'Confirmar'));
            if (isStaff() && b.estado === 'CONFIRMED') buttons.push(action(b, 'completar', 'Completar'));
            if (b.estado === 'PENDING' || b.estado === 'CONFIRMED') {
                buttons.push(action(b, 'cancelar', 'Cancelar', true));
            }
            return [b.id, b.sala, b.miembro, dateTime(b.inicio), dateTime(b.fin), STATUS[b.estado],
                money(b.costoTotal), buttons];
        }));
}

onSubmit('#filter-form', loadBookings);

// ---------- consumo ----------

onSubmit('#consumption-form', async data => {
    const id = isStaff() ? data.miembroId : user.miembroId;
    const c = await api.get('/api/miembros/' + id + '/consumo?mes=' + data.mes);
    renderTable($('#consumption-result'), ['Mes', 'Incluidas', 'Usadas', 'Restantes', 'Excedentes'],
        [[c.mes, c.horasIncluidas, c.horasUsadas, c.horasRestantes, c.horasExcedentes]]);
});

// ---------- miembros ----------

async function loadMembers() {
    const members = await api.get('/api/miembros');
    renderTable($('#member-list'), ['Documento', 'Nombre', 'Email', 'Plan', 'Estado', ''], members.map(m => {
        const suspended = m.estado === 'SUSPENDED';
        return [m.documento, m.nombreCompleto, m.email, m.plan, suspended ? 'Suspendido' : 'Activo',
            [button(suspended ? 'Activar' : 'Suspender', async () => {
                await api.patch('/api/miembros/' + m.id + (suspended ? '/activar' : '/suspender'));
                await loadMembers();
            }, !suspended)]];
    }));
}

onSubmit('#member-form', async (data, form) => {
    await api.post('/api/miembros', {...data, planId: Number(data.planId)});
    form.reset();
    await loadMembers();
    await loadMemberOptions();
    showMessage('Miembro registrado.');
});

//si ya habia un token en la pestaña, entra directo
if (api.token) {
    run(start);
}
