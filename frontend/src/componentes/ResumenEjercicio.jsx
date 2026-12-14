import { etiqueta, tipos, objetivos, materiales } from "../datos/catalogos";

export default function ResumenEjercicio({ ejercicio }) {
    const { tipo, jugadoresMinimos: min, jugadoresMaximos: max, material } = ejercicio;
    return (
        <div className="vc-resumen">
            <span>{etiqueta(tipos, tipo)}</span>
            <span>{max == null ? "Desde " + min : min === max ? min : min + "–" + max} jugadores</span>
            <span>{ejercicio.objetivos.map(o => etiqueta(objetivos, o)).join(" · ")}</span>
            <span>{material?.length
                ? material.map(m => etiqueta(materiales, m.nombre) + " × " + m.cantidad).join(" · ")
                : "Sin material"}</span>
        </div>
    );
}
