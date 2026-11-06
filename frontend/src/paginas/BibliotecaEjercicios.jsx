import { useState } from "react";
import TarjetaEjercicio from "../componentes/TarjetaEjercicio";
import FormularioEjercicio from "../componentes/FormularioEjercicio";
import { ejerciciosPrueba } from "../datos/ejerciciosPrueba";

function BibliotecaEjercicios() {
    const [ejercicios, setEjercicios] = useState(ejerciciosPrueba);
    const [mostrarFormulario, setMostrarFormulario] = useState(false);
    const [mensaje, setMensaje] = useState("");

    function abrirFormulario() {
        setMensaje("");
        setMostrarFormulario(true);
    }

    function guardarEjercicio(datos) {
        setEjercicios((anteriores) => {
            // ID temporal. Cuando conectemos la API, lo generará MySQL.
            const nuevoId =
                Math.max(0, ...anteriores.map((ejercicio) => ejercicio.id)) + 1;

            const nuevoEjercicio = {
                ...datos,
                id: nuevoId,
            };

            return [...anteriores, nuevoEjercicio];
        });

        setMostrarFormulario(false);
        setMensaje("Ejercicio añadido temporalmente a la biblioteca.");
    }

    function cancelarFormulario() {
        setMostrarFormulario(false);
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
                    onGuardar={guardarEjercicio}
                    onCancelar={cancelarFormulario}
                />
            )}

            <p className="text-secondary">
                Total de ejercicios: {ejercicios.length}
            </p>

            <div className="d-flex flex-column gap-3">
                {ejercicios.map((ejercicio) => (
                    <TarjetaEjercicio key={ejercicio.id} ejercicio={ejercicio} />
                ))}
            </div>
        </main>
    );
}

export default BibliotecaEjercicios;