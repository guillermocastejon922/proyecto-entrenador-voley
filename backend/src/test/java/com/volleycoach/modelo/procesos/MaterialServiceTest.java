package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.dao.MaterialDAO;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaterialServiceTest {

    // Simulamos el DAO para probar sin acceder a MySQL.
    private final MaterialDAO materialDAO = mock(MaterialDAO.class);
    private final MaterialService servicio = new MaterialService(materialDAO);

    @Test
    void nombreExistenteSeAcepta() {

        when(materialDAO.existe("balon")).thenReturn(true);

        assertTrue(servicio.existe("balon"));
        verify(materialDAO).existe("balon");
    }

    @Test
    void nombreDesconocidoSeRechaza() {

        when(materialDAO.existe("inventado")).thenReturn(false);

        assertFalse(servicio.existe("inventado"));
        verify(materialDAO).existe("inventado");
    }

    @Test
    void nombreNullSeRechazaSinConsultarElDao() {

        assertFalse(servicio.existe(null));

        // No necesitamos consultar MySQL para rechazar un nombre null.
        verifyNoInteractions(materialDAO);
    }

    @Test
    void nombreSeConsultaSinNormalizar() {

        // Aunque exista "balon", no convertimos automáticamente
        // variantes con espacios, mayúsculas o tildes.
        when(materialDAO.existe("balon")).thenReturn(true);

        assertTrue(servicio.existe("balon"));
        assertFalse(servicio.existe(" BALÓN "));

        // Comprobamos que el DAO recibe exactamente el texto original.
        verify(materialDAO).existe("balon");
        verify(materialDAO).existe(" BALÓN ");
    }
}