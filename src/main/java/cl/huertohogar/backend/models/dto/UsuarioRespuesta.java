package cl.huertohogar.backend.models.dto;

import cl.huertohogar.backend.models.entities.Rol;
import cl.huertohogar.backend.models.entities.Usuario;

public record UsuarioRespuesta(Long id, String nombre, String correo, Rol rol) {
    public static UsuarioRespuesta desde(Usuario u) {
        return new UsuarioRespuesta(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }
}
