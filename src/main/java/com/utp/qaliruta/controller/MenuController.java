package com.utp.qaliruta.controller;

import com.utp.qaliruta.model.Menu;
import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.service.CategoriaService;
import com.utp.qaliruta.service.IngredienteService;
import com.utp.qaliruta.service.MenuService;
import com.utp.qaliruta.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/menus")
public class MenuController {

    private final MenuService menuService;
    private final CategoriaService categoriaService;
    private final IngredienteService ingredienteService;
    private final UsuarioService usuarioService;

    public MenuController(
            MenuService menuService,
            CategoriaService categoriaService,
            IngredienteService ingredienteService,
            UsuarioService usuarioService) {
        this.menuService = menuService;
        this.categoriaService = categoriaService;
        this.ingredienteService = ingredienteService;
        this.usuarioService = usuarioService;
    }

    // LISTAR TODOS LOS MENÚS DEL USUARIO ACTUAL (READ)
    @GetMapping
    public String listarMenus(Model model, Authentication authentication) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioAutenticado(authentication);
        Long usuarioId = usuarioOpt.map(Usuario::getId).orElse(null);
        model.addAttribute("listaMenus", menuService.listarPorUsuario(usuarioId));
        return "menus";
    }

    // FORMULARIO DE NUEVO MENÚ (CREATE)
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("menu", new Menu());
        model.addAttribute("listaCategorias", categoriaService.listarTodas());
        model.addAttribute("listaIngredientes", ingredienteService.listarTodos());
        model.addAttribute("modoEdicion", false);
        return "crear_menu";
    }

    // FORMULARIO DE EDICIÓN (UPDATE - LECTURA DE DATOS A EDITAR)
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id, Model model, RedirectAttributes flash) {
        var menuOpt = menuService.buscarPorId(id);
        if (menuOpt.isEmpty()) {
            flash.addFlashAttribute("error", "El menú solicitado no existe.");
            return "redirect:/menus";
        }
        model.addAttribute("menu", menuOpt.get());
        model.addAttribute("listaCategorias", categoriaService.listarTodas());
        model.addAttribute("listaIngredientes", ingredienteService.listarTodos());
        model.addAttribute("modoEdicion", true);
        return "crear_menu";
    }

    // GUARDAR O ACTUALIZAR (CREATE / UPDATE con VALIDACIONES)
    @PostMapping("/guardar")
    public String guardarMenu(
            @Valid @ModelAttribute("menu") Menu menu,
            BindingResult result,
            Model model,
            RedirectAttributes flash,
            Authentication authentication) {

        if (result.hasErrors()) {
            model.addAttribute("listaCategorias", categoriaService.listarTodas());
            model.addAttribute("listaIngredientes", ingredienteService.listarTodos());
            model.addAttribute("modoEdicion", menu.getId() != null);
            return "crear_menu";
        }

        boolean esEdicion = menu.getId() != null;
        if (!esEdicion) {
            // asignar al usuario autenticado actual
            usuarioService.obtenerUsuarioAutenticado(authentication).ifPresent(menu::setUsuario);
        } else {
            // mantener el usuario original al editar
            menuService.buscarPorId(menu.getId()).ifPresent(original -> menu.setUsuario(original.getUsuario()));
        }
        menuService.guardar(menu);

        if (esEdicion) {
            flash.addFlashAttribute("mensajeExito", "Menú actualizado correctamente.");
        } else {
            flash.addFlashAttribute("mensajeExito", "Menú registrado con éxito.");
        }

        return "redirect:/menus";
    }

    // ELIMINAR REGISTRO (DELETE)
    @GetMapping("/eliminar/{id}")
    public String eliminarMenu(@PathVariable("id") Long id, RedirectAttributes flash) {
        try {
            menuService.eliminar(id);
            flash.addFlashAttribute("mensajeExito", "Menú eliminado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "No se pudo eliminar el menú.");
        }
        return "redirect:/menus";
    }
}
