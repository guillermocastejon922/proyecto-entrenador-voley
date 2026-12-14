import { useEffect, useRef, useState } from "react";
import { generarEjercicioIA } from "../servicios/ejercicios";

export default function SelectorCreacionEjercicio({
    onCrearManual,
    onCancelar,
    onPropuestaGenerada,
}) {
    const [indicaciones, setIndicaciones] = useState("");
    const [generando, setGenerando] = useState(false);
    const [errorIA, setErrorIA] = useState("");
    const peticionActual = useRef(null);

    useEffect(() => {
        return () => {
            peticionActual.current = null;
        };
    }, []);

    async function generar(evento) {
        evento.preventDefault();

        const texto = indicaciones.trim();
        if (!texto || peticionActual.current) return;

        const peticion = Symbol();
        peticionActual.current = peticion;
        setGenerando(true);
        setErrorIA("");

        try {
            const propuesta = await generarEjercicioIA(texto);
            if (peticionActual.current !== peticion) return;

            if (!propuesta?.titulo) {
                throw new Error("La IA ha devuelto una propuesta sin título. Prueba de nuevo.");
            }

            onPropuestaGenerada(propuesta);
        } catch (error) {
            if (peticionActual.current === peticion) {
                setErrorIA(error.message || "No se pudo generar el ejercicio.");
            }
        } finally {
            if (peticionActual.current === peticion) {
                peticionActual.current = null;
                setGenerando(false);
            }
        }
    }

    // Aquí continúa el return que ya tienes.
    return (
        <section
            className="bv-panel bv-selector-creacion"
            aria-labelledby="titulo-creacion-ejercicio"
        >
            <div className="bv-fila">
                <h2 id="titulo-creacion-ejercicio">
                    ¿Cómo quieres crear el ejercicio?
                </h2>

                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={onCancelar}
                >
                    Cancelar
                </button>
            </div>

            <div className="bv-creacion-opciones">
                <article className="bv-creacion-opcion">
                    <h3>Crear manualmente</h3>

                    <p className="bv-secundario">
                        Define el ejercicio, sus objetivos, duración, jugadores y
                        materiales.
                    </p>

                    <button
                        type="button"
                        className="bv-boton"
                        onClick={onCrearManual}
                    >
                        Crear manualmente
                    </button>
                </article>

                <article className="bv-creacion-opcion">
                    <h3>Crear con IA</h3>

                    <form onSubmit={generar}>
                        <div className="bv-campo">
                            <label htmlFor="indicaciones-ia">¿Qué quieres trabajar?</label>
                            <textarea
                                id="indicaciones-ia"
                                rows={4}
                                maxLength={2000}
                                placeholder="Ej.: recepción de saque para 10 juveniles, con 5 balones y 15 minutos."
                                value={indicaciones}
                                onChange={(evento) => setIndicaciones(evento.target.value)}
                                disabled={generando}
                                required
                            />
                        </div>

                        {errorIA && <p className="bv-error" role="alert">{errorIA}</p>}

                        <button
                            type="submit"
                            className="bv-boton"
                            disabled={generando || !indicaciones.trim()}
                        >
                            {generando ? "Generando ejercicio…" : "Generar ejercicio"}
                        </button>
                    </form>
                </article>
            </div>
        </section>
    );
}