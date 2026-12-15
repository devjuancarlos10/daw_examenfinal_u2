package pe.edu.uncp.estudiantes.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objetos de entrada y salida de /register y /login. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
            String nombre,

            @NotBlank(message = "El usuario es obligatorio")
            @Pattern(regexp = "^[a-zA-Z0-9._]{4,40}$",
                    message = "El usuario debe tener de 4 a 40 caracteres: letras, números, punto o guion bajo")
            String username,

            @NotBlank(message = "La contraseña es obligatoria")
            @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                    message = "La contraseña debe tener al menos 8 caracteres e incluir letras y números")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "El usuario es obligatorio") String username,
            @NotBlank(message = "La contraseña es obligatoria") String password) {
    }

    public record UsuarioResponse(Long id, String nombre, String username) {
    }

    /** Respuesta de /login: token JWT y datos básicos del usuario. */
    public record AuthResponse(String token, String tipo, long expiraEnSegundos, UsuarioResponse usuario) {
    }
}
