export async function listarMateriales() {
    const respuesta = await fetch("/api/materiales", {
        credentials: "include",
    });

    if (!respuesta.ok) {
        const error = await respuesta.json().catch(() => null);
        throw new Error(
            error?.mensaje || "No se pudo cargar el catálogo de materiales."
        );
    }

    const nombres = await respuesta.json();

    if (!Array.isArray(nombres) || nombres.some((nombre) => typeof nombre !== "string" || !nombre.trim())) {
        throw new Error("El catálogo de materiales recibido no es válido.");
    }

    return nombres.map((codigo) => ({
        codigo,
        nombre: codigo === "balon"
            ? "Balón"
            : codigo.charAt(0).toUpperCase() + codigo.slice(1),
    }));
}