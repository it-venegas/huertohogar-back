package cl.huertohogar.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductoApiTest {
    @Autowired
    private MockMvc mvc;

    private static RequestPostProcessor rol(String nombre) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + nombre));
    }

    private static String producto(String codigo, int precio) {
        return """
                {"codigo":"%s","nombre":"Kiwi","categoria":"frutas",
                 "formato":"kilo","precio":%d,"stock":10}
                """.formatted(codigo, precio);
    }

    @Test
    void listaElCatalogoInicial() throws Exception {
        mvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8));
    }

    @Test
    void creaUnProducto() throws Exception {
        mvc.perform(post("/api/v1/productos").with(rol("ADMINISTRADOR")).contentType(MediaType.APPLICATION_JSON)
                        .content(producto("fr004", 1500)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("FR004"))
                .andExpect(jsonPath("$.imagen").value("/img/logo.png"));
    }

    @Test
    void rechazaUnCodigoRepetido() throws Exception {
        mvc.perform(post("/api/v1/productos").with(rol("ADMINISTRADOR")).contentType(MediaType.APPLICATION_JSON)
                        .content(producto("FR001", 1500)))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaUnPrecioInvalido() throws Exception {
        mvc.perform(post("/api/v1/productos").with(rol("ADMINISTRADOR")).contentType(MediaType.APPLICATION_JSON)
                        .content(producto("FR004", 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precio").exists());
    }

    @Test
    void rechazaUnaCategoriaInexistente() throws Exception {
        mvc.perform(post("/api/v1/productos").with(rol("ADMINISTRADOR")).contentType(MediaType.APPLICATION_JSON)
                        .content(producto("FR004", 1500).replace("frutas", "carnes")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void responde404SiNoExiste() throws Exception {
        mvc.perform(get("/api/v1/productos/9999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/productos/9999").with(rol("ADMINISTRADOR"))).andExpect(status().isNotFound());
    }

    @Test
    void sinSesionNoSePuedeCrear() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(producto("FR004", 1500)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elVendedorYElClienteNoPuedenCrear() throws Exception {
        for (String nombre : new String[]{"VENDEDOR", "CLIENTE"}) {
            mvc.perform(post("/api/v1/productos").with(rol(nombre))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(producto("FR004", 1500)))
                    .andExpect(status().isForbidden());
        }
    }
}
