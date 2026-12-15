package pe.edu.uncp.estudiantes.estudiante;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que entran y salen de /students. */
public final class EstudianteDtos {

    private EstudianteDtos() {
    }

    public record EstudianteRequest(
            @NotBlank(message = "El código es obligatorio")
            @Pattern(regexp = "^[0-9A-Za-z]{6,12}$", message = "El código debe tener de 6 a 12 letras o números")
            String codigo,

            @NotBlank(message = "El DNI es obligatorio")
            @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener exactamente 8 dígitos")
            String dni,

            @NotBlank(message = "Los nombres son obligatorios")
            @Size(max = 80, message = "Los nombres admiten hasta 80 caracteres")
            String nombres,

            @NotBlank(message = "Los apellidos son obligatorios")
            @Size(max = 80, message = "Los apellidos admiten hasta 80 caracteres")
            String apellidos,

            @NotBlank(message = "El correo electrónico es obligatorio")
            @Email(message = "El correo electrónico no es válido")
            @Size(max = 120, message = "El correo admite hasta 120 caracteres")
            String correoElectronico,

            @NotBlank(message = "La carrera profesional es obligatoria")
            @Size(max = 100, message = "La carrera admite hasta 100 caracteres")
            String carreraProfesional) {
    }

    public record EstudianteResponse(Long id, String codigo, String dni, String nombres, String apellidos,
                                     String correoElectronico, String carreraProfesional) {

        static EstudianteResponse de(Estudiante e) {
            return new EstudianteResponse(e.getId(), e.getCodigo(), e.getDni(), e.getNombres(), e.getApellidos(),
                    e.getCorreoElectronico(), e.getCarreraProfesional());
        }
    }
}
