package cl.huertohogar.backend.excepcion;

public class ProductoNoEncontradoException extends RuntimeException {
    public ProductoNoEncontradoException(Long id) {
        super("No existe un producto con el id " + id + ".");
    }
}
