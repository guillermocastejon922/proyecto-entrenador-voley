import { obtenerCsrf } from "./autenticacion";

const RUTA = "/api/ejercicios";

// Función común para comunicarnos con la API.
export async function peticion(ruta = "", opciones = {}, necesitaCsrf = false, rutaBase = RUTA) {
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