package cl.huertohogar.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.ProductoDatos;
import cl.huertohogar.backend.excepcion.CategoriaNoValidaException;
import cl.huertohogar.backend.excepcion.CodigoDuplicadoException;
import cl.huertohogar.backend.excepcion.ProductoNoEncontradoException;
import cl.huertohogar.backend.excepcion.ReglaNegocioException;
import cl.huertohogar.backend.models.entities.Categoria;
import cl.huertohogar.backend.models.entities.Producto;
import cl.huertohogar.backend.repository.CategoriaRepository;
import cl.huertohogar.backend.repository.DetalleBoletaRepository;
import cl.huertohogar.backend.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProductoService {
    private static final String IMAGEN_POR_DEFECTO = "/img/logo.png";

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private DetalleBoletaRepository detalleBoletaRepository;

    public List<Producto> obtenerTodo() {
        return productoRepository.findAll(Sort.by("id"));
    }

    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    public Producto guardar(ProductoDatos datos) {
        String codigo = normalizar(datos.codigo());
        if (productoRepository.existsByCodigo(codigo)) {
            throw new CodigoDuplicadoException(codigo);
        }
        Producto producto = new Producto();
        copiar(datos, codigo, producto);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, ProductoDatos datos) {
        Producto producto = obtenerPorId(id);
        String codigo = normalizar(datos.codigo());
        if (productoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new CodigoDuplicadoException(codigo);
        }
        copiar(datos, codigo, producto);
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        Producto producto = obtenerPorId(id);
        if (detalleBoletaRepository.existsByProducto(producto)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el producto aparece en boletas. Puedes dejar su stock en 0.");
        }
        productoRepository.delete(producto);
    }

    private String normalizar(String codigo) {
        return codigo.toUpperCase(Locale.ROOT);
    }

    private void copiar(ProductoDatos datos, String codigo, Producto producto) {
        Categoria categoria = categoriaRepository.findByCodigo(datos.categoria())
                .orElseThrow(() -> new CategoriaNoValidaException(datos.categoria()));
        producto.setCodigo(codigo);
        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(categoria);
        producto.setFormato(datos.formato().trim());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        boolean sinImagen = datos.imagen() == null || datos.imagen().isBlank();
        producto.setImagen(sinImagen ? IMAGEN_POR_DEFECTO : datos.imagen().trim());
    }
}
