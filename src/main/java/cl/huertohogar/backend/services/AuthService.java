package cl.huertohogar.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.security.JwtService;
import cl.huertohogar.backend.models.dto.RegistroDatos;
import cl.huertohogar.backend.models.dto.AuthResponse;
import cl.huertohogar.backend.models.dto.UsuarioDatos;
import cl.huertohogar.backend.models.dto.UsuarioRespuesta;
import cl.huertohogar.backend.excepcion.ReglaNegocioException;
import cl.huertohogar.backend.models.entities.RefreshToken;
import cl.huertohogar.backend.models.entities.Rol;
import cl.huertohogar.backend.models.entities.Usuario;
import cl.huertohogar.backend.repository.RefreshTokenRepository;
import cl.huertohogar.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Transactional
public class AuthService {
    public record Sesion(AuthResponse respuesta, String refreshToken) {
    }

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Value("${app.refresh.duracion:P7D}")
    private Duration duracionRefresh;

    private final SecureRandom azar = new SecureRandom();

    public UsuarioRespuesta registrar(RegistroDatos datos) {
        return usuarioService.guardar(new UsuarioDatos(
                datos.nombre(), datos.correo(), datos.contrasena(), Rol.CLIENTE));
    }

    public Sesion login(String correo, String contrasena) {
        Usuario usuario = usuarioRepository.findByCorreo(UsuarioService.normalizar(correo))
                .filter(u -> passwordEncoder.matches(contrasena, u.getClaveHash()))
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED,
                        "Correo o contrasena incorrectos."));
        refreshTokenRepository.deleteByExpiraBefore(Instant.now());
        return abrirSesion(usuario);
    }

    public Sesion renovar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw sesionVencida();
        }
        RefreshToken guardado = refreshTokenRepository.findByHash(hash(refreshToken))
                .filter(t -> t.getExpira().isAfter(Instant.now()))
                .orElseThrow(this::sesionVencida);
        Usuario usuario = guardado.getUsuario();
        refreshTokenRepository.delete(guardado);
        return abrirSesion(usuario);
    }

    public void cerrar(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByHash(hash(refreshToken)).ifPresent(refreshTokenRepository::delete);
        }
    }

    public Duration duracionRefresh() {
        return duracionRefresh;
    }

    private Sesion abrirSesion(Usuario usuario) {
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        String nuevo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(hash(nuevo), usuario, Instant.now().plus(duracionRefresh)));

        AuthResponse respuesta = new AuthResponse(jwtService.generarToken(usuario),
                jwtService.getExpiracionSegundos(), UsuarioRespuesta.desde(usuario));
        return new Sesion(respuesta, nuevo);
    }

    private ReglaNegocioException sesionVencida() {
        return new ReglaNegocioException(HttpStatus.UNAUTHORIZED,
                "Tu sesion vencio. Inicia sesion otra vez.");
    }

    private static String hash(String texto) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
