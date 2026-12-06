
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
import Cabecera from "./componentes/Cabecera";
import "./paginas/BibliotecaEjercicios.css";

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
  const [hayCambiosPendientes, setHayCambiosPendientes] =
    useState(false);

  const confirmandoSalida = useRef(false);

  const [entrenamientos, setEntrenamientos] = useState([]);

  const [ejercicios, setEjercicios] = useState(() =>
    structuredClone(ejerciciosPrueba)
  );

  // Comprobar la sesión al abrir la aplicación.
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

  // Cambiar entre tema claro y oscuro.
  function cambiarTema() {
    const nuevoTema = tema === "claro" ? "oscuro" : "claro";

    setTema(nuevoTema);

    try {
      localStorage.setItem("voley-tema", nuevoTema);
    } catch {
      // La interfaz funciona sin almacenamiento.
    }
  }

  // Confirmar antes de abandonar formularios modificados.
  async function permitirSalida() {
    if (confirmandoSalida.current || saliendo) {
      return false;
    }

    if (!hayCambiosPendientes) {
      return true;
    }

    confirmandoSalida.current = true;

    try {
      return await confirmarDescarte();
    } finally {
      confirmandoSalida.current = false;
    }
  }

  // Navegación entre páginas.
  async function navegar(destino) {
    // Pulsar la pantalla actual no elimina el formulario.
    if (destino === pantalla) {
      return;
    }

    const permitido = await permitirSalida();

    if (!permitido) {
      return;
    }

    setPantalla(destino);
  }

  // Iniciar sesión.
  async function gestionarLogin(datos) {
    const usuario = await iniciarSesion(datos);

    setTema(leerTema());
    setPantalla("biblioteca");
    setErrorSalida("");
    setEntrenador(usuario);

    // El login ya se ha completado.
    try {
      await obtenerCsrf();
    } catch {
      // La siguiente operación solicitará el token.
    }
  }

  // Cerrar sesión.
  async function gestionarSalida() {
    if (saliendo) {
      return;
    }

    const permitido = await permitirSalida();

    if (!permitido) {
      return;
    }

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
        // El siguiente registro o login lo solicitará.
      }
    } catch (error) {
      setErrorSalida(error.message);
    } finally {
      setSaliendo(false);
    }
  }

  // Pantalla de comprobación de sesión.
  if (comprobando) {
    return (
      <main className="container py-5">
        <p role="status">Comprobando tu sesión…</p>
      </main>
    );
  }

  // Pantalla de error de conexión.
  if (errorInicial) {
    return (
      <main className="container py-5">
        <h1 className="h4">
          No podemos conectar con VolleyCoach
        </h1>

        <p role="alert">{errorInicial}</p>

        <button
          type="button"
          className="btn btn-primary"
          onClick={() =>
            setIntento((actual) => actual + 1)
          }
        >
          Reintentar
        </button>
      </main>
    );
  }

  // Acceso y registro cuando no hay sesión.
  if (!entrenador) {
    return (
      <Acceso
        onLogin={gestionarLogin}
        onRegister={registrarEntrenador}
      />
    );
  }

  // Aplicación principal con cabecera compartida.
  return (
    <div className="biblioteca" data-tema={tema}>
      <Cabecera
        tema={tema}
        pantalla={pantalla}
        nombre={entrenador.nombre}
        saliendo={saliendo}
        onNavegar={navegar}
        onCambiarTema={cambiarTema}
        onCerrarSesion={gestionarSalida}
      />

      {errorSalida && (
        <p
          className="alert alert-danger m-3"
          role="alert"
        >
          {errorSalida}
        </p>
      )}

      {pantalla === "entrenamientos" ? (
        <Entrenamientos
          tema={tema}
          entrenamientos={entrenamientos}
          ejerciciosBiblioteca={ejercicios}
          onCrearEntrenamiento={(nuevo) => {
            setEntrenamientos((anteriores) => [
              ...anteriores,
              nuevo,
            ]);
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
          onCambiosPendientes={setHayCambiosPendientes}
        />
      ) : (
        <BibliotecaEjercicios
          tema={tema}
          ejercicios={ejercicios}
          setEjercicios={setEjercicios}
          onCambiosPendientes={setHayCambiosPendientes}
        />
      )}
    </div>
  );
}
