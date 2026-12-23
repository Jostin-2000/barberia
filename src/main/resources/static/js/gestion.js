// =============================================================
// GESTIÓN: lógica de gestion.html
// Las dos tablas (barberos y servicios) funcionan igual:
// listar -> abrir ventana (nuevo o editar) -> guardar -> activar/desactivar
// =============================================================

const ventanaBarbero = document.getElementById('ventanaBarbero');
const formBarbero = document.getElementById('formBarbero');
const ventanaServicio = document.getElementById('ventanaServicio');
const formServicio = document.getElementById('formServicio');

// id de lo que se está editando. null = se está creando uno nuevo
let barberoEditando = null;
let servicioEditando = null;

// =================== BARBEROS ===================
async function cargarBarberos() {
    try {
        const barberos = await api('/api/barberos?todos=true');
        const tabla = document.getElementById('tablaBarberos');
        tabla.replaceChildren();
        for (const b of barberos) {
            const fila = crear('tr', '', b.activo ? '' : 'inactivo');

            const celdaNombre = crear('td');
            celdaNombre.append(crear('strong', b.nombre), crear('small', b.especialidad ?? ''));

            const celdaEstado = crear('td');
            celdaEstado.append(crear('span', b.activo ? 'Activo' : 'Inactivo', `etiqueta ${b.activo ? 'activo' : 'inactivo'}`));

            const celdaAcciones = crear('td');
            const acciones = crear('div', '', 'acciones');
            acciones.append(
                crearBoton('Editar', () => abrirBarbero(b), 'secundario pequeno'),
                crearBoton(b.activo ? 'Desactivar' : 'Activar',
                    () => activarBarbero(b), b.activo ? 'peligro pequeno' : 'exito pequeno'));
            celdaAcciones.append(acciones);

            fila.append(celdaNombre,
                crear('td', `${horaCorta(b.horaInicio)} – ${horaCorta(b.horaFin)}`),
                celdaEstado, celdaAcciones);
            tabla.append(fila);
        }
    } catch (error) {
        avisar(error.message, true);
    }
}

/** Abre la ventana. Sin barbero = nuevo; con barbero = editar (llena los campos). */
function abrirBarbero(barbero = null) {
    barberoEditando = barbero ? barbero.id : null;
    formBarbero.reset();
    mostrarError(formBarbero, '');
    document.getElementById('tituloBarbero').textContent = barbero ? 'Editar barbero' : 'Nuevo barbero';
    if (barbero) {
        // input type="time" espera "09:00", por eso recortamos los segundos
        llenarFormulario(formBarbero, {
            ...barbero,
            horaInicio: horaCorta(barbero.horaInicio),
            horaFin: horaCorta(barbero.horaFin)
        });
    }
    ventanaBarbero.showModal();
}

formBarbero.addEventListener('submit', async evento => {
    evento.preventDefault();
    if (!formBarbero.checkValidity()) {
        formBarbero.reportValidity();
        return;
    }
    // Nuevo -> POST /api/barberos ; Editar -> PUT /api/barberos/{id}
    const url = barberoEditando ? `/api/barberos/${barberoEditando}` : '/api/barberos';
    const metodo = barberoEditando ? 'PUT' : 'POST';
    try {
        await api(url, { method: metodo, body: JSON.stringify(leerFormulario(formBarbero)) });
        ventanaBarbero.close();
        avisar(barberoEditando ? 'Barbero actualizado' : 'Barbero creado');
        cargarBarberos();
    } catch (error) {
        mostrarError(formBarbero, error.message); // el error se ve dentro de la ventana
    }
});

async function activarBarbero(barbero) {
    try {
        await api(`/api/barberos/${barbero.id}/activo?valor=${!barbero.activo}`, { method: 'PATCH' });
        avisar(`${barbero.nombre} ${barbero.activo ? 'ya no aparece en las reservas' : 'vuelve a atender'}`);
        cargarBarberos();
    } catch (error) {
        avisar(error.message, true);
    }
}

// =================== SERVICIOS ===================
async function cargarServicios() {
    try {
        const servicios = await api('/api/servicios?todos=true');
        const tabla = document.getElementById('tablaServicios');
        tabla.replaceChildren();
        for (const s of servicios) {
            const fila = crear('tr', '', s.activo ? '' : 'inactivo');

            const celdaNombre = crear('td');
            celdaNombre.append(crear('strong', s.nombre),
                crear('small', s.activo ? (s.descripcion ?? '') : 'Inactivo'));

            const celdaAcciones = crear('td');
            const acciones = crear('div', '', 'acciones');
            acciones.append(
                crearBoton('Editar', () => abrirServicio(s), 'secundario pequeno'),
                crearBoton(s.activo ? 'Desactivar' : 'Activar',
                    () => activarServicio(s), s.activo ? 'peligro pequeno' : 'exito pequeno'));
            celdaAcciones.append(acciones);

            fila.append(celdaNombre, crear('td', `${s.duracionMinutos} min`),
                crear('td', dinero(s.precio)), celdaAcciones);
            tabla.append(fila);
        }
    } catch (error) {
        avisar(error.message, true);
    }
}

function abrirServicio(servicio = null) {
    servicioEditando = servicio ? servicio.id : null;
    formServicio.reset();
    mostrarError(formServicio, '');
    document.getElementById('tituloServicio').textContent = servicio ? 'Editar servicio' : 'Nuevo servicio';
    if (servicio) llenarFormulario(formServicio, servicio);
    ventanaServicio.showModal();
}

formServicio.addEventListener('submit', async evento => {
    evento.preventDefault();
    if (!formServicio.checkValidity()) {
        formServicio.reportValidity();
        return;
    }
    const url = servicioEditando ? `/api/servicios/${servicioEditando}` : '/api/servicios';
    const metodo = servicioEditando ? 'PUT' : 'POST';
    try {
        // Jackson convierte "30" en Integer y "6.50" en BigDecimal automáticamente
        await api(url, { method: metodo, body: JSON.stringify(leerFormulario(formServicio)) });
        ventanaServicio.close();
        avisar(servicioEditando ? 'Servicio actualizado' : 'Servicio creado');
        cargarServicios();
    } catch (error) {
        mostrarError(formServicio, error.message);
    }
});

async function activarServicio(servicio) {
    try {
        await api(`/api/servicios/${servicio.id}/activo?valor=${!servicio.activo}`, { method: 'PATCH' });
        avisar(`${servicio.nombre} ${servicio.activo ? 'desactivado' : 'activado'}`);
        cargarServicios();
    } catch (error) {
        avisar(error.message, true);
    }
}

// =================== INICIO ===================
document.getElementById('btnNuevoBarbero').addEventListener('click', () => abrirBarbero());
document.getElementById('btnNuevoServicio').addEventListener('click', () => abrirServicio());
cargarBarberos();
cargarServicios();
