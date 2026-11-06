import { useState } from "react";
import TarjetaEjercicio from "../componentes/TarjetaEjercicio";
import FormularioEjercicio from "../componentes/FormularioEjercicio";
import { ejerciciosPrueba } from "../datos/ejerciciosPrueba";

function BibliotecaEjercicios() {
    const [ejercicios, setEjercicios] = useState(ejerciciosPrueba);
    const [mostrarFormulario, setMostrarFormulario] = useState(false);
    const [ejercicioEnEdicion, setEjercicioEnEdicion] = useState(null);
    const [mensaje, setMensaje] = useState("");

    function abrirFormulario() {
        setMensaje("");
        setEjercicioEnEdicion(null);
        setMostrarFormulario(true);
    }

    function editarEjercicio(ejercicio) {
        setMensaje("");
        setEjercicioEnEdicion(ejercicio);
        setMostrarFormulario(true);
    }

    function cerrarFormulario() {
        setMostrarFormulario(false);
        setEjercicioEnEdicion(null);
    }

    function guardarEjercicio(datos) {
        if (ejercicioEnEdicion) {
            const idEditado = ejercicioEnEdicion.id;

            setEjercicios((anteriores) =>
                anteriores.map((ejercicio) =>
                    ejercicio.id === idEditado
                        ? { ...ejercicio, ...datos }
                        : ejercicio
                )
            );

            setMensaje("Ejercicio actualizado temporalmente.");
        } else {
            setEjercicios((anteriores) => {
                // ID temporal. Cuando conectemos la API, lo generará MySQL.
                const nuevoId =
                    Math.max(0, ...anteriores.map((ejercicio) => ejercicio.id)) + 1;

                return [...anteriores, { ...datos, id: nuevoId }];
            });

            setMensaje("Ejercicio añadido temporalmente a la biblioteca.");
        }

        cerrarFormulario();
    }

    function eliminarEjercicio(ejercicio) {
        const confirmado = window.confirm(
            `¿Quieres eliminar el ejercicio "${ejercicio.titulo}"?`
        );

        if (!confirmado) {
            return;
        }

        setEjercicios((anteriores) =>
            anteriores.filter((elemento) => elemento.id !== ejercicio.id)
        );

        // Si estábamos editando ese ejercicio, cerramos su formulario.
        if (ejercicioEnEdicion?.id === ejercicio.id) {
            cerrarFormulario();
        }

        setMensaje("Ejercicio eliminado de la lista temporal.");
    }

    return (
        <main className="container py-4">
            <header className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h1>Biblioteca de ejercicios</h1>
                    <p className="text-secondary mb-0">
                        Pulsa sobre un ejercicio para consultar toda su información.
                    </p>
                </div>

                {!mostrarFormulario && (
                    <button
                        type="button"
                        className="btn btn-primary"
                        onClick={abrirFormulario}
                    >
                        Nuevo ejercicio
                    </button>
                )}
            </header>

            <div className="alert alert-info">
                Modo de prueba: los cambios solo se guardan en memoria y se pierden
                al recargar la página.
            </div>

            {mensaje && (
                <div className="alert alert-success" role="status">
                    {mensaje}
                </div>
            )}

            {mostrarFormulario && (
                <FormularioEjercicio
                    key={ejercicioEnEdicion?.id ?? "nuevo"}
                    ejercicioInicial={ejercicioEnEdicion}
                    onGuardar={guardarEjercicio}
                    onCancelar={cerrarFormulario}
                />
            )}

            <p className="text-secondary">
                Total de ejercicios: {ejercicios.length}
            </p>

            {ejercicios.length === 0 && (
                <p className="text-center text-secondary border rounded p-4">
                    Todavía no tienes ejercicios. Pulsa «Nuevo ejercicio» para crear el primero.
                </p>
            )}

            <div className="d-flex flex-column gap-3">
                {ejercicios.map((ejercicio) => (
                    <TarjetaEjercicio
                        key={ejercicio.id}
                        ejercicio={ejercicio}
                        onEditar={editarEjercicio}
                        onEliminar={eliminarEjercicio}
                    />
                ))}
            </div>
        </main>
    );
}

export default BibliotecaEjercicios;