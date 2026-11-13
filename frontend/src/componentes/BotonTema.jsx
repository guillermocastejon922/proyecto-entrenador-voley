import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faMoon, faSun } from "@fortawesome/free-solid-svg-icons";

export default function BotonTema({
    tema,
    onCambiarTema,
    className = "bv-boton secundario",
}) {
    const oscuro = tema === "oscuro";
    const texto = oscuro ? "Activar modo claro" : "Activar modo oscuro";

    return (
        <button
            type="button"
            className={className}
            onClick={onCambiarTema}
            aria-label={texto}
            title={texto}
        >
            <FontAwesomeIcon
                icon={oscuro ? faSun : faMoon}
                aria-hidden="true"
                style={{ width: "1em", height: "1em" }}
            />
        </button>
    );
}