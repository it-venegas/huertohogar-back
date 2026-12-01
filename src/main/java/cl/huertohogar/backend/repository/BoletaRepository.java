package cl.huertohogar.backend.repository;

import org.springframework.stereotype.Repository;
import cl.huertohogar.backend.models.entities.Boleta;
import cl.huertohogar.backend.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    boolean existsByUsuario(Usuario usuario);
}
