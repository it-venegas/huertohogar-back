package cl.huertohogar.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.LoginRequest;
import cl.huertohogar.backend.models.dto.RegistroDatos;
import cl.huertohogar.backend.models.dto.AuthResponse;
import cl.huertohogar.backend.models.dto.UsuarioRespuesta;
import cl.huertohogar.backend.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion")
public class AuthController {
    static final String COOKIE = "refresh_token";

    @Autowired
    private AuthService authService;

    @Value("${app.cookie.segura:false}")
    private boolean cookieSegura;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una cuenta de cliente (400, 409 correo repetido)")
    public UsuarioRespuesta registrar(@Valid @RequestBody RegistroDatos datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesion y entrega el token (400, 401)")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest datos) {
        return conCookie(authService.login(datos.correo(), datos.contrasena()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el token usando la cookie (401 si vencio)")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = COOKIE, required = false) String refreshToken) {
        return conCookie(authService.renovar(refreshToken));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cierra la sesion y borra la cookie")
    public ResponseEntity<Void> logout(
            @CookieValue(name = COOKIE, required = false) String refreshToken) {
        authService.cerrar(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    private ResponseEntity<AuthResponse> conCookie(AuthService.Sesion sesion) {
        ResponseCookie cookie = cookie(sesion.refreshToken(), authService.duracionRefresh());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(sesion.respuesta());
    }

    private ResponseCookie cookie(String valor, Duration duracion) {
        return ResponseCookie.from(COOKIE, valor)
                .httpOnly(true)
                .secure(cookieSegura)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(duracion)
                .build();
    }
}
