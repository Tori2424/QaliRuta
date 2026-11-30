package com.utp.qaliruta.service;

import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // obtiene el usuario de la sesion actual mediante spring security
    public Optional<Usuario> obtenerUsuarioAutenticado(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return buscarPorCorreo(authentication.getName());
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(normalizarCorreo(correo));
    }

    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreo(normalizarCorreo(correo));
    }

    // normaliza datos, encripta la contraseña con bcrypt y guarda el nuevo usuario
    @Transactional
    public Usuario registrar(Usuario usuario) {
        usuario.setNombreCompleto(usuario.getNombreCompleto().trim());
        usuario.setCorreo(normalizarCorreo(usuario.getCorreo()));
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setNombreLocal(usuario.getNombreLocal().trim());
        usuario.setDireccionLocal(usuario.getDireccionLocal().trim());
        usuario.setTelefono(usuario.getTelefono().trim());
        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            usuario.setRol("ROLE_COMERCIANTE");
        }
        return usuarioRepository.save(usuario);
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
