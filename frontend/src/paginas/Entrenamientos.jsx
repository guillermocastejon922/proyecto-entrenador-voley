import { useState } from "react";
import FormularioEntrenamiento from "../componentes/FormularioEntrenamiento";
import BotonTema from "../componentes/BotonTema";
import DetalleEntrenamiento from "./DetalleEntrenamiento";
import "./BibliotecaEjercicios.css";
import "./Entrenamientos.css";
import SelectorCreacionEntrenamiento from "../componentes/SelectorCreacionEntrenamiento";
import Marca from "../componentes/Marca";

export default function Entrenamientos({
    tema,
    entrenamientos = [],
    onCrearEntrenamiento,
    onCambiarTema,
    onAbrirBiblioteca,
    onVolver,
    ejerciciosBiblioteca,
    onActualizarEntrenamiento,
    onCambiosPendientes,
}) {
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

    return (
        <div className="biblioteca entrenamientos" data-tema={tema}>
            <header className="bv-cabecera">
                <Marca tema={tema} className="bv-marca" />

                <nav className="bv-acciones" aria-label="Navegación principal">
                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={onAbrirBiblioteca}
                    >
                        Biblioteca
                    </button>

                    <button
                        type="button"
                        className="bv-boton"
                        aria-current="page"
                        onClick={() => {
                            setEntrenamientoId(null);
                            setMostrarOpciones(false);
                        }}
                    >
                        Entrenamientos
                    </button>
                </nav>

                <div className="bv-acciones">
                    <BotonTema
                        tema={tema}
                        onCambiarTema={onCambiarTema}
                    />

                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={onVolver}
                    >
                        Volver a Biblioteca
                    </button>
                </div>
            </header>

            <main className="bv-contenido">
                {seleccionado ? (
                    <DetalleEntrenamiento
                        entrenamiento={seleccionado}
                        ejerciciosBiblioteca={ejerciciosBiblioteca}
                        onActualizar={(actualizar) =>
                            onActualizarEntrenamiento(seleccionado.id, actualizar)
                        }
                        onVolver={() => setEntrenamientoId(null)}
                    />
                ) : mostrarOpciones ? (
                    <SelectorCreacionEntrenamiento
                        onCrearManual={() => {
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

                        <p className="bv-aviso">
                            <strong>Borradores de prueba.</strong> Se conservan al cambiar
                            de pantalla, pero se pierden al recargar.
                        </p>

                        {mostrarFormulario ? (
                            <section
                                className="bv-panel bv-formulario"
                                aria-labelledby="titulo-formulario-entrenamiento"
                            >
                                <FormularioEntrenamiento
                                    onGuardar={(nuevo) => {
                                        onCrearEntrenamiento(nuevo);
                                        setMostrarFormulario(false);
                                    }}
                                    onCancelar={() => setMostrarFormulario(false)}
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
                                            <span className="bv-tipo">Borrador de prueba</span>
                                        </div>

                                        <h2>{entrenamiento.titulo}</h2>

                                        <time
                                            className="bv-secundario"
                                            dateTime={entrenamiento.fecha}
                                        >
                                            {entrenamiento.fecha.split("-").reverse().join("/")}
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