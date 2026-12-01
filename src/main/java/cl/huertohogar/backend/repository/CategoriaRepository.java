package cl.huertohogar.backend.repository;

import org.springframework.stereotype.Repository;
import cl.huertohogar.backend.models.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByCodigo(String codigo);
}
