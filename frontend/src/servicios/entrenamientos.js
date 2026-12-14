import { peticion, descargarArchivo } from "./ejercicios";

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
    return lista.map(sesionDelServidor);
}

function sesionDelServidor(s) {
    return {
        ...s,
        id: crypto.randomUUID(),
        idServidor: s.id,
        pendiente: false,
        ejercicios: s.ejercicios.map((e) => ({ ...e, id: crypto.randomUUID() })),
    };
}

export async function importarSesion(archivo) {
    const cuerpo = new FormData();
    cuerpo.append("archivo", archivo);
    const sesion = await peticion("/importar", { method: "POST", body: cuerpo }, true, rutaSesiones, { estado: 201 });
    return sesionDelServidor(sesion);
}

export function exportarSesion(id) {
    return descargarArchivo("/entrenamientos/" + id + "/exportar", `entrenamiento-${id}.json`);
}

export function descargarPdf(id) {
    return descargarArchivo(`/entrenamientos/${id}/pdf`, `entrenamiento-${id}.pdf`, "application/pdf");
}

// Los UUID del editor solo identifican filas en React.
export function datosEjercicio(e) {
    return {
        titulo: e.titulo, descripcion: e.descripcion, tipo: e.tipo,
        objetivos: e.objetivos, duracionMinutos: e.duracionMinutos,
        jugadoresMinimos: e.jugadoresMinimos, jugadoresMaximos: e.jugadoresMaximos ?? null,
        material: (e.material ?? []).map(({ nombre, cantidad }) => ({ nombre, cantidad })),
    };
}

function datosSesion({ titulo, objetivos, ejercicios }) {
    return { titulo, objetivos, ejercicios: ejercicios.map(datosEjercicio) };
}

export function enviarSesion(sesion, destinatario) {
    return peticion("/entrenamientos", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ destinatario, fecha: sesion.fecha, entrenamiento: datosSesion(sesion) }),
    }, true, "/api/correo", { estado: 200 });
}

export function eliminarSesion(idServidor) {
    return peticion("/" + idServidor, { method: "DELETE" }, true, rutaSesiones, { estado: 204 });
}

export async function guardarSesion(sesion) {
    const { idServidor, fecha } = sesion;
    const datos = { ...datosSesion(sesion), fecha };
    const respuesta = await peticion(idServidor ? "/" + idServidor : "", {
        method: idServidor ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos),
    }, true, rutaSesiones, { estado: idServidor ? 204 : 201 });
    const id = idServidor ?? respuesta?.id;
    if (!Number.isInteger(id) || id < 1) throw new Error("Falta el ID de la sesión guardada.");
    return id;
}
