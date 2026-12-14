import { useEffect, useRef, useState } from "react";
import { avisarExito } from "../servicios/alertas";
import { tipos, etiqueta } from "../datos/catalogos";

function normalizar(texto) {
    return texto
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase();
}

export default function SelectorEjercicios({
    ejercicios = [],
    onAnadir,
    sustituyendo,
    onCerrar,
}) {
    const [busqueda, setBusqueda] = useState("");
    const [bloqueados, setBloqueados] = useState([]);
    const temporizadores = useRef(new Map());

    // Limpiar los temporizadores al cerrar el selector.
    useEffect(() => {
        const activos = temporizadores.current;

        return () => {
            activos.forEach((temporizador) => {
                clearTimeout(temporizador);
            });

            activos.clear();
        };
    }, []);

    function anadirEjercicio(ejercicio) {
        const id = ejercicio.id;

        // Evitar pulsaciones repetidas.
        if (temporizadores.current.has(id)) return;
        if (sustituyendo) {
            onAnadir(ejercicio);
            avisarExito("Ejercicio sustituido en la sesión.");
            return;
        }

        onAnadir(ejercicio);

        // Desactivar únicamente este ejercicio.
        setBloqueados((anteriores) => [...anteriores, id]);

        // Reactivar el botón después de 5 segundos.
        const temporizador = setTimeout(() => {
            setBloqueados((anteriores) =>
                anteriores.filter((elemento) => elemento !== id)
            );

            temporizadores.current.delete(id);
        }, 5000);

        temporizadores.current.set(id, temporizador);

        avisarExito("Ejercicio añadido a la sesión.");
    }

    const visibles = ejercicios.filter((ejercicio) =>
        normalizar(`${ejercicio.titulo} ${ejercicio.descripcion}`)
            .includes(normalizar(busqueda.trim()))
    );

    return (
        <section
            className="bv-panel"
            aria-labelledby="titulo-selector-ejercicios"
        >
            <div className="bv-fila">
                <h2 id="titulo-selector-ejercicios">
                    {sustituyendo ? `Sustituir «${sustituyendo}»` : "Añadir desde la biblioteca"}
                </h2>

                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={onCerrar}
                >
                    Cerrar
                </button>
            </div>

            <div className="bv-campo">
                <label htmlFor="buscar-ejercicio-sesion">
                    Buscar por título o descripción
                </label>

                <input
                    id="buscar-ejercicio-sesion"
                    type="search"
                    placeholder="Por ejemplo: recepción…"
                    value={busqueda}
                    onChange={(evento) => setBusqueda(evento.target.value)}
                    autoFocus
                />
            </div>

            <p className="bv-secundario" role="status">
                {visibles.length} ejercicios disponibles
            </p>

            {visibles.length === 0 ? (
                <p className="bv-secundario mb-0">
                    {ejercicios.length === 0
                        ? "Crea primero algún ejercicio en Biblioteca."
                        : "No hay ejercicios que coincidan con tu búsqueda."}
                </p>
            ) : (
                <ul className="sesion-selector-lista">
                    {visibles.map((ejercicio) => (
                        <li
                            className="sesion-selector-fila"
                            key={ejercicio.id}
                        >
                            <div>
                                <h3>{ejercicio.titulo}</h3>

                                <p className="bv-secundario">
                                    {etiqueta(tipos, ejercicio.tipo)}
                                    {" · "}
                                    {ejercicio.duracionMinutos} min
                                    {" · "}
                                    {ejercicio.jugadoresMaximos == null
                                        ? `Desde ${ejercicio.jugadoresMinimos} jugadores`
                                        : ejercicio.jugadoresMinimos === ejercicio.jugadoresMaximos
                                            ? `${ejercicio.jugadoresMinimos} jugadores`
                                            : `${ejercicio.jugadoresMinimos}–${ejercicio.jugadoresMaximos} jugadores`}
                                </p>
                            </div>
                            <button
                                type="button"
                                className="bv-boton sesion-boton-anadir"
                                disabled={bloqueados.includes(ejercicio.id)}
                                aria-label={
                                    bloqueados.includes(ejercicio.id)
                                        ? `${ejercicio.titulo} añadido`
                                        : `${sustituyendo ? "Usar" : "Añadir"} ${ejercicio.titulo}`
                                }
                                onClick={() => anadirEjercicio(ejercicio)}
                            >
                                {bloqueados.includes(ejercicio.id)
                                    ? "Añadido ✓"
                                    : sustituyendo ? "Usar este" : "Añadir"}
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </section>
    );
}