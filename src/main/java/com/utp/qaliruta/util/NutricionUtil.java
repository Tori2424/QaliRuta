package com.utp.qaliruta.util;

import com.utp.qaliruta.model.Ingrediente;
import com.utp.qaliruta.model.Menu;
import java.util.List;

public class NutricionUtil {

    private static final double REQUERIMIENTO_DIARIO_HIERRO_MG = 18.0;

    private static final double UMBRAL_RICO_HIERRO_MG = 3.0;

    private static final double UMBRAL_ORO_MG = 6.0;

    private NutricionUtil() {
    }

    public static double calcularHierroTotal(Menu menu) {
        if (menu == null || menu.getIngredientes() == null || menu.getIngredientes().isEmpty()) {
            return menu != null && menu.getContenidoHierro() != null ? menu.getContenidoHierro() : 0.0;
        }
        double sumIngredientes = menu.getIngredientes().stream()
                .filter(i -> i.getContenidoHierro() != null)
                .mapToDouble(Ingrediente::getContenidoHierro)
                .sum();
        return sumIngredientes > 0 ? sumIngredientes : (menu.getContenidoHierro() != null ? menu.getContenidoHierro() : 0.0);
    }

    public static double calcularPorcentajeDiario(double hierroMg) {
        if (hierroMg <= 0) return 0.0;
        return Math.min((hierroMg / REQUERIMIENTO_DIARIO_HIERRO_MG) * 100, 100.0);
    }

    public static boolean esRicoEnHierro(Menu menu) {
        return calcularHierroTotal(menu) >= UMBRAL_RICO_HIERRO_MG;
    }

    public static boolean calificaParaOro(Menu menu) {
        return calcularHierroTotal(menu) >= UMBRAL_ORO_MG;
    }

    public static double calcularHierroPromedio(List<Menu> menus) {
        if (menus == null || menus.isEmpty()) return 0.0;
        return menus.stream()
                .mapToDouble(NutricionUtil::calcularHierroTotal)
                .average()
                .orElse(0.0);
    }

    public static String obtenerNivelDistintivo(Menu menu) {
        double hierro = calcularHierroTotal(menu);
        if (hierro >= UMBRAL_ORO_MG) return "ORO";
        if (hierro >= UMBRAL_RICO_HIERRO_MG) return "PLATA";
        return "BRONCE";
    }
}
