import { useEffect, useState } from "react";
import "./Acceso.css";
import BotonTema from "../componentes/BotonTema";

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function obtenerTemaInicial() {
    try {
        const guardado = localStorage.getItem("voley-tema");

        if (guardado === "claro" || guardado === "oscuro") {
            return guardado;
        }
    } catch {
        // La página funciona aunque el navegador bloquee el almacenamiento.
    }

    return "claro";
}

function Icono({ tipo, ...props }) {
    return (
        <svg
            width="20"
            height="20"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="1.7"
            strokeLinecap="round"
            strokeLinejoin="round"
            aria-hidden="true"
            {...props}
        >
            {tipo === "sol" && (
                <>
                    <circle cx="12" cy="12" r="4" />
                    <path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5" />
                </>
            )}

            {tipo === "luna" && (
                <path d="M20.5 13.2A8.5 8.5 0 0 1 10.8 3.5a8.5 8.5 0 1 0 9.7 9.7Z" />
            )}

            {tipo === "balon" && (
                <>
                    <circle cx="12" cy="12" r="10" />
                    <path d="M4 6c7 0 12 6 12 15M11 2c-2 8 3 12 11 11M2 15c8 2 14-3 15-11" />
                </>
            )}

            {tipo === "ojo" && (
                <>
                    <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z" />
                    <circle cx="12" cy="12" r="3" />
                </>
            )}

            {tipo === "ojo-cerrado" && (
                <>
                    <path d="m3 3 18 18M10.6 5.1A12 12 0 0 1 12 5c6.5 0 10 7 10 7a20 20 0 0 1-3.2 4.1M6.3 6.3A22 22 0 0 0 2 12s3.5 7 10 7a12 12 0 0 0 5.1-1.1" />
                    <path d="M9.9 9.9a3 3 0 0 0 4.2 4.2" />
                </>
            )}
        </svg>
    );
}

function CampoContrasena({
    id,
    etiqueta,
    value,
    onChange,
    autoComplete,
    estado = "",
    descripcion,
}) {
    const [visible, setVisible] = useState(false);

    return (
        <div className="acceso-campo">
            <label htmlFor={id}>{etiqueta}</label>

            <div className="acceso-password">
                <input
                    id={id}
                    name={id}
                    type={visible ? "text" : "password"}
                    value={value}
                    onChange={onChange}
                    autoComplete={autoComplete}
                    required
                    className={estado}
                    aria-invalid={estado === "es-error"}
                    aria-describedby={descripcion}
                />

                <button
                    type="button"
                    className="acceso-ojo"
                    onClick={() => setVisible(!visible)}
                    aria-label={`${visible ? "Ocultar" : "Mostrar"} ${etiqueta.toLowerCase()}`}
                    aria-pressed={visible}
                >
                    <Icono tipo={visible ? "ojo-cerrado" : "ojo"} />
                </button>
            </div>
        </div>
    );
}

export default function Acceso({
    onLogin,
    onRegister,
    onRecuperar,
}) {
    const [tema, setTema] = useState(obtenerTemaInicial);
    const [registro, setRegistro] = useState(false);

    const [nombre, setNombre] = useState("");
    const [correo, setCorreo] = useState("");
    const [contrasena, setContrasena] = useState("");
    const [repetirContrasena, setRepetirContrasena] = useState("");
    const [recordarme, setRecordarme] = useState(false);

    const [enviando, setEnviando] = useState(false);
    const [mensaje, setMensaje] = useState(null);

    useEffect(() => {
        try {
            localStorage.setItem("voley-tema", tema);
        } catch {
            // El cambio de tema sigue funcionando durante esta visita.
        }
    }, [tema]);

    const correoLimpio = correo.trim();
    const correoValido = CORREO_VALIDO.test(correoLimpio);

    // Requisitos de contraseña acordados con el backend.
    const requisitos = [
        {
            texto: "9 caracteres o más",
            cumplido: contrasena.length >= 9,
        },
        {
            texto: "Una mayúscula",
            cumplido: /\p{Lu}/u.test(contrasena),
        },
        {
            texto: "Una minúscula",
            cumplido: /\p{Ll}/u.test(contrasena),
        },
        {
            texto: "Un número",
            cumplido: /[0-9]/.test(contrasena),
        },
        {
            // BCrypt admite un máximo de 72 bytes en UTF-8.
            texto: "Máximo 72 bytes",
            cumplido: new TextEncoder().encode(contrasena).length <= 72,
        },
    ];

    const contrasenaValida = requisitos.every(
        (requisito) => requisito.cumplido
    );

    const coinciden =
        repetirContrasena.length > 0 &&
        contrasena === repetirContrasena;

    // Comprobamos los mismos límites que utiliza el backend.
    const formularioValido = registro
        ? nombre.trim().length > 0 &&
        nombre.trim().length <= 150 &&
        correoValido &&
        correoLimpio.length <= 254 &&
        contrasenaValida &&
        coinciden
        : correoValido &&
        contrasena.length > 0 &&
        new TextEncoder().encode(contrasena).length <= 72;

    function actualizar(setter) {
        return (event) => {
            setter(event.target.value);
            setMensaje(null);
        };
    }

    function cambiarPantalla() {
        if (enviando) return;

        setRegistro(!registro);
        setNombre("");
        setContrasena("");
        setRepetirContrasena("");
        setRecordarme(false);
        setMensaje(null);
    }

    async function enviarFormulario(event) {
        event.preventDefault();

        if (!formularioValido || enviando) return;

        const accion = registro ? onRegister : onLogin;

        if (typeof accion !== "function") {
            setMensaje({
                tipo: "error",
                texto:
                    "El formulario está listo, pero falta conectar esta acción con la autenticación del proyecto.",
            });
            return;
        }

        setEnviando(true);
        setMensaje(null);

        try {
            if (registro) {
                await accion({
                    nombre: nombre.trim(),
                    correo: correoLimpio,
                    contrasena,
                });

                setRegistro(false);
                setNombre("");
                setContrasena("");
                setRepetirContrasena("");

                setMensaje({
                    tipo: "correcto",
                    texto: "Cuenta creada. Ya puedes iniciar sesión.",
                });
            } else {
                await accion({
                    correo: correoLimpio,
                    contrasena,
                    recordarme,
                });
            }
        } catch (error) {
            setMensaje({
                tipo: "error",
                texto:
                    error instanceof Error
                        ? error.message
                        : "No se ha podido completar la operación. Inténtalo de nuevo.",
            });
        } finally {
            setEnviando(false);
        }
    }

    async function recuperarContrasena() {
        if (typeof onRecuperar !== "function") {
            setMensaje({
                tipo: "error",
                texto: "La recuperación de contraseña todavía no está conectada.",
            });
            return;
        }

        setEnviando(true);
        setMensaje(null);

        try {
            await onRecuperar(correoLimpio);
        } catch (error) {
            setMensaje({
                tipo: "error",
                texto:
                    error instanceof Error
                        ? error.message
                        : "No se ha podido abrir la recuperación de contraseña.",
            });
        } finally {
            setEnviando(false);
        }
    }

    return (
        <div className="acceso" data-tema={tema}>
            <header className="acceso-cabecera">
                <div className="acceso-marca">
                    <Icono tipo="balon" width="32" height="32" />
                    <span>VolleyCoach</span>
                </div>

                <BotonTema
                    tema={tema}
                    onCambiarTema={() =>
                        setTema((actual) =>
                            actual === "claro" ? "oscuro" : "claro"
                        )
                    }
                    className="acceso-tema"
                />
            </header>

            <main className="acceso-contenido">
                <section
                    className="acceso-tarjeta"
                    aria-labelledby="acceso-titulo"
                >
                    <p className="acceso-antetitulo">
                        {registro
                            ? "TU EQUIPO EMPIEZA AQUÍ"
                            : "TU PISTA, TU EQUIPO"}
                    </p>

                    <h1 id="acceso-titulo">
                        {registro ? "Crea tu cuenta" : "Vuelve a la pista"}
                    </h1>

                    <p className="acceso-descripcion">
                        {registro
                            ? "Organiza tu equipo desde el primer día."
                            : "Entra para preparar tu próximo entrenamiento."}
                    </p>

                    <form onSubmit={enviarFormulario} noValidate>
                        <fieldset
                            className="acceso-formulario"
                            disabled={enviando}
                            aria-busy={enviando}
                        >
                            <legend className="acceso-sr">
                                {registro ? "Registro" : "Inicio de sesión"}
                            </legend>

                            {registro && (
                                <div className="acceso-campo">
                                    <label htmlFor="nombre">Nombre</label>
                                    <input
                                        id="nombre"
                                        name="nombre"
                                        type="text"
                                        value={nombre}
                                        onChange={actualizar(setNombre)}
                                        autoComplete="name"
                                        placeholder="Tu nombre"
                                        required
                                    />
                                </div>
                            )}

                            <div className="acceso-campo">
                                <label htmlFor="correo">Correo electrónico</label>

                                <input
                                    id="correo"
                                    name="correo"
                                    type="email"
                                    value={correo}
                                    onChange={actualizar(setCorreo)}
                                    autoComplete={registro ? "email" : "username"}
                                    autoCapitalize="none"
                                    spellCheck={false}
                                    placeholder="nombre@ejemplo.com"
                                    required
                                    className={
                                        correo.length === 0
                                            ? ""
                                            : correoValido
                                                ? "es-correcto"
                                                : "es-error"
                                    }
                                    aria-invalid={correo.length > 0 && !correoValido}
                                    aria-describedby="correo-ayuda"
                                />

                                <p
                                    id="correo-ayuda"
                                    className={`acceso-ayuda ${correoValido ? "es-correcto" : "es-error"
                                        }`}
                                    aria-live="polite"
                                >
                                    {correo.length > 0 &&
                                        (correoValido
                                            ? "✓ Formato de correo válido"
                                            : "Introduce un correo como nombre@ejemplo.com.")}
                                </p>
                            </div>

                            <div>
                                <CampoContrasena
                                    key={registro ? "registro-password" : "login-password"}
                                    id="contrasena"
                                    etiqueta="Contraseña"
                                    value={contrasena}
                                    onChange={actualizar(setContrasena)}
                                    autoComplete={
                                        registro ? "new-password" : "current-password"
                                    }
                                    descripcion={registro ? "password-requisitos" : undefined}
                                />

                                {registro && (
                                    <div
                                        id="password-requisitos"
                                        className="acceso-requisitos"
                                    >
                                        <p>Tu contraseña debe incluir:</p>

                                        <ul aria-live="polite" aria-atomic="true">
                                            {requisitos.map(({ texto, cumplido }) => (
                                                <li
                                                    key={texto}
                                                    className={cumplido ? "cumplido" : ""}
                                                >
                                                    <span aria-hidden="true">
                                                        {cumplido ? "✓" : "○"}
                                                    </span>
                                                    <span className="acceso-sr">
                                                        {cumplido ? "Cumplido: " : "Pendiente: "}
                                                    </span>
                                                    {texto}
                                                </li>
                                            ))}
                                        </ul>
                                    </div>
                                )}
                            </div>

                            {registro && (
                                <div>
                                    <CampoContrasena
                                        id="repetir-contrasena"
                                        etiqueta="Repite la contraseña"
                                        value={repetirContrasena}
                                        onChange={actualizar(setRepetirContrasena)}
                                        autoComplete="new-password"
                                        descripcion="coincidencia-ayuda"
                                        estado={
                                            repetirContrasena.length === 0
                                                ? ""
                                                : coinciden
                                                    ? "es-correcto"
                                                    : "es-error"
                                        }
                                    />

                                    <p
                                        id="coincidencia-ayuda"
                                        className={`acceso-ayuda ${coinciden ? "es-correcto" : "es-error"
                                            }`}
                                        aria-live="polite"
                                    >
                                        {repetirContrasena.length > 0 &&
                                            (coinciden
                                                ? "✓ Las contraseñas coinciden"
                                                : "Las contraseñas todavía no coinciden.")}
                                    </p>
                                </div>
                            )}

                            {!registro && (
                                <div className="acceso-opciones">
                                    <label className="acceso-recordar">
                                        <input
                                            type="checkbox"
                                            checked={recordarme}
                                            onChange={(event) =>
                                                setRecordarme(event.target.checked)
                                            }
                                        />
                                        <span>Recordarme</span>
                                    </label>

                                    <button
                                        type="button"
                                        className="acceso-enlace"
                                        onClick={recuperarContrasena}
                                    >
                                        ¿Olvidaste tu contraseña?
                                    </button>
                                </div>
                            )}

                            {mensaje && (
                                <p
                                    className={`acceso-aviso ${mensaje.tipo}`}
                                    role={mensaje.tipo === "error" ? "alert" : "status"}
                                >
                                    {mensaje.texto}
                                </p>
                            )}

                            <button
                                type="submit"
                                className="acceso-boton"
                                disabled={!formularioValido || enviando}
                            >
                                {enviando
                                    ? "Procesando…"
                                    : registro
                                        ? "Crear cuenta"
                                        : "Iniciar sesión"}
                            </button>
                        </fieldset>
                    </form>

                    <div className="acceso-cambio">
                        <span>
                            {registro
                                ? "¿Ya tienes cuenta?"
                                : "¿No tienes cuenta?"}
                        </span>

                        <button
                            type="button"
                            className="acceso-enlace"
                            onClick={cambiarPantalla}
                            disabled={enviando}
                        >
                            {registro ? "Inicia sesión" : "Regístrate"}
                        </button>
                    </div>
                </section>
            </main>
        </div>
    );
}