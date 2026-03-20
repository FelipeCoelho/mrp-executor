# mrp-executor

Aplicação Quarkus para execução de jobs MRP (Material Requirements Planning).

## Tecnologias

- **Java 17**
- **Quarkus 3.8.1**
- **Gradle 8.6**
- **RESTEasy Reactive + Jackson**
- **SmallRye Health**
- **Hibernate Validator**

## Estrutura do Projeto

```
mrp-executor/
├── build.gradle
├── settings.gradle
├── gradle/wrapper/
└── src/
    ├── main/
    │   ├── java/com/mrp/executor/
    │   │   ├── resource/
    │   │   │   ├── MrpJob.java          # Model
    │   │   │   └── MrpExecutorResource.java  # REST endpoints
    │   │   └── service/
    │   │       └── MrpExecutorService.java   # Business logic
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/mrp/executor/
            └── MrpExecutorResourceTest.java
```

## Executar em modo de desenvolvimento

```bash
./gradlew quarkusDev
```

## Build

```bash
./gradlew build
```

## Executar JAR

```bash
java -jar build/quarkus-app/quarkus-run.jar
```

## Endpoints

| Método | Path | Descrição |
|--------|------|-----------|
| GET    | /api/jobs | Listar todos os jobs |
| GET    | /api/jobs/{id} | Buscar job por ID |
| POST   | /api/jobs | Criar novo job |
| POST   | /api/jobs/{id}/execute | Executar job |
| DELETE | /api/jobs/{id} | Remover job |
| GET    | /api/jobs/stats | Estatísticas dos jobs |
| GET    | /health | Health check |
| GET    | /swagger-ui | Swagger UI |

## Exemplo de uso

### Criar um job
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Content-Type: application/json" \
  -d '{"name": "MRP Run Q1", "type": "PLANNING", "priority": 1}'
```

### Executar um job
```bash
curl -X POST http://localhost:8080/api/jobs/{id}/execute
```

### Listar estatísticas
```bash
curl http://localhost:8080/api/jobs/stats
```
