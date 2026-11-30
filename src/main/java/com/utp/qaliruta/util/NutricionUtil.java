package com.utp.qaliruta.util;

import com.utp.qaliruta.model.Ingrediente;
import com.utp.qaliruta.model.Menu;
import java.util.List;

// utilidades de calculos nutricionales centrados en hierro
public class NutricionUtil {

    // requerimiento diario de hierro en mg segun oms para adultos
    private static final double REQUERIMIENTO_DIARIO_HIERRO_MG = 18.0;

    // umbral minimo de hierro (mg) para que un menu sea considerado "rico en hierro"
    private static final double UMBRAL_RICO_HIERRO_MG = 3.0;

    // puntaje minimo de hierro para obtener distintivo de nivel oro
    private static final double UMBRAL_ORO_MG = 6.0;

    private NutricionUtil() {
        // clase estatica, no se instancia
    }

    // calcula el total de hierro sumando los ingredientes del menu
    public static double calcularHierroTotal(Menu menu) {
        if (menu == null || menu.getIngredientes() == null || menu.getIngredientes().isEmpty()) {
            return menu != null && menu.getContenidoHierro() != null ? menu.getContenidoHierro() : 0.0;
        }
        double sumIngredientes = menu.getIngredientes().stream()
                .filter(i -> i.getContenidoHierro() != null)
                .mapToDouble(Ingrediente::getContenidoHierro)
                .sum();
        // si hay ingredientes con hierro los usamos, si no usamos el campo directo del menu
        return sumIngredientes > 0 ? sumIngredientes : menu.getContenidoHierro();
    }

    // calcula el porcentaje del requerimiento diario cubierto por el hierro dado
    public static double calcularPorcentajeDiario(double hierroMg) {
        if (hierroMg <= 0) return 0.0;
        return Math.min((hierroMg / REQUERIMIENTO_DIARIO_HIERRO_MG) * 100, 100.0);
    }

    // indica si el menu tiene suficiente hierro para ser "rico en hierro"
    public static boolean esRicoEnHierro(Menu menu) {
        return calcularHierroTotal(menu) >= UMBRAL_RICO_HIERRO_MG;
    }

    // indica si el menu califica para el distintivo de nivel oro
    public static boolean calificaParaOro(Menu menu) {
        return calcularHierroTotal(menu) >= UMBRAL_ORO_MG;
    }

    // calcula el hierro promedio de una lista de menus
    public static double calcularHierroPromedio(List<Menu> menus) {
        if (menus == null || menus.isEmpty()) return 0.0;
        return menus.stream()
                .mapToDouble(NutricionUtil::calcularHierroTotal)
                .average()
                .orElse(0.0);
    }

    // devuelve la etiqueta de nivel segun el hierro del menu
    public static String obtenerNivelDistintivo(Menu menu) {
        double hierro = calcularHierroTotal(menu);
        if (hierro >= UMBRAL_ORO_MG) return "ORO";
        if (hierro >= UMBRAL_RICO_HIERRO_MG) return "PLATA";
        return "BRONCE";
    }
}
