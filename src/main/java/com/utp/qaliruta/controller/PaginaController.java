package com.utp.qaliruta.controller;

import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.service.MenuService;
import com.utp.qaliruta.service.UsuarioService;
import com.utp.qaliruta.util.FormatoUtil;
import com.utp.qaliruta.util.NutricionUtil;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PaginaController {

    private final MenuService menuService;
    private final UsuarioService usuarioService;

    public PaginaController(MenuService menuService, UsuarioService usuarioService) {
        this.menuService = menuService;
        this.usuarioService = usuarioService;
    }

    // ruta principal de bienvenida
    @GetMapping({"/", "/index"})
    public String mostrarIndex() {
        return "index";
    }

    @GetMapping("/inicio")
    public String mostrarInicio(Model model, Authentication authentication) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioAutenticado(authentication);
        Long usuarioId = usuarioOpt.map(Usuario::getId).orElse(null);

        model.addAttribute("listaMenus", menuService.listarRecientesPorUsuario(usuarioId));

        String nombreCompleto = usuarioOpt.map(Usuario::getNombreCompleto).orElse("Usuario");
        String nombreUsuario = FormatoUtil.capitalizarPalabras(nombreCompleto.split(" ")[0]);
        model.addAttribute("nombreUsuario", nombreUsuario);

        boolean esOro = menuService.tieneMenuOroPorUsuario(usuarioId);
        double hierroPromedio = menuService.calcularHierroPromedioPorUsuario(usuarioId);
        double porcentajeDiario = NutricionUtil.calcularPorcentajeDiario(hierroPromedio);

        model.addAttribute("esOro", esOro);
        model.addAttribute("hierroPromedio", FormatoUtil.formatearHierro(hierroPromedio));
        model.addAttribute("porcentajeDiario", FormatoUtil.formatearPorcentajeDiario(porcentajeDiario));
        return "inicio";
    }

    @GetMapping("/crear_menu")
    public String redirigirCrearMenu() {
        return "redirect:/menus/nuevo";
    }

    @GetMapping("/perfil")
    public String perfil() {
        return "perfil";
    }

    @GetMapping("/distintivo")
    public String distintivo(Model model, Authentication authentication) {
        cargarDatosLocal(model, authentication);
        return "distintivo";
    }

    @GetMapping("/distintivo/qr")
    public String codigoQr(Model model, Authentication authentication) {
        cargarDatosLocal(model, authentication);
        return "codigo_qr";
    }

    // carga nombre y direccion del local del usuario autenticado
    private void cargarDatosLocal(Model model, Authentication authentication) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioAutenticado(authentication);
        String nombreLocal = usuarioOpt.map(Usuario::getNombreLocal).orElse("El Buen Sabor");
        String direccionLocal = usuarioOpt.map(Usuario::getDireccionLocal).orElse("Av. Perú 123, Lima");

        model.addAttribute("nombreLocal", FormatoUtil.capitalizarPalabras(nombreLocal));
        model.addAttribute("direccionLocal", direccionLocal);
        model.addAttribute("fechaVencimiento", FormatoUtil.formatearFechaLegible(FormatoUtil.calcularFechaVencimiento()));
    }

    @GetMapping("/contacto")
    public String contacto() {
        return "contacto";
    }

    @PostMapping("/enviar-contacto")
    public String procesarContacto() {
        return "contacto_exito";
    }
}
