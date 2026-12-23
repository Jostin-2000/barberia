// =============================================================
// AGENDA: lógica de agenda.html
// Muestra los turnos de un día agrupados por barbero y permite
// marcarlos como completados, no asistió o cancelados.
// =============================================================

const campoFecha = document.getElementById('fecha');
const tablero = document.getElementById('tablero');
let barberos = []; // se cargan una sola vez

async function iniciar() {
    campoFecha.value = hoyISO();
    try {
        barberos = await api('/api/barberos?todos=true'); // incluye inactivos (pueden tener turnos viejos)
    } catch (error) {
        avisar(error.message, true);
    }
    cargarAgenda();
    // Se actualiza sola cada 60 segundos por si entran reservas nuevas
    setInterval(cargarAgenda, 60000);
}

async function cargarAgenda() {
    const fecha = campoFecha.value;
    if (!fecha) return;
    document.getElementById('textoFecha').textContent = fechaLarga(fecha);
    try {
        const agenda = await api(`/api/turnos/agenda?fecha=${fecha}`); // TurnoController.agenda
        document.getElementById('numReservados').textContent = agenda.reservados;
        document.getElementById('numCompletados').textContent = agenda.completados;
        document.getElementById('numCancelados').textContent = agenda.cancelados;
        document.getElementById('ingresos').textContent = dinero(agenda.ingresos);
        dibujarTablero(agenda.turnos);
    } catch (error) {
        avisar(error.message, true);
    }
}

/** Crea una columna por barbero con sus turnos dentro. */
function dibujarTablero(turnos) {
    tablero.replaceChildren();
    // Barberos activos, más los inactivos que tengan turnos ese día
    const visibles = barberos.filter(b => b.activo || turnos.some(t => t.barberoId === b.id));

    if (visibles.length === 0) {
        tablero.append(crear('p', 'No hay barberos registrados.', 'vacio'));
        return;
    }

    for (const barbero of visibles) {
        const suyos = turnos.filter(t => t.barberoId === barbero.id);
        const columna = crear('div', '', 'columna');

        const cabecera = crear('div', '', 'columna-cabecera');
        const texto = crear('div');
        texto.append(crear('strong', barbero.nombre),
            crear('small', `${horaCorta(barbero.horaInicio)} – ${horaCorta(barbero.horaFin)} · ${suyos.length} turno(s)`));
        cabecera.append(crear('span', iniciales(barbero.nombre), 'avatar'), texto);
        columna.append(cabecera);

        if (suyos.length === 0) {
            columna.append(crear('p', 'Sin turnos este día', 'vacio'));
        }
        for (const turno of suyos) {
            columna.append(crearTarjetaTurno(turno));
        }
        tablero.append(columna);
    }
}

/** Tarjeta de un turno. La clase con el estado (p. ej. "COMPLETADO") cambia el color del borde. */
function crearTarjetaTurno(turno) {
    const tarjeta = crear('article', '', `turno ${turno.estado}`);

    const cabecera = crear('div', '', 'turno-cabecera');
    cabecera.append(
        crear('span', `${horaCorta(turno.horaInicio)} – ${horaCorta(turno.horaFin)}`, 'turno-hora'),
        crearEstado(turno.estado));

    tarjeta.append(cabecera,
        crear('p', `${turno.cliente} · ${turno.telefono}`),
        crear('p', `${turno.servicio} · ${dinero(turno.precio)}`, 'suave'));

    if (turno.nota) {
        tarjeta.append(crear('p', turno.nota, 'nota'));
    }

    // Solo un turno RESERVADO tiene botones (igual que EstadoTurno.puedeCambiarA en Java)
    if (turno.estado === 'RESERVADO') {
        const acciones = crear('div', '', 'turno-acciones');
        acciones.append(
            crearBoton('✓ Completado', () => cambiarEstado(turno, 'COMPLETADO'), 'exito pequeno'),
            crearBoton('No asistió', () => cambiarEstado(turno, 'NO_ASISTIO'), 'secundario pequeno'),
            crearBoton('Cancelar', () => cambiarEstado(turno, 'CANCELADO'), 'peligro pequeno'));
        tarjeta.append(acciones);
    }
    return tarjeta;
}

async function cambiarEstado(turno, nuevo) {
    try {
        await api(`/api/turnos/${turno.id}/estado?nuevo=${nuevo}`, { method: 'PATCH' });
        avisar(`Turno de ${turno.cliente}: ${ESTADOS[nuevo]}`);
        cargarAgenda();
    } catch (error) {
        avisar(error.message, true);
    }
}

// ---------- Cambiar de día ----------
function moverDia(cantidad) {
    campoFecha.value = sumarDias(campoFecha.value || hoyISO(), cantidad);
    cargarAgenda();
}

campoFecha.addEventListener('change', cargarAgenda);
document.getElementById('btnAnterior').addEventListener('click', () => moverDia(-1));
document.getElementById('btnSiguiente').addEventListener('click', () => moverDia(1));
document.getElementById('btnHoy').addEventListener('click', () => {
    campoFecha.value = hoyISO();
    cargarAgenda();
});

iniciar();
