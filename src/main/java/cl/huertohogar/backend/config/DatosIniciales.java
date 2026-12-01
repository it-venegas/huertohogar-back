package cl.huertohogar.backend.config;

import cl.huertohogar.backend.models.entities.Categoria;
import cl.huertohogar.backend.models.entities.Producto;
import cl.huertohogar.backend.models.entities.Rol;
import cl.huertohogar.backend.models.entities.Usuario;
import cl.huertohogar.backend.repository.CategoriaRepository;
import cl.huertohogar.backend.repository.ProductoRepository;
import cl.huertohogar.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DatosIniciales {
    @Bean
    CommandLineRunner cargarProductos(ProductoRepository productoRepository,
                                     CategoriaRepository categoriaRepository) {
        return argumentos -> {
            if (categoriaRepository.count() > 0) {
                return;
            }
            Categoria frutas = categoriaRepository.save(new Categoria("frutas", "Frutas Frescas"));
            Categoria verduras = categoriaRepository.save(new Categoria("verduras", "Verduras Organicas"));
            Categoria organicos = categoriaRepository.save(new Categoria("organicos", "Productos Organicos"));
            productoRepository.saveAll(List.of(
                    new Producto("FR001", "Manzanas Fuji", frutas, "malla de 1 kilo", 1200, 150, "/img/manzana.jpg"),
                    new Producto("FR002", "Platanos Cavendish", frutas, "kilo", 800, 250, "/img/platano.jpg"),
                    new Producto("FR003", "Naranjas Valencia", frutas, "malla de 2 kilos", 1000, 200, "/img/naranja.jpg"),
                    new Producto("VR001", "Zanahorias organicas", verduras, "malla de 1 kilo", 900, 100, "/img/zanahorias.jpg"),
                    new Producto("VR002", "Lechuga organica", verduras, "unidad", 790, 80, "/img/lechuga.jpg"),
                    new Producto("VR003", "Papas", verduras, "malla de 2 kilos", 1590, 120, "/img/papa.jpg"),
                    new Producto("PO001", "Tomates organicos", organicos, "kilo", 2490, 60, "/img/tomate.jpg"),
                    new Producto("PO002", "Palta Hass", organicos, "malla de 1 kilo", 3290, 45, "/img/palta.jpg")
            ));
        };
    }

    @Bean
    CommandLineRunner cargarUsuarios(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                     @Value("${app.datos.usuarios-prueba:false}") boolean activar) {
        return argumentos -> {
            if (!activar || usuarioRepository.count() > 0) {
                return;
            }
            usuarioRepository.saveAll(List.of(
                    new Usuario("Isabel Torres", "admin@duoc.cl",
                            passwordEncoder.encode("admin123"), Rol.ADMINISTRADOR),
                    new Usuario("Francisca Silva", "vendedor@duoc.cl",
                            passwordEncoder.encode("venta123"), Rol.VENDEDOR),
                    new Usuario("Josefa Munoz", "cliente@gmail.com",
                            passwordEncoder.encode("cliente1"), Rol.CLIENTE)
            ));
        };
    }
}
