import { useRef, useState } from "react";
import { importarEjercicios, exportarEjercicios, listarEjercicios } from "../servicios/ejercicios";
import { avisarError, avisarExito, confirmarAccion, conEspera } from "../servicios/alertas";

export default function ArchivosBiblioteca({ total, setEjercicios }) {
    const entrada = useRef(null);
    const [ocupado, setOcupado] = useState(false);
    const [aviso, setAviso] = useState("");

    async function ejecutar(tarea) {
        if (ocupado) return;
        setOcupado(true);
        setAviso("");
        try {
            await tarea();
        } catch (error) {
            await avisarError(error);
        } finally {
            setOcupado(false);
        }
    }

    async function importar(archivo) {
        if (!archivo) return;
        if (!archivo.name.toLowerCase().endsWith(".json")) throw new Error("Selecciona un archivo con extensión .json.");
        if (!archivo.size || archivo.size > 1048576) {
            throw new Error("Selecciona un JSON no vacío de hasta 1 MiB.");
        }
        let datos;
        try {
            datos = JSON.parse((await archivo.text()).replace(/^\uFEFF/, ""));
        } catch {
            throw new Error("El archivo no contiene JSON válido.");
        }
        if (datos?.version !== 1 || !Array.isArray(datos.ejercicios) ||
            datos.ejercicios.length < 1 || datos.ejercicios.length > 100) {
            throw new Error("Usa el formato VolleyCoach versión 1 con entre 1 y 100 ejercicios.");
        }
        const cantidad = datos.ejercicios.length;
        if (!await confirmarAccion("Importar ejercicios",
            `Archivo «${archivo.name}» · ${cantidad} ejercicios. Se añadirán como copias. Los existentes se conservarán, incluso si hay duplicados.`,
            "Importar")) return;

        let resultado;
        try {
            await conEspera("Importando ejercicios…", async () => {
                resultado = await importarEjercicios(archivo);
                setEjercicios(await listarEjercicios());
            });
        } catch (error) {
            if (!resultado) throw error;
            setAviso("La importación se completó, pero no se pudo actualizar la lista. Recarga antes de repetirla.");
            return;
        }
        avisarExito(`Ejercicios importados: ${resultado.importados}.`);
    }

    async function exportar() {
        await conEspera("Preparando archivo…", exportarEjercicios);
    }

    return (
        <div className="vc-archivos">
            <input ref={entrada} type="file" accept=".json,application/json" hidden
                onChange={(evento) => {
                    const archivo = evento.target.files[0];
                    evento.target.value = "";
                    if (archivo) ejecutar(() => importar(archivo));
                }} />
            <button type="button" className="bv-boton secundario" disabled={ocupado}
                onClick={() => entrada.current.click()}>Importar JSON</button>
            <button type="button" className="bv-boton secundario" disabled={ocupado || total > 100}
                onClick={() => ejecutar(exportar)}>Exportar JSON</button>
            {total > 100 && <p className="bv-aviso">Solo se pueden exportar bibliotecas de hasta 100 ejercicios.</p>}
            {aviso && <p className="bv-aviso" role="status">{aviso}</p>}
        </div>
    );
}
