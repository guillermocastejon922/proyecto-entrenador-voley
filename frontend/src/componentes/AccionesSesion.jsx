import { useState } from "react";
import { descargarPdf, exportarSesion, enviarSesion, eliminarSesion } from "../servicios/entrenamientos";
import { avisarError, avisarExito, confirmarAccion, conEspera, pedirDestinatario } from "../servicios/alertas";

export default function AccionesSesion({ sesion, onEliminar, editando, guardando, onGuardar }) {
    const [ocupado, setOcupado] = useState(false);
    const cantidad = sesion.ejercicios.length;
    const valida = cantidad > 0 && cantidad <= 20;
    const bloqueo = ocupado || guardando || editando;

    const compartir = valida && sesion.idServidor && !sesion.pendiente;

    async function ejecutar(tarea) {
        if (bloqueo) return;
        setOcupado(true);
        try {
            await tarea();
        } catch (error) {
            await avisarError(error);
        } finally {
            setOcupado(false);
        }
    }

    async function enviar() {
        const correo = await pedirDestinatario(sesion.titulo);
        if (!correo) return;
        await conEspera("Enviando correo…", () => enviarSesion(sesion, correo));
        avisarExito("Correo aceptado para su envío.");
    }

    async function borrar() {
        const guardada = Boolean(sesion.idServidor);
        const confirmar = await confirmarAccion(guardada ? "¿Eliminar esta sesión?" : "¿Descartar el borrador?",
            `Se perderá «${sesion.titulo}»${guardada ? " y cualquier cambio pendiente" : ""}. Tu biblioteca se conservará.`,
            guardada ? "Eliminar sesión" : "Descartar borrador", true);
        if (!confirmar) return;
        if (guardada) await conEspera("Eliminando sesión…", () => eliminarSesion(sesion.idServidor));
        onEliminar(sesion.id);
        avisarExito(guardada ? "Sesión eliminada." : "Borrador descartado.");
    }

    return (
        <div className="vc-acciones-sesion">
            <span role="status">
                {editando ? "Aplica o cancela la edición."
                    : !valida ? "Incluye entre 1 y 20 ejercicios."
                    : !sesion.idServidor ? "Guarda el borrador para compartirlo."
                    : sesion.pendiente ? "Guarda los cambios para compartir la sesión." : "Sesión guardada"}
            </span>
            <button type="button" className="bv-boton secundario" disabled={bloqueo || !compartir}
                onClick={() => ejecutar(() => conEspera("Descargando PDF…",
                    () => descargarPdf(sesion.idServidor)))}>Descargar PDF</button>
            <button type="button" className="bv-boton secundario" disabled={bloqueo || !compartir}
                    onClick={() => ejecutar(() => conEspera("Exportando sesión…",
                        () => exportarSesion(sesion.idServidor)))}>Exportar sesión JSON</button>
            <button type="button" className="bv-boton peligro" disabled={bloqueo}
                onClick={() => ejecutar(borrar)}>
                {sesion.idServidor ? "Eliminar sesión" : "Descartar borrador"}
            </button>
            <button type="button" className="bv-boton secundario" disabled={bloqueo || !compartir}
                onClick={() => ejecutar(enviar)}>Enviar por correo</button>
            <button type="button" className="bv-boton" disabled={bloqueo || !valida || !sesion.pendiente}
                onClick={onGuardar}>{guardando ? "Guardando…" : "Guardar sesión"}</button>
        </div>
    );
}
