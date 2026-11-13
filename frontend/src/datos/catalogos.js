export const tipos = [
    { codigo: "ANALITICO", nombre: "Analítico" },
    { codigo: "SINTETICO", nombre: "Sintético" },
    { codigo: "GLOBAL", nombre: "Global" },
];

export const objetivos = [
    { codigo: "RECEPCION", nombre: "Recepción" },
    { codigo: "SAQUE", nombre: "Saque" },
    { codigo: "DEFENSA", nombre: "Defensa" },
    { codigo: "COLOCACION", nombre: "Colocación" },
    { codigo: "ATAQUE", nombre: "Ataque" },
    { codigo: "BLOQUEO", nombre: "Bloqueo" },
    { codigo: "PREPARACION_FISICA", nombre: "Preparación física" },
];

// Catálogo provisional, pendiente de confirmar con Guille e Iván.
export const materiales = [
    { codigo: "balon", nombre: "Balón" },
    { codigo: "cono", nombre: "Cono" },
    { codigo: "red", nombre: "Red" },
    { codigo: "aro", nombre: "Aro" },
    { codigo: "peto", nombre: "Peto" },
];

export function etiqueta(catalogo, codigo) {
    return catalogo.find((elemento) => elemento.codigo === codigo)?.nombre
        ?? codigo;
}