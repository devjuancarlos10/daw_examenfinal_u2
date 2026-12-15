package pe.edu.uncp.estudiantes.estudiante;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    boolean existsByCodigo(String codigo);
    boolean existsByDni(String dni);
    boolean existsByCorreoElectronicoIgnoreCase(String correo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
    boolean existsByDniAndIdNot(String dni, Long id);
    boolean existsByCorreoElectronicoIgnoreCaseAndIdNot(String correo, Long id);

    List<Estudiante> findAllByOrderByApellidosAscNombresAsc();

    /** Búsqueda por código, DNI, nombres, apellidos o carrera. */
    @Query("""
            select e from Estudiante e
            where lower(e.codigo) like lower(concat('%', :q, '%'))
               or e.dni like concat('%', :q, '%')
               or lower(e.nombres) like lower(concat('%', :q, '%'))
               or lower(e.apellidos) like lower(concat('%', :q, '%'))
               or lower(e.carreraProfesional) like lower(concat('%', :q, '%'))
            order by e.apellidos, e.nombres
            """)
    List<Estudiante> buscar(@Param("q") String q);
}
