package cl.huertohogar.backend.repository;

import org.springframework.stereotype.Repository;
import cl.huertohogar.backend.models.entities.DetalleBoleta;
import cl.huertohogar.backend.models.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {
    boolean existsByProducto(Producto producto);
}
