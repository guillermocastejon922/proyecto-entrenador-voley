import ImportarSesion from "../componentes/ImportarSesion";
import { useState } from "react";
import FormularioEntrenamiento from "../componentes/FormularioEntrenamiento";
import DetalleEntrenamiento from "./DetalleEntrenamiento";
import "./BibliotecaEjercicios.css";
import "./Entrenamientos.css";
import SelectorCreacionEntrenamiento from "../componentes/SelectorCreacionEntrenamiento";

export default function Entrenamientos({
    tema,
    entrenamientos = [],
    onCrearEntrenamiento, onImportarSesion,
    onGuardarSesion,
    onEliminar, onCopia, estadoBiblioteca,
    ejerciciosBiblioteca,
    onActualizarEntrenamiento,
    onCambiosPendientes,
}) {
    const [propuestaIA, setPropuestaIA] = useState(null);
    const [mostrarFormulario, setMostrarFormulario] = useState(false);
    const [mostrarOpciones, setMostrarOpciones] = useState(false);
    const [entrenamientoId, setEntrenamientoId] = useState(null);

    const seleccionado = entrenamientos.find(
        (entrenamiento) => entrenamiento.id === entrenamientoId
    );

    function calcularDuracion(ejercicios = []) {
        return ejercicios.reduce(
            (total, ejercicio) =>
                total + (Number(ejercicio.duracionMinutos) || 0),
            0
        );
    }


    function duplicarEntrenamiento(entrenamiento) {
        // Crear una copia independiente del entrenamiento.
        const copia = structuredClone(entrenamiento);

        // Asignar un identificador nuevo.
        copia.id = crypto.randomUUID();
        copia.titulo = `${entrenamiento.titulo.slice(0, 192)} (copia)`;

        // Cada ejercicio también tendrá un ID independiente.
        copia.ejercicios = (entrenamiento.ejercicios ?? []).map(
            (ejercicio) => ({
                ...structuredClone(ejercicio),
                id: crypto.randomUUID(),
            })
        );

        // Añadir el entrenamiento copiado al listado.
        onCrearEntrenamiento(copia);

        // Abrir directamente el detalle de la copia.
        setEntrenamientoId(copia.id);
    }


    return (
        <div className="vc-pagina entrenamientos" data-tema={tema}>
            <main className="bv-contenido">
                {seleccionado ? (
                    <DetalleEntrenamiento
                        entrenamiento={seleccionado}
                        onEliminar={(id) => {
                            onEliminar(id);
                            setEntrenamientoId(null);
                        }}
                        estadoBiblioteca={estadoBiblioteca}
                        onCopia={onCopia}
                        onGuardarSesion={onGuardarSesion}
                        ejerciciosBiblioteca={ejerciciosBiblioteca}
                        onActualizar={(actualizar) =>
                            onActualizarEntrenamiento(seleccionado.id, actualizar)
                        }
                        onVolver={() => setEntrenamientoId(null)}
                        onCambiosPendientes={onCambiosPendientes}
                    />
                ) : mostrarOpciones ? (
                    <SelectorCreacionEntrenamiento
                        onPropuestaGenerada={(propuesta) => {
                            setPropuestaIA(propuesta);
                            setMostrarOpciones(false);
                            setMostrarFormulario(true);
                        }}
                        onCrearManual={() => {
                            setPropuestaIA(null);
                            setMostrarOpciones(false);
                            setMostrarFormulario(true);
                        }}
                        onVolver={() => setMostrarOpciones(false)}
                    />
                ) : (
                    <>
                        <header className="bv-presentacion">
                            <div>
                                <p className="bv-antetitulo">
                                    PREPARA TU PRÓXIMA SESIÓN
                                </p>

                                <h1>Entrenamientos</h1>

                                <p className="bv-secundario">
                                    Organiza tus sesiones y prepara los ejercicios de cada día.
                                </p>
                            </div>

                            {!mostrarFormulario && (
                                <button
                                    type="button"
                                    className="bv-boton"
                                    onClick={() => setMostrarOpciones(true)}
                                >
                                    + Nuevo entrenamiento
                                </button>
                            )}
                        </header>

                        {!mostrarFormulario && !mostrarOpciones && (
                            <ImportarSesion onImportar={sesion => {
                                onImportarSesion(sesion);
                                setEntrenamientoId(sesion.id);
                            }} />
                        )}
                        {entrenamientos.some(s => s.pendiente) && (
                            <p className="bv-aviso">Hay cambios sin guardar. Abre la sesión y pulsa «Guardar sesión» antes de salir.</p>
                        )}

                        {mostrarFormulario ? (
                            <section
                                className="bv-panel bv-formulario"
                                aria-labelledby="titulo-formulario-entrenamiento"
                            >
                                <FormularioEntrenamiento
                                    propuesta={propuestaIA}
                                    onGuardar={(nuevo) => {
                                        onCrearEntrenamiento(nuevo);
                                        setEntrenamientoId(nuevo.id);
                                        setPropuestaIA(null);
                                        setMostrarFormulario(false);
                                    }}
                                    onCancelar={() => {
                                        setPropuestaIA(null);
                                        setMostrarFormulario(false);
                                    }}
                                    onCambiosPendientes={onCambiosPendientes}
                                />
                            </section>
                        ) : entrenamientos.length === 0 ? (
                            <section className="bv-panel bv-vacio">
                                <h2>Todavía no hay entrenamientos</h2>

                                <p className="bv-secundario mt-3 mb-0">
                                    Pulsa «Nuevo entrenamiento» para preparar tu primera sesión.
                                </p>
                            </section>
                        ) : (
                            <div className="entrenamientos-lista">
                                {entrenamientos.map((entrenamiento) => (
                                    <article
                                        className="bv-panel entrenamiento-tarjeta"
                                        key={entrenamiento.id}
                                    >
                                        <div className="bv-etiquetas">
                                            <span className="bv-tipo" data-pendiente={entrenamiento.pendiente}>
                                                {!entrenamiento.idServidor ? "Borrador"
                                                    : entrenamiento.pendiente ? "Cambios pendientes" : "Guardada"}
                                            </span>
                                        </div>

                                        <h2>{entrenamiento.titulo}</h2>

                                        <time
                                            className="bv-secundario"
                                            dateTime={entrenamiento.fecha}
                                        >
                                            {new Intl.DateTimeFormat("es-ES", { dateStyle: "long" })
                                                .format(new Date(entrenamiento.fecha + "T12:00:00"))}
                                        </time>

                                        <p className="entrenamiento-resumen">
                                            {entrenamiento.objetivos}
                                        </p>

                                        <div className="entrenamiento-pie">
                                            <div className="entrenamiento-datos bv-secundario">
                                                <span>
                                                    {entrenamiento.ejercicios.length} ejercicios
                                                </span>

                                                <span>
                                                    {calcularDuracion(entrenamiento.ejercicios)} min
                                                </span>
                                            </div>

                                            <button
                                                type="button"
                                                className="bv-boton secundario"
                                                onClick={() => duplicarEntrenamiento(entrenamiento)}
                                                aria-label={`Duplicar entrenamiento: ${entrenamiento.titulo}`}
                                            >
                                                Duplicar
                                            </button>

                                            <button
                                                type="button"
                                                className="bv-boton"
                                                onClick={() =>
                                                    setEntrenamientoId(entrenamiento.id)
                                                }
                                                aria-label={`Ver entrenamiento: ${entrenamiento.titulo}`}
                                            >
                                                Ver entrenamiento
                                            </button>
                                        </div>
                                    </article>
                                ))}
                            </div>
                        )}
                    </>
                )}
            </main>
        </div>
    );
}