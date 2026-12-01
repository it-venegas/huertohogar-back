package cl.huertohogar.backend.models.dto;

import cl.huertohogar.backend.models.entities.Boleta;
import cl.huertohogar.backend.models.entities.DetalleBoleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaRespuesta(Long id, LocalDateTime fecha, String cliente, String correo,
                              Integer subtotal, Integer envio, Integer total, List<Linea> detalles) {
    public record Linea(String codigo, String nombre, Integer precioUnitario,
                        Integer cantidad, Integer subtotal) {
        static Linea desde(DetalleBoleta d) {
            return new Linea(d.getCodigoProducto(), d.getNombreProducto(), d.getPrecioUnitario(),
                    d.getCantidad(), d.getSubtotal());
        }
    }

    public static BoletaRespuesta desde(Boleta b) {
        return new BoletaRespuesta(b.getId(), b.getFecha(), b.getUsuario().getNombre(),
                b.getUsuario().getCorreo(), b.getSubtotal(), b.getEnvio(), b.getTotal(),
                b.getDetalles().stream().map(Linea::desde).toList());
    }
}
