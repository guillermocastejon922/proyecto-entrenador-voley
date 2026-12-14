import { peticion } from "./ejercicios";

export async function generarEntrenamientoIA(indicaciones) {
    const propuesta = await peticion(
        "/entrenamientos",
        {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ indicaciones: indicaciones.trim() }),
        },
        true,
        "/api/ia"
    );

    const textoValido = (valor) => typeof valor === "string" && valor.trim();
    if (
        !textoValido(propuesta?.titulo) ||
        !textoValido(propuesta?.objetivos) ||
        !Array.isArray(propuesta?.ejercicios) ||
        !propuesta.ejercicios.length ||
        propuesta.ejercicios.length > 20 ||
        propuesta.ejercicios.some((e) => !textoValido(e?.titulo))
    ) {
        throw new Error("La propuesta está incompleta. Vuelve a generarla.");
    }

    return {
        titulo: propuesta.titulo.trim(),
        objetivos: propuesta.objetivos.trim(),
        ejercicios: propuesta.ejercicios.map((ejercicio) => ({
            ...ejercicio,
            id: crypto.randomUUID(),
            ejercicioOrigenId: null,
        })),
    };
}

const rutaSesiones = "/api/entrenamientos";

export async function listarSesiones() {
    const lista = await peticion("", {}, false, rutaSesiones);
    if (!Array.isArray(lista)) throw new Error("Listado de sesiones incorrecto.");
    return lista.map((s) => ({
        ...s,
        id: crypto.randomUUID(),
        idServidor: s.id,
        pendiente: false,
        ejercicios: s.ejercicios.map((e) => ({ ...e, id: crypto.randomUUID() })),
    }));
}

// Los UUID del editor solo identifican filas en React.
export async function guardarSesion({ idServidor, titulo, fecha, objetivos, ejercicios }) {
    const datos = {
        titulo, fecha, objetivos,
        ejercicios: ejercicios.map((e) => ({
            titulo: e.titulo, descripcion: e.descripcion, tipo: e.tipo,
            objetivos: e.objetivos, duracionMinutos: e.duracionMinutos,
            jugadoresMinimos: e.jugadoresMinimos, jugadoresMaximos: e.jugadoresMaximos ?? null,
            material: (e.material ?? []).map(({ nombre, cantidad }) => ({ nombre, cantidad })),
        })),
    };
    const respuesta = await peticion(idServidor ? "/" + idServidor : "", {
        method: idServidor ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos),
    }, true, rutaSesiones);
    const id = idServidor ?? respuesta?.id;
    if (!Number.isInteger(id) || id < 1) throw new Error("Falta el ID de la sesión guardada.");
    return id;
}
