package ma.projet.grpc;

import static org.junit.jupiter.api.Assertions.*;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.controllers.CompteServiceImpl;
import ma.projet.grpc.stubs.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "grpc.server.port=0")
class CompteServiceIntegrationTest {
    @Autowired
    private CompteServiceImpl grpc;

    @Test
    void createReadUpdateAndStats() {
        var input = CompteRequest.newBuilder().setSolde(1200)
                .setDateCreation("2026-12-14").setType(TypeCompte.COURANT).build();
        var saved = new Observer<SaveCompteResponse>();
        grpc.saveCompte(SaveCompteRequest.newBuilder().setCompte(input).build(), saved);
        assertNull(saved.error);
        String id = saved.value.getCompte().getId();
        assertFalse(id.isBlank());

        var found = new Observer<GetCompteByIdResponse>();
        grpc.compteById(GetCompteByIdRequest.newBuilder().setId(id).build(), found);
        assertEquals(1200f, found.value.getCompte().getSolde());

        var updated = new Observer<SaveCompteResponse>();
        grpc.saveCompte(SaveCompteRequest.newBuilder().setCompte(input.toBuilder()
                .setId(id).setSolde(1500).build()).build(), updated);
        assertEquals(id, updated.value.getCompte().getId());
        assertEquals(1500f, updated.value.getCompte().getSolde());

        var all = new Observer<GetAllComptesResponse>();
        grpc.allComptes(GetAllComptesRequest.getDefaultInstance(), all);
        assertEquals(1, all.value.getComptesCount());

        var stats = new Observer<GetTotalSoldeResponse>();
        grpc.totalSolde(GetTotalSoldeRequest.getDefaultInstance(), stats);
        assertEquals(1, stats.value.getStats().getCount());
        assertEquals(1500f, stats.value.getStats().getSum());
    }

    @Test
    void unknownAccountReturnsNotFound() {
        var observer = new Observer<GetCompteByIdResponse>();
        grpc.compteById(GetCompteByIdRequest.newBuilder().setId("missing").build(), observer);
        assertEquals(Status.Code.NOT_FOUND, Status.fromThrowable(observer.error).getCode());
    }

    private static class Observer<T> implements StreamObserver<T> {
        T value;
        Throwable error;
        @Override public void onNext(T value) { this.value = value; }
        @Override public void onError(Throwable error) { this.error = error; }
        @Override public void onCompleted() {}
    }
}
