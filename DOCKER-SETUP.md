# Configuração do Ambiente Docker

## Serviços Disponíveis

O docker-compose.yml configura os seguintes serviços:

- **PostgreSQL** (porta 5433): Banco de dados principal
- **Redis** (porta 6380): Cache e sessões
- **Kafka** (portas 9092/29092): Message broker
- **Zookeeper** (porta 2181): Coordenação do Kafka
- **Kafka UI** (porta 9000): Interface web para gerenciar Kafka
- **Keycloak** (porta 7001): Autenticação e autorização

## Iniciar os Serviços

```bash
docker-compose up -d
```

## Parar os Serviços

```bash
docker-compose down
```

## Parar e Remover Volumes (limpar dados)

```bash
docker-compose down -v
```

## Acessar os Serviços

### PostgreSQL
```bash
psql -h localhost -p 5433 -U simulador -d simulador
# Senha: simulador
```

### Redis
```bash
redis-cli -h localhost -p 6380
```

### Kafka UI
Acesse: http://localhost:9000

### Keycloak Admin Console
Acesse: http://localhost:7001
- Usuário: admin
- Senha: admin

## Configuração do Keycloak

1. Acesse http://localhost:7001
2. Faça login com admin/admin
3. Crie um novo realm ou use o realm "master"
4. Crie um client chamado "backend-service"
5. Configure o client secret e atualize em `application.properties`

## Executar a Aplicação

### Modo Development
```bash
./gradlew quarkusDev
```

### Build
```bash
./gradlew build
```

## Variáveis de Ambiente

As configurações estão em:
- `application.properties`: Configurações padrão
- `application-dev.properties`: Configurações de desenvolvimento (portas do docker-compose)

Para usar o perfil dev:
```bash
./gradlew quarkusDev -Dquarkus.profile=dev
```
