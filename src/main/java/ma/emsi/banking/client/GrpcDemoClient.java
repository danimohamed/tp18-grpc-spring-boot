package ma.emsi.banking.client;

import ma.emsi.banking.grpc.CompteId;
import ma.emsi.banking.grpc.CompteList;
import ma.emsi.banking.grpc.CompteReply;
import ma.emsi.banking.grpc.CompteRequest;
import ma.emsi.banking.grpc.CompteServiceGrpc;
import ma.emsi.banking.grpc.Empty;
import ma.emsi.banking.grpc.TotalReply;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Client gRPC Spring Boot : invoque le service au demarrage et affiche les resultats.
 * Desactivez avec --demo=false pour un serveur pur.
 */
@Component
public class GrpcDemoClient implements CommandLineRunner {

    @GrpcClient("banking")
    private CompteServiceGrpc.CompteServiceBlockingStub stub;

    @Override
    public void run(String... args) {
        if (args.length > 0 && "false".equalsIgnoreCase(findArg(args, "demo"))) {
            return;
        }
        try {
            System.out.println("=== Client gRPC -> localhost:9090 ===");

            CompteList all = stub.getAllComptes(Empty.getDefaultInstance());
            System.out.println("GetAllComptes         : " + all.getComptesCount() + " comptes");
            all.getComptesList().forEach(c ->
                    System.out.println("   #" + c.getId() + " — " + c.getSolde() + " DH — " + c.getType()));

            CompteReply one = stub.getCompte(CompteId.newBuilder().setId(2).build());
            System.out.println("GetCompte(2)          : #" + one.getId() + " " + one.getSolde() + " DH " + one.getType());

            CompteReply added = stub.addCompte(CompteRequest.newBuilder().setSolde(999.99).setType("COURANT").build());
            System.out.println("AddCompte(999.99)     : " + added.getId() + " / " + added.getSolde() + " DH");

            TotalReply total = stub.totalSolde(Empty.getDefaultInstance());
            System.out.println("TotalSolde            : " + total.getTotal() + " DH sur " + total.getNombre() + " comptes");
            System.out.println("=== Fin du client gRPC ===");
        } catch (Exception e) {
            System.out.println("[gRPC client] Le serveur n'est pas encore disponible : " + e.getMessage());
        }
    }

    private static String findArg(String[] args, String key) {
        for (String a : args) {
            if (a.startsWith("--" + key + "=")) {
                return a.substring(("--" + key + "=").length());
            }
        }
        return null;
    }
}
