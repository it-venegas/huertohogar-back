package cl.huertohogar.backend.models.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BoletaDatos(
        @NotEmpty(message = "La compra no tiene productos.")
        @Size(max = 100, message = "Una compra admite hasta 100 lineas.")
        List<@NotNull(message = "Hay una linea vacia.") @Valid Item> items
) {
    public record Item(
            @NotBlank(message = "Falta el codigo del producto.")
            String codigo,

            @NotNull(message = "Ingresa la cantidad.")
            @Min(value = 1, message = "La cantidad minima es 1.")
            @Max(value = 1000, message = "La cantidad maxima es 1000.")
            Integer cantidad
    ) {
    }
}
