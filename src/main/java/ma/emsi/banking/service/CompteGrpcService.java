package ma.emsi.banking.service;

import io.grpc.stub.StreamObserver;
import ma.emsi.banking.grpc.CompteId;
import ma.emsi.banking.grpc.CompteList;
import ma.emsi.banking.grpc.CompteReply;
import ma.emsi.banking.grpc.CompteRequest;
import ma.emsi.banking.grpc.CompteServiceGrpc;
import ma.emsi.banking.grpc.Empty;
import ma.emsi.banking.grpc.TotalReply;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementation gRPC du service bancaire (TP18).
 * Le serveur ecoute sur le port 9090 (voir application.properties).
 */
@GrpcService
public class CompteGrpcService extends CompteServiceGrpc.CompteServiceImplBase {

    private final AtomicLong counter = new AtomicLong(3);
    private final Map<Long, CompteReply> comptes = new ConcurrentHashMap<>();

    public CompteGrpcService() {
        String today = LocalDate.now().toString();
        comptes.put(1L, CompteReply.newBuilder().setId(1).setSolde(7500.00).setType("EPARGNE").setDateCreation(today).build());
        comptes.put(2L, CompteReply.newBuilder().setId(2).setSolde(1250.50).setType("COURANT").setDateCreation(today).build());
        comptes.put(3L, CompteReply.newBuilder().setId(3).setSolde(4200.75).setType("EPARGNE").setDateCreation(today).build());
    }

    @Override
    public void getAllComptes(Empty request, StreamObserver<CompteList> responseObserver) {
        CompteList list = CompteList.newBuilder().addAllComptes(comptes.values()).build();
        System.out.println("[gRPC] GetAllComptes -> " + list.getComptesCount() + " comptes");
        responseObserver.onNext(list);
        responseObserver.onCompleted();
    }

    @Override
    public void getCompte(CompteId request, StreamObserver<CompteReply> responseObserver) {
        CompteReply compte = comptes.get(request.getId());
        System.out.println("[gRPC] GetCompte(" + request.getId() + ") -> " + (compte == null ? "NOT_FOUND" : "OK"));
        if (compte == null) {
            responseObserver.onNext(CompteReply.getDefaultInstance());
        } else {
            responseObserver.onNext(compte);
        }
        responseObserver.onCompleted();
    }

    @Override
    public void addCompte(CompteRequest request, StreamObserver<CompteReply> responseObserver) {
        long id = counter.incrementAndGet();
        CompteReply compte = CompteReply.newBuilder()
                .setId(id)
                .setSolde(request.getSolde())
                .setType(request.getType().isEmpty() ? "COURANT" : request.getType())
                .setDateCreation(LocalDate.now().toString())
                .build();
        comptes.put(id, compte);
        System.out.println("[gRPC] AddCompte -> #" + id + " " + request.getSolde() + " DH");
        responseObserver.onNext(compte);
        responseObserver.onCompleted();
    }

    @Override
    public void totalSolde(Empty request, StreamObserver<TotalReply> responseObserver) {
        double total = comptes.values().stream().mapToDouble(CompteReply::getSolde).sum();
        TotalReply reply = TotalReply.newBuilder()
                .setTotal(Math.round(total * 100.0) / 100.0)
                .setNombre(comptes.size())
                .build();
        System.out.println("[gRPC] TotalSolde -> " + reply.getTotal() + " DH (" + reply.getNombre() + " comptes)");
        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }
}
