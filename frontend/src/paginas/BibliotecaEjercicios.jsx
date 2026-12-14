import ArchivosBiblioteca from "../componentes/ArchivosBiblioteca";
import { useCallback, useEffect, useRef, useState } from "react";
import { tipos, objetivos } from "../datos/catalogos";
import { listarMateriales } from "../servicios/materiales";
import FormularioEjercicio from "../componentes/FormularioEjercicio";
import TarjetaEjercicio from "../componentes/TarjetaEjercicio";
import "./BibliotecaEjercicios.css";
import {
    confirmarEliminacion,
    confirmarDescarte,
    avisarExito,
} from "../servicios/alertas";
import SelectorCreacionEjercicio from "../componentes/SelectorCreacionEjercicio";
import {
    crearEjercicio,
    actualizarEjercicio,
    eliminarEjercicio as eliminarEjercicioAPI,
} from "../servicios/ejercicios";

const filtrosVacios = {
    texto: "",
    tipo: "",
    objetivos: [],
    modoObjetivos: "cualquiera",
    jugadores: "",
    material: "",
    duracionMaxima: "",
};

function normalizar(texto) {
    return texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
}

export default function BibliotecaEjercicios({
    tema,
    ejercicios,
    setEjercicios,
    onCambiosPendientes,
}) {
    const [mostrarFormulario, setMostrarFormulario] = useState(false);
    const [mostrarSelector, setMostrarSelector] = useState(false);
    const [ejercicioEnEdicion, setEjercicioEnEdicion] = useState(null);
    const [propuestaIA, setPropuestaIA] = useState(null);
    const [filtros, setFiltros] = useState(filtrosVacios);
    const [orden, setOrden] = useState("original");
    const zonaFormulario = useRef(null);
    const listadoEjercicios = useRef(null);

    const cambiosFormulario = useRef(false);
    const confirmandoCambio = useRef(false);

    const guardadoEnCurso = useRef(false);
    const [guardando, setGuardando] = useState(false);
    const [errorGuardado, setErrorGuardado] = useState("");
    const [errorListado, setErrorListado] = useState("");

    const [materiales, setMateriales] = useState([]);
    const [cargandoMateriales, setCargandoMateriales] = useState(true);
    const [errorMateriales, setErrorMateriales] = useState("");
    const [intentoMateriales, setIntentoMateriales] = useState(0);

    useEffect(() => {
        let activo = true;

        async function cargarMateriales() {
            setCargandoMateriales(true);
            setErrorMateriales("");

            try {
                const catalogo = await listarMateriales();

                if (activo) {
                    setMateriales(catalogo);
                }
            } catch (error) {
                if (activo) {
                    setErrorMateriales(
                        error.message || "No se pudieron cargar los materiales."
                    );
                }
            } finally {
                if (activo) {
                    setCargandoMateriales(false);
                }
            }
        }

        cargarMateriales();

        return () => {
            activo = false;
        };
    }, [intentoMateriales]);

    const registrarCambios = useCallback((hayCambios) => {
        cambiosFormulario.current = Boolean(hayCambios);
        onCambiosPendientes?.(Boolean(hayCambios));
    }, [onCambiosPendientes]);

    function abrirSelectorCreacion() {
        // Conservamos cualquier formulario que ya esté abierto.
        if (mostrarFormulario) {
            zonaFormulario.current?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });

            zonaFormulario.current?.querySelector("#titulo")?.focus();
            return;
        }

        setMostrarSelector(true);

        requestAnimationFrame(() => {
            zonaFormulario.current?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });
        });
    }

    async function abrirFormulario(ejercicio = null, borrador = null) {
        if (confirmandoCambio.current) return;

        const mismoFormulario =
            mostrarFormulario &&
            (ejercicioEnEdicion?.id ?? null) === (ejercicio?.id ?? null);

        // Si ya está abierto ese ejercicio, conservamos lo escrito.
        if (mismoFormulario) {
            zonaFormulario.current?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });

            zonaFormulario.current?.querySelector("#titulo")?.focus();
            return;
        }

        if (mostrarFormulario && cambiosFormulario.current) {
            confirmandoCambio.current = true;

            try {
                const descartar = await confirmarDescarte();

                if (!descartar) return;
            } finally {
                confirmandoCambio.current = false;
            }
        }

        setMostrarSelector(false);
        setErrorGuardado("");
        setEjercicioEnEdicion(ejercicio);
        setPropuestaIA(borrador);
        setMostrarFormulario(true);

        requestAnimationFrame(() => {
            zonaFormulario.current?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });

            zonaFormulario.current?.querySelector("#titulo")?.focus();
        });
    }

    function cerrarFormulario() {
        setMostrarFormulario(false);
        setEjercicioEnEdicion(null);
        setPropuestaIA(null);
    }

    async function guardarEjercicio(datos) {
        if (guardadoEnCurso.current) return;

        guardadoEnCurso.current = true;
        setGuardando(true);
        setErrorGuardado("");

        try {
            if (ejercicioEnEdicion) {
                const id = ejercicioEnEdicion.id;
                await actualizarEjercicio(id, datos);

                setEjercicios((anteriores) =>
                    anteriores.map((ejercicio) =>
                        ejercicio.id === id
                            ? { ...ejercicio, ...datos, id }
                            : ejercicio
                    )
                );
            } else {
                const creado = await crearEjercicio(datos);
                setEjercicios((anteriores) => [...anteriores, creado]);
            }

            cerrarFormulario();
            void avisarExito(
                ejercicioEnEdicion ? "Ejercicio actualizado." : "Ejercicio creado."
            );
        } catch (error) {
            setErrorGuardado(error.message);
        } finally {
            guardadoEnCurso.current = false;
            setGuardando(false);
        }
    }

    async function duplicarEjercicio(ejercicio) {
        if (guardadoEnCurso.current) return;

        guardadoEnCurso.current = true;
        setErrorListado("");

        try {
            const copia = await crearEjercicio({
                titulo: `${ejercicio.titulo} (copia)`,
                descripcion: ejercicio.descripcion,
                tipo: ejercicio.tipo,
                objetivos: ejercicio.objetivos,
                duracionMinutos: ejercicio.duracionMinutos,
                jugadoresMinimos: ejercicio.jugadoresMinimos,
                jugadoresMaximos: ejercicio.jugadoresMaximos,
                material: ejercicio.material,
            });

            setEjercicios((anteriores) =>
                anteriores.flatMap((elemento) =>
                    elemento.id === ejercicio.id ? [elemento, copia] : [elemento]
                )
            );

            void avisarExito("Copia creada.");
        } catch (error) {
            setErrorListado(error.message);
        } finally {
            guardadoEnCurso.current = false;
        }
    }

    async function eliminarEjercicio(ejercicio) {
        if (guardadoEnCurso.current) return;

        guardadoEnCurso.current = true;
        setErrorListado("");

        try {
            const confirmado = await confirmarEliminacion(ejercicio.titulo);
            if (!confirmado) return;

            await eliminarEjercicioAPI(ejercicio.id);

            setEjercicios((anteriores) =>
                anteriores.filter((elemento) => elemento.id !== ejercicio.id)
            );

            if (ejercicioEnEdicion?.id === ejercicio.id) {
                cerrarFormulario();
            }

            void avisarExito("Ejercicio eliminado.");
        } catch (error) {
            setErrorListado(error.message);
        } finally {
            guardadoEnCurso.current = false;
        }
    }

    function cambiarFiltro(evento) {
        const { name, value } = evento.target;
        setFiltros((anteriores) => ({ ...anteriores, [name]: value }));
    }

    function cambiarObjetivoFiltro(codigo) {
        setFiltros((anteriores) => ({
            ...anteriores,
            objetivos: anteriores.objetivos.includes(codigo)
                ? anteriores.objetivos.filter((objetivo) => objetivo !== codigo)
                : [...anteriores.objetivos, codigo],
        }));
    }

    const jugadores = Number(filtros.jugadores);
    const jugadoresValidos = filtros.jugadores === "" ||
        (Number.isInteger(jugadores) && jugadores > 0);

    const duracionMaxima = Number(filtros.duracionMaxima);

    const duracionValida = filtros.duracionMaxima === "" ||
        (Number.isInteger(duracionMaxima) && duracionMaxima > 0);

    const visibles = ejercicios.filter((ejercicio) => {
        const textoCoincide = normalizar(
            `${ejercicio.titulo} ${ejercicio.descripcion}`
        ).includes(normalizar(filtros.texto.trim()));

        const jugadoresCoinciden = filtros.jugadores === "" || (
            jugadoresValidos &&
            jugadores >= ejercicio.jugadoresMinimos &&
            (
                ejercicio.jugadoresMaximos == null ||
                jugadores <= ejercicio.jugadoresMaximos
            )
        );

        // Sin objetivos seleccionados, no filtramos por objetivos.
        const objetivosCoinciden = filtros.objetivos.length === 0 ||
            (
                filtros.modoObjetivos === "todos"
                    ? filtros.objetivos.every(
                        (objetivo) => ejercicio.objetivos.includes(objetivo)
                    )
                    : filtros.objetivos.some(
                        (objetivo) => ejercicio.objetivos.includes(objetivo)
                    )
            );

        const duracionCoincide = filtros.duracionMaxima === "" ||
            (
                duracionValida &&
                ejercicio.duracionMinutos <= duracionMaxima
            );

        return textoCoincide && duracionCoincide &&
            (!filtros.tipo || ejercicio.tipo === filtros.tipo) &&
            objetivosCoinciden &&
            jugadoresCoinciden &&
            (
                !filtros.material ||
                ejercicio.material.some(
                    (material) => material.nombre === filtros.material
                )
            );
    });

    // Ordenamos una copia para no cambiar el orden de la biblioteca original.
    const ejerciciosOrdenados = [...visibles];

    if (orden === "titulo") {
        ejerciciosOrdenados.sort((a, b) =>
            a.titulo.localeCompare(b.titulo, "es", { sensitivity: "base" })
        );
    } else if (orden === "duracion-asc") {
        ejerciciosOrdenados.sort((a, b) =>
            a.duracionMinutos - b.duracionMinutos
        );
    } else if (orden === "duracion-desc") {
        ejerciciosOrdenados.sort((a, b) =>
            b.duracionMinutos - a.duracionMinutos
        );
    }

    const hayFiltros =
        filtros.texto !== "" ||
        filtros.tipo !== "" ||
        filtros.objetivos.length > 0 ||
        filtros.jugadores !== "" ||
        filtros.material !== "" ||
        filtros.duracionMaxima !== "";

    function cambiarDespliegueTodos(abiertos) {
        const tarjetas = listadoEjercicios.current?.querySelectorAll(
            "details.bv-ejercicio"
        );

        tarjetas?.forEach((tarjeta) => {
            tarjeta.open = abiertos;
        });
    }

    return (
        <div className="vc-pagina" data-tema={tema}>
            <main className="bv-contenido">
                <header className="bv-presentacion">
                    <div>
                        <p className="bv-antetitulo">TU PRÓXIMO ENTRENAMIENTO EMPIEZA AQUÍ</p>
                        <h1>Biblioteca de ejercicios</h1>
                        <p className="bv-secundario">
                            Encuentra una idea, adáptala a tu equipo y vuelve a la pista.
                        </p>
                    </div>
                    <button className="bv-boton" onClick={abrirSelectorCreacion}>
                        + Nuevo ejercicio
                    </button>
                </header>

                {!mostrarFormulario && !mostrarSelector && (
                    <ArchivosBiblioteca total={ejercicios.length} setEjercicios={setEjercicios} />
                )}

                {cargandoMateriales && (
                    <p className="bv-aviso" role="status">Cargando materiales…</p>
                )}

                {errorMateriales && (
                    <div className="bv-aviso" role="alert">
                        <p>{errorMateriales}</p>
                        <button
                            type="button"
                            className="bv-boton secundario"
                            onClick={() => setIntentoMateriales((actual) => actual + 1)}
                        >
                            Reintentar carga de materiales
                        </button>
                    </div>
                )}


                <div ref={zonaFormulario}>
                    {mostrarSelector && (
                        <SelectorCreacionEjercicio
                            onCrearManual={() => abrirFormulario()}
                            onPropuestaGenerada={(propuesta) => abrirFormulario(null, propuesta)}
                            onCancelar={() => setMostrarSelector(false)}
                        />
                    )}
                    {mostrarFormulario && (
                        <FormularioEjercicio
                            key={ejercicioEnEdicion?.id ?? "nuevo"}
                            ejercicioInicial={ejercicioEnEdicion ?? propuestaIA}
                            esEdicion={Boolean(ejercicioEnEdicion)}
                            onGuardar={guardarEjercicio}
                            materiales={materiales}
                            onCancelar={cerrarFormulario}
                            onCambiosPendientes={registrarCambios}
                            guardando={guardando}
                            errorGuardado={errorGuardado}
                        />
                    )}
                </div>

                <section className="bv-panel" aria-labelledby="titulo-filtros">
                    <div className="bv-fila">
                        <h2 id="titulo-filtros">Encuentra tu ejercicio</h2>
                        {hayFiltros && (
                            <button
                                className="bv-boton secundario"
                                onClick={() => setFiltros({ ...filtrosVacios })}
                            >
                                Limpiar filtros
                            </button>
                        )}
                    </div>

                    <div className="bv-campo">
                        <label htmlFor="buscar">Buscar por título o descripción</label>
                        <input
                            id="buscar"
                            name="texto"
                            type="search"
                            placeholder="Por ejemplo: recepción, parejas, zona 4…"
                            value={filtros.texto}
                            onChange={cambiarFiltro}
                        />
                    </div>

                    <div className="bv-grid-formulario bv-grid-filtros">
                        {[
                            ["tipo", "Tipo", tipos, "Todos los tipos"],
                            ["material", "Material utilizado", materiales, "Cualquier material"],
                        ].map(([campo, titulo, catalogo, opcion]) => (
                            <div className="bv-campo" key={campo}>
                                <label htmlFor={`filtro-${campo}`}>{titulo}</label>
                                <select
                                    id={`filtro-${campo}`}
                                    name={campo}
                                    value={filtros[campo]}
                                    onChange={cambiarFiltro}
                                >
                                    <option value="">{opcion}</option>
                                    {catalogo.map((elemento) => (
                                        <option key={elemento.codigo} value={elemento.codigo}>
                                            {elemento.nombre}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        ))}

                        <div className="bv-campo">
                            <label htmlFor="filtro-jugadores">Jugadores disponibles</label>
                            <input
                                id="filtro-jugadores"
                                name="jugadores"
                                type="number"
                                min="1"
                                step="1"
                                inputMode="numeric"
                                placeholder="Sin filtrar"
                                value={filtros.jugadores}
                                onChange={cambiarFiltro}
                                aria-invalid={!jugadoresValidos}
                                aria-describedby={!jugadoresValidos ? "filtro-jugadores-error" : undefined}
                            />
                            {!jugadoresValidos && (
                                <p className="bv-error" id="filtro-jugadores-error">
                                    Introduce un entero mayor que cero.
                                </p>
                            )}
                        </div>
                        <div className="bv-campo">
                            <label htmlFor="filtro-duracion">Duración máxima (minutos)</label>
                            <input
                                id="filtro-duracion"
                                name="duracionMaxima"
                                type="number"
                                min="1"
                                step="1"
                                inputMode="numeric"
                                placeholder="Sin límite"
                                value={filtros.duracionMaxima}
                                onChange={cambiarFiltro}
                                aria-invalid={!duracionValida}
                                aria-describedby={
                                    !duracionValida ? "filtro-duracion-error" : undefined
                                }
                            />

                            {!duracionValida && (
                                <p className="bv-error" id="filtro-duracion-error">
                                    Introduce minutos enteros mayores que cero.
                                </p>
                            )}
                        </div>
                    </div>
                    <fieldset className="bv-grupo bv-filtro-objetivos">
                        <legend>Objetivos del ejercicio</legend>

                        <div className="bv-opciones">
                            {objetivos.map((objetivo) => (
                                <label className="bv-opcion" key={objetivo.codigo}>
                                    <input
                                        type="checkbox"
                                        checked={filtros.objetivos.includes(objetivo.codigo)}
                                        onChange={() => cambiarObjetivoFiltro(objetivo.codigo)}
                                    />
                                    {objetivo.nombre}
                                </label>
                            ))}
                        </div>

                        {filtros.objetivos.length > 0 && (
                            <div className="bv-modo-objetivos">
                                <span id="etiqueta-modo-objetivos">Mostrar ejercicios que trabajen:</span>

                                <div
                                    className="bv-opciones"
                                    role="group"
                                    aria-labelledby="etiqueta-modo-objetivos"
                                >
                                    <label className="bv-opcion">
                                        <input
                                            type="radio"
                                            name="modoObjetivos"
                                            value="cualquiera"
                                            checked={filtros.modoObjetivos === "cualquiera"}
                                            onChange={cambiarFiltro}
                                        />
                                        Cualquiera de los seleccionados
                                    </label>

                                    <label className="bv-opcion">
                                        <input
                                            type="radio"
                                            name="modoObjetivos"
                                            value="todos"
                                            checked={filtros.modoObjetivos === "todos"}
                                            onChange={cambiarFiltro}
                                        />
                                        Todos los seleccionados
                                    </label>
                                </div>
                            </div>
                        )}
                    </fieldset>
                </section>

                <div className="bv-resultados">
                    <div>
                        <h2>Tus ejercicios</h2>
                        <span className="bv-secundario" role="status">
                            {visibles.length} de {ejercicios.length} ejercicios
                        </span>
                    </div>

                    <div className="bv-campo bv-orden">
                        <label htmlFor="orden-ejercicios">Ordenar por</label>
                        <select
                            id="orden-ejercicios"
                            value={orden}
                            onChange={(evento) => setOrden(evento.target.value)}
                        >
                            <option value="original">Orden original</option>
                            <option value="titulo">Nombre: A–Z</option>
                            <option value="duracion-asc">Menor duración primero</option>
                            <option value="duracion-desc">Mayor duración primero</option>
                        </select>
                    </div>
                </div>

                {visibles.length > 0 && (
                    <div
                        className="bv-acciones"
                        role="group"
                        aria-label="Desplegar o plegar los ejercicios visibles"
                        style={{ marginBottom: "16px" }}
                    >
                        <button
                            type="button"
                            className="bv-boton secundario"
                            onClick={() => cambiarDespliegueTodos(true)}
                        >
                            Desplegar todos
                        </button>

                        <button
                            type="button"
                            className="bv-boton secundario"
                            onClick={() => cambiarDespliegueTodos(false)}
                        >
                            Plegar todos
                        </button>
                    </div>
                )}

                {errorListado && (
                    <p className="alert alert-danger" role="alert">
                        {errorListado}
                    </p>
                )}

                {visibles.length === 0 ? (
                    <section className="bv-panel bv-vacio">
                        <h3>
                            {ejercicios.length === 0
                                ? "Tu biblioteca empieza aquí"
                                : "No hay ejercicios con estos filtros"}
                        </h3>

                        <p className="bv-secundario">
                            {ejercicios.length === 0
                                ? "Crea tu primer ejercicio para preparar tus entrenamientos."
                                : "Prueba otra búsqueda o limpia los filtros para ver tu biblioteca."}
                        </p>

                        {ejercicios.length === 0 ? (
                            <button
                                type="button"
                                className="bv-boton"
                                onClick={abrirSelectorCreacion}
                            >
                                + Crear mi primer ejercicio
                            </button>
                        ) : (
                            <button
                                type="button"
                                className="bv-boton secundario"
                                onClick={() => setFiltros({ ...filtrosVacios })}
                            >
                                Limpiar filtros
                            </button>
                        )}
                    </section>
                ) : (
                    <div className="bv-listado" ref={listadoEjercicios}>
                        {ejerciciosOrdenados.map((ejercicio) => (
                            <TarjetaEjercicio
                                key={ejercicio.id}
                                ejercicio={ejercicio}
                                onEditar={abrirFormulario}
                                onDuplicar={duplicarEjercicio}
                                onEliminar={eliminarEjercicio}
                            />
                        ))}
                    </div>
                )
                }
            </main>
        </div>
    );
}