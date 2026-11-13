import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faMoon } from "@fortawesome/free-solid-svg-icons";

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
            {oscuro ? (
                <svg
                    xmlns="http://www.w3.org/2000/svg"
                    width="20"
                    height="20"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    aria-hidden="true"
                    focusable="false"
                    style={{ verticalAlign: "middle" }}
                >
                    <circle cx="12" cy="12" r="4" />
                    <path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5" />
                </svg>
            ) : (
                <FontAwesomeIcon
                    icon={faMoon}
                    aria-hidden="true"
                    style={{ width: "1em", height: "1em" }}
                />
            )}
        </button>
    );
}