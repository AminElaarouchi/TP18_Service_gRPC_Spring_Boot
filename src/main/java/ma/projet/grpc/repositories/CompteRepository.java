package ma.projet.grpc.repositories;

import ma.projet.grpc.domain.CompteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<CompteEntity, String> {}
