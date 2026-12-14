import { useRef, useState } from "react";
import Marca from "./Marca";
import BotonTema from "./BotonTema";
import "./Cabecera.css";

const destinos = [
    ["biblioteca", "Biblioteca"],
    ["entrenamientos", "Entrenamientos"],
];

export default function Cabecera({
    tema,
    pantalla,
    nombre,
    saliendo,
    onNavegar,
    onCambiarTema,
    onCerrarSesion,
}) {
    const [menuAbierto, setMenuAbierto] = useState(false);
    const botonMenu = useRef(null);

    function cerrarMenu() {
        setMenuAbierto(false);
        if (menuAbierto && botonMenu.current?.getClientRects().length) {
            botonMenu.current.focus();
        }
    }

    function navegar(destino) {
        cerrarMenu();
        onNavegar(destino);
    }

    function manejarTeclado(evento) {
        if (evento.key === "Escape" && menuAbierto) {
            cerrarMenu();
        }
    }

    return (
        <header className="vc-cabecera" onKeyDown={manejarTeclado}>
            <div className="vc-cabecera-interior">
                <Marca tema={tema} className="bv-marca" />

                <div className="vc-controles-movil">
                    <span className="vc-saludo vc-saludo-tablet">
                        Hola, <strong>{nombre}</strong>
                    </span>
                    <BotonTema tema={tema} onCambiarTema={onCambiarTema} onAbrir={() => setMenuAbierto(false)} />

                    <button
                        ref={botonMenu}
                        type="button"
                        className="bv-boton secundario"
                        aria-label={menuAbierto ? "Cerrar menú" : "Abrir menú"}
                        aria-expanded={menuAbierto}
                        aria-controls="vc-menu-principal"
                        onClick={() => setMenuAbierto(abierto => !abierto)}
                    >
                        <svg
                            width="22"
                            height="22"
                            viewBox="0 0 24 24"
                            fill="none"
                            stroke="currentColor"
                            strokeWidth="2"
                            strokeLinecap="round"
                            aria-hidden="true"
                        >
                            <path
                                d={menuAbierto
                                    ? "M6 6l12 12M18 6L6 18"
                                    : "M3 6h18M3 12h18M3 18h18"}
                            />
                        </svg>
                    </button>
                </div>

                <div id="vc-menu-principal" className="vc-menu" data-abierto={menuAbierto}>
                    <nav className="vc-navegacion" aria-label="Navegación principal">
                        {destinos.map(([destino, etiqueta]) => (
                            <button
                                key={destino}
                                type="button"
                                className={`bv-boton ${pantalla === destino ? "" : "secundario"}`}
                                aria-current={pantalla === destino ? "page" : undefined}
                                disabled={saliendo}
                                onClick={() => navegar(destino)}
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
                            className="bv-boton secundario vc-tema-escritorio"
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
            </div>
        </header>
    );
}