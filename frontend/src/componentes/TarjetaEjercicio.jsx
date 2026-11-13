import { tipos, objetivos, materiales, etiqueta } from "../datos/catalogos";

export default function TarjetaEjercicio({ ejercicio, onEditar, onDuplicar, onEliminar }) {
    const jugadores = ejercicio.jugadoresMaximos == null
        ? `${ejercicio.jugadoresMinimos}+ jugadores`
        : ejercicio.jugadoresMinimos === ejercicio.jugadoresMaximos
            ? `${ejercicio.jugadoresMinimos} jugadores`
            : `${ejercicio.jugadoresMinimos}–${ejercicio.jugadoresMaximos} jugadores`;

    return (
        <details className="bv-ejercicio">
            <summary>
                <span className="bv-tarjeta-superior">
                    <span className="bv-tipo">{etiqueta(tipos, ejercicio.tipo)}</span>
                    <span className="bv-desplegar" aria-hidden="true">+</span>
                </span>

                <span className="bv-titulo-ejercicio">{ejercicio.titulo}</span>

                <span className="bv-metadatos">
                    <span>{ejercicio.duracionMinutos} min</span>
                    <span>{jugadores}</span>
                </span>

                <span className="bv-etiquetas">
                    {ejercicio.objetivos.map((codigo) => (
                        <span className="bv-etiqueta" key={codigo}>
                            {etiqueta(objetivos, codigo)}
                        </span>
                    ))}
                </span>
            </summary>

            <div className="bv-detalle">
                <h3>Cómo se realiza</h3>
                <p className="bv-descripcion">{ejercicio.descripcion}</p>

                <h3>Material necesario</h3>
                {ejercicio.material.length === 0 ? (
                    <p className="bv-secundario">No requiere material.</p>
                ) : (
                    <ul className="bv-lista-material">
                        {ejercicio.material.map((material) => (
                            <li key={material.nombre}>
                                <span>{etiqueta(materiales, material.nombre)}</span>
                                <strong>× {material.cantidad}</strong>
                            </li>
                        ))}
                    </ul>
                )}

                <div className="bv-acciones">
                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={() => onEditar(ejercicio)}
                    >
                        Editar
                    </button>
                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={() => onDuplicar(ejercicio)}
                    >
                        Duplicar
                    </button>
                    <button
                        type="button"
                        className="bv-boton peligro"
                        onClick={() => onEliminar(ejercicio)}
                    >
                        Eliminar
                    </button>
                </div>
            </div>
        </details>
    );
}