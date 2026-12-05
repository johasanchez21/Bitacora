package cl.duoc.bitacora.service;

import cl.duoc.bitacora.model.Usuario;
import cl.duoc.bitacora.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> autenticar(String correo, String password) {
        if (correo == null || password == null) {
            return Optional.empty();
        }
        return usuarioRepository.findByCorreoIgnoreCase(correo.trim())
                .filter(u -> u.getPassword().equals(password));
    }

    public Usuario registrar(Usuario usuario) {
        usuario.setId(null);
        if (usuarioRepository.findByCorreoIgnoreCase(usuario.getCorreo()).isPresent()) {
            throw new IllegalArgumentException("El correo ya se encuentra registrado");
        }
        return usuarioRepository.save(usuario);
    }
}