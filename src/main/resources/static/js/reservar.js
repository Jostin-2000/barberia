// =============================================================
// RESERVAR: lógica de la página index.html
// Flujo: servicio -> barbero -> día -> hora -> datos -> confirmar
// =============================================================

// Lo que el cliente va eligiendo. null = todavía no elige.
const eleccion = { servicio: null, barbero: null, fecha: null, hora: null };

// Deben coincidir con TurnoService.java (DIAS_MAXIMOS y DIA_CERRADO)
const DIAS_MAXIMOS = 14;
const DOMINGO = 0; // en JavaScript getDay(): 0 = domingo, 1 = lunes...

// Atajos a los elementos que más usamos
const listaServicios = document.getElementById('listaServicios');
const listaBarberos = document.getElementById('listaBarberos');
const listaDias = document.getElementById('listaDias');
const listaHoras = document.getElementById('listaHoras');
const formReserva = document.getElementById('formReserva');

// ---------- PASO 1: servicios ----------
async function cargarServicios() {
    try {
        const servicios = await api('/api/servicios'); // GET -> ServicioController.listar
        listaServicios.replaceChildren(); // borra lo anterior
        if (servicios.length === 0) {
            listaServicios.append(crear('p', 'No hay servicios disponibles', 'vacio'));
        }
        for (const s of servicios) {
            const boton = crearBoton('', () => elegirServicio(s, boton), 'opcion');
            boton.append(
                crear('strong', s.nombre),
                crear('small', s.descripcion ?? ''),
                crear('small', `⏱ ${s.duracionMinutos} min`),
                crear('span', dinero(s.precio), 'precio'));
            listaServicios.append(boton);
        }
    } catch (error) {
        avisar(error.message, true);
    }
}

function elegirServicio(servicio, boton) {
    eleccion.servicio = servicio;
    marcar(listaServicios, boton);
    desbloquear('pasoBarbero');
    // Cambiar el servicio cambia la duración: hay que recalcular las horas
    if (eleccion.barbero && eleccion.fecha) cargarHoras();
    actualizarResumen();
}

// ---------- PASO 2: barberos ----------
async function cargarBarberos() {
    try {
        const barberos = await api('/api/barberos');
        listaBarberos.replaceChildren();
        for (const b of barberos) {
            const boton = crearBoton('', () => elegirBarbero(b, boton), 'opcion barbero');
            const texto = crear('span');
            texto.append(
                crear('strong', b.nombre),
                crear('small', b.especialidad ?? 'Barbero'),
                crear('small', `${horaCorta(b.horaInicio)} – ${horaCorta(b.horaFin)}`));
            // display:flex en columna para que cada línea quede debajo de la otra
            texto.style.display = 'flex';
            texto.style.flexDirection = 'column';
            boton.append(crear('span', iniciales(b.nombre), 'avatar'), texto);
            listaBarberos.append(boton);
        }
    } catch (error) {
        avisar(error.message, true);
    }
}

function elegirBarbero(barbero, boton) {
    eleccion.barbero = barbero;
    marcar(listaBarberos, boton);
    desbloquear('pasoHora');
    if (!eleccion.fecha) {
        // Primera vez: elige automáticamente el primer día abierto
        listaDias.querySelector('button')?.click();
    } else {
        cargarHoras();
    }
    actualizarResumen();
}

// ---------- PASO 3: días y horas ----------
function dibujarDias() {
    listaDias.replaceChildren();
    for (let i = 0; i <= DIAS_MAXIMOS; i++) {
        const iso = sumarDias(hoyISO(), i);
        const fecha = aFecha(iso);
        if (fecha.getDay() === DOMINGO) continue; // los domingos no se muestran

        const boton = crearBoton('', () => elegirDia(iso, boton), 'dia');
        boton.append(
            crear('small', i === 0 ? 'Hoy' : fecha.toLocaleDateString('es', { weekday: 'short' })),
            crear('span', fecha.getDate(), 'grande'),
            crear('small', fecha.toLocaleDateString('es', { month: 'short' })));
        listaDias.append(boton);
    }
}

function elegirDia(iso, boton) {
    eleccion.fecha = iso;
    marcar(listaDias, boton);
    cargarHoras();
    actualizarResumen();
}

/** Pide al servidor las horas libres (CalculadoraHorarios.java hace el cálculo). */
async function cargarHoras() {
    eleccion.hora = null;              // la hora anterior puede ya no servir
    bloquear('pasoDatos');
    actualizarResumen();
    listaHoras.replaceChildren(crear('p', 'Buscando horas libres...', 'suave'));

    // URLSearchParams arma "barberoId=1&servicioId=2&fecha=..." escapando caracteres raros
    const parametros = new URLSearchParams({
        barberoId: eleccion.barbero.id,
        servicioId: eleccion.servicio.id,
        fecha: eleccion.fecha
    });
    try {
        const horas = await api(`/api/turnos/horas-libres?${parametros}`);
        listaHoras.replaceChildren();
        document.getElementById('textoHoras').textContent =
            `Horas disponibles para el ${fechaLarga(eleccion.fecha)} (${horas.length})`;
        if (horas.length === 0) {
            listaHoras.append(crear('p', 'No quedan horas libres ese día. Prueba otro día u otro barbero.', 'vacio'));
        }
        for (const h of horas) {
            const boton = crearBoton(horaCorta(h), () => elegirHora(h, boton), 'hora');
            listaHoras.append(boton);
        }
    } catch (error) {
        listaHoras.replaceChildren(crear('p', error.message, 'vacio'));
    }
}

function elegirHora(hora, boton) {
    eleccion.hora = hora;
    marcar(listaHoras, boton);
    desbloquear('pasoDatos');
    actualizarResumen();
    document.getElementById('pasoDatos').scrollIntoView({ behavior: 'smooth', block: 'center' });
}

// ---------- PASO 4: confirmar ----------
formReserva.addEventListener('submit', async evento => {
    evento.preventDefault(); // evita que el navegador recargue la página
    mostrarError(formReserva, '');

    // checkValidity revisa required y pattern; reportValidity muestra el globo del navegador
    if (!formReserva.checkValidity()) {
        formReserva.reportValidity();
        return;
    }

    // "..." copia los campos del formulario dentro del objeto
    const datos = {
        ...leerFormulario(formReserva),
        servicioId: eleccion.servicio.id,
        barberoId: eleccion.barbero.id,
        fecha: eleccion.fecha,
        horaInicio: eleccion.hora
    };

    const boton = document.getElementById('btnReservar');
    boton.disabled = true; // evita que hagan doble clic y reserven dos veces
    try {
        // POST -> TurnoController.reservar. JSON.stringify convierte el objeto en texto JSON
        const turno = await api('/api/turnos', { method: 'POST', body: JSON.stringify(datos) });
        mostrarComprobante(turno);
        formReserva.reset();
        cargarHoras(); // la hora reservada ya no debe aparecer
    } catch (error) {
        mostrarError(formReserva, error.message);
        // Si otro cliente tomó la hora, recargamos las horas libres
        if (error.message.includes('tomado')) cargarHoras();
    } finally {
        boton.disabled = false; // finally se ejecuta haya error o no
    }
});

function mostrarComprobante(turno) {
    const lista = document.getElementById('datosComprobante');
    lista.replaceChildren();
    const filas = [
        ['N.º de turno', `#${turno.id}`],
        ['Cliente', turno.cliente],
        ['Servicio', turno.servicio],
        ['Barbero', turno.barbero],
        ['Fecha', fechaLarga(turno.fecha)],
        ['Hora', `${horaCorta(turno.horaInicio)} – ${horaCorta(turno.horaFin)}`],
        ['Total', dinero(turno.precio)]
    ];
    for (const [titulo, valor] of filas) {
        lista.append(crear('dt', titulo), crear('dd', valor));
    }
    document.getElementById('ventanaComprobante').showModal();
}

// ---------- Resumen lateral ----------
function actualizarResumen() {
    const { servicio, barbero, fecha, hora } = eleccion; // "desestructuración"
    document.getElementById('resServicio').textContent = servicio ? `${servicio.nombre} (${servicio.duracionMinutos} min)` : '—';
    document.getElementById('resBarbero').textContent = barbero ? barbero.nombre : '—';
    document.getElementById('resFecha').textContent = fecha ? fechaLarga(fecha) : '—';
    document.getElementById('resHora').textContent = hora ? horaCorta(hora) : '—';
    document.getElementById('resTotal').textContent = dinero(servicio ? servicio.precio : 0);
}

// ---------- Mis turnos (consultar y cancelar) ----------
const formConsulta = document.getElementById('formConsulta');

formConsulta.addEventListener('submit', evento => {
    evento.preventDefault();
    if (!formConsulta.checkValidity()) {
        formConsulta.reportValidity();
        return;
    }
    buscarMisTurnos();
});

async function buscarMisTurnos() {
    const telefono = formConsulta.telefono.value.trim();
    const contenedor = document.getElementById('misTurnos');
    try {
        const turnos = await api(`/api/turnos/cliente?telefono=${encodeURIComponent(telefono)}`);
        contenedor.replaceChildren();
        if (turnos.length === 0) {
            contenedor.append(crear('p', 'No tienes turnos pendientes con este teléfono.', 'vacio'));
        }
        for (const t of turnos) {
            const fila = crear('div', '', 'fila');
            const datos = crear('div', '', 'datos');
            datos.append(
                crear('strong', `${t.servicio} con ${t.barbero}`),
                crear('small', `${fechaLarga(t.fecha)} · ${horaCorta(t.horaInicio)} · ${dinero(t.precio)}`));
            fila.append(datos, crearEstado(t.estado),
                crearBoton('Cancelar', () => cancelar(t, telefono), 'peligro pequeno'));
            contenedor.append(fila);
        }
    } catch (error) {
        avisar(error.message, true);
    }
}

async function cancelar(turno, telefono) {
    try {
        // PATCH -> TurnoController.cancelarPorCliente
        await api(`/api/turnos/${turno.id}/cancelar?telefono=${encodeURIComponent(telefono)}`, { method: 'PATCH' });
        avisar(`Turno del ${fechaLarga(turno.fecha)} cancelado`);
        buscarMisTurnos();
        if (eleccion.barbero && eleccion.fecha) cargarHoras(); // esa hora quedó libre
    } catch (error) {
        avisar(error.message, true);
    }
}

// ---------- Ayudantes de esta página ----------
/** Pinta como "elegida" solo la opción tocada dentro de un contenedor. */
function marcar(contenedor, boton) {
    contenedor.querySelectorAll('.elegida').forEach(b => b.classList.remove('elegida'));
    boton.classList.add('elegida');
}

function desbloquear(id) { document.getElementById(id).classList.remove('bloqueado'); }
function bloquear(id) { document.getElementById(id).classList.add('bloqueado'); }

// ---------- Inicio ----------
dibujarDias();
cargarServicios();
cargarBarberos();
