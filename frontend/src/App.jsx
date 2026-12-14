import { listarSesiones, guardarSesion } from "./servicios/entrenamientos";

import { useEffect, useRef, useState } from "react";
import Acceso from "./paginas/Acceso";
import BibliotecaEjercicios from "./paginas/BibliotecaEjercicios";
import Entrenamientos from "./paginas/Entrenamientos";
import { listarEjercicios } from "./servicios/ejercicios";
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
import "./estilos/encinas.css";

function leerTema() {
  try {
    const tema = localStorage.getItem("voley-tema");
    return ["claro", "oscuro", "encinas"].includes(tema) ? tema : "claro";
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
  const [ejercicios, setEjercicios] = useState([]);
  const [cargandoEjercicios, setCargandoEjercicios] = useState(true);
  const [errorEjercicios, setErrorEjercicios] = useState("");
  const [intentoEjercicios, setIntentoEjercicios] = useState(0);

  const [cargandoSesiones, setCargandoSesiones] = useState(true);
  const [errorSesiones, setErrorSesiones] = useState("");
  const [intentoSesiones, setIntentoSesiones] = useState(0);
  const guardandoSesion = useRef(false);

  useEffect(() => {
    if (!entrenador) return;
    let activo = true;
    setCargandoSesiones(true);
    setErrorSesiones("");
    listarSesiones()
      .then((lista) => {
        if (activo) setEntrenamientos(lista);
      })
      .catch((error) => {
        if (activo) setErrorSesiones(error.message);
      })
      .finally(() => {
        if (activo) setCargandoSesiones(false);
      });
    return () => { activo = false; };
  }, [entrenador, intentoSesiones]);

  const hayBorradores = entrenamientos.some((s) => s.pendiente);

  useEffect(() => {
    if (!hayBorradores) return;
    function advertir(evento) {
      evento.preventDefault();
      evento.returnValue = "";
    }
    window.addEventListener("beforeunload", advertir);
    return () => window.removeEventListener("beforeunload", advertir);
  }, [hayBorradores]);

  async function persistirSesion(sesion) {
    if (guardandoSesion.current) return;
    guardandoSesion.current = true;
    try {
      const idServidor = await guardarSesion(sesion);
      setEntrenamientos((lista) => lista.map((actual) =>
        actual.id === sesion.id
          ? { ...actual, idServidor, pendiente: actual !== sesion }
          : actual
      ));
    } finally {
      guardandoSesion.current = false;
    }
  }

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

  useEffect(() => {
    if (!entrenador) return;

    let activo = true;

    async function cargarEjercicios() {
      setCargandoEjercicios(true);
      setErrorEjercicios("");

      try {
        const biblioteca = await listarEjercicios();

        if (activo) {
          setEjercicios(biblioteca);
        }
      } catch (error) {
        if (activo) {
          setErrorEjercicios(error.message);
        }
      } finally {
        if (activo) {
          setCargandoEjercicios(false);
        }
      }
    }

    cargarEjercicios();

    return () => {
      activo = false;
    };
  }, [entrenador, intentoEjercicios]);

  function cambiarTema(nuevoTema) {
    setTema(nuevoTema);

    try {
      localStorage.setItem("voley-tema", nuevoTema);
    } catch {
      // La interfaz funciona sin almacenamiento.
    }
  }

  // Confirmar antes de abandonar formularios modificados.
  async function permitirSalida(cerrarCuenta = false) {
    if (confirmandoSalida.current || saliendo || guardandoSesion.current) {
      return false;
    }

    if (!hayCambiosPendientes && !(cerrarCuenta && hayBorradores)) {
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

    const permitido = await permitirSalida(true);

    if (!permitido) {
      return;
    }

    setSaliendo(true);
    setErrorSalida("");

    try {
      await cerrarSesion();

      setEntrenador(null);
      setEntrenamientos([]);
      setCargandoSesiones(true);
      setEjercicios([]);
      setErrorEjercicios("");
      setCargandoEjercicios(true);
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
        tema={tema}
        onCambiarTema={cambiarTema}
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
        cargandoSesiones ? (
          <p className="m-3" role="status">Cargando sesiones…</p>
        ) : errorSesiones ? (
          <div className="alert alert-danger m-3" role="alert">
            <p>No se pudieron cargar las sesiones. {errorSesiones}</p>
            <button type="button" className="btn btn-outline-danger"
              onClick={() => setIntentoSesiones((n) => n + 1)}>
              Reintentar
            </button>
          </div>
        ) : (
        <Entrenamientos
          onGuardarSesion={persistirSesion}
          onEliminar={(id) => setEntrenamientos(lista => lista.filter(s => s.id !== id))}
          onCopia={(ejercicio) => setEjercicios(lista => [...lista, ejercicio])}
          estadoBiblioteca={cargandoEjercicios ? "Cargando biblioteca…" : errorEjercicios}
          tema={tema}
          entrenamientos={entrenamientos}
          ejerciciosBiblioteca={ejercicios}
          onImportarSesion={sesion => setEntrenamientos(lista => [sesion, ...lista])}
          onCrearEntrenamiento={(nuevo) => {
            setEntrenamientos((anteriores) => [
              ...anteriores,
              { ...nuevo, idServidor: null, pendiente: true },
            ]);
          }}
          onActualizarEntrenamiento={(id, actualizar) => {
            setEntrenamientos((anteriores) =>
              anteriores.map((entrenamiento) =>
                entrenamiento.id === id
                  ? { ...actualizar(entrenamiento), pendiente: true }
                  : entrenamiento
              )
            );
          }}
          onCambiosPendientes={setHayCambiosPendientes}
        />
        )
      ) : cargandoEjercicios ? (
        <p className="m-3" role="status">
          Cargando tus ejercicios…
        </p>
      ) : errorEjercicios ? (
        <div className="alert alert-danger m-3" role="alert">
          <p>{errorEjercicios}</p>
          <button
            type="button"
            className="btn btn-outline-danger"
            onClick={() => setIntentoEjercicios((actual) => actual + 1)}
          >
            Reintentar
          </button>
        </div>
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
