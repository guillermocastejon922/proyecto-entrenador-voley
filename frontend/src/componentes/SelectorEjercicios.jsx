import { useState } from "react";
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
    onCerrar,
}) {
    const [busqueda, setBusqueda] = useState("");
    const [aviso, setAviso] = useState("");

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
                    Añadir desde la biblioteca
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
                {aviso || `${visibles.length} ejercicios disponibles`}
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
                                className="bv-boton"
                                aria-label={`Añadir ${ejercicio.titulo}`}
                                onClick={() => {
                                    onAnadir(ejercicio);
                                    setAviso(`Añadido: ${ejercicio.titulo}.`);
                                }}
                            >
                                Añadir
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </section>
    );
}