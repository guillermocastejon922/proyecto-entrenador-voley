import { useEffect, useRef, useState } from "react";
import Acceso from "./paginas/Acceso";
import BibliotecaEjercicios from "./paginas/BibliotecaEjercicios";
import Entrenamientos from "./paginas/Entrenamientos";
import { ejerciciosPrueba } from "./datos/ejerciciosPrueba";
import { confirmarDescarte } from "./servicios/alertas";
import {
  obtenerCsrf,
  consultarSesion,
  registrarEntrenador,
  iniciarSesion,
  cerrarSesion,
} from "./servicios/autenticacion";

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
  const [pantalla, setPantalla] = useState("biblioteca");
  const [tema, setTema] = useState(leerTema);
  const [entrenador, setEntrenador] = useState(null);
  const [comprobando, setComprobando] = useState(true);
  const [errorInicial, setErrorInicial] = useState("");
  const [intento, setIntento] = useState(0);
  const [saliendo, setSaliendo] = useState(false);
  const [errorSalida, setErrorSalida] = useState("");
  const [hayCambiosPendientes, setHayCambiosPendientes] = useState(false);
  const confirmandoSalida = useRef(false);
  const [entrenamientos, setEntrenamientos] = useState([]);
  const [ejercicios, setEjercicios] = useState(() =>
    structuredClone(ejerciciosPrueba)
  );

  useEffect(() => {
    let activo = true;

    async function comprobarSesion() {
      setComprobando(true);
      setErrorInicial("");

      try {
        await obtenerCsrf();
        const usuario = await consultarSesion();

        if (activo) {
          setEntrenador(usuario);
        }
      } catch (error) {
        if (activo) {
          setErrorInicial(error.message);
        }
      } finally {
        if (activo) {
          setComprobando(false);
        }
      }
    }

    comprobarSesion();

    return () => {
      activo = false;
    };
  }, [intento]);

  function cambiarTema() {
    const nuevoTema = tema === "claro" ? "oscuro" : "claro";
    setTema(nuevoTema);

    try {
      localStorage.setItem("voley-tema", nuevoTema);
    } catch {
      // La interfaz sigue funcionando sin almacenamiento.
    }
  }

  async function permitirSalida() {
    if (confirmandoSalida.current || saliendo) return false;
    if (!hayCambiosPendientes) return true;

    confirmandoSalida.current = true;

    try {
      return await confirmarDescarte();
    } finally {
      confirmandoSalida.current = false;
    }
  }

  async function navegar(destino) {
    // Pulsar la pantalla actual no elimina el formulario.
    if (destino === pantalla) return;

    const permitido = await permitirSalida();

    if (!permitido) return;

    setPantalla(destino);
  }

  async function gestionarLogin(datos) {
    const usuario = await iniciarSesion(datos);

    setTema(leerTema());
    setPantalla("biblioteca");
    setErrorSalida("");
    setEntrenador(usuario);

    // El login ya se ha completado. Si falla la renovación,
    // la próxima operación volverá a solicitar el token.
    try {
      await obtenerCsrf();
    } catch {
      // No mostramos un login fallido si la sesión ya existe.
    }
  }

  async function gestionarSalida() {
    if (saliendo) return;

    const permitido = await permitirSalida();

    if (!permitido) return;

    setSaliendo(true);
    setErrorSalida("");

    try {
      await cerrarSesion();

      setEntrenador(null);
      setEntrenamientos([]);
      setEjercicios(structuredClone(ejerciciosPrueba));
      setPantalla("biblioteca");

      try {
        await obtenerCsrf();
      } catch {
        // El siguiente registro o login volverá a solicitarlo.
      }
    } catch (error) {
      setErrorSalida(error.message);
    } finally {
      setSaliendo(false);
    }
  }

  if (comprobando) {
    return (
      <main className="container py-5">
        <p role="status">Comprobando tu sesión…</p>
      </main>
    );
  }

  if (errorInicial) {
    return (
      <main className="container py-5">
        <h1 className="h4">No podemos conectar con VolleyCoach</h1>

        <p role="alert">{errorInicial}</p>

        <button
          type="button"
          className="btn btn-primary"
          onClick={() => setIntento((actual) => actual + 1)}
        >
          Reintentar
        </button>
      </main>
    );
  }

  if (!entrenador) {
    return (
      <Acceso
        onLogin={gestionarLogin}
        onRegister={registrarEntrenador}
      />
    );
  }

  return (
    <>
      <nav
        className="d-flex flex-wrap align-items-center gap-3 px-3 py-2"
        aria-label="Navegación principal"
        style={{
          background: tema === "oscuro" ? "#1a211e" : "#ffffff",
          color: tema === "oscuro" ? "#edf5f0" : "#182638",
          borderBottom: `1px solid ${tema === "oscuro" ? "#35453d" : "#94a3b8"
            }`,
        }}
      >
        <span className="me-auto">
          Hola, <strong>{entrenador.nombre}</strong>
        </span>

        <button
          type="button"
          className="btn btn-link"
          style={{ color: "inherit" }}
          aria-current={pantalla === "biblioteca" ? "page" : undefined}
          onClick={() => navegar("biblioteca")}
          disabled={saliendo}
        >
          Biblioteca
        </button>

        <button
          type="button"
          className="btn btn-link"
          style={{ color: "inherit" }}
          aria-current={pantalla === "entrenamientos" ? "page" : undefined}
          onClick={() => navegar("entrenamientos")}
          disabled={saliendo}
        >
          Entrenamientos
        </button>

        <button
          type="button"
          className="btn btn-link"
          style={{ color: "inherit" }}
          onClick={gestionarSalida}
          disabled={saliendo}
        >
          {saliendo ? "Cerrando sesión…" : "Cerrar sesión"}
        </button>
      </nav>

      {errorSalida && (
        <p className="alert alert-danger m-3" role="alert">
          {errorSalida}
        </p>
      )}

      {pantalla === "entrenamientos" ? (
        <Entrenamientos
          tema={tema}
          entrenamientos={entrenamientos}
          ejerciciosBiblioteca={ejercicios}
          onCrearEntrenamiento={(nuevo) => {
            setEntrenamientos((anteriores) => [...anteriores, nuevo]);
          }}
          onActualizarEntrenamiento={(id, actualizar) => {
            setEntrenamientos((anteriores) =>
              anteriores.map((entrenamiento) =>
                entrenamiento.id === id
                  ? actualizar(entrenamiento)
                  : entrenamiento
              )
            );
          }}
          onCambiarTema={cambiarTema}
          onAbrirBiblioteca={() => navegar("biblioteca")}
          onVolver={() => navegar("biblioteca")}
          onCambiosPendientes={setHayCambiosPendientes}
        />
      ) : (
        <BibliotecaEjercicios
          tema={tema}
          ejercicios={ejercicios}
          setEjercicios={setEjercicios}
          onCambiarTema={cambiarTema}
          onVolver={() => navegar("entrenamientos")}
          onCambiosPendientes={setHayCambiosPendientes}
        />
      )}
    </>
  );
}