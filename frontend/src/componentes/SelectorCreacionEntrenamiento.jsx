export default function SelectorCreacionEntrenamiento({
    onCrearManual,
    onVolver,
}) {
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
                    <div className="sesion-opcion-titulo">
                        <h2>Crear con IA</h2>

                        <span className="bv-tipo">Próximamente</span>
                    </div>

                    <p className="bv-secundario">
                        El agente preparará una propuesta según tu equipo y tus
                        objetivos.
                    </p>

                    <ul>
                        <li>Indica el tiempo y los jugadores.</li>
                        <li>Define el nivel y los materiales.</li>
                        <li>Revisa y modifica la propuesta.</li>
                    </ul>

                    <button
                        type="button"
                        className="bv-boton"
                        disabled
                        aria-describedby="sesion-ia-disponibilidad"
                    >
                        Crear con IA
                    </button>

                    <p
                        id="sesion-ia-disponibilidad"
                        className="bv-secundario sesion-opcion-nota"
                    >
                        Disponible cuando conectemos el agente.
                    </p>
                </article>
            </div>

            <p className="bv-secundario sesion-selector-nota">
                Ambas opciones llevarán al mismo editor de entrenamiento.
            </p>
        </section>
    );
}