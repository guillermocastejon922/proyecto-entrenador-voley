
package com.volleycoach.configuracion;

import com.volleycoach.modelo.dao.EntrenadorDAO;
import com.volleycoach.modelo.dao.EntrenadorDAOImpl;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PersistenciaConfig {

    // Registramos la implementación JDBC del DAO.
    // Spring podrá inyectarla en los servicios que la necesiten.
    @Bean
    public EntrenadorDAO entrenadorDAO() {

        return new EntrenadorDAOImpl();
    }
}
