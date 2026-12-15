package pe.edu.uncp.estudiantes.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.uncp.estudiantes.auth.AuthDtos.LoginRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.RegisterRequest;
import pe.edu.uncp.estudiantes.auth.AuthDtos.UsuarioResponse;

/** Pregunta 1: POST /register y POST /login. */
@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return AuthService.aRespuesta(authService.autenticar(request));
    }
}
