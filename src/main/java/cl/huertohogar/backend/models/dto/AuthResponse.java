package cl.huertohogar.backend.models.dto;

public record AuthResponse(String token, long expiraEnSegundos, UsuarioRespuesta usuario) {
}
