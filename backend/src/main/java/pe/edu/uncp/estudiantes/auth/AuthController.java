package pe.edu.uncp.estudiantes.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.uncp.estudiantes.auth.AuthDtos.AuthResponse;
import pe.edu.uncp.estudiantes.auth.AuthDtos.LoginRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.RegisterRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.UsuarioResponse;
import pe.edu.uncp.estudiantes.security.JwtService;
import pe.edu.uncp.estudiantes.usuario.Usuario;

/** Pregunta 1: POST /register y POST /login. */
@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    /** Valida las credenciales y entrega el token JWT que protege los demás recursos. */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Usuario u = authService.autenticar(request);
        String token = jwtService.generarToken(u.getUsername(), u.getNombre());
        return new AuthResponse(token, "Bearer", jwtService.vigenciaEnSegundos(), AuthService.aRespuesta(u));
    }
}
