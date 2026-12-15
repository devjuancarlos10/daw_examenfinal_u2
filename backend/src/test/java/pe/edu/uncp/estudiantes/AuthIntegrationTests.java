package pe.edu.uncp.estudiantes;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class AuthIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private void registrar(String username) throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Usuario Test\",\"username\":\"" + username + "\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    void registroYLoginDevuelvenToken() throws Exception {
        registrar("auth01");
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"auth01\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void usuarioDuplicadoDevuelve409() throws Exception {
        registrar("auth02");
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Otro\",\"username\":\"auth02\",\"password\":\"Clave2026\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void contrasenaDebilDevuelve400() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Debil\",\"username\":\"auth03\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.password", notNullValue()));
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        registrar("auth04");
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"auth04\",\"password\":\"Incorrecta1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void recursoProtegidoSinTokenDevuelve401() throws Exception {
        mvc.perform(get("/students")).andExpect(status().isUnauthorized());
        mvc.perform(get("/students").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
    }
}
