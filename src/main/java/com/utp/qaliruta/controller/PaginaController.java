package com.utp.qaliruta.controller;

import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.service.MenuService;
import com.utp.qaliruta.service.UsuarioService;
import java.util.Optional;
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
    public String mostrarInicio(Model model) {
        // obtenemos el usuario actual o ultimo registrado
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUltimoRegistrado();
        Long usuarioId = usuarioOpt.map(Usuario::getId).orElse(null);

        // listamos los menus recientes pertenecientes al usuario actual
        model.addAttribute("listaMenus", menuService.listarRecientesPorUsuario(usuarioId));

        // nombre del usuario o saludo
        String nombreUsuario = usuarioOpt.map(Usuario::getNombreCompleto).orElse("José");
        model.addAttribute("nombreUsuario", nombreUsuario);

        // th:if para mostrar u ocultar el distintivo de oro
        boolean usuarioTieneOro = true;
        model.addAttribute("esOro", usuarioTieneOro);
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
    public String distintivo(Model model) {
        cargarDatosLocal(model);
        return "distintivo";
    }

    @GetMapping("/distintivo/qr")
    public String codigoQr(Model model) {
        cargarDatosLocal(model);
        return "codigo_qr";
    }

    // carga nombre y direccion del local registrado o valores demo si aun no hay usuario
    private void cargarDatosLocal(Model model) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUltimoRegistrado();
        String nombreLocal = usuarioOpt.map(Usuario::getNombreLocal).orElse("El Buen Sabor");
        String direccionLocal = usuarioOpt.map(Usuario::getDireccionLocal).orElse("Av. Perú 123, Lima");
        model.addAttribute("nombreLocal", nombreLocal);
        model.addAttribute("direccionLocal", direccionLocal);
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
