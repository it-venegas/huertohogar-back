package cl.huertohogar.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BoletaApiTest {
    @Autowired
    private MockMvc mvc;

    private String cliente() throws Exception {
        return Sesiones.bearer(mvc, "cliente@gmail.com", "cliente1");
    }

    private ResultActions comprar(String autorizacion, String items) throws Exception {
        return mvc.perform(post("/api/v1/boletas").header("Authorization", autorizacion)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[" + items + "]}"));
    }

    private static String item(String codigo, int cantidad) {
        return """
                {"codigo":"%s","cantidad":%d}""".formatted(codigo, cantidad);
    }

    @Test
    void elServidorCalculaLosTotalesYDescuentaStock() throws Exception {
        comprar(cliente(), item("FR001", 2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(2400))
                .andExpect(jsonPath("$.envio").value(2000))
                .andExpect(jsonPath("$.total").value(4400))
                .andExpect(jsonPath("$.detalles[0].nombre").value("Manzanas Fuji"));

        mvc.perform(get("/api/v1/productos"))
                .andExpect(jsonPath("$[0].stock").value(148));
    }

    @Test
    void elEnvioEsGratisDesde20000() throws Exception {
        comprar(cliente(), item("PO002", 7))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.envio").value(0))
                .andExpect(jsonPath("$.total").value(23030));
    }

    @Test
    void sumaLasLineasRepetidas() throws Exception {
        comprar(cliente(), item("FR001", 1) + "," + item("fr001", 2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.detalles.length()").value(1))
                .andExpect(jsonPath("$.detalles[0].cantidad").value(3));
    }

    @Test
    void rechazaUnaCompraSinStock() throws Exception {
        comprar(cliente(), item("PO002", 46)).andExpect(status().isConflict());
    }

    @Test
    void rechazaProductosInexistentesYComprasVacias() throws Exception {
        comprar(cliente(), item("XX999", 1)).andExpect(status().isBadRequest());
        comprar(cliente(), "").andExpect(status().isBadRequest());
        comprar(cliente(), item("FR001", 0)).andExpect(status().isBadRequest());
    }

    @Test
    void elVendedorVeLasOrdenesPeroNoCompra() throws Exception {
        comprar(cliente(), item("FR001", 1)).andExpect(status().isCreated());
        String vendedor = Sesiones.bearer(mvc, "vendedor@duoc.cl", "venta123");

        mvc.perform(get("/api/v1/boletas").header("Authorization", vendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value("cliente@gmail.com"));
        comprar(vendedor, item("FR001", 1)).andExpect(status().isForbidden());
    }

    @Test
    void elClienteNoVeLasOrdenes() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", cliente()))
                .andExpect(status().isForbidden());
    }
}
