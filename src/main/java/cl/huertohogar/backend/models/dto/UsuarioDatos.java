package cl.huertohogar.backend.models.dto;

import cl.huertohogar.backend.models.entities.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioDatos(
        @NotBlank(message = "Ingresa el nombre.")
        @Size(max = 151, message = "El nombre no puede superar los 151 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa el correo.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(regexp = Reglas.CORREO, message = Reglas.MENSAJE_CORREO)
        String correo,

        @Size(max = 10, message = "La contrasena debe tener entre 4 y 10 caracteres.")
        String contrasena,

        @NotNull(message = "Elige un rol.")
        Rol rol
) {
}
