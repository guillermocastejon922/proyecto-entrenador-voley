import { useRef, useState } from "react";
import TarjetaEjercicio from "../componentes/TarjetaEjercicio";
import FormularioEjercicio from "../componentes/FormularioEjercicio";
import { ejerciciosPrueba } from "../datos/ejerciciosPrueba";
import { tipos, objetivos, materiales } from "../datos/catalogos";
import "./BibliotecaEjercicios.css";
import { confirmarEliminacion, avisarExito } from "../servicios/alertas";

const filtrosVacios = {
    texto: "",
    tipo: "",
    objetivo: "",
    jugadores: "",
    material: "",
};

function normalizar(texto) {
    return texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
}

export default function BibliotecaEjercicios({ tema, onCambiarTema, onVolver }) {
    const [ejercicios, setEjercicios] = useState(ejerciciosPrueba);
    const [mostrarFormulario, setMostrarFormulario] = useState(false);
    const [ejercicioEnEdicion, setEjercicioEnEdicion] = useState(null);
    const [filtros, setFiltros] = useState(filtrosVacios);
    const siguienteId = useRef(4);
    const zonaFormulario = useRef(null);

    function abrirFormulario(ejercicio = null) {
        setEjercicioEnEdicion(ejercicio);
        setMostrarFormulario(true);

        // Esperamos a que React pinte el formulario antes de mover el foco.
        requestAnimationFrame(() => {
            zonaFormulario.current?.querySelector("#titulo")?.focus();
        });
    }

    function cerrarFormulario() {
        setMostrarFormulario(false);
        setEjercicioEnEdicion(null);
    }

    function guardarEjercicio(datos) {
        if (ejercicioEnEdicion) {
            setEjercicios((anteriores) =>
                anteriores.map((ejercicio) =>
                    ejercicio.id === ejercicioEnEdicion.id
                        ? { ...datos, id: ejercicio.id }
                        : ejercicio
                )
            );
            void avisarExito("Ejercicio actualizado en la biblioteca de prueba.");
        } else {
            // Identificador exclusivo del modo de prueba.
            const nuevo = { ...datos, id: siguienteId.current++ };
            setEjercicios((anteriores) => [...anteriores, nuevo]);
            void avisarExito("Ejercicio creado en la biblioteca de prueba.");
        }

        cerrarFormulario();
    }

    async function eliminarEjercicio(ejercicio) {
        const confirmado = await confirmarEliminacion(ejercicio.titulo);

        if (!confirmado) return;

        setEjercicios((anteriores) =>
            anteriores.filter((elemento) => elemento.id !== ejercicio.id)
        );

        if (ejercicioEnEdicion?.id === ejercicio.id) {
            cerrarFormulario();
        }

        void avisarExito("Ejercicio eliminado de la biblioteca de prueba.");
    }

    function cambiarFiltro(evento) {
        const { name, value } = evento.target;
        setFiltros((anteriores) => ({ ...anteriores, [name]: value }));
    }

    const jugadores = Number(filtros.jugadores);
    const jugadoresValidos = filtros.jugadores === "" ||
        (Number.isInteger(jugadores) && jugadores > 0);

    const visibles = ejercicios.filter((ejercicio) => {
        const textoCoincide = normalizar(
            `${ejercicio.titulo} ${ejercicio.descripcion}`
        ).includes(normalizar(filtros.texto.trim()));

        const jugadoresCoinciden = filtros.jugadores === "" || (
            jugadoresValidos &&
            jugadores >= ejercicio.jugadoresMinimos &&
            (ejercicio.jugadoresMaximos == null ||
                jugadores <= ejercicio.jugadoresMaximos)
        );

        return textoCoincide &&
            (!filtros.tipo || ejercicio.tipo === filtros.tipo) &&
            (!filtros.objetivo || ejercicio.objetivos.includes(filtros.objetivo)) &&
            jugadoresCoinciden &&
            (!filtros.material || ejercicio.material.some(
                (material) => material.nombre === filtros.material
            ));
    });

    const hayFiltros = Object.values(filtros).some((valor) => valor !== "");

    return (
        <div className="biblioteca" data-tema={tema}>
            <header className="bv-cabecera">
                <span className="bv-marca">VolleyCoach</span>
                <div className="bv-acciones">
                    <button className="bv-boton secundario" onClick={onCambiarTema}>
                        Modo {tema === "claro" ? "oscuro" : "claro"}
                    </button>
                    <button className="bv-boton secundario" onClick={onVolver}>
                        Volver al acceso
                    </button>
                </div>
            </header>

            <main className="bv-contenido">
                <header className="bv-presentacion">
                    <div>
                        <p className="bv-antetitulo">TU PRÓXIMO ENTRENAMIENTO EMPIEZA AQUÍ</p>
                        <h1>Biblioteca de ejercicios</h1>
                        <p className="bv-secundario">
                            Encuentra una idea, adáptala a tu equipo y vuelve a la pista.
                        </p>
                    </div>
                    <button className="bv-boton" onClick={() => abrirFormulario()}>
                        + Nuevo ejercicio
                    </button>
                </header>

                <p className="bv-aviso">
                    <strong>Biblioteca de prueba.</strong> Los cambios se pierden al
                    recargar o salir de esta pantalla.
                </p>


                <div ref={zonaFormulario}>
                    {mostrarFormulario && (
                        <FormularioEjercicio
                            key={ejercicioEnEdicion?.id ?? "nuevo"}
                            ejercicioInicial={ejercicioEnEdicion}
                            onGuardar={guardarEjercicio}
                            onCancelar={cerrarFormulario}
                        />
                    )}
                </div>

                <section className="bv-panel" aria-labelledby="titulo-filtros">
                    <div className="bv-fila">
                        <h2 id="titulo-filtros">Encuentra tu ejercicio</h2>
                        {hayFiltros && (
                            <button
                                className="bv-boton secundario"
                                onClick={() => setFiltros({ ...filtrosVacios })}
                            >
                                Limpiar filtros
                            </button>
                        )}
                    </div>

                    <div className="bv-campo">
                        <label htmlFor="buscar">Buscar por título o descripción</label>
                        <input
                            id="buscar"
                            name="texto"
                            type="search"
                            placeholder="Por ejemplo: recepción, parejas, zona 4…"
                            value={filtros.texto}
                            onChange={cambiarFiltro}
                        />
                    </div>

                    <div className="bv-grid-formulario">
                        {[
                            ["tipo", "Tipo", tipos, "Todos los tipos"],
                            ["objetivo", "Objetivo", objetivos, "Todos los objetivos"],
                            ["material", "Material utilizado", materiales, "Cualquier material"],
                        ].map(([campo, titulo, catalogo, opcion]) => (
                            <div className="bv-campo" key={campo}>
                                <label htmlFor={`filtro-${campo}`}>{titulo}</label>
                                <select
                                    id={`filtro-${campo}`}
                                    name={campo}
                                    value={filtros[campo]}
                                    onChange={cambiarFiltro}
                                >
                                    <option value="">{opcion}</option>
                                    {catalogo.map((elemento) => (
                                        <option key={elemento.codigo} value={elemento.codigo}>
                                            {elemento.nombre}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        ))}

                        <div className="bv-campo">
                            <label htmlFor="filtro-jugadores">Jugadores disponibles</label>
                            <input
                                id="filtro-jugadores"
                                name="jugadores"
                                type="number"
                                min="1"
                                step="1"
                                inputMode="numeric"
                                placeholder="Sin filtrar"
                                value={filtros.jugadores}
                                onChange={cambiarFiltro}
                                aria-invalid={!jugadoresValidos}
                                aria-describedby={!jugadoresValidos ? "filtro-jugadores-error" : undefined}
                            />
                            {!jugadoresValidos && (
                                <p className="bv-error" id="filtro-jugadores-error">
                                    Introduce un entero mayor que cero.
                                </p>
                            )}
                        </div>
                    </div>
                </section>

                <div className="bv-resultados">
                    <h2>Tus ejercicios</h2>
                    <span className="bv-secundario" role="status">
                        {visibles.length} de {ejercicios.length} ejercicios
                    </span>
                </div>

                {visibles.length === 0 ? (
                    <section className="bv-panel bv-vacio">
                        <h3>
                            {ejercicios.length === 0
                                ? "Tu biblioteca empieza aquí"
                                : "No hay ejercicios con estos filtros"}
                        </h3>
                        <p className="bv-secundario">
                            {ejercicios.length === 0
                                ? "Crea tu primer ejercicio con el botón superior."
                                : "Prueba otra búsqueda o limpia los filtros."}
                        </p>
                    </section>
                ) : (
                    <div className="bv-listado">
                        {visibles.map((ejercicio) => (
                            <TarjetaEjercicio
                                key={ejercicio.id}
                                ejercicio={ejercicio}
                                onEditar={abrirFormulario}
                                onEliminar={eliminarEjercicio}
                            />
                        ))}
                    </div>
                )}
            </main>
        </div>
    );
}