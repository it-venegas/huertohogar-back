package cl.huertohogar.backend.excepcion;

public class CodigoDuplicadoException extends RuntimeException {
    public CodigoDuplicadoException(String codigo) {
        super("Ya existe un producto con el codigo " + codigo + ".");
    }
}
