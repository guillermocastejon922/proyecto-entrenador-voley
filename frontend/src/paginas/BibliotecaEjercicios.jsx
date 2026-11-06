import TarjetaEjercicio from "../componentes/TarjetaEjercicio";
import { ejerciciosPrueba } from "../datos/ejerciciosPrueba";

function BibliotecaEjercicios() {
    return (
        <main className="container py-4">
            <header className="mb-4">
                <h1>Biblioteca de ejercicios</h1>
                <p className="text-secondary">
                    Pulsa sobre un ejercicio para consultar toda su información.
                </p>
            </header>

            <div className="alert alert-info">
                Mostrando datos de prueba. Todavía no estamos conectados al backend.
            </div>

            <div className="d-flex flex-column gap-3">
                {ejerciciosPrueba.map((ejercicio) => (
                    <TarjetaEjercicio key={ejercicio.id} ejercicio={ejercicio} />
                ))}
            </div>
        </main>
    );
}

export default BibliotecaEjercicios;