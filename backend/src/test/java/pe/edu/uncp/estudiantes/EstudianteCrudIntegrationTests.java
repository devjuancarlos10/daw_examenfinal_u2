package pe.edu.uncp.estudiantes;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import pe.edu.uncp.estudiantes.estudiante.EstudianteRepository;

@SpringBootTest
class EstudianteCrudIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private EstudianteRepository estudiantes;

    private MockMvc mvc;
    private String token;

    @BeforeEach
    void preparar() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        estudiantes.deleteAll();
        String usuario = "crud" + System.nanoTime() % 100000;
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Docente\",\"username\":\"" + usuario + "\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isCreated());
        String cuerpo = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + usuario + "\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = "Bearer " + extraer(cuerpo, "token");
    }

    private static String extraer(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"?([^\",}]+)").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("No se encontro " + campo + " en " + json);
        }
        return m.group(1);
    }

    private String json(String codigo, String dni, String correo) {
        return """
                {"codigo":"%s","dni":"%s","nombres":"Ana Maria","apellidos":"Rojas Paucar",
                 "correoElectronico":"%s","carreraProfesional":"Ingenieria de Sistemas"}
                """.formatted(codigo, dni, correo);
    }

    private String crear(String codigo, String dni, String correo) throws Exception {
        String cuerpo = mvc.perform(post("/students").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json(codigo, dni, correo)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return extraer(cuerpo, "id");
    }

    @Test
    void crearListarActualizarYEliminar() throws Exception {
        String id = crear("2026ts0001", "70000001", "Ana.Rojas@UNCP.edu.pe");

        mvc.perform(get("/students").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigo").value("2026TS0001"))
                .andExpect(jsonPath("$[0].correoElectronico").value("ana.rojas@uncp.edu.pe"));

        mvc.perform(put("/students/" + id).header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("2026TS0001", "70000001", "ana.nuevo@uncp.edu.pe")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correoElectronico").value("ana.nuevo@uncp.edu.pe"));

        mvc.perform(delete("/students/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/students/" + id).header("Authorization", token))
                .andExpect(status().isNotFound());
    }

    @Test
    void dniDuplicadoDevuelve409() throws Exception {
        crear("2026TS0002", "70000002", "uno@uncp.edu.pe");
        mvc.perform(post("/students").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json("2026TS0003", "70000002", "dos@uncp.edu.pe")))
                .andExpect(status().isConflict());
    }

    @Test
    void datosInvalidosDevuelven400ConErroresPorCampo() throws Exception {
        mvc.perform(post("/students").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json("X", "123", "no-es-correo")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.dni").exists())
                .andExpect(jsonPath("$.errores.correoElectronico").exists());
    }

    @Test
    void busquedaFiltraPorTexto() throws Exception {
        crear("2026TS0004", "70000004", "cuatro@uncp.edu.pe");
        mvc.perform(get("/students").param("q", "70000004").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/students").param("q", "no-existe").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void actualizarInexistenteDevuelve404() throws Exception {
        mvc.perform(put("/students/99999").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json("2026TS0009", "70000009", "x@uncp.edu.pe")))
                .andExpect(status().isNotFound());
    }
}
