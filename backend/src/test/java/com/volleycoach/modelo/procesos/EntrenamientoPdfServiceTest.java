package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.MaterialEjercicio;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntrenamientoPdfServiceTest {

    private static final int ENTRENADOR_ID = 7;
    private static final int ENTRENAMIENTO_ID = 42;

    private final EntrenamientoService entrenamientos = mock(EntrenamientoService.class);
    private final EntrenamientoPdfService pdf = new EntrenamientoPdfService(entrenamientos);

    @Test
    void generaUnPdfValidoParaUnEntrenamientoPropio() throws Exception {
        byte[] bytes = generarPdf(1);

        try (PDDocument documento = Loader.loadPDF(bytes)) {
            assertThat(documento.getNumberOfPages()).isEqualTo(1);
            assertThat(documento.getDocumentInformation().getCreator()).isEqualTo("VolleyCoach");
        }
    }

    @Test
    void devuelveNullSiElEntrenamientoNoExiste() throws Exception {
        assertThat(pdf.generar(ENTRENADOR_ID, ENTRENAMIENTO_ID)).isNull();
        verify(entrenamientos).buscar(ENTRENADOR_ID, ENTRENAMIENTO_ID);
    }

    @Test
    void incluyeLosDatosDeLaSesionYDelEjercicio() throws Exception {
        try (PDDocument documento = Loader.loadPDF(generarPdf(1))) {
            String texto = new PDFTextStripper().getText(documento);

            assertThat(texto).contains(
                    "Sesión de recepción",
                    "14/12/2026",
                    "15 minutos",
                    "Mejorar el primer toque",
                    "Ejercicio 1",
                    "Analítico",
                    "6 - 12 jugadores",
                    "Objetivos: Recepción",
                    "Practicar el control del balón",
                    "Balón: 3 unidades");
        }
    }

    @Test
    void conservaTodosLosEjerciciosEnUnaSesionDeVariasPaginas() throws Exception {
        try (PDDocument documento = Loader.loadPDF(generarPdf(20))) {
            assertThat(documento.getNumberOfPages()).isGreaterThan(1);
            String texto = new PDFTextStripper().getText(documento);

            int posicionAnterior = -1;
            for (int numero = 1; numero <= 20; numero++) {
                String encabezado = String.format("%02d. Ejercicio %d", numero, numero);
                int posicion = texto.indexOf(encabezado);
                assertThat(posicion).as(encabezado).isGreaterThan(posicionAnterior);
                posicionAnterior = posicion;
            }
        }
    }

    @Test
    void numeraCadaPaginaConElTotalDelDocumento() throws Exception {
        try (PDDocument documento = Loader.loadPDF(generarPdf(20))) {
            int total = documento.getNumberOfPages();
            assertThat(total).isGreaterThan(1);

            PDFTextStripper lector = new PDFTextStripper();
            for (int pagina = 1; pagina <= total; pagina++) {
                lector.setStartPage(pagina);
                lector.setEndPage(pagina);
                assertThat(lector.getText(documento))
                        .contains("Página " + pagina + " de " + total);
            }
        }
    }

    @Test
    void respetaElAmbitoDelEntrenadorAlConsultarElMismoId() throws Exception {
        int otroEntrenador = 8;
        when(entrenamientos.buscar(ENTRENADOR_ID, ENTRENAMIENTO_ID))
                .thenReturn(crearEntrenamiento(1));

        assertThat(pdf.generar(otroEntrenador, ENTRENAMIENTO_ID)).isNull();
        assertThat(pdf.generar(ENTRENADOR_ID, ENTRENAMIENTO_ID)).isNotEmpty();

        verify(entrenamientos).buscar(otroEntrenador, ENTRENAMIENTO_ID);
        verify(entrenamientos).buscar(ENTRENADOR_ID, ENTRENAMIENTO_ID);
    }

    private byte[] generarPdf(int cantidadEjercicios) throws Exception {
        when(entrenamientos.buscar(ENTRENADOR_ID, ENTRENAMIENTO_ID))
                .thenReturn(crearEntrenamiento(cantidadEjercicios));
        return pdf.generar(ENTRENADOR_ID, ENTRENAMIENTO_ID);
    }

    private Entrenamiento crearEntrenamiento(int cantidadEjercicios) {
        Entrenamiento entrenamiento = new Entrenamiento();
        entrenamiento.setId(ENTRENAMIENTO_ID);
        entrenamiento.setTitulo("Sesión de recepción");
        entrenamiento.setFecha(LocalDate.of(2026, 12, 14));
        entrenamiento.setObjetivos("Mejorar el primer toque");

        for (int numero = 1; numero <= cantidadEjercicios; numero++) {
            Ejercicio ejercicio = new Ejercicio();
            ejercicio.setTitulo("Ejercicio " + numero);
            ejercicio.setDescripcion("Practicar el control del balón");
            ejercicio.setTipo("ANALITICO");
            ejercicio.setObjetivos(new ArrayList<>(List.of("RECEPCION")));
            ejercicio.setDuracionMinutos(15);
            ejercicio.setJugadoresMinimos(6);
            ejercicio.setJugadoresMaximos(12);
            ejercicio.getMaterial().add(new MaterialEjercicio("balon", 3));
            entrenamiento.getEjercicios().add(ejercicio);
        }

        return entrenamiento;
    }
}
