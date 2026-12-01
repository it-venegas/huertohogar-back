package cl.huertohogar.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import cl.huertohogar.backend.models.dto.UsuarioDatos;
import cl.huertohogar.backend.models.dto.UsuarioRespuesta;
import cl.huertohogar.backend.excepcion.ReglaNegocioException;
import cl.huertohogar.backend.models.entities.Rol;
import cl.huertohogar.backend.models.entities.Usuario;
import cl.huertohogar.backend.repository.BoletaRepository;
import cl.huertohogar.backend.repository.RefreshTokenRepository;
import cl.huertohogar.backend.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BoletaRepository boletaRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public static String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    public List<UsuarioRespuesta> obtenerTodo() {
        return usuarioRepository.findAll(Sort.by("id")).stream().map(UsuarioRespuesta::desde).toList();
    }

    public UsuarioRespuesta obtenerPorId(Long id) {
        return UsuarioRespuesta.desde(buscar(id));
    }

    public UsuarioRespuesta guardar(UsuarioDatos datos) {
        String correo = normalizar(datos.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw correoRepetido();
        }
        validarClave(datos.contrasena());
        Usuario usuario = new Usuario(datos.nombre().trim(), correo,
                passwordEncoder.encode(datos.contrasena()), datos.rol());
        return UsuarioRespuesta.desde(usuarioRepository.save(usuario));
    }

    public UsuarioRespuesta actualizar(Long id, UsuarioDatos datos, String correoDeQuienPide) {
        Usuario usuario = buscar(id);
        String correo = normalizar(datos.correo());
        if (usuarioRepository.existsByCorreoAndIdNot(correo, id)) {
            throw correoRepetido();
        }
        boolean esElMismo = usuario.getCorreo().equals(correoDeQuienPide);
        if (esElMismo && (datos.rol() != Rol.ADMINISTRADOR || !correo.equals(usuario.getCorreo()))) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "No puedes cambiar tu propio rol ni tu propio correo.");
        }

        boolean cambiaClave = datos.contrasena() != null && !datos.contrasena().isBlank();
        boolean cambiaRol = usuario.getRol() != datos.rol();
        if (cambiaClave) {
            validarClave(datos.contrasena());
            usuario.setClaveHash(passwordEncoder.encode(datos.contrasena()));
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(datos.rol());

        if (cambiaClave || cambiaRol) {
            refreshTokenRepository.deleteByUsuario(usuario);
        }
        return UsuarioRespuesta.desde(usuario);
    }

    public void eliminar(Long id, String correoDeQuienPide) {
        Usuario usuario = buscar(id);
        if (usuario.getCorreo().equals(correoDeQuienPide)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "No puedes eliminar tu propia cuenta.");
        }
        if (boletaRepository.existsByUsuario(usuario)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el usuario tiene boletas.");
        }
        refreshTokenRepository.deleteByUsuario(usuario);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND,
                        "No existe un usuario con el id " + id + "."));
    }

    private void validarClave(String clave) {
        if (clave == null || clave.isBlank() || clave.length() < 4 || clave.length() > 10) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                    "La contrasena debe tener entre 4 y 10 caracteres.");
        }
    }

    private ReglaNegocioException correoRepetido() {
        return new ReglaNegocioException(HttpStatus.CONFLICT,
                "Ya existe una cuenta registrada con ese correo.");
    }
}
