# Arquitetura do Projeto MRP Executor

## Visão Geral

Este projeto segue a arquitetura hexagonal (portas e adaptadores) com separação clara em três camadas:

- **Domain**: Núcleo de negócio com entidades, value objects e portas
- **Application**: Orquestração de casos de uso e comandos
- **Adapters**: Implementações de infraestrutura (web, persistência, etc.)

## Estrutura de Pacotes

```
com.mrp.executor
├── domain
│   └── job
│       ├── Job.java              # Entidade de domínio com regras de negócio
│       ├── JobId.java            # Value object para identificação
│       ├── JobStatus.java        # Enum de estados
│       └── JobRepository.java    # Porta de persistência
├── application
│   ├── job
│   │   ├── JobApplicationService.java    # Orquestração de casos de uso
│   │   ├── CreateJobCommand.java         # Comando de entrada
│   │   └── JobResponse.java              # DTO de resposta
│   └── exception
│       ├── GlobalExceptionMapper.java    # Tratamento global de erros
│       └── ErrorResponse.java            # Resposta de erro padronizada
└── adapters
    ├── web
    │   └── JobResource.java              # REST endpoint (JAX-RS)
    └── repository
        └── JobRepositoryPanache.java     # Implementação JPA
```

## Fluxo de Requisição

1. **JobResource** (adapter web) recebe requisição HTTP
2. Valida entrada com Bean Validation
3. Chama **JobApplicationService** (application)
4. Service orquestra domínio e repositório
5. **Job** (domain) executa regras de negócio
6. **JobRepositoryPanache** (adapter) persiste dados
7. Resposta é convertida para **JobResponse** e retornada

## Regras de Negócio no Domínio

A entidade `Job` contém toda a lógica de negócio:

- Validação de campos obrigatórios no construtor
- Método `execute()` para iniciar execução
- Método `markAsCompleted()` para finalizar com sucesso
- Método `markAsFailed()` para registrar falha
- Método `canBeExecuted()` para verificar se pode ser executado

## Endpoints REST

Base URL: `/v1/jobs`

- `GET /v1/jobs` - Lista todos os jobs
- `GET /v1/jobs/{id}` - Busca job por ID
- `POST /v1/jobs` - Cria novo job
- `POST /v1/jobs/{id}/execute` - Executa job
- `DELETE /v1/jobs/{id}` - Remove job
- `GET /v1/jobs/stats` - Estatísticas de jobs

## Persistência

- Banco de dados: PostgreSQL
- ORM: Hibernate com JPA
- Migrations: Flyway
- ID tipado como `@Embeddable`

## Princípios Seguidos

1. **Separação de responsabilidades**: Cada camada tem papel bem definido
2. **Inversão de dependência**: Domain não depende de infraestrutura
3. **Injeção por construtor**: Todas as dependências são finais e injetadas no construtor
4. **Regras no domínio**: Lógica de negócio vive nas entidades
5. **Imutabilidade**: Commands e responses são imutáveis (records)
6. **Versionamento de API**: Endpoints versionados (`/v1`)

## Testes

Os testes estão em `src/test/java/com/mrp/executor/MrpExecutorResourceTest.java` e cobrem:

- Listagem de jobs
- Criação de job
- Execução de job
- Estatísticas
- Casos de erro (job não encontrado)
- Health check
