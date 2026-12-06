package com.volleycoach.configuracion;

import com.volleycoach.modelo.dao.EntrenadorDAO;
import com.volleycoach.modelo.dao.EntrenadorDAOImpl;
import com.volleycoach.modelo.dao.EjercicioDAO;
import com.volleycoach.modelo.dao.EjercicioDAOImpl;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.volleycoach.modelo.dao.MaterialDAO;
import com.volleycoach.modelo.dao.MaterialDAOImpl;

@Configuration
public class PersistenciaConfig {

    // Registramos el DAO de entrenadores para que Spring
    // pueda proporcionarlo a los servicios.
    @Bean
    public EntrenadorDAO entrenadorDAO() {
        return new EntrenadorDAOImpl();
    }

    // Registramos el DAO de ejercicios.
    // Su constructor no abre conexiones con MySQL:
    // se abren cuando se realiza una operación.
    @Bean
    public EjercicioDAO ejercicioDAO() {
        return new EjercicioDAOImpl();
    }

    // Registramos el DAO del catálogo de materiales.
    @Bean
    public MaterialDAO materialDAO() {
        return new MaterialDAOImpl();
    }
}