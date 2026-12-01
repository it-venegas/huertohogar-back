package cl.huertohogar.backend.models.dto;

import cl.huertohogar.backend.models.entities.Boleta;

import java.time.LocalDateTime;

public record BoletaResumen(Long id, LocalDateTime fecha, String cliente, String correo, Integer total) {
    public static BoletaResumen desde(Boleta b) {
        return new BoletaResumen(b.getId(), b.getFecha(), b.getUsuario().getNombre(),
                b.getUsuario().getCorreo(), b.getTotal());
    }
}
