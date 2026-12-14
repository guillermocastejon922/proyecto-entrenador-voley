let csrf = null;

async function peticion(ruta, opciones = {}) {
    let respuesta;

    try {
        respuesta = await fetch(`/api/auth${ruta}`, {
            ...opciones,
            credentials: "include",
        });
    } catch {
        throw new Error("No se ha podido conectar con el servidor.");
    }

    const texto = await respuesta.text();
    let datos = null;

    if (texto) {
        try {
            datos = JSON.parse(texto);
        } catch {
            throw new Error("El servidor ha devuelto una respuesta inesperada.");
        }
    }

    if (!respuesta.ok) {
        if (respuesta.status === 403) csrf = null;
        const error = new Error(
            datos?.mensaje || "No se ha podido completar la operación."
        );

        error.estado = respuesta.status;
        error.codigo = datos?.codigo;
        error.errores = datos?.errores;
        throw error;
    }

    return datos;
}

export async function obtenerCsrf() {
    csrf = null;
    const datos = await peticion("/csrf");

    if (!datos?.headerName || !datos?.token) {
        throw new Error("No se ha podido preparar la sesión.");
    }

    csrf = datos;
    return csrf;
}

async function cabecerasConCsrf(tipoContenido) {
    if (!csrf) {
        await obtenerCsrf();
    }

    const cabeceras = {
        [csrf.headerName]: csrf.token,
    };

    if (tipoContenido) {
        cabeceras["Content-Type"] = tipoContenido;
    }

    return cabeceras;
}

export async function consultarSesion() {
    try {
        return await peticion("/me");
    } catch (error) {
        // Un 401 significa que todavía no hay una sesión iniciada.
        if (error.estado === 401) {
            return null;
        }

        throw error;
    }
}

export async function registrarEntrenador({
    nombre,
    correo,
    contrasena,
}) {
    const headers = await cabecerasConCsrf("application/json");

    return peticion("/registro", {
        method: "POST",
        headers,
        body: JSON.stringify({
            nombre,
            email: correo,
            password: contrasena,
        }),
    });
}

export async function iniciarSesion({ correo, contrasena }) {
    const headers = await cabecerasConCsrf(
        "application/x-www-form-urlencoded"
    );

    const entrenador = await peticion("/login", {
        method: "POST",
        headers,
        body: new URLSearchParams({
            email: correo,
            password: contrasena,
        }),
    });

    // Spring renueva la protección CSRF al iniciar sesión.
    csrf = null;

    return entrenador;
}

export async function cerrarSesion() {
    const headers = await cabecerasConCsrf();

    await peticion("/logout", {
        method: "POST",
        headers,
    });

    csrf = null;
}