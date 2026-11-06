import { useState } from "react";

const objetivosDisponibles = [
    { codigo: "RECEPCION", nombre: "Recepción" },
    { codigo: "SAQUE", nombre: "Saque" },
    { codigo: "DEFENSA", nombre: "Defensa" },
    { codigo: "COLOCACION", nombre: "Colocación" },
    { codigo: "ATAQUE", nombre: "Ataque" },
    { codigo: "BLOQUEO", nombre: "Bloqueo" },
    { codigo: "PREPARACION_FISICA", nombre: "Preparación física" },
];

function FormularioEjercicio({
    ejercicioInicial,
    onGuardar,
    onCancelar,
}) {
    const [formulario, setFormulario] = useState({
        titulo: ejercicioInicial?.titulo ?? "",
        descripcion: ejercicioInicial?.descripcion ?? "",
        tipo: ejercicioInicial?.tipo ?? "ANALITICO",
        objetivos: ejercicioInicial?.objetivos ?? [],
        duracionMinutos: ejercicioInicial?.duracionMinutos ?? "",
        jugadoresMinimos: ejercicioInicial?.jugadoresMinimos ?? "",
        material: ejercicioInicial?.material ?? "",
    });

    const [error, setError] = useState("");

    function cambiarCampo(evento) {
        const { name, value } = evento.target;

        setFormulario((anterior) => ({
            ...anterior,
            [name]: value,
        }));
    }

    function cambiarObjetivo(evento) {
        const { value, checked } = evento.target;

        setFormulario((anterior) => ({
            ...anterior,
            objetivos: checked
                ? [...anterior.objetivos, value]
                : anterior.objetivos.filter((objetivo) => objetivo !== value),
        }));
    }

    function guardar(evento) {
        evento.preventDefault();
        setError("");

        if (!formulario.titulo.trim() || !formulario.descripcion.trim()) {
            setError("El título y la descripción no pueden estar en blanco.");
            return;
        }

        if (formulario.objetivos.length === 0) {
            setError("Selecciona al menos un objetivo.");
            return;
        }

        const duracion = Number(formulario.duracionMinutos);
        const jugadores = Number(formulario.jugadoresMinimos);

        if (
            !Number.isInteger(duracion) ||
            duracion < 1 ||
            !Number.isInteger(jugadores) ||
            jugadores < 1
        ) {
            setError("La duración y los jugadores deben ser enteros mayores que cero.");
            return;
        }

        onGuardar({
            ...formulario,
            titulo: formulario.titulo.trim(),
            descripcion: formulario.descripcion.trim(),
            material: formulario.material.trim(),
            duracionMinutos: duracion,
            jugadoresMinimos: jugadores,
        });
    }

    return (
        <section className="card shadow-sm mb-4" aria-labelledby="titulo-formulario">
            <div className="card-body">
                <h2 id="titulo-formulario" className="h4 mb-3">
                    {ejercicioInicial ? "Editar ejercicio" : "Nuevo ejercicio"}
                </h2>

                <form onSubmit={guardar}>
                    {error && (
                        <div className="alert alert-danger" role="alert">
                            {error}
                        </div>
                    )}

                    <div className="mb-3">
                        <label htmlFor="titulo" className="form-label">
                            Título
                        </label>
                        <input
                            id="titulo"
                            name="titulo"
                            className="form-control"
                            value={formulario.titulo}
                            onChange={cambiarCampo}
                            required
                        />
                    </div>

                    <div className="mb-3">
                        <label htmlFor="descripcion" className="form-label">
                            Descripción
                        </label>
                        <textarea
                            id="descripcion"
                            name="descripcion"
                            className="form-control"
                            rows={4}
                            value={formulario.descripcion}
                            onChange={cambiarCampo}
                            required
                        />
                    </div>

                    <div className="row g-3 mb-3">
                        <div className="col-12 col-md-4">
                            <label htmlFor="tipo" className="form-label">
                                Tipo
                            </label>
                            <select
                                id="tipo"
                                name="tipo"
                                className="form-select"
                                value={formulario.tipo}
                                onChange={cambiarCampo}
                            >
                                <option value="ANALITICO">Analítico</option>
                                <option value="SINTETICO">Sintético</option>
                                <option value="GLOBAL">Global</option>
                            </select>
                        </div>

                        <div className="col-12 col-md-4">
                            <label htmlFor="duracionMinutos" className="form-label">
                                Duración (minutos)
                            </label>
                            <input
                                id="duracionMinutos"
                                name="duracionMinutos"
                                type="number"
                                min="1"
                                step="1"
                                className="form-control"
                                value={formulario.duracionMinutos}
                                onChange={cambiarCampo}
                                required
                            />
                        </div>

                        <div className="col-12 col-md-4">
                            <label htmlFor="jugadoresMinimos" className="form-label">
                                Jugadores mínimos
                            </label>
                            <input
                                id="jugadoresMinimos"
                                name="jugadoresMinimos"
                                type="number"
                                min="1"
                                step="1"
                                className="form-control"
                                value={formulario.jugadoresMinimos}
                                onChange={cambiarCampo}
                                required
                            />
                        </div>
                    </div>

                    <fieldset className="mb-3">
                        <legend className="fs-6">Objetivos (elige al menos uno)</legend>

                        <div className="d-flex flex-wrap gap-3">
                            {objetivosDisponibles.map((objetivo) => (
                                <div className="form-check" key={objetivo.codigo}>
                                    <input
                                        id={`objetivo-${objetivo.codigo}`}
                                        type="checkbox"
                                        className="form-check-input"
                                        value={objetivo.codigo}
                                        checked={formulario.objetivos.includes(objetivo.codigo)}
                                        onChange={cambiarObjetivo}
                                    />
                                    <label
                                        htmlFor={`objetivo-${objetivo.codigo}`}
                                        className="form-check-label"
                                    >
                                        {objetivo.nombre}
                                    </label>
                                </div>
                            ))}
                        </div>
                    </fieldset>

                    <div className="mb-3">
                        <label htmlFor="material" className="form-label">
                            Material (opcional)
                        </label>
                        <input
                            id="material"
                            name="material"
                            className="form-control"
                            value={formulario.material}
                            onChange={cambiarCampo}
                        />
                    </div>

                    <div className="d-flex gap-2">
                        <button type="submit" className="btn btn-primary">
                            {ejercicioInicial ? "Guardar cambios" : "Guardar ejercicio"}
                        </button>

                        <button
                            type="button"
                            className="btn btn-outline-secondary"
                            onClick={onCancelar}
                        >
                            Cancelar
                        </button>
                    </div>
                </form>
            </div>
        </section>
    );
}

export default FormularioEjercicio;