import { useEffect } from "react";

export default function useCambiosSinGuardar(
    hayCambios,
    onCambiosPendientes
) {
    // Informa a App de si el formulario tiene cambios.
    useEffect(() => {
        onCambiosPendientes?.(hayCambios);
    }, [hayCambios, onCambiosPendientes]);

    // Al cerrar el formulario, elimina su aviso pendiente.
    useEffect(() => {
        return () => {
            onCambiosPendientes?.(false);
        };
    }, [onCambiosPendientes]);

    // Protege frente a recargar o cerrar la pestaña.
    useEffect(() => {
        if (!hayCambios) return;

        function avisarAntesDeSalir(evento) {
            evento.preventDefault();
            evento.returnValue = "";
        }

        window.addEventListener("beforeunload", avisarAntesDeSalir);

        return () => {
            window.removeEventListener(
                "beforeunload",
                avisarAntesDeSalir
            );
        };
    }, [hayCambios]);
}