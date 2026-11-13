import "./Marca.css";

export default function Marca({ tema, className = "" }) {
    return (
        <span className={`vc-marca ${className}`} data-tema={tema}>
            <span className="vc-marca-icono" aria-hidden="true" />
            <span className="vc-marca-nombre">VolleyCoach</span>
        </span>
    );
}