package cl.huertohogar.backend.excepcion;

public class CategoriaNoValidaException extends RuntimeException {
    public CategoriaNoValidaException(String codigo) {
        super("No existe la categoria " + codigo + ".");
    }
}
