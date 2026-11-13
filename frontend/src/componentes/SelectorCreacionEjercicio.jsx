export default function SelectorCreacionEjercicio({
    onCrearManual,
    onCancelar,
}) {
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
                    <div className="bv-acciones">
                        <h3>Crear con IA</h3>
                        <span className="bv-tipo">Próximamente</span>
                    </div>

                    <p className="bv-secundario">
                        Describe qué quieres trabajar y revisa la propuesta del agente
                        antes de añadirla a tu biblioteca.
                    </p>

                    <button
                        type="button"
                        className="bv-boton"
                        disabled
                        aria-describedby="ejercicio-ia-ayuda"
                    >
                        Crear con IA
                    </button>

                    <p id="ejercicio-ia-ayuda" className="bv-secundario">
                        Disponible cuando conectemos el agente.
                    </p>
                </article>
            </div>
        </section>
    );
}