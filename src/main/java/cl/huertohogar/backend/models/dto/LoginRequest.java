package cl.huertohogar.backend.models.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Ingresa tu correo.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        String correo,

        @NotBlank(message = "Ingresa una contrasena.")
        @Size(max = 10, message = "La contrasena no puede superar los 10 caracteres.")
        String contrasena
) {
}
