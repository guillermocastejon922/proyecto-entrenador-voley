import { obtenerCsrf } from "./autenticacion";

const RUTA = "/api/ejercicios";

// Función común para comunicarnos con la API.
export async function peticion(ruta = "", opciones = {}, necesitaCsrf = false, rutaBase = RUTA, { descarga = false, estado } = {}) {
    const cabeceras = { ...opciones.headers };

    // Las operaciones que modifican datos necesitan CSRF.
    if (necesitaCsrf) {
        const csrf = await obtenerCsrf();
        cabeceras[csrf.headerName] = csrf.token;
    }

    let respuesta;

    try {
        respuesta = await fetch(`${rutaBase}${ruta}`, {
            ...opciones,
            headers: cabeceras,
            credentials: "include",
        });
    } catch {
        throw new Error("No se ha podido conectar con el servidor.");
    }

    if (respuesta.ok && estado && respuesta.status !== estado) {
        throw new Error("Respuesta inesperada. Comprueba los datos antes de repetir la operación.");
    }
    if (respuesta.ok && descarga) return respuesta.blob();

    // Algunas respuestas, como HTTP 204, no tienen cuerpo.
    const texto = await respuesta.text();
    let datos = null;

    if (texto) {
        try {
            datos = JSON.parse(texto);
        } catch {
            if (respuesta.ok) {
                throw new Error("Respuesta inesperada del servidor.");
            }
        }
    }

    if (!respuesta.ok) {
        const error = new Error(
            datos?.mensaje ||
            datos?.detail ||
            ({
                401: "La sesión ha caducado. Copia los cambios pendientes y recarga para iniciar sesión.",
                403: "Acceso denegado. Vuelve a intentarlo para renovar la protección de la sesión.",
                404: "El recurso ya no está disponible. Revisa tus cambios antes de recargar.",
                413: "El archivo supera 1 MiB.",
                429: "Has alcanzado el límite de peticiones. Inténtalo más tarde.",
                503: "Servicio temporalmente no disponible.",
            })[respuesta.status] ||
            "No se ha podido completar la operación."
        );

        error.estado = respuesta.status;
        error.codigo = datos?.codigo;
        error.errores = datos?.errores || {};

        throw error;
    }

    return datos;
}

// GET: obtener la biblioteca del entrenador.
export async function listarEjercicios() {
    const datos = await peticion();

    if (!Array.isArray(datos)) {
        throw new Error("La biblioteca recibida no es válida.");
    }

    return datos;
}

// POST: crear un ejercicio en la base de datos.
export async function crearEjercicio(ejercicio) {
    return peticion(
        "",
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(ejercicio),
        },
        true
    );
}

// PUT: actualizar un ejercicio existente.
export async function actualizarEjercicio(id, ejercicio) {
    return peticion(
        `/${id}`,
        {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(ejercicio),
        },
        true
    );
}

// DELETE: eliminar un ejercicio.
export async function eliminarEjercicio(id) {
    return peticion(
        `/${id}`,
        {
            method: "DELETE",
        },
        true
    );
}

export function generarEjercicioIA(indicaciones) {
    return peticion(
        "/ejercicios",
        {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ indicaciones: indicaciones.trim() }),
        },
        true,
        "/api/ia"
    );
}
export function importarEjercicios(archivo) {
    const cuerpo = new FormData();
    cuerpo.append("archivo", archivo);
    return peticion("/importar", { method: "POST", body: cuerpo }, true, RUTA, { estado: 201 });
}

export async function descargarArchivo(ruta, nombre, tipo = "application/json") {
    const contenido = await peticion(ruta, {}, false, "/api", { descarga: true, estado: 200 });
    if (contenido.type.split(";")[0] !== tipo || !contenido.size) {
        throw new Error("El servidor no ha devuelto un archivo válido.");
    }
    const enlace = document.createElement("a");
    enlace.href = URL.createObjectURL(contenido);
    enlace.download = nombre;
    document.body.appendChild(enlace);
    enlace.click();
    enlace.remove();
    setTimeout(() => URL.revokeObjectURL(enlace.href), 30000);
}

export function exportarEjercicios() {
    return descargarArchivo("/ejercicios/exportar", "ejercicios-volleycoach.json");
}
