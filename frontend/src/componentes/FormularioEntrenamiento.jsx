import ResumenEjercicio from "./ResumenEjercicio";
import { confirmarAccion, conEspera, avisarError } from "../servicios/alertas";
import { generarEntrenamientoIA } from "../servicios/entrenamientos";
import { useState } from "react";
import { confirmarDescarte } from "../servicios/alertas";
import useCambiosSinGuardar from "../hooks/useCambiosSinGuardar";

export default function FormularioEntrenamiento({
    propuesta = null,
    onGuardar,
    onCancelar,
    onCambiosPendientes,
}) {
    const [titulo, setTitulo] = useState(propuesta?.titulo ?? "");
    const [fecha, setFecha] = useState("");
    const [objetivos, setObjetivos] = useState(propuesta?.objetivos ?? "");
    const [ejercicios, setEjercicios] = useState(propuesta?.ejercicios ?? []);
    const [error, setError] = useState("");
    const hayCambios = Boolean(propuesta || titulo || fecha || objetivos);
    useCambiosSinGuardar(hayCambios, onCambiosPendientes);

    const [indicaciones, setIndicaciones] = useState(propuesta?.indicaciones ?? "");

    async function regenerar() {
        const acepta = await confirmarAccion("¿Generar otra propuesta?",
            "Se sustituirán el título, los objetivos y los ejercicios. La fecha se mantendrá.", "Generar de nuevo");
        if (!acepta) return;
        try {
            const nueva = await conEspera("Preparando otra sesión…",
                () => generarEntrenamientoIA(indicaciones));
            setTitulo(nueva.titulo);
            setObjetivos(nueva.objetivos);
            setEjercicios(nueva.ejercicios);
            setError("");
        } catch (fallo) {
            await avisarError(fallo);
        }
    }

    function guardar(evento) {
        evento.preventDefault();

        if (!titulo.trim() || !fecha || !objetivos.trim()) {
            setError("Completa el nombre, la fecha y los objetivos.");
            return;
        }

        // El borrador se guarda en el servidor desde su pantalla de detalle.
        onGuardar({
            id: crypto.randomUUID(),
            titulo: titulo.trim(),
            fecha,
            objetivos: objetivos.trim(),
            ejercicios,
        });
    }

    async function cancelar() {

        if (hayCambios) {
            const confirmado = await confirmarDescarte();

            if (!confirmado) return;
        }

        onCancelar();
    }

    return (
        <form onSubmit={guardar}>
            <div className="bv-fila">
                <h2 id="titulo-formulario-entrenamiento">
                    {propuesta ? "Revisa la propuesta de IA" : "Nuevo entrenamiento"}
                </h2>
            </div>

            {propuesta && (
                <details className="vc-regenerar">
                    <summary>Ajustar indicaciones y volver a generar</summary>
                    <div className="bv-campo">
                        <label htmlFor="nuevas-indicaciones">Indicaciones</label>
                        <textarea id="nuevas-indicaciones" rows={3} value={indicaciones} maxLength={2000}
                            onChange={evento => setIndicaciones(evento.target.value)} />
                    </div>
                    <button className="bv-boton secundario" type="button" onClick={regenerar}
                        disabled={!indicaciones.trim()}>Generar otra propuesta</button>
                </details>
            )}
            {error && (
                <p className="bv-aviso" role="alert">
                    <span className="bv-error">{error}</span>
                </p>
            )}

            <div className="row">
                <div className="col-12 col-md-8">
                    <div className="bv-campo">
                        <label htmlFor="sesion-titulo">
                            Nombre del entrenamiento
                        </label>

                        <input
                            id="sesion-titulo" maxLength={200}
                            type="text"
                            placeholder="Ej.: Recepción y salida de ataque"
                            value={titulo}
                            onChange={(evento) => setTitulo(evento.target.value)}
                            required
                            autoFocus
                        />
                    </div>
                </div>

                <div className="col-12 col-md-4">
                    <div className="bv-campo">
                        <label htmlFor="sesion-fecha">Fecha</label>

                        <input
                            id="sesion-fecha"
                            type="date"
                            value={fecha}
                            onChange={(evento) => setFecha(evento.target.value)}
                            required
                        />
                    </div>
                </div>
            </div>

            <div className="bv-campo">
                <label htmlFor="sesion-objetivos">
                    Objetivos de la sesión
                </label>

                <textarea
                    id="sesion-objetivos" maxLength={2000}
                    rows={3}
                    value={objetivos}
                    onChange={(evento) => setObjetivos(evento.target.value)}
                    aria-describedby="sesion-ayuda"
                    required
                />
            </div>

            <p id="sesion-ayuda" className="bv-secundario">
                Elige una fecha. En el borrador podrás ajustar minutos, cambiar el orden
                y añadir ejercicios de tu biblioteca.
            </p>

            {propuesta && (
                <section aria-label="Ejercicios propuestos">
                    <h3 className="h5">
                        {ejercicios.length} ejercicios · {ejercicios.reduce(
                            (total, e) => total + (Number(e.duracionMinutos) || 0), 0
                        )} min
                    </h3>
                    <p className="bv-secundario">
                        Podrás sustituirlos o guardar una copia en tu biblioteca desde el borrador.
                    </p>
                    {ejercicios.map((e) => (
                        <article key={e.id} className="bv-panel mb-3">
                            <div className="entrenamiento-ejercicio-cabecera">
                                <h4 className="h5 mb-0 fw-bold">{e.titulo}</h4>
                                <span className="bv-tipo">{e.duracionMinutos} min</span>
                            </div>
                            <ResumenEjercicio ejercicio={e} />
                            <p>{e.descripcion}</p>
                            <button
                                type="button"
                                className="bv-boton secundario"
                                aria-label={`Quitar ${e.titulo}`}
                                onClick={() => setEjercicios((lista) =>
                                    lista.filter((item) => item.id !== e.id)
                                )}
                            >
                                Quitar
                            </button>
                        </article>
                    ))}
                </section>
            )}

            <div className="bv-acciones justify-content-end mt-4">
                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={cancelar}
                >
                    Cancelar
                </button>

                <button type="submit" className="bv-boton">
                    Crear borrador
                </button>
            </div>
        </form>
    );
}