import { useRef, useState } from "react";
import { importarSesion } from "../servicios/entrenamientos";
import { avisarError, avisarExito, confirmarAccion, conEspera } from "../servicios/alertas";

export default function ImportarSesion({ onImportar }) {
    const entrada = useRef(null);
    const [ocupado, setOcupado] = useState(false);

    async function seleccionar(evento) {
        const archivo = evento.target.files[0];
        evento.target.value = "";
        if (!archivo || ocupado) return;
        setOcupado(true);
        try {
            if (!archivo.name.toLowerCase().endsWith(".json")) throw new Error("Selecciona un archivo con extensión .json.");
            if (!archivo.size || archivo.size > 1048576) throw new Error("Selecciona un JSON de hasta 1 MiB.");
            let datos;
            try {
                datos = JSON.parse((await archivo.text()).replace(/^\uFEFF/, ""));
            } catch {
                throw new Error("El archivo no contiene JSON válido.");
            }
            const sesion = datos?.entrenamiento;
            if (datos?.version !== 1 || typeof sesion?.titulo !== "string" ||
                !Array.isArray(sesion.ejercicios) || !sesion.ejercicios.length || sesion.ejercicios.length > 20) {
                throw new Error("Usa una sesión de VolleyCoach con entre 1 y 20 ejercicios.");
            }
            if (!await confirmarAccion("Importar sesión",
                "Se guardará una copia de «" + sesion.titulo + "» con " + sesion.ejercicios.length +
                " ejercicios. Tu biblioteca se conservará.", "Importar")) return;
            const copia = await conEspera("Importando sesión…", () => importarSesion(archivo));
            onImportar(copia);
            avisarExito("Sesión importada y guardada.");
        } catch (error) {
            await avisarError(error);
        } finally {
            setOcupado(false);
        }
    }

    return (
        <div className="vc-archivos">
            <input ref={entrada} type="file" accept=".json,application/json" hidden onChange={seleccionar} />
            <button type="button" className="bv-boton secundario" disabled={ocupado}
                onClick={() => entrada.current.click()}>Importar sesión JSON</button>
        </div>
    );
}
