package cl.huertohogar.backend.models.dto;

import cl.huertohogar.backend.models.entities.Producto;

public record ProductoRespuesta(Long id, String codigo, String nombre, String categoria,
                                String formato, Integer precio, Integer stock, String imagen) {
    public static ProductoRespuesta desde(Producto p) {
        return new ProductoRespuesta(p.getId(), p.getCodigo(), p.getNombre(),
                p.getCategoria().getCodigo(), p.getFormato(), p.getPrecio(),
                p.getStock(), p.getImagen());
    }
}
