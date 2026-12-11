package com.volleycoach.modelo.dao;

import com.volleycoach.excepciones.ArchivoException;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

final class JsonIntercambio {
    private static final JsonMapper JSON = JsonMapper.builder()
            .disable(StreamReadFeature.AUTO_CLOSE_SOURCE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .withCoercionConfig(LogicalType.Textual, config -> config
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build();

    private JsonIntercambio() {
    }

    static <T> T leer(InputStream entrada, Class<T> tipo) {
        if (entrada == null) {
            throw new ArchivoException("Falta el flujo del archivo JSON.");
        }
        try {
            // Jackson cierra su parser. AUTO_CLOSE_SOURCE deja abierto el flujo ajeno.
            return exigir(JSON.readValue(
                    new InputStreamReader(entrada, StandardCharsets.UTF_8.newDecoder()), tipo));
        } catch (JacksonException causa) {
            throw new ArchivoException("No se pudo leer el archivo JSON.", causa);
        }
    }

    static byte[] escribir(Object documento) {
        try {
            return JSON.writeValueAsBytes(documento);
        } catch (JacksonException causa) {
            throw new ArchivoException("No se pudo escribir el archivo JSON.", causa);
        }
    }

    static <T> T exigir(T valor) {
        if (valor == null) {
            throw new ArchivoException("El archivo JSON no tiene la estructura esperada.");
        }
        return valor;
    }

    static ArrayList<Ejercicio> leerEjercicios(List<EjercicioJson> datos) {
        ArrayList<Ejercicio> ejercicios = new ArrayList<>();
        for (EjercicioJson ejercicio : exigir(datos)) {
            ejercicios.add(exigir(ejercicio).aBean());
        }
        return ejercicios;
    }

    static List<EjercicioJson> escribirEjercicios(List<Ejercicio> ejercicios) {
        return exigir(ejercicios).stream().map(EjercicioJson::desde).toList();
    }

    record EjercicioJson(String titulo, String descripcion, String tipo,
                         ArrayList<String> objetivos, int duracionMinutos,
                         int jugadoresMinimos, Integer jugadoresMaximos, List<MaterialJson> material) {
        static EjercicioJson desde(Ejercicio ejercicio) {
            exigir(ejercicio);
            List<MaterialJson> materiales = exigir(ejercicio.getMaterial()).stream()
                    .map(MaterialJson::desde).toList();
            return new EjercicioJson(ejercicio.getTitulo(), ejercicio.getDescripcion(),
                    ejercicio.getTipo(), ejercicio.getObjetivos(), ejercicio.getDuracionMinutos(),
                    ejercicio.getJugadoresMinimos(), ejercicio.getJugadoresMaximos(), materiales);
        }

        Ejercicio aBean() {
            Ejercicio ejercicio = new Ejercicio();
            ejercicio.setTitulo(titulo);
            ejercicio.setDescripcion(descripcion);
            ejercicio.setTipo(tipo);
            ejercicio.setObjetivos(objetivos);
            ejercicio.setDuracionMinutos(duracionMinutos);
            ejercicio.setJugadoresMinimos(jugadoresMinimos);
            ejercicio.setJugadoresMaximos(jugadoresMaximos);
            if (material == null) {
                ejercicio.setMaterial(null);
            } else {
                ArrayList<MaterialEjercicio> materiales = new ArrayList<>();
                for (MaterialJson datos : material) {
                    materiales.add(exigir(datos).aBean());
                }
                ejercicio.setMaterial(materiales);
            }
            return ejercicio;
        }
    }

    record MaterialJson(String nombre, int cantidad) {
        static MaterialJson desde(MaterialEjercicio material) {
            exigir(material);
            return new MaterialJson(material.getNombre(), material.getCantidad());
        }

        MaterialEjercicio aBean() {
            return new MaterialEjercicio(nombre, cantidad);
        }
    }
}
