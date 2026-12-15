package pe.edu.uncp.estudiantes.estudiante;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.uncp.estudiantes.estudiante.EstudianteDtos.EstudianteRequest;
import pe.edu.uncp.estudiantes.estudiante.EstudianteDtos.EstudianteResponse;

/** Pregunta 3: CRUD de estudiantes. Todas las rutas exigen el token JWT. */
@RestController
@RequestMapping("/students")
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    /** Lista todos; con ?q= filtra por código, DNI, nombres, apellidos o carrera. */
    @GetMapping
    public List<EstudianteResponse> listar(@RequestParam(required = false) String q) {
        return service.listar(q);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstudianteResponse registrar(@Valid @RequestBody EstudianteRequest request) {
        return service.crear(request);
    }

    @GetMapping("/{id}")
    public EstudianteResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PutMapping("/{id}")
    public EstudianteResponse actualizar(@PathVariable Long id, @Valid @RequestBody EstudianteRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
