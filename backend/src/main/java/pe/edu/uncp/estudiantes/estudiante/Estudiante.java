package pe.edu.uncp.estudiantes.estudiante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidad Estudiante (Pregunta 2): tabla "estudiantes" en MySQL. */
@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String codigo;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(name = "correo_electronico", nullable = false, unique = true, length = 120)
    private String correoElectronico;

    @Column(name = "carrera_profesional", nullable = false, length = 100)
    private String carreraProfesional;

    protected Estudiante() {
        // requerido por JPA
    }

    public Estudiante(String codigo, String dni, String nombres, String apellidos,
                      String correoElectronico, String carreraProfesional) {
        this.codigo = codigo;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correoElectronico = correoElectronico;
        this.carreraProfesional = carreraProfesional;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getDni() { return dni; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getCorreoElectronico() { return correoElectronico; }
    public String getCarreraProfesional() { return carreraProfesional; }

    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setDni(String dni) { this.dni = dni; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }
    public void setCarreraProfesional(String carreraProfesional) { this.carreraProfesional = carreraProfesional; }
}
