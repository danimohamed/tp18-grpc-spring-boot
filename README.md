# TP 18 — Service gRPC avec Spring Boot

Service bancaire **gRPC** en Spring Boot 3.2 avec `grpc-spring-boot-starter` (net.devh) :
contrat `banking.proto`, implémentation `@GrpcService` et client `@GrpcClient`.

## Serveur gRPC et appels réels

![gRPC](screenshots/01-grpc-server-client.png)

## Contrat (banking.proto)

```protobuf
service CompteService {
  rpc GetAllComptes (Empty) returns (CompteList);
  rpc GetCompte (CompteId) returns (CompteReply);
  rpc AddCompte (CompteRequest) returns (CompteReply);
  rpc TotalSolde (Empty) returns (TotalReply);
}
```

## Configuration

```properties
grpc.server.port=9090
grpc.client.banking.address=static://localhost:9090
grpc.client.banking.negotiationType=PLAINTEXT
```

## Exécution

```bash
mvn clean package
java -jar target/ms-banque-grpc.jar
```

Stack : Spring Boot 3.2.5 · gRPC 1.63 · Protobuf 3.25 · grpc-spring-boot-starter 3.1.0.
