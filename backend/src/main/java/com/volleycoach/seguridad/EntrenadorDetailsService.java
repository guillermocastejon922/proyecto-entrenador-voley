
package com.volleycoach.seguridad;

import java.util.Locale;

import com.volleycoach.modelo.beans.Entrenador;
import com.volleycoach.modelo.dao.EntrenadorDAO;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class EntrenadorDetailsService implements UserDetailsService {

    // DAO que permite recuperar entrenadores de MySQL.
    private final EntrenadorDAO entrenadorDAO;

    // Recibimos el DAO mediante el constructor.
    public EntrenadorDetailsService(EntrenadorDAO entrenadorDAO) {

        this.entrenadorDAO = entrenadorDAO;
    }

    // Spring Security ejecutará este método
    // cuando un entrenador intente iniciar sesión.
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Aplicamos la misma normalización que en el registro.
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        // Buscamos al entrenador en MySQL.
        Entrenador entrenador = entrenadorDAO.buscarPorEmail(emailNormalizado);

        // Si no existe, rechazamos la autenticación.
        if (entrenador == null) {

            throw new UsernameNotFoundException(
                    "Credenciales incorrectas.");
        }

        // Transformamos el entrenador de la base de datos
        // en una identidad reconocida por Spring Security.
        return new EntrenadorPrincipal(
                entrenador.getId(),
                entrenador.getNombre(),
                entrenador.getEmail(),
                entrenador.getPasswordHash());
    }
}
