package com.utp.qaliruta.service;

import com.utp.qaliruta.model.Usuario;
import com.utp.qaliruta.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // obtiene el ultimo usuario registrado como respaldo temporal antes de activar sesiones
    public Optional<Usuario> obtenerUltimoRegistrado() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        if (usuarios.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(usuarios.get(usuarios.size() - 1));
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(normalizarCorreo(correo));
    }

    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreo(normalizarCorreo(correo));
    }

    // normaliza datos y guarda el nuevo usuario con rol comerciante por defecto
    @Transactional
    public Usuario registrar(Usuario usuario) {
        usuario.setNombreCompleto(usuario.getNombreCompleto().trim());
        usuario.setCorreo(normalizarCorreo(usuario.getCorreo()));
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
