package cl.huertohogar.backend.models.dto;

final class Reglas {
    static final String CORREO =
            "(?i)^\\s*[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)\\s*$";

    static final String MENSAJE_CORREO =
            "Solo aceptamos correos @duoc.cl, @profesor.duoc.cl y @gmail.com.";

    private Reglas() {
    }
}
