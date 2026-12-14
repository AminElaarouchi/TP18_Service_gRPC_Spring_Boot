package ma.projet.grpc.controllers;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.domain.CompteEntity;
import ma.projet.grpc.services.CompteService;
import ma.projet.grpc.stubs.*;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {
    private final CompteService service;

    public CompteServiceImpl(CompteService service) {
        this.service = service;
    }

    private Compte toMessage(CompteEntity entity) {
        return Compte.newBuilder()
                .setId(entity.getId())
                .setSolde(entity.getSolde())
                .setDateCreation(entity.getDateCreation())
                .setType(TypeCompte.valueOf(entity.getType()))
                .build();
    }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> observer) {
        var response = GetAllComptesResponse.newBuilder();
        service.findAll().stream().map(this::toMessage).forEach(response::addComptes);
        observer.onNext(response.build());
        observer.onCompleted();
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> observer) {
        CompteEntity entity = service.findById(request.getId());
        if (entity == null) {
            observer.onError(Status.NOT_FOUND.withDescription("Compte introuvable").asRuntimeException());
            return;
        }
        observer.onNext(GetCompteByIdResponse.newBuilder().setCompte(toMessage(entity)).build());
        observer.onCompleted();
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> observer) {
        var comptes = service.findAll();
        float sum = (float) comptes.stream().mapToDouble(CompteEntity::getSolde).sum();
        var stats = SoldeStats.newBuilder().setCount(comptes.size()).setSum(sum)
                .setAverage(comptes.isEmpty() ? 0 : sum / comptes.size()).build();
        observer.onNext(GetTotalSoldeResponse.newBuilder().setStats(stats).build());
        observer.onCompleted();
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> observer) {
        if (!request.hasCompte() || request.getCompte().getSolde() < 0) {
            observer.onError(Status.INVALID_ARGUMENT.withDescription("Compte ou solde invalide").asRuntimeException());
            return;
        }
        var input = request.getCompte();
        CompteEntity entity = service.save(input.getId(), input.getSolde(), input.getDateCreation(), input.getType().name());
        if (entity == null) {
            observer.onError(Status.NOT_FOUND.withDescription("Compte à modifier introuvable").asRuntimeException());
            return;
        }
        observer.onNext(SaveCompteResponse.newBuilder().setCompte(toMessage(entity)).build());
        observer.onCompleted();
    }
}
