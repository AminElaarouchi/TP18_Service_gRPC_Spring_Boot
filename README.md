# TP18 — Service gRPC de comptes avec Spring Boot

Le contrat `src/main/proto/CompteService.proto` définit quatre RPC : liste des comptes, recherche par identifiant, statistiques des soldes et création ou mise à jour. Maven génère les classes Java Protobuf et gRPC. Les comptes sont conservés dans H2 via Spring Data JPA ; les identifiants UUID sont créés dans la couche service.

Les tests d'intégration vérifient création, lecture, mise à jour, statistiques et réponse `NOT_FOUND` dans un contexte Spring avec H2.

## Démarrer

```powershell
mvn clean test
mvn spring-boot:run
```

Le serveur gRPC écoute sur `localhost:9090`. Avec [grpcurl](https://github.com/fullstorydev/grpcurl), lancer depuis la racine du projet :

```powershell
grpcurl -plaintext -import-path src/main/proto -proto CompteService.proto -d '{"compte":{"solde":1200,"dateCreation":"2026-12-14","type":"COURANT"}}' localhost:9090 CompteService/SaveCompte
grpcurl -plaintext -import-path src/main/proto -proto CompteService.proto -d '{}' localhost:9090 CompteService/AllComptes
grpcurl -plaintext -import-path src/main/proto -proto CompteService.proto -d '{}' localhost:9090 CompteService/TotalSolde
```

Pour modifier un compte, inclure son `id` dans `compte`. Le contrat du lab ne portait pas d'identifiant dans `CompteRequest` ; ce champ a été ajouté pour rendre la mise à jour effective. Les données H2 en mémoire disparaissent au redémarrage.
