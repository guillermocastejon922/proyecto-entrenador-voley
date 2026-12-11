package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import com.volleycoach.modelo.dao.JsonIntercambio.EjercicioJson;
import java.io.InputStream;
import java.util.List;

public class EjercicioArchivoDAOImpl implements EjercicioArchivoDAO {
    @Override
    public ArchivoEjerciciosDTO leer(InputStream entrada) {
        Documento datos = JsonIntercambio.leer(entrada, Documento.class);
        ArchivoEjerciciosDTO archivo = new ArchivoEjerciciosDTO();
        archivo.setVersion(datos.version());
        archivo.setEjercicios(JsonIntercambio.leerEjercicios(datos.ejercicios()));
        return archivo;
    }

    @Override
    public byte[] escribir(ArchivoEjerciciosDTO archivo) {
        JsonIntercambio.exigir(archivo);
        return JsonIntercambio.escribir(new Documento(archivo.getVersion(),
                JsonIntercambio.escribirEjercicios(archivo.getEjercicios())));
    }

    record Documento(Integer version, List<EjercicioJson> ejercicios) {
    }
}
