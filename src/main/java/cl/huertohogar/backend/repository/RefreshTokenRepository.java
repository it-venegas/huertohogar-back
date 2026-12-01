package cl.huertohogar.backend.repository;

import org.springframework.stereotype.Repository;
import cl.huertohogar.backend.models.entities.RefreshToken;
import cl.huertohogar.backend.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByHash(String hash);

    void deleteByUsuario(Usuario usuario);

    void deleteByExpiraBefore(Instant momento);
}
