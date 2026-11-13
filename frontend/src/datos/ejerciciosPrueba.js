// Datos de demostración. No proceden de la API.
export const ejerciciosPrueba = [
    {
        id: 1,
        titulo: "Recepción por parejas",
        descripcion:
            "Un jugador envía el balón y su compañero recibe hacia una zona marcada. Cambian de función cada dos minutos.",
        tipo: "ANALITICO",
        objetivos: ["RECEPCION"],
        duracionMinutos: 10,
        jugadoresMinimos: 2,
        jugadoresMaximos: null,
        material: [
            { nombre: "balon", cantidad: 1 },
            { nombre: "cono", cantidad: 2 },
        ],
    },
    {
        id: 2,
        titulo: "Colocación a zona 4 y de espaldas a zona 2",
        descripcion:
            "Un compañero envía el balón al colocador, que alterna colocaciones hacia las zonas 4 y 2. Los jugadores situados en esas zonas recogen el balón y lo devuelven.",
        tipo: "SINTETICO",
        objetivos: ["COLOCACION"],
        duracionMinutos: 15,
        jugadoresMinimos: 4,
        jugadoresMaximos: 8,
        material: [
            { nombre: "balon", cantidad: 3 },
            { nombre: "red", cantidad: 1 },
        ],
    },
    {
        id: 3,
        titulo: "Juego 6 contra 6 con objetivo de recepción",
        descripcion:
            "Se juega un partido en el que cada equipo consigue un punto adicional cuando una buena recepción permite construir un ataque.",
        tipo: "GLOBAL",
        objetivos: ["RECEPCION", "COLOCACION", "ATAQUE"],
        duracionMinutos: 20,
        jugadoresMinimos: 12,
        jugadoresMaximos: 12,
        material: [
            { nombre: "balon", cantidad: 1 },
            { nombre: "red", cantidad: 1 },
        ],
    },
];