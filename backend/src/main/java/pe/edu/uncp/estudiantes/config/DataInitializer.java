package pe.edu.uncp.estudiantes.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.uncp.estudiantes.estudiante.Estudiante;
import pe.edu.uncp.estudiantes.estudiante.EstudianteRepository;
import pe.edu.uncp.estudiantes.usuario.Usuario;
import pe.edu.uncp.estudiantes.usuario.UsuarioRepository;

/**
 * Carga datos de demostración solo si las tablas están vacías.
 * Se desactiva con app.seed.enabled=false. Los nombres son ficticios.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarios;
    private final EstudianteRepository estudiantes;
    private final PasswordEncoder encoder;

    public DataInitializer(UsuarioRepository usuarios, EstudianteRepository estudiantes, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.estudiantes = estudiantes;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!usuarios.existsByUsername("admin")) {
            usuarios.save(new Usuario("Administrador", "admin", encoder.encode("Admin2026")));
            log.info("Usuario de demostración creado: admin / Admin2026");
        }
        if (estudiantes.count() == 0) {
            estudiantes.saveAll(List.of(
                    new Estudiante("2022100011", "70451236", "Andrea Lucía", "Quispe Rojas", "andrea.quispe@uncp.edu.pe", "Ingeniería de Sistemas"),
                    new Estudiante("2022100024", "71589324", "Bruno Alonso", "Huamán Ccanto", "bruno.huaman@uncp.edu.pe", "Ingeniería de Sistemas"),
                    new Estudiante("2021200037", "72031458", "Camila Rosa", "Pérez Vilca", "camila.perez@uncp.edu.pe", "Ingeniería Civil"),
                    new Estudiante("2023300041", "73864512", "Diego Martín", "Torres Inga", "diego.torres@uncp.edu.pe", "Ingeniería Electrónica"),
                    new Estudiante("2020400058", "70912384", "Elena Sofía", "Mendoza Rivera", "elena.mendoza@uncp.edu.pe", "Administración de Empresas"),
                    new Estudiante("2022500063", "71345698", "Fernando José", "Ramos Poma", "fernando.ramos@uncp.edu.pe", "Contabilidad"),
                    new Estudiante("2023100079", "74125863", "Gabriela Inés", "Salazar Ñahui", "gabriela.salazar@uncp.edu.pe", "Ingeniería de Sistemas"),
                    new Estudiante("2021600082", "72658741", "Hugo Renato", "Cárdenas Limaymanta", "hugo.cardenas@uncp.edu.pe", "Arquitectura")));
            log.info("Se cargaron {} estudiantes de demostración", estudiantes.count());
        }
    }
}
