import Marca from "./Marca";
import BotonTema from "./BotonTema";
import "./Cabecera.css";

export default function Cabecera({
    tema,
    pantalla,
    nombre,
    saliendo,
    onNavegar,
    onCambiarTema,
    onCerrarSesion,
}) {
    return (
        <header className="vc-cabecera">
            <div className="vc-cabecera-interior">
                <Marca tema={tema} className="bv-marca" />

                <nav
                    className="vc-navegacion"
                    aria-label="Navegación principal"
                >
                    {[
                        ["biblioteca", "Biblioteca"],
                        ["entrenamientos", "Entrenamientos"],
                    ].map(([destino, etiqueta]) => (
                        <button
                            key={destino}
                            type="button"
                            className={`bv-boton ${pantalla === destino ? "" : "secundario"
                                }`}
                            aria-current={
                                pantalla === destino ? "page" : undefined
                            }
                            onClick={() => onNavegar(destino)}
                            disabled={saliendo}
                        >
                            {etiqueta}
                        </button>
                    ))}
                </nav>

                <div className="vc-cuenta">
                    <span className="vc-saludo">
                        Hola, <strong>{nombre}</strong>
                    </span>

                    <BotonTema
                        tema={tema}
                        onCambiarTema={onCambiarTema}
                        className="bv-boton secundario"
                    />

                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={onCerrarSesion}
                        disabled={saliendo}
                    >
                        {saliendo ? "Cerrando sesión…" : "Cerrar sesión"}
                    </button>
                </div>
            </div>
        </header>
    );
}