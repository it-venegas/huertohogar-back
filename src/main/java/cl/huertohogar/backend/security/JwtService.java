package cl.huertohogar.backend.security;

import cl.huertohogar.backend.models.entities.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class JwtService {
    private final JwtEncoder codificador;

    private final Duration duracion;

    public JwtService(JwtEncoder codificador,
                      @Value("${app.jwt.duracion:PT15M}") Duration duracion) {
        this.codificador = codificador;
        this.duracion = duracion;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getCorreo())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))
                .claim("rol", usuario.getRol().name())
                .claim("nombre", usuario.getNombre())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return codificador.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }

    public long getExpiracionSegundos() {
        return duracion.toSeconds();
    }
}
