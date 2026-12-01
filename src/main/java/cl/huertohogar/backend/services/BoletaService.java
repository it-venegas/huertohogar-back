package cl.huertohogar.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.BoletaDatos;
import cl.huertohogar.backend.models.dto.BoletaRespuesta;
import cl.huertohogar.backend.models.dto.BoletaResumen;
import cl.huertohogar.backend.excepcion.ReglaNegocioException;
import cl.huertohogar.backend.models.entities.Boleta;
import cl.huertohogar.backend.models.entities.Producto;
import cl.huertohogar.backend.models.entities.Usuario;
import cl.huertohogar.backend.repository.BoletaRepository;
import cl.huertohogar.backend.repository.ProductoRepository;
import cl.huertohogar.backend.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
@Transactional
public class BoletaService {
    static final int COSTO_ENVIO = 2000;
    static final int MONTO_ENVIO_GRATIS = 20000;

    @Autowired
    private BoletaRepository boletaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public BoletaRespuesta guardar(BoletaDatos datos, String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED,
                        "Tu cuenta ya no existe."));

        Map<String, Integer> cantidades = new TreeMap<>();
        for (BoletaDatos.Item item : datos.items()) {
            cantidades.merge(item.codigo().trim().toUpperCase(Locale.ROOT), item.cantidad(), Integer::sum);
        }

        Boleta boleta = new Boleta(usuario, LocalDateTime.now());
        int subtotal = 0;
        for (Map.Entry<String, Integer> pedido : cantidades.entrySet()) {
            Producto producto = productoRepository.bloquearPorCodigo(pedido.getKey())
                    .orElseThrow(() -> new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                            "No existe el producto " + pedido.getKey() + "."));
            int cantidad = pedido.getValue();
            if (cantidad > producto.getStock()) {
                throw new ReglaNegocioException(HttpStatus.CONFLICT,
                        "No hay stock suficiente de " + producto.getNombre()
                                + ". Quedan " + producto.getStock() + ".");
            }
            producto.setStock(producto.getStock() - cantidad);
            boleta.agregarDetalle(producto, cantidad);
            subtotal = Math.addExact(subtotal, Math.multiplyExact(producto.getPrecio(), cantidad));
        }

        int envio = subtotal >= MONTO_ENVIO_GRATIS ? 0 : COSTO_ENVIO;
        boleta.fijarTotales(subtotal, envio);
        return BoletaRespuesta.desde(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResumen> obtenerTodo() {
        return boletaRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream().map(BoletaResumen::desde).toList();
    }

    @Transactional(readOnly = true)
    public BoletaRespuesta obtenerPorId(Long id) {
        return boletaRepository.findById(id)
                .map(BoletaRespuesta::desde)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND,
                        "No existe la boleta " + id + "."));
    }
}
