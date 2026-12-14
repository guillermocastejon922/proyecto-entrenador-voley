import { useState } from "react";
import { crearEjercicio } from "../servicios/ejercicios";
import { datosEjercicio } from "../servicios/entrenamientos";
import { avisarError, avisarExito, confirmarAccion, conEspera } from "../servicios/alertas";

export default function CopiarEjercicio({ ejercicio, biblioteca, onCopia }) {
    const [ocupado, setOcupado] = useState(false);
    const datos = datosEjercicio(ejercicio);
    const existe = biblioteca.some(e => JSON.stringify(datosEjercicio(e)) === JSON.stringify(datos));

    async function copiar() {
        if (ocupado || existe) return;
        setOcupado(true);
        try {
            const acepta = await confirmarAccion("Añadir a la biblioteca",
                `Se creará una copia independiente de «${ejercicio.titulo}».`, "Guardar copia");
            if (!acepta) return;
            const copia = await conEspera("Guardando ejercicio…", () => crearEjercicio(datos));
            onCopia(copia);
            avisarExito("Ejercicio añadido a tu biblioteca.");
        } catch (error) {
            await avisarError(error);
        } finally {
            setOcupado(false);
        }
    }

    return <button type="button" className="bv-boton secundario" disabled={ocupado || existe}
        onClick={copiar}>{existe ? "En biblioteca" : "Guardar en biblioteca"}</button>;
}
