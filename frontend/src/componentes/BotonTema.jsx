import { useEffect, useRef, useState, useId } from "react";

const temas = { claro: "Azul y hielo", oscuro: "Negro y verde", encinas: "Encinas Volley" };

export default function BotonTema({ tema, onCambiarTema, onAbrir, className = "bv-boton secundario" }) {
    const [abierto, setAbierto] = useState(false);
    const caja = useRef(null);
    const boton = useRef(null);
    const id = useId();

    useEffect(() => {
        if (!abierto) return;
        function cerrar(evento) {
            if (!caja.current?.contains(evento.target)) setAbierto(false);
        }
        document.addEventListener("pointerdown", cerrar);
        document.addEventListener("focusin", cerrar);
        return () => {
            document.removeEventListener("pointerdown", cerrar);
            document.removeEventListener("focusin", cerrar);
        };
    }, [abierto]);

    return (
        <div className="vc-temas" ref={caja} onKeyDown={(evento) => {
            if (abierto && evento.key === "Escape") {
                evento.stopPropagation();
                setAbierto(false);
                boton.current.focus();
            }
        }}>
            <button type="button" ref={boton} className={className}
                aria-label={`Cambiar tema. Actual: ${temas[tema]}`}
                title="Cambiar tema" aria-expanded={abierto} aria-controls={id}
                onClick={() => {
                    if (!abierto) onAbrir?.();
                    setAbierto(!abierto);
                }}>
                <span aria-hidden="true" className={`vc-muestra muestra-${tema}`} />
            </button>
            {abierto && (
                <div className="vc-paleta" role="group" aria-label="Temas" id={id}>
                    {Object.entries(temas).map(([clave, nombre]) => (
                        <button key={clave} type="button" aria-pressed={tema === clave}
                            onClick={() => {
                                onCambiarTema(clave);
                                setAbierto(false);
                                boton.current.focus();
                            }}>
                            <span aria-hidden="true" className={`vc-muestra muestra-${clave}`} />
                            {nombre}
                            {clave === tema && <span aria-hidden="true">✓</span>}
                        </button>
                    ))}
                </div>
            )}
        </div>
    );
}
