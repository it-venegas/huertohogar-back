package cl.huertohogar.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.ProductoDatos;
import cl.huertohogar.backend.models.dto.ProductoRespuesta;
import cl.huertohogar.backend.services.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "CRUD del catalogo")
public class ProductoController {
    @Autowired
    private ProductoService productoService;

    @GetMapping
    @Operation(summary = "Lista todos los productos")
    public List<ProductoRespuesta> obtenerTodosLosProductos() {
        return productoService.obtenerTodo().stream().map(ProductoRespuesta::desde).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un producto por su id (404 si no existe)")
    public ProductoRespuesta obtenerProductoPorId(@PathVariable Long id) {
        return ProductoRespuesta.desde(productoService.obtenerPorId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un producto (400 datos invalidos, 409 codigo repetido)")
    public ProductoRespuesta crearProducto(@Valid @RequestBody ProductoDatos datos) {
        return ProductoRespuesta.desde(productoService.guardar(datos));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reemplaza los datos de un producto (400, 404 o 409)")
    public ProductoRespuesta actualizarProducto(@PathVariable Long id, @Valid @RequestBody ProductoDatos datos) {
        return ProductoRespuesta.desde(productoService.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un producto (404 si no existe, 409 si tiene ventas)")
    public void eliminarProducto(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
