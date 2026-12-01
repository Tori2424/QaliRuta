package com.utp.qaliruta.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatoUtil {

    private static final DateTimeFormatter FORMATO_FECHA_LEGIBLE =
            DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy", Locale.of("es", "PE"));

    private static final DateTimeFormatter FORMATO_FECHA_CORTA =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.of("es", "PE"));

    private FormatoUtil() {
    }

    public static String formatearFechaLegible(LocalDate fecha) {
        if (fecha == null) return "";
        return fecha.format(FORMATO_FECHA_LEGIBLE);
    }

    public static String formatearFechaCorta(LocalDate fecha) {
        if (fecha == null) return "";
        return fecha.format(FORMATO_FECHA_CORTA);
    }

    public static LocalDate calcularFechaVencimiento() {
        return LocalDate.now().plusYears(1);
    }

    public static String formatearHierro(double hierroMg) {
        return String.format(Locale.US, "%.2f mg", hierroMg);
    }

    public static String formatearPorcentajeDiario(double porcentaje) {
        return String.format(Locale.US, "%.0f%%", porcentaje);
    }

    public static String formatearPrecio(Double precio) {
        if (precio == null) return "S/ 0.00";
        return String.format(Locale.US, "S/ %.2f", precio);
    }

    public static String capitalizarPalabras(String texto) {
        if (texto == null || texto.isBlank()) return "";
        String[] palabras = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                sb.append(Character.toUpperCase(palabra.charAt(0)))
                  .append(palabra.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static String truncar(String texto, int maxCaracteres) {
        if (texto == null) return "";
        if (texto.length() <= maxCaracteres) return texto;
        return texto.substring(0, maxCaracteres).trim() + "...";
    }
}
