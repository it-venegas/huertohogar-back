package cl.huertohogar.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.UsuarioDatos;
import cl.huertohogar.backend.models.dto.UsuarioRespuesta;
import cl.huertohogar.backend.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Lista los usuarios")
    public List<UsuarioRespuesta> obtenerTodosLosUsuarios() {
        return usuarioService.obtenerTodo();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un usuario (404 si no existe)")
    public UsuarioRespuesta obtenerUsuarioPorId(@PathVariable Long id) {
        return usuarioService.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario con cualquier rol (400, 409)")
    public UsuarioRespuesta crearUsuario(@Valid @RequestBody UsuarioDatos datos) {
        return usuarioService.guardar(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita un usuario (400, 404, 409)")
    public UsuarioRespuesta actualizarUsuario(@PathVariable Long id, @Valid @RequestBody UsuarioDatos datos,
                                       Authentication sesion) {
        return usuarioService.actualizar(id, datos, sesion.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario (404, 409 si tiene boletas)")
    public void eliminarUsuario(@PathVariable Long id, Authentication sesion) {
        usuarioService.eliminar(id, sesion.getName());
    }
}
