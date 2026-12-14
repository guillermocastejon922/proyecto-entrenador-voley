import AccionesSesion from "../componentes/AccionesSesion";
import ResumenEjercicio from "../componentes/ResumenEjercicio";
import CopiarEjercicio from "../componentes/CopiarEjercicio";
import { useEffect, useRef, useState } from "react";
import SelectorEjercicios from "../componentes/SelectorEjercicios";
import {
    avisarExito,
    confirmarQuitarDeSesion,
    confirmarDescarte,
} from "../servicios/alertas";
import useCambiosSinGuardar from "../hooks/useCambiosSinGuardar";

export default function DetalleEntrenamiento({
    entrenamiento,
    ejerciciosBiblioteca = [],
    onActualizar,
    onGuardarSesion,
    onEliminar, onCopia, estadoBiblioteca,
    onVolver,
    onCambiosPendientes,
}) {
    const tituloRef = useRef(null);
    const ejercicios = entrenamiento.ejercicios ?? [];
    const [sustituirId, setSustituirId] = useState(null);
    const [mostrarSelector, setMostrarSelector] = useState(false);


    const [editando, setEditando] = useState(false);

    const [datosEdicion, setDatosEdicion] = useState({
        titulo: entrenamiento.titulo,
        fecha: entrenamiento.fecha,
        objetivos: entrenamiento.objetivos,
    });

    const [errorEdicion, setErrorEdicion] = useState("");

    const hayCambiosEdicion = editando && (
        datosEdicion.titulo !== entrenamiento.titulo ||
        datosEdicion.fecha !== entrenamiento.fecha ||
        datosEdicion.objetivos !== entrenamiento.objetivos
    );

    useCambiosSinGuardar(hayCambiosEdicion, onCambiosPendientes);

    const [guardando, setGuardando] = useState(false);
    const [errorGuardado, setErrorGuardado] = useState("");
    const cantidadValida = ejercicios.length >= 1 && ejercicios.length <= 20;

    async function guardarEnServidor() {
        if (guardando || editando || !cantidadValida || !entrenamiento.pendiente) return;
        setGuardando(true);
        setErrorGuardado("");
        try {
            await onGuardarSesion(entrenamiento);
            avisarExito("Sesión guardada.");
        } catch (error) {
            const detalle = Object.values(error.errores ?? {}).join(" ");
            setErrorGuardado(detalle || error.message || "No se pudo guardar la sesión.");
        } finally {
            setGuardando(false);
        }
    }

    function iniciarEdicion() {
        setDatosEdicion({
            titulo: entrenamiento.titulo,
            fecha: entrenamiento.fecha,
            objetivos: entrenamiento.objetivos,
        });

        setErrorEdicion("");
        setEditando(true);
    }

    function cambiarDato(evento) {
        const { name, value } = evento.target;

        setDatosEdicion((anterior) => ({
            ...anterior,
            [name]: value,
        }));
    }

    function guardarDatos(evento) {
        evento.preventDefault();

        if (
            !datosEdicion.titulo.trim() ||
            !datosEdicion.fecha ||
            !datosEdicion.objetivos.trim()
        ) {
            setErrorEdicion("Completa todos los campos.");
            return;
        }

        onActualizar((actual) => ({
            ...actual,
            titulo: datosEdicion.titulo.trim(),
            fecha: datosEdicion.fecha,
            objetivos: datosEdicion.objetivos.trim(),
        }));

        setErrorEdicion("");
        setEditando(false);
    }

    async function cancelarEdicion() {
        if (hayCambiosEdicion) {
            const confirmado = await confirmarDescarte();

            if (!confirmado) return false;
        }

        setEditando(false);
        setErrorEdicion("");
        return true;
    }

    async function volverAlListado() {
        if (editando) {
            const permitido = await cancelarEdicion();
            if (!permitido) return;
        }

        onVolver();
    }


    const duracionTotal = ejercicios.reduce(
        (total, ejercicio) =>
            total + (Number(ejercicio.duracionMinutos) || 0),
        0
    );

    useEffect(() => {
        tituloRef.current?.focus();
    }, [entrenamiento.id]);

    function cerrarSelector() {
        setMostrarSelector(false);
        setSustituirId(null);
    }

    function anadirEjercicio(ejercicio) {
        const copia = {
            ...structuredClone(ejercicio),
            id: crypto.randomUUID(),
            ejercicioOrigenId: ejercicio.id,
        };

        onActualizar((actual) => ({
            ...actual,
            ejercicios: sustituirId
                ? actual.ejercicios.map(e => e.id === sustituirId ? copia : e)
                : [...actual.ejercicios, copia],
        }));
        if (sustituirId) {
            cerrarSelector();
            requestAnimationFrame(() => document.getElementById("minutos-" + copia.id)?.focus());
        }
    }

    function moverEjercicio(id, desplazamiento) {
        onActualizar((actual) => {
            const lista = [...actual.ejercicios];
            const origen = lista.findIndex((ejercicio) => ejercicio.id === id);
            const destino = origen + desplazamiento;

            if (origen < 0 || destino < 0 || destino >= lista.length) {
                return actual;
            }

            [lista[origen], lista[destino]] = [lista[destino], lista[origen]];

            return { ...actual, ejercicios: lista };
        });
    }

    function cambiarDuracion(id, minutos) {
        onActualizar((actual) => ({
            ...actual,
            ejercicios: actual.ejercicios.map((ejercicio) =>
                ejercicio.id === id
                    ? { ...ejercicio, duracionMinutos: minutos }
                    : ejercicio
            ),
        }));
    }

    async function quitarEjercicio(ejercicio) {
        const confirmado = await confirmarQuitarDeSesion(ejercicio.titulo);

        if (!confirmado) return;
        if (sustituirId === ejercicio.id) cerrarSelector();

        onActualizar((actual) => ({
            ...actual,
            ejercicios: actual.ejercicios.filter(
                (elemento) => elemento.id !== ejercicio.id
            ),
        }));
    }

    return (
        <div className="entrenamiento-detalle" inert={guardando} aria-busy={guardando}>
            <div>
                <button
                    type="button"
                    className="bv-boton secundario"
                    onClick={volverAlListado}
                >
                    Volver a entrenamientos
                </button>
            </div>

            <header>
                <p className="bv-antetitulo">DETALLE DE LA SESIÓN</p>

                <h1 ref={tituloRef} tabIndex={-1}>
                    {entrenamiento.titulo}
                </h1>

                <div className="entrenamiento-datos bv-secundario">
                    <time dateTime={entrenamiento.fecha}>
                        {entrenamiento.fecha.split("-").reverse().join("/")}
                    </time>

                    <span>{ejercicios.length} ejercicios</span>
                    <span>{duracionTotal} min</span>
                </div>
                <button
                    type="button"
                    className="bv-boton secundario mt-3"
                    onClick={iniciarEdicion}
                    disabled={editando}
                >
                    Editar datos
                </button>
            </header>

            {editando && (
                <form
                    className="bv-panel bv-formulario"
                    onSubmit={guardarDatos}
                >
                    <h2 className="mb-4">Editar entrenamiento</h2>

                    {errorEdicion && (
                        <p className="bv-error" role="alert">
                            {errorEdicion}
                        </p>
                    )}

                    <div className="bv-campo">
                        <label htmlFor="editar-sesion-titulo">
                            Nombre del entrenamiento
                        </label>

                        <input
                            id="editar-sesion-titulo"
                            name="titulo" maxLength={200}
                            type="text"
                            value={datosEdicion.titulo}
                            onChange={cambiarDato}
                            required
                        />
                    </div>

                    <div className="bv-campo">
                        <label htmlFor="editar-sesion-fecha">
                            Fecha
                        </label>

                        <input
                            id="editar-sesion-fecha"
                            name="fecha"
                            type="date"
                            value={datosEdicion.fecha}
                            onChange={cambiarDato}
                            required
                        />
                    </div>

                    <div className="bv-campo">
                        <label htmlFor="editar-sesion-objetivos">
                            Objetivos de la sesión
                        </label>

                        <textarea
                            id="editar-sesion-objetivos"
                            name="objetivos" maxLength={2000}
                            rows={4}
                            value={datosEdicion.objetivos}
                            onChange={cambiarDato}
                            required
                        />
                    </div>

                    <div className="bv-acciones">
                        <button type="submit" className="bv-boton">
                            Aplicar cambios
                        </button>

                        <button
                            type="button"
                            className="bv-boton secundario"
                            onClick={cancelarEdicion}
                        >
                            Cancelar
                        </button>
                    </div>
                </form>
            )}

            <div className="bv-aviso">
                <AccionesSesion sesion={entrenamiento} editando={editando}
                    guardando={guardando} onGuardar={guardarEnServidor} onEliminar={onEliminar} />
                {errorGuardado && <p className="bv-error mt-2" role="alert">{errorGuardado}</p>}
            </div>

            <section
                className="bv-panel"
                aria-labelledby="titulo-objetivos-sesion"
            >
                <h2 id="titulo-objetivos-sesion">Objetivos de la sesión</h2>

                <p className="entrenamiento-texto mt-3 mb-0">
                    {entrenamiento.objetivos}
                </p>
            </section>

            <section aria-labelledby="titulo-ejercicios-sesion">
                <div className="bv-fila mb-3">
                    <h2 id="titulo-ejercicios-sesion">
                        Ejercicios del entrenamiento
                    </h2>

                    {!mostrarSelector && !estadoBiblioteca && ejercicios.length < 20 && (
                        <button
                            type="button"
                            className="bv-boton"
                            onClick={() => setMostrarSelector(true)}
                        >
                            + Añadir desde Biblioteca
                        </button>
                    )}
                </div>

                {estadoBiblioteca && <p role="status">{estadoBiblioteca}</p>}
                {ejercicios.length >= 20 && <p className="bv-secundario">Límite de 20 ejercicios. Puedes sustituir o quitar uno.</p>}
                {mostrarSelector && (
                    <div className="mb-4">
                        <SelectorEjercicios key={sustituirId ?? "alta"}
                            ejercicios={ejerciciosBiblioteca}
                            onAnadir={anadirEjercicio}
                            sustituyendo={ejercicios.find(e => e.id === sustituirId)?.titulo}
                            onCerrar={cerrarSelector}
                        />
                    </div>
                )}

                {ejercicios.length === 0 ? (
                    <div className="bv-panel bv-vacio">
                        <h3 className="h5">Esta sesión todavía no tiene ejercicios</h3>

                        <p className="bv-secundario mt-3 mb-0">
                            Pulsa «Añadir desde Biblioteca» para elegir los ejercicios de esta sesión.
                        </p>
                    </div>
                ) : (
                    <ol className="entrenamiento-ejercicios">
                        {ejercicios.map((ejercicio, indice) => (
                            <li
                                className="bv-panel entrenamiento-ejercicio"
                                key={ejercicio.id ?? indice}
                            >
                                <span className="entrenamiento-numero" aria-hidden="true">
                                    {String(indice + 1).padStart(2, "0")}
                                </span>

                                <div className="entrenamiento-ejercicio-contenido">
                                    <div className="entrenamiento-ejercicio-cabecera">
                                        <h3 className="h5 mb-0">{ejercicio.titulo}</h3>

                                        <span className="bv-tipo">
                                            {Number(ejercicio.duracionMinutos) || 0} min
                                        </span>
                                    </div>

                                    <ResumenEjercicio ejercicio={ejercicio} />
                                    <p className="entrenamiento-texto mt-3 mb-0">
                                        {ejercicio.descripcion || "Sin descripción."}
                                    </p>
                                    <div className="sesion-ejercicio-controles">
                                        <div className="bv-campo sesion-duracion">
                                            <label htmlFor={`minutos-${ejercicio.id}`}>Minutos</label>

                                            <input
                                                key={`${ejercicio.id}-${ejercicio.duracionMinutos}`}
                                                id={`minutos-${ejercicio.id}`}
                                                type="number"
                                                min="1"
                                                step="1"
                                                required
                                                defaultValue={ejercicio.duracionMinutos}
                                                onBlur={(evento) => {
                                                    const campo = evento.currentTarget;
                                                    const minutos = Number(campo.value);

                                                    if (
                                                        campo.value.trim() === "" ||
                                                        !Number.isSafeInteger(minutos) ||
                                                        minutos <= 0 || minutos > 2147483647
                                                    ) {
                                                        campo.value = String(ejercicio.duracionMinutos);
                                                        return;
                                                    }

                                                    if (minutos !== ejercicio.duracionMinutos) {
                                                        cambiarDuracion(ejercicio.id, minutos);
                                                    }
                                                }}
                                                onKeyDown={(evento) => {
                                                    if (evento.key === "Enter") {
                                                        evento.preventDefault();
                                                        evento.currentTarget.blur();
                                                    }
                                                }}
                                                aria-describedby={`ayuda-minutos-${ejercicio.id}`}
                                            />

                                            <small
                                                id={`ayuda-minutos-${ejercicio.id}`}
                                                className="bv-secundario"
                                            >
                                                Enter o salir del campo para aplicar. Solo enteros positivos;
                                                un valor inválido restaura el anterior.
                                            </small>
                                        </div>

                                        <div className="bv-acciones">
                                            {!estadoBiblioteca && <>
                                                <CopiarEjercicio ejercicio={ejercicio} biblioteca={ejerciciosBiblioteca} onCopia={onCopia} />
                                                <button type="button" className="bv-boton secundario"
                                                    onClick={() => {
                                                        setSustituirId(ejercicio.id);
                                                        setMostrarSelector(true);
                                                    }}>Sustituir</button>
                                            </>}
                                            <button
                                                type="button"
                                                className="bv-boton secundario"
                                                disabled={indice === 0}
                                                onClick={() => moverEjercicio(ejercicio.id, -1)}
                                                aria-label={`Subir ${ejercicio.titulo}`}
                                            >
                                                Subir
                                            </button>

                                            <button
                                                type="button"
                                                className="bv-boton secundario"
                                                disabled={indice === ejercicios.length - 1}
                                                onClick={() => moverEjercicio(ejercicio.id, 1)}
                                                aria-label={`Bajar ${ejercicio.titulo}`}
                                            >
                                                Bajar
                                            </button>

                                            <button
                                                type="button"
                                                className="bv-boton secundario sesion-quitar"
                                                onClick={() => quitarEjercicio(ejercicio)}
                                                aria-label={`Quitar ${ejercicio.titulo} de la sesión`}
                                            >
                                                Quitar
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </li>
                        ))}
                    </ol>
                )}
            </section>
        </div>
    );
}