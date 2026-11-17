import { useState } from "react";
import { confirmarDescarte } from "../servicios/alertas";
import useCambiosSinGuardar from "../hooks/useCambiosSinGuardar";

export default function FormularioEntrenamiento({
    onGuardar,
    onCancelar,
    onCambiosPendientes,
}) {
    const [titulo, setTitulo] = useState("");
    const [fecha, setFecha] = useState("");
    const [objetivos, setObjetivos] = useState("");
    const [error, setError] = useState("");
    const hayCambios = Boolean(titulo || fecha || objetivos);
    useCambiosSinGuardar(hayCambios, onCambiosPendientes);

    function guardar(evento) {
        evento.preventDefault();

        if (!titulo.trim() || !fecha || !objetivos.trim()) {
            setError("Completa el nombre, la fecha y los objetivos.");
            return;
        }

        // Modelo provisional del frontend.
        onGuardar({
            id: crypto.randomUUID(),
            titulo: titulo.trim(),
            fecha,
            objetivos: objetivos.trim(),
            ejercicios: [],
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
                    Nuevo entrenamiento
                </h2>
            </div>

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
                            id="sesion-titulo"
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
                    id="sesion-objetivos"
                    rows={3}
                    value={objetivos}
                    onChange={(evento) => setObjetivos(evento.target.value)}
                    aria-describedby="sesion-ayuda"
                    required
                />
            </div>

            <p id="sesion-ayuda" className="bv-secundario">
                Describe qué quieres trabajar con el equipo. Después
                incorporaremos los ejercicios y calcularemos la duración.
            </p>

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