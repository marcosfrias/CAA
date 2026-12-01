package com.caa.calendario;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Exporta los datos del calendario a un libro que también puede volver a importarse. */
public final class ExportadorCalendarioExcel {

    private static final List<String> COLUMNAS = List.of(
            "Empresa", "Actividad", "Nº de expediente", "Correo", "Certificó",
            "Descripción del proceso", "Consultor", "Fecha Auditoría", "Fecha Notificación");

    private ExportadorCalendarioExcel() {
    }

    public static void exportar(Path destino, List<Map<String, String>> registros,
                                List<String> actividades) throws IOException {
        try (Workbook libro = new XSSFWorkbook()) {
            CellStyle estiloEncabezado = libro.createCellStyle();
            Font fuenteEncabezado = libro.createFont();
            fuenteEncabezado.setBold(true);
            estiloEncabezado.setFont(fuenteEncabezado);

            CellStyle estiloCertificado = libro.createCellStyle();
            estiloCertificado.setAlignment(HorizontalAlignment.CENTER);
            Font fuenteCertificado = libro.createFont();
            fuenteCertificado.setBold(true);
            fuenteCertificado.setColor(IndexedColors.GREEN.getIndex());
            estiloCertificado.setFont(fuenteCertificado);

            CellStyle estiloNoCertificado = libro.createCellStyle();
            estiloNoCertificado.setAlignment(HorizontalAlignment.CENTER);
            Font fuenteNoCertificado = libro.createFont();
            fuenteNoCertificado.setBold(true);
            fuenteNoCertificado.setColor(IndexedColors.RED.getIndex());
            estiloNoCertificado.setFont(fuenteNoCertificado);

            Sheet eventos = libro.createSheet("Eventos");
            escribirFila(eventos.createRow(0), COLUMNAS, estiloEncabezado);
            for (int i = 0; i < registros.size(); i++) {
                Map<String, String> registro = registros.get(i);
                Row fila = eventos.createRow(i + 1);
                for (int columna = 0; columna < COLUMNAS.size(); columna++) {
                    String encabezado = COLUMNAS.get(columna);
                    String clave = claveRegistro(encabezado);
                    Cell celda = fila.createCell(columna);
                    String valor = registro.getOrDefault(clave, "");
                    celda.setCellValue(valor);
                    if ("Certificó".equals(encabezado) && !valor.isBlank()) {
                        celda.setCellStyle("✓".equals(valor) ? estiloCertificado : estiloNoCertificado);
                    }
                }
            }
            for (int columna = 0; columna < COLUMNAS.size(); columna++) {
                eventos.autoSizeColumn(columna);
                eventos.setColumnWidth(columna, Math.min(eventos.getColumnWidth(columna), 15000));
            }

            Sheet hojaActividades = libro.createSheet("Actividades");
            escribirFila(hojaActividades.createRow(0), List.of("Actividad"), estiloEncabezado);
            for (int i = 0; i < actividades.size(); i++) {
                hojaActividades.createRow(i + 1).createCell(0).setCellValue(actividades.get(i));
            }
            hojaActividades.autoSizeColumn(0);

            try (OutputStream salida = Files.newOutputStream(destino)) {
                libro.write(salida);
            }
        }
    }

    private static String claveRegistro(String encabezado) {
        if ("Empresa".equals(encabezado)) return "company";
        if ("Actividad".equals(encabezado)) return "actividad";
        if ("Nº de expediente".equals(encabezado)) return "fileNumber";
        if ("Correo".equals(encabezado)) return "email";
        if ("Certificó".equals(encabezado)) return "certifico";
        if ("Descripción del proceso".equals(encabezado)) return "descripcion";
        if ("Consultor".equals(encabezado)) return "consultor";
        if ("Fecha Auditoría".equals(encabezado)) return "fechaAuditoria";
        if ("Fecha Notificación".equals(encabezado)) return "fechaNotificacion";
        return "";
    }

    private static void escribirFila(Row fila, List<String> valores, CellStyle estilo) {
        for (int i = 0; i < valores.size(); i++) {
            Cell celda = fila.createCell(i);
            celda.setCellValue(valores.get(i));
            celda.setCellStyle(estilo);
        }
    }
}
