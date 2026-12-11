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
