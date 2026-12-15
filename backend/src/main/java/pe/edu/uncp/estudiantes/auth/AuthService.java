package pe.edu.uncp.estudiantes.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.uncp.estudiantes.auth.AuthDtos.LoginRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.RegisterRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.UsuarioResponse;
import pe.edu.uncp.estudiantes.error.ApiException;
import pe.edu.uncp.estudiantes.usuario.Usuario;
import pe.edu.uncp.estudiantes.usuario.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse registrar(RegisterRequest req) {
        String username = req.username().trim().toLowerCase();
        if (usuarios.existsByUsername(username)) {
            throw ApiException.conflicto("El usuario '" + username + "' ya está registrado");
        }
        Usuario u = usuarios.save(new Usuario(req.nombre().trim(), username, passwordEncoder.encode(req.password())));
        return aRespuesta(u);
    }

    /** Verifica las credenciales. El mismo mensaje para usuario o contraseña incorrectos evita revelar cuál falló. */
    @Transactional(readOnly = true)
    public Usuario autenticar(LoginRequest req) {
        return usuarios.findByUsername(req.username().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> ApiException.noAutorizado("Usuario o contraseña incorrectos"));
    }

    public static UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getUsername());
    }
}
