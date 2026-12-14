import Swal from "sweetalert2";
import "sweetalert2/dist/sweetalert2.min.css";
import "../estilos/alertas.css";

function configurarAlerta() {
    const pantalla = document.querySelector(
        ".biblioteca, .acceso, .entrenamientos"
    );
    const estilos = getComputedStyle(pantalla ?? document.documentElement);
    const prefijo = pantalla?.matches(".biblioteca, .entrenamientos")
        ? "--bv-"
        : "--";

    function color(nombre, alternativa) {
        return estilos.getPropertyValue(prefijo + nombre).trim() || alternativa;
    }

    const oscuro = ["oscuro", "encinas"].includes(pantalla?.dataset.tema);

    return {
        theme: oscuro ? "dark" : "light",
        background: color("panel", color("tarjeta", "#ffffff")),
        color: color("texto", "#182638"),
        heightAuto: false,
        buttonsStyling: false,
        customClass: {
            popup: "voley-alerta",
            title: "voley-alerta-titulo",
            htmlContainer: "voley-alerta-texto",
            actions: "voley-alerta-acciones",
            confirmButton: "voley-alerta-boton",
            cancelButton: "voley-alerta-boton voley-alerta-cancelar",
            closeButton: "voley-alerta-cerrar",
        },
        didOpen: (popup) => {
            const variables = {
                "--alerta-borde": color("borde", "#94a3b8"),
                "--alerta-principal": color("principal", "#234b76"),
                "--alerta-texto-boton": color(
                    "boton-texto",
                    color("texto-boton", "#ffffff")
                ),
                "--alerta-secundario": color("secundario", "#526277"),
            };

            Object.entries(variables).forEach(([nombre, valor]) => {
                popup.style.setProperty(nombre, valor);
            });
        },
    };
}

export async function confirmarEliminacion(titulo) {
    const resultado = await Swal.fire({
        ...configurarAlerta(),
        icon: "warning",
        titleText: "¿Eliminar ejercicio?",
        // Usamos texto, no HTML, para mostrar el título introducido.
        text: `Vas a eliminar «${titulo}» de la biblioteca.`,
        showCancelButton: true,
        confirmButtonText: "Sí, eliminar",
        cancelButtonText: "Cancelar",
        reverseButtons: true,
        focusCancel: true,
    });

    return resultado.isConfirmed;
}

export function avisarExito(texto) {
    const configuracion = configurarAlerta();
    delete configuracion.heightAuto;

    return Swal.fire({
        ...configuracion,
        toast: true,
        position: "top-end",
        icon: "success",
        titleText: texto,
        showConfirmButton: false,
        showCloseButton: true,
        closeButtonAriaLabel: "Cerrar aviso",
        timer: 4000,
        timerProgressBar: true,
        didOpen: (popup) => {
            configuracion.didOpen(popup);

            // Da tiempo a leer el aviso con ratón o teclado.
            popup.addEventListener("mouseenter", Swal.stopTimer);
            popup.addEventListener("mouseleave", Swal.resumeTimer);
            popup.addEventListener("focusin", Swal.stopTimer);
            popup.addEventListener("focusout", Swal.resumeTimer);
        },
    });
}

export async function confirmarDescarte() {
    const resultado = await Swal.fire({
        ...configurarAlerta(),
        icon: "warning",
        titleText: "¿Descartar los cambios?",
        text: "Los cambios que no hayas guardado se perderán.",
        showCancelButton: true,
        confirmButtonText: "Descartar cambios",
        cancelButtonText: "Seguir editando",
        reverseButtons: true,
        focusCancel: true,
    });

    return resultado.isConfirmed;
}

export async function confirmarQuitarDeSesion(titulo) {
    const resultado = await Swal.fire({
        ...configurarAlerta(),
        icon: "warning",
        titleText: "¿Quitar de la sesión?",
        text: `Se quitará «${titulo}» de este entrenamiento. El ejercicio de Biblioteca no se eliminará.`,
        showCancelButton: true,
        confirmButtonText: "Sí, quitar",
        cancelButtonText: "Cancelar",
        reverseButtons: true,
        focusCancel: true,
    });

    return resultado.isConfirmed;
}
export async function confirmarAccion(titulo, texto, accion, destructiva = false) {
    const respuesta = await Swal.fire({
        ...configurarAlerta(),
        titleText: titulo, text: texto,
        icon: destructiva ? "warning" : "question",
        showCancelButton: true, cancelButtonText: "Cancelar",
        confirmButtonText: accion, reverseButtons: true, focusCancel: true,
    });
    return respuesta.isConfirmed;
}

export async function pedirDestinatario(titulo) {
    const respuesta = await Swal.fire({
        ...configurarAlerta(),
        titleText: "Enviar entrenamiento",
        text: titulo,
        input: "email", inputLabel: "Correo del destinatario",
        inputPlaceholder: "entrenador@ejemplo.es",
        inputAttributes: { maxlength: "254", autocomplete: "email" },
        inputValidator: (valor) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(valor.trim())
            ? undefined : "Escribe un correo electrónico válido.",
        showCancelButton: true, cancelButtonText: "Cancelar",
        confirmButtonText: "Revisar envío", reverseButtons: true,
    });
    if (!respuesta.isConfirmed) return null;
    const correo = respuesta.value.trim();
    const confirmado = await confirmarAccion(
        "¿Confirmas el envío?", `Se enviará el PDF adjunto de «${titulo}» a ${correo}.`, "Enviar correo"
    );
    return confirmado ? correo : null;
}

// Bloquea la navegación mientras el servidor confirma una operación de escritura.
export async function conEspera(titulo, tarea) {
    const configuracion = configurarAlerta();
    Swal.fire({
        ...configuracion, titleText: titulo,
        showConfirmButton: false, allowOutsideClick: false, allowEscapeKey: false,
        didOpen: (popup) => {
            configuracion.didOpen(popup);
            if (popup === Swal.getPopup()) Swal.showLoading();
        },
    });
    try {
        return await tarea();
    } finally {
        Swal.close();
    }
}

export function avisarError(error) {
    const detalles = Object.entries(error.errores ?? {}).slice(0, 4)
        .map(([campo, mensaje]) => `${campo}: ${mensaje}`);
    return Swal.fire({
        ...configurarAlerta(), titleText: "Revisa la operación", icon: "error",
        text: [error.message, ...detalles].join(" "), confirmButtonText: "Cerrar",
    });
}
