package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEjerciciosDTO;
import java.io.InputStream;

public interface EjercicioArchivoDAO {
    ArchivoEjerciciosDTO leer(InputStream entrada);
    byte[] escribir(ArchivoEjerciciosDTO archivo);
}
