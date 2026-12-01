package cl.huertohogar.backend;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

final class Sesiones {
    private Sesiones() {
    }

    static String credenciales(String correo, String contrasena) {
        return """
                {"correo":"%s","contrasena":"%s"}
                """.formatted(correo, contrasena);
    }

    static MvcResult entrar(MockMvc mvc, String correo, String contrasena) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales(correo, contrasena)))
                .andExpect(status().isOk())
                .andReturn();
    }

    static String bearer(MockMvc mvc, String correo, String contrasena) throws Exception {
        String cuerpo = entrar(mvc, correo, contrasena).getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(cuerpo, "$.token");
    }
}
