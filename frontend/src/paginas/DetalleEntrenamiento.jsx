import { useEffect, useRef } from "react";

export default function DetalleEntrenamiento({
    entrenamiento,
    onVolver,
}) {
    const tituloRef = useRef(null);
    const ejercicios = entrenamiento.ejercicios ?? [];

    const duracionTotal = ejercicios.reduce(
        (total, ejercicio) =>
            total + (Number(ejercicio.duracionMinutos) || 0),
        0
    );

    useEffect(() => {
        tituloRef.current?.focus();
    }, [entrenamiento.id]);

    return (
        <div className="entrenamiento-detalle">
            <div>
                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={onVolver}
                >
                    Volver a entrenamientos
                </button>
            </div>

            <header>
                <p className="bv-antetitulo">DETALLE DE LA SESIÓN</p>

                <h1 ref={tituloRef} tabIndex={-1}>
                    {entrenamiento.titulo}
                </h1>

                <div className="entrenamiento-datos bv-secundario">
                    <time dateTime={entrenamiento.fecha}>
                        {entrenamiento.fecha.split("-").reverse().join("/")}
                    </time>

                    <span>{ejercicios.length} ejercicios</span>
                    <span>{duracionTotal} min</span>
                </div>
            </header>

            <p className="bv-aviso">
                <strong>Borrador de prueba.</strong> Se perderá al recargar la página.
            </p>

            <section
                className="bv-panel"
                aria-labelledby="titulo-objetivos-sesion"
            >
                <h2 id="titulo-objetivos-sesion">Objetivos de la sesión</h2>

                <p className="entrenamiento-texto mt-3 mb-0">
                    {entrenamiento.objetivos}
                </p>
            </section>

            <section aria-labelledby="titulo-ejercicios-sesion">
                <h2 id="titulo-ejercicios-sesion" className="mb-3">
                    Ejercicios del entrenamiento
                </h2>

                {ejercicios.length === 0 ? (
                    <div className="bv-panel bv-vacio">
                        <h3 className="h5">Esta sesión todavía no tiene ejercicios</h3>

                        <p className="bv-secundario mt-3 mb-0">
                            El siguiente paso será incorporar ejercicios de la biblioteca,
                            ordenar la sesión y ajustar sus tiempos.
                        </p>
                    </div>
                ) : (
                    <ol className="entrenamiento-ejercicios">
                        {ejercicios.map((ejercicio, indice) => (
                            <li
                                className="bv-panel entrenamiento-ejercicio"
                                key={ejercicio.id ?? indice}
                            >
                                <span className="entrenamiento-numero" aria-hidden="true">
                                    {String(indice + 1).padStart(2, "0")}
                                </span>

                                <div className="entrenamiento-ejercicio-contenido">
                                    <div className="entrenamiento-ejercicio-cabecera">
                                        <h3 className="h5 mb-0">{ejercicio.titulo}</h3>

                                        <span className="bv-tipo">
                                            {Number(ejercicio.duracionMinutos) || 0} min
                                        </span>
                                    </div>

                                    <p className="entrenamiento-texto mt-3 mb-0">
                                        {ejercicio.descripcion || "Sin descripción."}
                                    </p>
                                </div>
                            </li>
                        ))}
                    </ol>
                )}
            </section>
        </div>
    );
}