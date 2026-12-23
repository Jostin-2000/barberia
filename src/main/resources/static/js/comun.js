// =============================================================
// FUNCIONES COMUNES: las usan las 3 páginas.
// Se carga ANTES que el script de cada página (ver el orden de <script> en el HTML),
// por eso reservar.js, agenda.js y gestion.js pueden llamar a estas funciones.
// =============================================================

/**
 * Llama a la API del servidor (nuestros @RestController).
 * fetch = función del navegador para hacer peticiones HTTP.
 * async/await = esperar la respuesta sin congelar la página.
 *
 * Si el servidor responde con error (400, 404...), lanza un Error con el mensaje
 * que armó ManejadorErrores.java, para mostrarlo al usuario.
 */
async function api(url, opciones = {}) {
    const respuesta = await fetch(url, {
        headers: { 'Content-Type': 'application/json' }, // enviamos JSON
        ...opciones                                       // method, body... de quien llama
    });
    // .catch(() => null): si la respuesta no trae JSON, usamos null en vez de fallar
    const datos = await respuesta.json().catch(() => null);
    if (!respuesta.ok) {
        // ?. y ??: si datos es null o no tiene mensaje, usamos un texto genérico
        throw new Error(datos?.mensaje ?? `Error ${respuesta.status}`);
    }
    return datos;
}

/**
 * Crea un elemento HTML. Se usa textContent (no innerHTML) para que, si alguien escribe
 * código en su nombre o nota (<script>...), se muestre como texto y NO se ejecute (XSS).
 */
function crear(etiqueta, texto = '', clase = '') {
    const elemento = document.createElement(etiqueta);
    elemento.textContent = texto;
    elemento.className = clase;
    return elemento;
}

/** Crea un botón que ejecuta "accion" al hacer clic. */
function crearBoton(texto, accion, clase = '') {
    const boton = crear('button', texto, clase);
    boton.type = 'button'; // así no envía formularios por accidente
    boton.addEventListener('click', accion);
    return boton;
}

// ---------- Formatos para mostrar ----------
function dinero(valor) {
    return '$' + Number(valor).toFixed(2); // 6 -> "$6.00"
}

/** "09:30:00" (como llega LocalTime en el JSON) -> "09:30" */
function horaCorta(hora) {
    return hora ? hora.slice(0, 5) : '';
}

/** Convierte "2026-12-23" en un Date de JavaScript (en la hora local). */
function aFecha(iso) {
    const [anio, mes, dia] = iso.split('-').map(Number);
    return new Date(anio, mes - 1, dia); // en JS los meses van de 0 a 11
}

/** "2026-12-23" -> "martes, 23 de diciembre" */
function fechaLarga(iso) {
    return aFecha(iso).toLocaleDateString('es', { weekday: 'long', day: 'numeric', month: 'long' });
}

/** Date -> "2026-12-23" (el formato que entiende LocalDate en Java) */
function aISO(d) {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function hoyISO() {
    return aISO(new Date());
}

/** Suma días a una fecha ISO. JavaScript ajusta solo el cambio de mes y de año. */
function sumarDias(iso, cantidad) {
    const d = aFecha(iso);
    d.setDate(d.getDate() + cantidad);
    return aISO(d);
}

/** "Andrés Molina" -> "AM" */
function iniciales(nombre) {
    return nombre.split(' ').filter(Boolean).slice(0, 2).map(p => p[0].toUpperCase()).join('');
}

// ---------- Estados de los turnos ----------
// Las claves son iguales al enum EstadoTurno de Java
const ESTADOS = {
    RESERVADO: 'Reservado',
    COMPLETADO: 'Completado',
    CANCELADO: 'Cancelado',
    NO_ASISTIO: 'No asistió'
};

/** Etiqueta de color: la clase CSS "estado-RESERVADO" etc. está en styles.css */
function crearEstado(estado) {
    return crear('span', ESTADOS[estado], `etiqueta estado-${estado}`);
}

// ---------- Mensaje flotante ----------
let temporizadorAviso;
/** Muestra un mensaje abajo a la derecha durante 4 segundos (rojo si es error). */
function avisar(texto, esError = false) {
    const caja = document.getElementById('aviso');
    caja.textContent = texto;
    caja.className = esError ? 'aviso error' : 'aviso';
    caja.hidden = false;
    clearTimeout(temporizadorAviso);
    temporizadorAviso = setTimeout(() => { caja.hidden = true; }, 4000);
}

// ---------- Formularios ----------
/**
 * Lee todos los campos de un <form> y devuelve un objeto { nombre: valor }.
 * Usa el atributo name de cada input. Los campos vacíos se envían como null.
 */
function leerFormulario(form) {
    const datos = {};
    for (const [nombre, valor] of new FormData(form)) {
        datos[nombre] = valor.trim() === '' ? null : valor.trim();
    }
    return datos;
}

/** Hace lo contrario: llena los campos del formulario con un objeto (para editar). */
function llenarFormulario(form, objeto) {
    for (const campo of form.elements) {
        if (campo.name && campo.name in objeto) campo.value = objeto[campo.name] ?? '';
    }
}

/** Muestra (u oculta, si mensaje está vacío) el recuadro rojo de error de un formulario. */
function mostrarError(form, mensaje) {
    const caja = form.querySelector('.error-form');
    caja.textContent = mensaje;
    caja.hidden = !mensaje;
}

// Cualquier botón con el atributo data-cerrar cierra la ventana (<dialog>) en la que está
document.addEventListener('click', evento => {
    if (evento.target.matches('[data-cerrar]')) {
        evento.target.closest('dialog').close();
    }
});
