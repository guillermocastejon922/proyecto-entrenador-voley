package com.volleycoach.modelo.procesos;

import com.volleycoach.modelo.beans.Entrenamiento;
import com.volleycoach.modelo.beans.Ejercicio;
import com.volleycoach.modelo.beans.MaterialEjercicio;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class EntrenamientoPdfService {

    private static final Color AZUL = new Color(24, 52, 91);
    private static final Color GRIS = new Color(82, 100, 122);
    private static final Color FONDO = new Color(238, 243, 248);
    private static final Color NEGRO = new Color(35, 40, 48);

    private static final float MARGEN = 45;
    private static final float ANCHO = PDRectangle.A4.getWidth() - MARGEN * 2;

    private final EntrenamientoService entrenamientoService;

    public EntrenamientoPdfService(
            EntrenamientoService entrenamientoService) {

        this.entrenamientoService = entrenamientoService;
    }

    // Recupera un entrenamiento propio y genera su PDF.
    public byte[] generar(int entrenadorId, int entrenamientoId)
            throws IOException {

        Entrenamiento entrenamiento = entrenamientoService.buscar(
                entrenadorId, entrenamientoId);

        if (entrenamiento == null) {
            return null;
        }

        return generar(entrenamiento);
    }

    // Genera un PDF a partir de los datos de un entrenamiento.
    // Permite reutilizar el generador para el envio por correo.
    public byte[] generar(Entrenamiento entrenamiento)
            throws IOException {

        try (PDDocument documento = new PDDocument();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            documento.getDocumentInformation()
                    .setTitle(entrenamiento.getTitulo());

            documento.getDocumentInformation()
                    .setCreator("VolleyCoach");

            try (DisenoPdf diseno = new DisenoPdf(documento)) {

                diseno.nuevaPagina();

                diseno.parrafo(
                        entrenamiento.getTitulo(),
                        true, 23, AZUL);

                diseno.espacio(10);

                diseno.parrafo(
                        "FECHA: " + entrenamiento.getFecha().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        true, 11, GRIS);

                diseno.parrafo(
                        "DURACIÓN TOTAL: "
                                + entrenamiento.getEjercicios().stream()
                                        .mapToLong(Ejercicio::getDuracionMinutos)
                                        .sum()
                                + " minutos",
                        true, 11, GRIS);

                diseno.espacio(16);

                diseno.banda(
                        "OBJETIVOS DE LA SESIÓN",
                        FONDO, AZUL);

                diseno.parrafo(
                        entrenamiento.getObjetivos(),
                        false, 11, NEGRO);

                diseno.espacio(20);

                int numero = 1;

                for (Ejercicio ejercicio : entrenamiento.getEjercicios()) {

                    escribirEjercicio(diseno, ejercicio, numero);

                    numero++;
                }
            }

            // Añadimos la numeración cuando conocemos
            // el número total de páginas.
            numerarPaginas(documento);

            documento.save(salida);

            return salida.toByteArray();
        }
    }

    // Escribe la información completa de cada ejercicio.
    private void escribirEjercicio(
            DisenoPdf diseno,
            Ejercicio ejercicio,
            int numero) throws IOException {

        diseno.asegurarEspacio(100);

        diseno.banda(
                String.format("%02d. %s",
                        numero, ejercicio.getTitulo()),
                AZUL, Color.WHITE);

        String jugadores;

        if (ejercicio.getJugadoresMaximos() == null) {

            jugadores = "Desde "
                    + ejercicio.getJugadoresMinimos()
                    + " jugadores";

        } else {

            jugadores = ejercicio.getJugadoresMinimos()
                    + " - "
                    + ejercicio.getJugadoresMaximos()
                    + " jugadores";
        }

        diseno.parrafo(
                traducir(ejercicio.getTipo())
                        + " | "
                        + ejercicio.getDuracionMinutos()
                        + " min | "
                        + jugadores,
                true, 10, GRIS);

        diseno.espacio(5);

        List<String> objetivos = new ArrayList<>();

        for (String objetivo : ejercicio.getObjetivos()) {
            objetivos.add(traducir(objetivo));
        }

        diseno.parrafo(
                "Objetivos: " + String.join(", ", objetivos),
                true, 10, GRIS);

        diseno.espacio(5);

        diseno.parrafo(
                ejercicio.getDescripcion(),
                false, 11, NEGRO);

        diseno.espacio(8);

        diseno.asegurarEspacio(35);

        diseno.parrafo(
                "Material necesario",
                true, 11, AZUL);

        if (ejercicio.getMaterial().isEmpty()) {

            diseno.parrafo(
                    "No requiere material.",
                    false, 10, GRIS);

        } else {

            for (MaterialEjercicio material : ejercicio.getMaterial()) {

                diseno.parrafo(
                        "- " + traducirMaterial(material.getNombre())
                                + ": " + material.getCantidad()
                                + (material.getCantidad() == 1
                                        ? " unidad"
                                        : " unidades"),
                        false, 10, NEGRO);
            }
        }

        diseno.espacio(18);
    }

    // Mejora la presentación de los valores del catálogo.
    private String traducir(String valor) {

        return switch (valor) {
            case "ANALITICO" -> "Analítico";
            case "SINTETICO" -> "Sintético";
            case "GLOBAL" -> "Global";
            case "RECEPCION" -> "Recepción";
            case "SAQUE" -> "Saque";
            case "DEFENSA" -> "Defensa";
            case "COLOCACION" -> "Colocación";
            case "ATAQUE" -> "Ataque";
            case "BLOQUEO" -> "Bloqueo";
            case "PREPARACION_FISICA" -> "Preparación física";
            default -> valor;
        };
    }

    private String traducirMaterial(String nombre) {

        return switch (nombre) {
            case "balon" -> "Balón";
            case "cono" -> "Cono";
            case "aro" -> "Aro";
            case "peto" -> "Peto";
            case "red" -> "Red";
            default -> nombre;
        };
    }

    // Escribe el pie de página de cada hoja.
    private void numerarPaginas(PDDocument documento)
            throws IOException {

        PDFont fuente = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA);

        int total = documento.getNumberOfPages();

        for (int i = 0; i < total; i++) {

            PDPage pagina = documento.getPage(i);

            try (PDPageContentStream contenido = new PDPageContentStream(
                    documento,
                    pagina,
                    PDPageContentStream.AppendMode.APPEND,
                    true,
                    true)) {

                contenido.setStrokingColor(FONDO);
                contenido.moveTo(MARGEN, 42);
                contenido.lineTo(MARGEN + ANCHO, 42);
                contenido.stroke();

                escribirTexto(
                        contenido, fuente, 9, GRIS,
                        MARGEN, 26,
                        "Generado con VolleyCoach");

                String numeracion = "Página " + (i + 1) + " de " + total;

                float anchoTexto = fuente.getStringWidth(numeracion)
                        / 1000 * 9;

                escribirTexto(
                        contenido, fuente, 9, GRIS,
                        MARGEN + ANCHO - anchoTexto,
                        26, numeracion);
            }
        }
    }

    private static void escribirTexto(
            PDPageContentStream contenido,
            PDFont fuente,
            float tamano,
            Color color,
            float x,
            float y,
            String texto) throws IOException {

        contenido.beginText();
        contenido.setFont(fuente, tamano);
        contenido.setNonStrokingColor(color);
        contenido.newLineAtOffset(x, y);
        contenido.showText(texto);
        contenido.endText();
    }

    // Gestiona la maquetación y los saltos de página.
    private static class DisenoPdf implements AutoCloseable {

        private final PDDocument documento;

        private final PDFont normal = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA);

        private final PDFont negrita = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA_BOLD);

        private PDPageContentStream contenido;
        private float y;

        DisenoPdf(PDDocument documento) {
            this.documento = documento;
        }

        void nuevaPagina() throws IOException {

            close();

            PDPage pagina = new PDPage(PDRectangle.A4);
            documento.addPage(pagina);

            contenido = new PDPageContentStream(
                    documento, pagina);

            y = pagina.getMediaBox().getHeight() - MARGEN;

            escribirTexto(
                    contenido, negrita, 22, AZUL,
                    MARGEN, y, "VolleyCoach");

            String encabezado = "PLAN DE ENTRENAMIENTO";

            float anchoEncabezado = normal.getStringWidth(encabezado)
                    / 1000 * 9;

            escribirTexto(
                    contenido, normal, 9, GRIS,
                    MARGEN + ANCHO - anchoEncabezado,
                    y, encabezado);

            y -= 13;

            contenido.setStrokingColor(AZUL);
            contenido.setLineWidth(2);
            contenido.moveTo(MARGEN, y);
            contenido.lineTo(MARGEN + ANCHO, y);
            contenido.stroke();

            y -= 30;
        }

        void asegurarEspacio(float altura)
                throws IOException {

            if (y - altura < 60) {
                nuevaPagina();
            }
        }

        void espacio(float cantidad) {
            y -= cantidad;
        }

        // Escribe un texto adaptándolo al ancho de la hoja.
        void parrafo(
                String texto,
                boolean destacado,
                float tamano,
                Color color) throws IOException {

            PDFont fuente = destacado ? negrita : normal;

            List<String> lineas = dividirTexto(
                    texto, fuente, tamano, ANCHO);

            for (String linea : lineas) {

                asegurarEspacio(tamano + 5);

                escribirTexto(
                        contenido, fuente, tamano,
                        color, MARGEN, y, linea);

                y -= tamano + 5;
            }
        }

        // Dibuja una banda de color con un encabezado.
        void banda(
                String texto,
                Color fondo,
                Color colorTexto) throws IOException {

            List<String> lineas = dividirTexto(
                    texto, negrita, 12, ANCHO - 20);

            float altura = lineas.size() * 16 + 12;

            // Evita que una banda larga se salga de la hoja.
            for (String linea : lineas) {

                asegurarEspacio(28);

                contenido.setNonStrokingColor(fondo);
                contenido.addRect(
                        MARGEN, y - 22, ANCHO, 28);
                contenido.fill();

                escribirTexto(
                        contenido, negrita, 12,
                        colorTexto, MARGEN + 10, y - 12,
                        linea);

                y -= 28;
            }

            y -= 10;
        }

        // Divide textos largos respetando el ancho disponible.
        private List<String> dividirTexto(
                String texto,
                PDFont fuente,
                float tamano,
                float anchoMaximo) throws IOException {

            List<String> lineas = new ArrayList<>();

            texto = limpiarTexto(texto, fuente);

            for (String parrafo : texto.split("\\R", -1)) {

                StringBuilder linea = new StringBuilder();

                for (String palabra : parrafo.split("\\s+")) {

                    if (palabra.isEmpty()) {
                        continue;
                    }

                    String candidata = linea.isEmpty()
                            ? palabra
                            : linea + " " + palabra;

                    float ancho = fuente.getStringWidth(candidata)
                            / 1000 * tamano;

                    if (ancho <= anchoMaximo) {

                        linea.setLength(0);
                        linea.append(candidata);

                    } else {

                        if (!linea.isEmpty()) {

                            lineas.add(linea.toString());
                            linea.setLength(0);
                        }

                        // Divide también palabras excepcionalmente largas.
                        for (char caracter : palabra.toCharArray()) {

                            String fragmento = linea.toString() + caracter;

                            if (fuente.getStringWidth(fragmento)
                                    / 1000 * tamano > anchoMaximo
                                    && !linea.isEmpty()) {

                                lineas.add(linea.toString());
                                linea.setLength(0);
                            }

                            linea.append(caracter);
                        }
                    }
                }

                lineas.add(linea.toString());
            }

            return lineas;
        }

        // Evita errores con caracteres que Helvetica no admite.
        private String limpiarTexto(
                String texto, PDFont fuente)
                throws IOException {

            if (texto == null) {
                return "";
            }

            StringBuilder resultado = new StringBuilder();

            for (int codigo : texto.codePoints().toArray()) {

                if (codigo == '\n' || codigo == '\r') {

                    resultado.appendCodePoint(codigo);
                    continue;
                }

                if (Character.isWhitespace(codigo)) {

                    resultado.append(' ');
                    continue;
                }

                String caracter = new String(Character.toChars(codigo));

                try {

                    fuente.getStringWidth(caracter);
                    resultado.append(caracter);

                } catch (IllegalArgumentException e) {

                    resultado.append('?');
                }
            }

            return resultado.toString();
        }

        @Override
        public void close() throws IOException {

            if (contenido != null) {

                contenido.close();
                contenido = null;
            }
        }
    }
}