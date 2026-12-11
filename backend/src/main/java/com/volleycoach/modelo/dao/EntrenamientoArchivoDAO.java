package com.volleycoach.modelo.dao;

import com.volleycoach.dto.ArchivoEntrenamientoDTO;
import java.io.InputStream;

public interface EntrenamientoArchivoDAO {
    ArchivoEntrenamientoDTO leer(InputStream entrada);
    byte[] escribir(ArchivoEntrenamientoDTO archivo);
}
