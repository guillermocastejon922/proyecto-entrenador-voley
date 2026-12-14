import { useRef, useState } from "react";
import { confirmarDescarte } from "../servicios/alertas";
import { tipos, objetivos } from "../datos/catalogos";
import useCambiosSinGuardar from "../hooks/useCambiosSinGuardar";

function enteroPositivo(valor) {
    if (String(valor).trim() === "") return null;

    const numero = Number(valor);
    return Number.isInteger(numero) && numero > 0 ? numero : null;
}

export default function FormularioEjercicio({
    ejercicioInicial,
    esEdicion = false,
    materiales,
    onGuardar,
    guardando,
    errorGuardado,
    onCancelar,
    onCambiosPendientes,
}) {
    const [formulario, setFormulario] = useState(() => ({
        titulo: ejercicioInicial?.titulo ?? "",
        descripcion: ejercicioInicial?.descripcion ?? "",
        tipo: ejercicioInicial?.tipo ?? "ANALITICO",
        objetivos: [...(ejercicioInicial?.objetivos ?? [])],
        duracionMinutos: ejercicioInicial?.duracionMinutos ?? "",
        jugadoresMinimos: ejercicioInicial?.jugadoresMinimos ?? "",
        jugadoresMaximos: ejercicioInicial?.jugadoresMaximos ?? "",
        material: (ejercicioInicial?.material ?? []).map((fila) => ({
            ...fila,
        })),
    }));

    const [errores, setErrores] = useState({});
    // Conservamos una fotografía del formulario al abrirlo.
    const valoresIniciales = useRef(JSON.stringify(formulario));
    const confirmandoCancelacion = useRef(false);

    const hayCambios =
        JSON.stringify(formulario) !== valoresIniciales.current;

    useCambiosSinGuardar(hayCambios, onCambiosPendientes);

    async function intentarCancelar() {
        if (confirmandoCancelacion.current) return;

        if (!hayCambios) {
            onCancelar();
            return;
        }

        confirmandoCancelacion.current = true;

        try {
            const descartar = await confirmarDescarte();

            if (descartar) {
                onCancelar();
            }
        } finally {
            confirmandoCancelacion.current = false;
        }
    }

    function cambiarCampo(evento) {
        const { name, value } = evento.target;
        setFormulario((anterior) => ({ ...anterior, [name]: value }));
    }

    function cambiarObjetivo(codigo) {
        setFormulario((anterior) => ({
            ...anterior,
            objetivos: anterior.objetivos.includes(codigo)
                ? anterior.objetivos.filter((valor) => valor !== codigo)
                : [...anterior.objetivos, codigo],
        }));
    }

    function agregarMaterial() {
        setFormulario((anterior) => {
            const disponible = materiales.find(
                (material) => !anterior.material.some(
                    (fila) => fila.nombre === material.codigo
                )
            );

            if (!disponible) return anterior;

            return {
                ...anterior,
                material: [
                    ...anterior.material,
                    { nombre: disponible.codigo, cantidad: 1 },
                ],
            };
        });
    }

    function cambiarMaterial(indice, campo, valor) {
        setFormulario((anterior) => ({
            ...anterior,
            material: anterior.material.map((fila, posicion) =>
                posicion === indice ? { ...fila, [campo]: valor } : fila
            ),
        }));
    }

    function quitarMaterial(indice) {
        setFormulario((anterior) => ({
            ...anterior,
            material: anterior.material.filter(
                (_, posicion) => posicion !== indice
            ),
        }));
    }

    function guardar(evento) {
        evento.preventDefault();

        const nuevosErrores = {};
        const duracion = enteroPositivo(formulario.duracionMinutos);
        const minimo = enteroPositivo(formulario.jugadoresMinimos);
        const maximoVacio =
            String(formulario.jugadoresMaximos).trim() === "";
        const maximo = maximoVacio
            ? null
            : enteroPositivo(formulario.jugadoresMaximos);

        if (!formulario.titulo.trim()) {
            nuevosErrores.titulo = "Escribe un título.";
        }

        if (!formulario.descripcion.trim()) {
            nuevosErrores.descripcion = "Explica cómo se realiza el ejercicio.";
        }

        if (!tipos.some((tipo) => tipo.codigo === formulario.tipo)) {
            nuevosErrores.tipo = "Selecciona un tipo válido.";
        }

        if (
            formulario.objetivos.length === 0 ||
            new Set(formulario.objetivos).size !== formulario.objetivos.length ||
            formulario.objetivos.some(
                (codigo) => !objetivos.some((objetivo) => objetivo.codigo === codigo)
            )
        ) {
            nuevosErrores.objetivos = "Selecciona al menos un objetivo válido, sin repetir.";
        }

        if (duracion === null) {
            nuevosErrores.duracionMinutos = "Introduce minutos enteros mayores que cero.";
        }

        if (minimo === null) {
            nuevosErrores.jugadoresMinimos = "Introduce un mínimo entero mayor que cero.";
        }

        if (!maximoVacio && maximo === null) {
            nuevosErrores.jugadoresMaximos = "Introduce un entero positivo o deja vacío.";
        } else if (maximo !== null && minimo !== null && maximo < minimo) {
            nuevosErrores.jugadoresMaximos = "El máximo no puede ser inferior al mínimo.";
        }

        const nombres = formulario.material.map((fila) => fila.nombre);

        if (
            new Set(nombres).size !== nombres.length ||
            formulario.material.some(
                (fila) =>
                    !materiales.some((material) => material.codigo === fila.nombre) ||
                    enteroPositivo(fila.cantidad) === null
            )
        ) {
            nuevosErrores.material =
                "Selecciona materiales sin repetir y cantidades enteras mayores que cero.";
        }

        setErrores(nuevosErrores);

        if (Object.keys(nuevosErrores).length > 0) return;

        // Construimos solo los campos del contrato; no enviamos id ni propietario.
        onGuardar({
            titulo: formulario.titulo.trim(),
            descripcion: formulario.descripcion.trim(),
            tipo: formulario.tipo,
            objetivos: [...formulario.objetivos],
            duracionMinutos: duracion,
            jugadoresMinimos: minimo,
            jugadoresMaximos: maximo,
            material: formulario.material.map((fila) => ({
                nombre: fila.nombre,
                cantidad: enteroPositivo(fila.cantidad),
            })),
        });
    }

    function atributos(campo) {
        return {
            id: campo,
            name: campo,
            value: formulario[campo],
            onChange: cambiarCampo,
            "aria-invalid": Boolean(errores[campo]),
            "aria-describedby": errores[campo] ? `${campo}-error` : undefined,
        };
    }

    function mostrarError(campo) {
        return errores[campo] ? (
            <p className="bv-error" id={`${campo}-error`}>
                {errores[campo]}
            </p>
        ) : null;
    }

    return (
        <section className="bv-panel bv-formulario" aria-labelledby="titulo-formulario">
            <header className="bv-fila">
                <div>
                    <p className="bv-antetitulo">DISEÑA TU EJERCICIO</p>
                    <h2 id="titulo-formulario">
                        {esEdicion ? "Editar ejercicio" : "Nuevo ejercicio"}
                    </h2>
                </div>
                <button type="button" className="bv-boton secundario" onClick={intentarCancelar}>
                    Cancelar
                </button>
            </header>

            <form onSubmit={guardar} noValidate>
                {Object.keys(errores).length > 0 && (
                    <p className="bv-error" role="alert">
                        Revisa los campos indicados antes de guardar.
                    </p>
                )}

                <div className="bv-campo">
                    <label htmlFor="titulo">Título</label>
                    <input {...atributos("titulo")} required />
                    {mostrarError("titulo")}
                </div>

                <div className="bv-campo">
                    <label htmlFor="descripcion">Cómo se realiza</label>
                    <textarea {...atributos("descripcion")} rows={4} required />
                    {mostrarError("descripcion")}
                </div>

                <div className="bv-grid-formulario">
                    <div className="bv-campo">
                        <label htmlFor="tipo">Tipo de ejercicio</label>
                        <select {...atributos("tipo")}>
                            {tipos.map((tipo) => (
                                <option key={tipo.codigo} value={tipo.codigo}>
                                    {tipo.nombre}
                                </option>
                            ))}
                        </select>
                        {mostrarError("tipo")}
                    </div>

                    {[
                        ["duracionMinutos", "Duración (minutos)"],
                        ["jugadoresMinimos", "Jugadores mínimos"],
                        ["jugadoresMaximos", "Jugadores máximos (opcional)"],
                    ].map(([campo, texto]) => (
                        <div className="bv-campo" key={campo}>
                            <label htmlFor={campo}>{texto}</label>
                            <input
                                {...atributos(campo)}
                                type="number"
                                min="1"
                                step="1"
                                inputMode="numeric"
                                required={campo !== "jugadoresMaximos"}
                                placeholder={campo === "jugadoresMaximos" ? "Sin máximo" : ""}
                            />
                            {mostrarError(campo)}
                        </div>
                    ))}
                </div>

                <fieldset className="bv-grupo">
                    <legend>Objetivos · selecciona al menos uno</legend>
                    <div className="bv-opciones">
                        {objetivos.map((objetivo) => (
                            <label className="bv-opcion" key={objetivo.codigo}>
                                <input
                                    type="checkbox"
                                    checked={formulario.objetivos.includes(objetivo.codigo)}
                                    onChange={() => cambiarObjetivo(objetivo.codigo)}
                                    aria-describedby={errores.objetivos ? "objetivos-error" : undefined}
                                />
                                {objetivo.nombre}
                            </label>
                        ))}
                    </div>
                    {mostrarError("objetivos")}
                </fieldset>

                <fieldset className="bv-grupo">
                    <legend>Material necesario</legend>
                    <p className="bv-secundario">
                        Añade cada material y su cantidad. Si no necesitas material, deja la lista vacía.
                    </p>

                    {formulario.material.map((fila, indice) => (
                        <div className="bv-material" key={indice}>
                            <div className="bv-campo">
                                <label htmlFor={`material-${indice}`}>Material {indice + 1}</label>
                                <select
                                    id={`material-${indice}`}
                                    value={fila.nombre}
                                    onChange={(evento) =>
                                        cambiarMaterial(indice, "nombre", evento.target.value)
                                    }
                                    aria-describedby={errores.material ? "material-error" : undefined}
                                >
                                    {materiales.map((material) => (
                                        <option
                                            key={material.codigo}
                                            value={material.codigo}
                                            disabled={formulario.material.some(
                                                (otra, posicion) =>
                                                    posicion !== indice &&
                                                    otra.nombre === material.codigo
                                            )}
                                        >
                                            {material.nombre}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="bv-campo">
                                <label htmlFor={`cantidad-${indice}`}>Cantidad</label>
                                <input
                                    id={`cantidad-${indice}`}
                                    type="number"
                                    min="1"
                                    step="1"
                                    inputMode="numeric"
                                    value={fila.cantidad}
                                    onChange={(evento) =>
                                        cambiarMaterial(indice, "cantidad", evento.target.value)
                                    }
                                    aria-describedby={errores.material ? "material-error" : undefined}
                                />
                            </div>

                            <button
                                type="button"
                                className="bv-boton peligro"
                                onClick={() => quitarMaterial(indice)}
                                aria-label={`Quitar material ${indice + 1}`}
                            >
                                Quitar
                            </button>
                        </div>
                    ))}

                    {mostrarError("material")}

                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={agregarMaterial}
                        disabled={formulario.material.length >= materiales.length}
                    >
                        + Añadir material
                    </button>
                </fieldset>

                {errorGuardado && (
                    <p className="alert alert-danger" role="alert">
                        {errorGuardado}
                    </p>
                )}

                <div className="bv-acciones">
                    <button type="submit" className="bv-boton" disabled={guardando}>
                        {guardando
                            ? "Guardando…"
                            : esEdicion ? "Guardar cambios" : "Crear ejercicio"}
                    </button>

                    <button
                        type="button"
                        className="bv-boton secundario"
                        onClick={intentarCancelar}
                        disabled={guardando}
                    >
                        Cancelar
                    </button>
                </div>
            </form>
        </section>
    );
}