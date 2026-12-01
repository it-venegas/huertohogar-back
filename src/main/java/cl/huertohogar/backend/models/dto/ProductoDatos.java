package cl.huertohogar.backend.models.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductoDatos(
        @NotBlank(message = "Ingresa el codigo del producto.")
        @Size(max = 10, message = "El codigo no puede superar los 10 caracteres.")
        @Pattern(regexp = "^[A-Za-z0-9]*$", message = "El codigo solo puede tener letras y numeros.")
        String codigo,

        @NotBlank(message = "Ingresa el nombre.")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
        String nombre,

        @NotBlank(message = "Ingresa la categoria.")
        String categoria,

        @NotBlank(message = "Ingresa el formato.")
        @Size(max = 30, message = "El formato no puede superar los 30 caracteres.")
        String formato,

        @NotNull(message = "Ingresa el precio.")
        @Min(value = 1, message = "El precio debe ser 1 o mas.")
        Integer precio,

        @NotNull(message = "Ingresa el stock.")
        @Min(value = 0, message = "El stock debe ser 0 o mas.")
        Integer stock,

        @Size(max = 255, message = "La ruta de la imagen es demasiado larga.")
        String imagen
) {
}
