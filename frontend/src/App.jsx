import { useState } from "react";
import Acceso from "./paginas/Acceso";
import BibliotecaEjercicios from "./paginas/BibliotecaEjercicios";
import Entrenamientos from "./paginas/Entrenamientos";
import { ejerciciosPrueba } from "./datos/ejerciciosPrueba";

function leerTema() {
  try {
    return localStorage.getItem("voley-tema") === "oscuro"
      ? "oscuro"
      : "claro";
  } catch {
    return "claro";
  }
}

export default function App() {
  const [pantalla, setPantalla] = useState("acceso");
  const [tema, setTema] = useState(leerTema);
  const [entrenamientos, setEntrenamientos] = useState([]);
  const [ejercicios, setEjercicios] = useState(() =>
    structuredClone(ejerciciosPrueba)
  );

  function abrirBiblioteca() {
    // Recoge el tema que se haya elegido en la pantalla de acceso.
    setTema(leerTema());
    setPantalla("biblioteca");
  }

  function cambiarTema() {
    const nuevoTema = tema === "claro" ? "oscuro" : "claro";
    setTema(nuevoTema);

    try {
      localStorage.setItem("voley-tema", nuevoTema);
    } catch {
      // La interfaz sigue funcionando sin almacenamiento.
    }
  }

  if (pantalla === "entrenamientos") {
    return (
      <Entrenamientos
        tema={tema}
        entrenamientos={entrenamientos}
        onCrearEntrenamiento={(nuevo) => {
          setEntrenamientos((anteriores) => [...anteriores, nuevo]);
        }}
        onCambiarTema={cambiarTema}
        onAbrirBiblioteca={() => setPantalla("biblioteca")}
        onVolver={() => setPantalla("acceso")}
        ejerciciosBiblioteca={ejercicios}
        onActualizarEntrenamiento={(id, actualizar) => {
          setEntrenamientos((anteriores) =>
            anteriores.map((entrenamiento) =>
              entrenamiento.id === id
                ? actualizar(entrenamiento)
                : entrenamiento
            )
          );
        }}
      />
    );
  }

  if (pantalla === "biblioteca") {
    return (
      <BibliotecaEjercicios
        tema={tema}
        ejercicios={ejercicios}
        setEjercicios={setEjercicios}
        onCambiarTema={cambiarTema}
        onVolver={() => setPantalla("acceso")}
      />
    );
  }

  return (
    <>
      <div
        style={{
          padding: "12px 16px",
          background: "#e8eff7",
          color: "#182638",
          display: "flex",
          flexWrap: "wrap",
          justifyContent: "center",
          alignItems: "center",
          gap: "12px",
        }}
      >
        <span>Autenticación pendiente de integración.</span>
        <button
          type="button"
          className="btn btn-outline-dark"
          onClick={abrirBiblioteca}
        >
          Abrir biblioteca de prueba
        </button>
        <button
          type="button"
          className="btn btn-outline-dark"
          onClick={() => {
            setTema(leerTema());
            setPantalla("entrenamientos");
          }}
        >
          Abrir entrenamientos de prueba
        </button>
      </div>
      <Acceso />
    </>
  );
}