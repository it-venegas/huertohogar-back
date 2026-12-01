package cl.huertohogar.backend.models.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroDatos(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 151, message = "El nombre no puede superar los 151 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa tu correo.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(regexp = Reglas.CORREO, message = Reglas.MENSAJE_CORREO)
        String correo,

        @NotBlank(message = "Ingresa una contrasena.")
        @Size(min = 4, max = 10, message = "La contrasena debe tener entre 4 y 10 caracteres.")
        String contrasena
) {
}
