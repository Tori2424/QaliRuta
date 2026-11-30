package com.utp.qaliruta.controller;

import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", new Usuario());
        }
        return "registro";
    }

    // valida campos, verifica correo unico y guarda usuario en base de datos
    @PostMapping("/registro")
    public String registrarUsuario(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            RedirectAttributes flash) {

        if (usuario.getCorreo() != null && usuarioService.existeCorreo(usuario.getCorreo())) {
            result.rejectValue("correo", "error.usuario", "Este correo ya está registrado");
        }

        if (result.hasErrors()) {
            return "registro";
        }

        usuarioService.registrar(usuario);
        flash.addFlashAttribute("mensajeRegistro", "¡Cuenta creada con éxito! Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
