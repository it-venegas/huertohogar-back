package cl.huertohogar.backend;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthApiTest {
    @Autowired
    private MockMvc mvc;

    private static String registro(String correo) {
        return """
                {"nombre":"Ana Perez","correo":"%s","contrasena":"clave1"}
                """.formatted(correo);
    }

    @Test
    void elRegistroSiempreCreaUnCliente() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("Ana@Gmail.com").replace("}", ",\"rol\":\"ADMINISTRADOR\"}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correo").value("ana@gmail.com"))
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.claveHash").doesNotExist());

        Sesiones.entrar(mvc, "ana@gmail.com", "clave1");
    }

    @Test
    void noSePuedeRepetirUnCorreo() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("admin@duoc.cl")))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaUnDominioNoPermitido() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@hotmail.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.correo").exists());
    }

    @Test
    void loginCorrectoEntregaTokenYCookie() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(Sesiones.credenciales("admin@duoc.cl", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("ADMINISTRADOR"))
                .andExpect(cookie().httpOnly("refresh_token", true));
    }

    @Test
    void loginIncorrectoResponde401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(Sesiones.credenciales("admin@duoc.cl", "mala1234")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elRefreshTokenSirveUnaSolaVez() throws Exception {
        Cookie primera = Sesiones.entrar(mvc, "admin@duoc.cl", "admin123")
                .getResponse().getCookie("refresh_token");

        mvc.perform(post("/api/v1/auth/refresh").cookie(primera))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mvc.perform(post("/api/v1/auth/refresh").cookie(primera))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void despuesDeSalirNoSePuedeRenovar() throws Exception {
        Cookie sesion = Sesiones.entrar(mvc, "cliente@gmail.com", "cliente1")
                .getResponse().getCookie("refresh_token");

        mvc.perform(post("/api/v1/auth/logout").cookie(sesion)).andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/refresh").cookie(sesion)).andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenFalsoResponde401() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer inventado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void soloElAdministradorGestionaUsuarios() throws Exception {
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", Sesiones.bearer(mvc, "vendedor@duoc.cl", "venta123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", Sesiones.bearer(mvc, "admin@duoc.cl", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void elAdministradorNoPuedeEliminarse() throws Exception {
        String admin = Sesiones.bearer(mvc, "admin@duoc.cl", "admin123");
        String lista = mvc.perform(get("/api/v1/usuarios").header("Authorization", admin))
                .andReturn().getResponse().getContentAsString();
        Integer id = com.jayway.jsonpath.JsonPath
                .<java.util.List<Integer>>read(lista, "$[?(@.correo=='admin@duoc.cl')].id").get(0);

        mvc.perform(delete("/api/v1/usuarios/" + id).header("Authorization", admin))
                .andExpect(status().isConflict());
    }
}
