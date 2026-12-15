package pe.edu.uncp.estudiantes.estudiante;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.uncp.estudiantes.error.ApiException;
import pe.edu.uncp.estudiantes.estudiante.EstudianteDtos.EstudianteRequest;
import pe.edu.uncp.estudiantes.estudiante.EstudianteDtos.EstudianteResponse;

/** Reglas del CRUD de estudiantes (Pregunta 3). */
@Service
public class EstudianteService {

    private final EstudianteRepository repo;

    public EstudianteService(EstudianteRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponse> listar(String q) {
        List<Estudiante> filas = (q == null || q.isBlank())
                ? repo.findAllByOrderByApellidosAscNombresAsc()
                : repo.buscar(q.trim());
        return filas.stream().map(EstudianteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EstudianteResponse obtener(Long id) {
        return EstudianteResponse.de(buscar(id));
    }

    @Transactional
    public EstudianteResponse crear(EstudianteRequest req) {
        Datos d = normalizar(req);
        if (repo.existsByCodigo(d.codigo)) throw duplicado("código", d.codigo);
        if (repo.existsByDni(d.dni)) throw duplicado("DNI", d.dni);
        if (repo.existsByCorreoElectronicoIgnoreCase(d.correo)) throw duplicado("correo", d.correo);
        Estudiante e = new Estudiante(d.codigo, d.dni, d.nombres, d.apellidos, d.correo, d.carrera);
        return EstudianteResponse.de(repo.save(e));
    }

    @Transactional
    public EstudianteResponse actualizar(Long id, EstudianteRequest req) {
        Estudiante e = buscar(id);
        Datos d = normalizar(req);
        if (repo.existsByCodigoAndIdNot(d.codigo, id)) throw duplicado("código", d.codigo);
        if (repo.existsByDniAndIdNot(d.dni, id)) throw duplicado("DNI", d.dni);
        if (repo.existsByCorreoElectronicoIgnoreCaseAndIdNot(d.correo, id)) throw duplicado("correo", d.correo);
        e.setCodigo(d.codigo);
        e.setDni(d.dni);
        e.setNombres(d.nombres);
        e.setApellidos(d.apellidos);
        e.setCorreoElectronico(d.correo);
        e.setCarreraProfesional(d.carrera);
        return EstudianteResponse.de(e);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    private Estudiante buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el estudiante con id " + id));
    }

    private static ApiException duplicado(String campo, String valor) {
        return ApiException.conflicto("Ya existe un estudiante con " + campo + " " + valor);
    }

    private record Datos(String codigo, String dni, String nombres, String apellidos, String correo, String carrera) {
    }

    /** Limpia espacios y unifica mayúsculas antes de validar duplicados y guardar. */
    private static Datos normalizar(EstudianteRequest r) {
        return new Datos(r.codigo().trim().toUpperCase(), r.dni().trim(), r.nombres().trim(), r.apellidos().trim(),
                r.correoElectronico().trim().toLowerCase(), r.carreraProfesional().trim());
    }
}
