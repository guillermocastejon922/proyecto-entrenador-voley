const etiquetasTipos = {
    ANALITICO: "Analítico",
    SINTETICO: "Sintético",
    GLOBAL: "Global",
};

const etiquetasObjetivos = {
    RECEPCION: "Recepción",
    SAQUE: "Saque",
    DEFENSA: "Defensa",
    COLOCACION: "Colocación",
    ATAQUE: "Ataque",
    BLOQUEO: "Bloqueo",
    PREPARACION_FISICA: "Preparación física",
};

function TarjetaEjercicio({ ejercicio, onEditar, onEliminar }) {
    return (
        <details className="ejercicio-desplegable border rounded bg-white shadow-sm">
            <summary className="p-3">
                <div className="ejercicio-resumen">
                    <h2 className="h5 mb-0">{ejercicio.titulo}</h2>

                    <div className="d-flex flex-wrap align-items-center gap-2">
                        <span className="badge text-bg-primary">
                            {etiquetasTipos[ejercicio.tipo] ?? ejercicio.tipo}
                        </span>

                        <span className="text-secondary">
                            {ejercicio.duracionMinutos} min
                        </span>
                    </div>
                </div>
            </summary>

            <div className="p-3 border-top">
                <h3 className="h6">Descripción</h3>
                <p className="ejercicio-descripcion">{ejercicio.descripcion}</p>

                <h3 className="h6">Objetivos</h3>
                <div className="d-flex flex-wrap gap-2 mb-3">
                    {ejercicio.objetivos.map((objetivo) => (
                        <span key={objetivo} className="badge text-bg-secondary">
                            {etiquetasObjetivos[objetivo] ?? objetivo}
                        </span>
                    ))}
                </div>

                <p className="mb-2">
                    <strong>Jugadores mínimos:</strong> {ejercicio.jugadoresMinimos}
                </p>

                <p className="mb-0">
                    <strong>Material:</strong>{" "}
                    {ejercicio.material || "Sin material indicado"}
                </p>

                <div className="d-flex flex-wrap gap-2 mt-3">
                    <button
                        type="button"
                        className="btn btn-outline-primary"
                        onClick={() => onEditar(ejercicio)}
                    >
                        Editar ejercicio
                    </button>

                    <button
                        type="button"
                        className="btn btn-outline-danger"
                        onClick={() => onEliminar(ejercicio)}
                    >
                        Eliminar ejercicio
                    </button>
                </div>

                {/* Aquí incorporaremos la pizarra cuando acordemos
            el formato del dibujo con Guille e Iván. */}
            </div>
        </details>
    );
}

export default TarjetaEjercicio;