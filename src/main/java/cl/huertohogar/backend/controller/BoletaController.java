package cl.huertohogar.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.BoletaDatos;
import cl.huertohogar.backend.models.dto.BoletaRespuesta;
import cl.huertohogar.backend.models.dto.BoletaResumen;
import cl.huertohogar.backend.services.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas")
public class BoletaController {
    @Autowired
    private BoletaService boletaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Compra: crea la boleta y descuenta stock (400, 401, 403, 409)")
    public BoletaRespuesta crearBoleta(@Valid @RequestBody BoletaDatos datos, Authentication sesion) {
        return boletaService.guardar(datos, sesion.getName());
    }

    @GetMapping
    @Operation(summary = "Lista las ordenes (administrador y vendedor)")
    public List<BoletaResumen> obtenerTodasLasBoletas() {
        return boletaService.obtenerTodo();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una orden (404 si no existe)")
    public BoletaRespuesta obtenerBoletaPorId(@PathVariable Long id) {
        return boletaService.obtenerPorId(id);
    }
}
