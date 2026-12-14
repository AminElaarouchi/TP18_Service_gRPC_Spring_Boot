package ma.projet.grpc.services;

import java.util.List;
import java.util.UUID;
import ma.projet.grpc.domain.CompteEntity;
import ma.projet.grpc.repositories.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompteService {
    private final CompteRepository repository;

    public CompteService(CompteRepository repository) {
        this.repository = repository;
    }

    public List<CompteEntity> findAll() { return repository.findAll(); }
    public CompteEntity findById(String id) { return repository.findById(id).orElse(null); }

    @Transactional
    public CompteEntity save(String id, float solde, String dateCreation, String type) {
        CompteEntity entity = id.isBlank()
                ? new CompteEntity(UUID.randomUUID().toString(), solde, dateCreation, type)
                : repository.findById(id).orElse(null);
        if (entity == null) return null;
        entity.update(solde, dateCreation, type);
        return repository.save(entity);
    }
}
