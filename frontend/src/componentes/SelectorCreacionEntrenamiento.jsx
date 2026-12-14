import { useEffect, useRef, useState } from "react";
import { generarEntrenamientoIA } from "../servicios/entrenamientos";

export default function SelectorCreacionEntrenamiento({
    onCrearManual,
    onVolver,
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
            const propuesta = await generarEntrenamientoIA(texto);
            if (peticionActual.current !== peticion) return;

            onPropuestaGenerada({ ...propuesta, indicaciones: texto });
        } catch (error) {
            if (peticionActual.current === peticion) {
                setErrorIA(error.message || "No se pudo generar el entrenamiento.");
            }
        } finally {
            if (peticionActual.current === peticion) {
                peticionActual.current = null;
                setGenerando(false);
            }
        }
    }

    return (
        <section className="sesion-selector">
            <div>
                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={onVolver}
                >
                    Volver a entrenamientos
                </button>
            </div>

            <header className="sesion-selector-presentacion">
                <h1>¿Cómo quieres crear tu sesión?</h1>

                <p className="bv-secundario">
                    Elige cómo empezar a preparar tu entrenamiento.
                </p>
            </header>

            <div className="sesion-opciones">
                <article className="bv-panel sesion-opcion">
                    <h2>Crear manualmente</h2>

                    <p className="bv-secundario">
                        Selecciona ejercicios de tu biblioteca y organiza la sesión
                        a tu medida.
                    </p>

                    <ul>
                        <li>Define los objetivos y la fecha.</li>
                        <li>Añade y ordena los ejercicios.</li>
                        <li>Ajusta los minutos de cada actividad.</li>
                    </ul>

                    <button
                        type="button"
                        className="bv-boton"
                        onClick={onCrearManual}
                    >
                        Crear manualmente
                    </button>
                </article>

                <article className="bv-panel sesion-opcion">
                    <h2>Crear con IA</h2>
                    <form onSubmit={generar}>
                        <div className="bv-campo">
                            <label htmlFor="sesion-ia">¿Qué quieres trabajar?</label>
                            <textarea
                                id="sesion-ia"
                                rows={4}
                                maxLength={2000}
                                required
                                disabled={generando}
                                value={indicaciones}
                                onChange={(evento) => setIndicaciones(evento.target.value)}
                                placeholder="70 minutos, 12 juveniles, recepción y ataque en K1. Una pista y seis balones."
                            />
                        </div>
                        {errorIA && <p className="bv-error" role="alert">{errorIA}</p>}
                        <button
                            type="submit"
                            className="bv-boton"
                            disabled={generando || !indicaciones.trim()}
                        >
                            {generando ? "Generando sesión…" : "Generar entrenamiento"}
                        </button>
                    </form>
                </article>
            </div>

            <p className="bv-secundario sesion-selector-nota">
                Ambas opciones llevarán al mismo editor de entrenamiento.
            </p>
        </section>
    );
}