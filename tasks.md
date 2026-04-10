# Tasks - MRP Executor

## Visão Geral

Este documento lista as tarefas de implementação organizadas por camada arquitetural, seguindo a ordem de desenvolvimento recomendada: Domain → Application → Adapters.

## Status das Tasks

- ✅ **COMPLETED**: Implementado e testado
- 🚧 **IN_PROGRESS**: Em desenvolvimento
- ⏳ **PENDING**: Aguardando implementação
- ⏸️ **BLOCKED**: Bloqueado por dependência

---

## Fase 1: Domain Layer (Camada de Domínio)

### Task 1.1: Criar Value Object JobId ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 1h

**Descrição:**
Implementar value object para identificação única de jobs.

**Critérios de Aceite:**
- Classe `JobId` criada em `domain.job`
- Anotada com `@Embeddable`
- Construtor protegido para JPA
- Construtor público recebendo String
- Método estático `generate()` para criar novo ID (UUID)
- Método `value()` para obter String
- Imutável

**Arquivos:**
- `src/main/java/com/mrp/executor/domain/job/JobId.java`

---

### Task 1.2: Criar Enum JobStatus ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Criar enum para representar estados possíveis de um job.

**Critérios de Aceite:**
- Enum `JobStatus` criado em `domain.job`
- Valores: PENDING, RUNNING, COMPLETED, FAILED
- Sem lógica adicional nesta versão

**Arquivos:**
- `src/main/java/com/mrp/executor/domain/job/JobStatus.java`

---

### Task 1.3: Criar Entidade Job ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 3h

**Descrição:**
Implementar entidade de domínio Job com regras de negócio.

**Critérios de Aceite:**
- Classe `Job` criada em `domain.job`
- Anotada com `@Entity`
- Campos: id (JobId), name, type, priority, status, createdAt, updatedAt
- Construtor protegido para JPA
- Construtor público validando regras de negócio
- Método `validateBusinessRules()` privado
- Método `execute()` para iniciar execução
- Método `markAsCompleted()` para marcar como concluído
- Método `markAsFailed()` para marcar como falho
- Método `canBeExecuted()` para verificar se pode executar
- Validações lançam exceções de domínio
- Getters para todos os campos

**Regras de Negócio:**
- Name não pode ser null ou vazio
- Type não pode ser null ou vazio
- Priority deve ser maior que zero
- Status inicial sempre PENDING
- Só pode executar se status for PENDING
- Só pode marcar como concluído/falho se status for RUNNING

**Arquivos:**
- `src/main/java/com/mrp/executor/domain/job/Job.java`

---

### Task 1.4: Criar Porta JobRepository ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Definir interface de repositório no domínio.

**Critérios de Aceite:**
- Interface `JobRepository` criada em `domain.job`
- Métodos:
  - `void save(Job job)`
  - `Optional<Job> findById(JobId id)`
  - `List<Job> findAll()`
  - `boolean deleteById(JobId id)`
- Sem anotações de framework
- Documentação JavaDoc

**Arquivos:**
- `src/main/java/com/mrp/executor/domain/job/JobRepository.java`

---

### Task 1.5: Criar Exceções de Domínio ⏳
**Status**: PENDING  
**Prioridade**: Média  
**Estimativa**: 1h

**Descrição:**
Criar exceções específicas para violações de regras de negócio.

**Critérios de Aceite:**
- Classe `BusinessLogicException` em `domain.exception`
- Classe `Constraint` (enum) com tipos de violação
- Exceções específicas:
  - `InvalidJobStateException`
  - `InvalidJobDataException`
- Mensagens descritivas

**Arquivos:**
- `src/main/java/com/mrp/executor/domain/exception/BusinessLogicException.java`
- `src/main/java/com/mrp/executor/domain/exception/Constraint.java`
- `src/main/java/com/mrp/executor/domain/exception/InvalidJobStateException.java`
- `src/main/java/com/mrp/executor/domain/exception/InvalidJobDataException.java`

---

## Fase 2: Application Layer (Camada de Aplicação)

### Task 2.1: Criar Command CreateJobCommand ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Criar command imutável para criação de job.

**Critérios de Aceite:**
- Record `CreateJobCommand` em `application.job`
- Campos: name, type, priority
- Validações Bean Validation:
  - `@NotNull` e `@NotBlank` para name
  - `@NotNull` e `@NotBlank` para type
  - `@NotNull` e `@Min(1)` para priority

**Arquivos:**
- `src/main/java/com/mrp/executor/application/job/CreateJobCommand.java`

---

### Task 2.2: Criar DTO JobResponse ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Criar DTO imutável para resposta de job.

**Critérios de Aceite:**
- Record `JobResponse` em `application.job`
- Campos: id, name, type, priority, status, createdAt, updatedAt
- Método estático `from(Job job)` para conversão
- Formato de data ISO-8601

**Arquivos:**
- `src/main/java/com/mrp/executor/application/job/JobResponse.java`

---

### Task 2.3: Criar JobApplicationService ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 3h

**Descrição:**
Implementar serviço de aplicação para orquestrar casos de uso.

**Critérios de Aceite:**
- Classe `JobApplicationService` em `application.job`
- Anotada com `@ApplicationScoped`
- Injeção de `JobRepository` por construtor (final)
- Métodos:
  - `JobResponse create(CreateJobCommand command)` com `@Transactional`
  - `List<JobResponse> listAll()`
  - `Optional<JobResponse> findById(String id)`
  - `void execute(String id)` com `@Transactional`
  - `void delete(String id)` com `@Transactional`
- Conversão de entidade para DTO
- Tratamento de Optional

**Arquivos:**
- `src/main/java/com/mrp/executor/application/job/JobApplicationService.java`

---

### Task 2.4: Criar ErrorResponse ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Criar DTO para respostas de erro padronizadas.

**Critérios de Aceite:**
- Record `ErrorResponse` em `application.exception`
- Campos: message, status, errors (lista opcional)
- Construtores para erro simples e com lista de erros

**Arquivos:**
- `src/main/java/com/mrp/executor/application/exception/ErrorResponse.java`

---

### Task 2.5: Criar GlobalExceptionMapper ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 2h

**Descrição:**
Implementar tratamento centralizado de exceções.

**Critérios de Aceite:**
- Classe `GlobalExceptionMapper` em `application.exception`
- Implementa `ExceptionMapper<Exception>`
- Anotada com `@Provider`
- Trata:
  - `ConstraintViolationException` → 400
  - `BusinessLogicException` → 422
  - `NoSuchElementException` → 404
  - `Exception` genérica → 500
- Retorna `ErrorResponse` padronizado
- Não expõe stack trace em produção

**Arquivos:**
- `src/main/java/com/mrp/executor/application/exception/GlobalExceptionMapper.java`

---

### Task 2.6: Criar Command ExecuteJobCommand ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 15min

**Descrição:**
Criar command para execução de job (se necessário).

**Critérios de Aceite:**
- Record `ExecuteJobCommand` em `application.job`
- Campo: jobId
- Validação `@NotNull`

**Arquivos:**
- `src/main/java/com/mrp/executor/application/job/ExecuteJobCommand.java`

**Nota:** Avaliar necessidade, pois execução pode receber apenas ID na URL.

---

## Fase 3: Adapters Layer (Camada de Adaptadores)

### Task 3.1: Criar JobRepositoryPanache ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 2h

**Descrição:**
Implementar adapter de persistência usando Panache.

**Critérios de Aceite:**
- Classe `JobRepositoryPanache` em `adapters.repository`
- Implementa `JobRepository` do domínio
- Anotada com `@ApplicationScoped`
- Injeção de `EntityManager` por construtor (final)
- Implementa todos os métodos da porta
- Usa Panache para operações de persistência
- Conversão adequada de JobId

**Arquivos:**
- `src/main/java/com/mrp/executor/adapters/repository/JobRepositoryPanache.java`

---

### Task 3.2: Criar JobResource ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 3h

**Descrição:**
Implementar REST resource para endpoints de Job.

**Critérios de Aceite:**
- Classe `JobResource` em `adapters.web`
- Anotada com `@Path("/v1/jobs")`
- Anotações `@Consumes` e `@Produces` para JSON
- Injeção de `JobApplicationService` por construtor (final)
- Endpoints:
  - `POST /` - criar job
  - `GET /` - listar todos
  - `GET /{id}` - buscar por ID
  - `POST /{id}/execute` - executar job
  - `DELETE /{id}` - remover job
- Validação com `@Valid`
- Respostas HTTP adequadas (201, 200, 204, 404)
- Location header no POST

**Arquivos:**
- `src/main/java/com/mrp/executor/adapters/web/JobResource.java`

---

### Task 3.3: Adicionar Endpoint de Estatísticas ⏳
**Status**: PENDING  
**Prioridade**: Média  
**Estimativa**: 2h

**Descrição:**
Implementar endpoint para estatísticas de jobs.

**Critérios de Aceite:**
- Método `GET /v1/jobs/stats` em `JobResource`
- Retorna contagem por status
- DTO `JobStatsResponse` criado
- Método `getStats()` em `JobApplicationService`
- Query agregada no repositório

**Arquivos:**
- `src/main/java/com/mrp/executor/adapters/web/JobResource.java` (atualizar)
- `src/main/java/com/mrp/executor/application/job/JobStatsResponse.java` (criar)
- `src/main/java/com/mrp/executor/application/job/JobApplicationService.java` (atualizar)
- `src/main/java/com/mrp/executor/domain/job/JobRepository.java` (atualizar)

---

## Fase 4: Infraestrutura e Configuração

### Task 4.1: Criar Migration Flyway ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 1h

**Descrição:**
Criar script de migration para tabela jobs.

**Critérios de Aceite:**
- Arquivo `V1__create_jobs_table.sql` em `src/main/resources/db/migration`
- Tabela `jobs` com todos os campos
- Índices em `status` e `priority`
- Constraints adequadas

**Arquivos:**
- `src/main/resources/db/migration/V1__create_jobs_table.sql`

---

### Task 4.2: Configurar application.properties ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 30min

**Descrição:**
Configurar propriedades da aplicação.

**Critérios de Aceite:**
- `application.properties` com configurações comuns
- `application-dev.properties` com configurações de desenvolvimento
- Datasource PostgreSQL configurado
- Flyway habilitado
- Hibernate configurado para não gerar schema

**Arquivos:**
- `src/main/resources/application.properties`
- `src/main/resources/application-dev.properties`

---

### Task 4.3: Configurar Docker Compose ⏳
**Status**: PENDING  
**Prioridade**: Média  
**Estimativa**: 1h

**Descrição:**
Criar docker-compose para ambiente de desenvolvimento.

**Critérios de Aceite:**
- Arquivo `docker-compose.yml` na raiz
- Serviço PostgreSQL configurado
- Variáveis de ambiente adequadas
- Volume para persistência de dados
- Porta exposta (5432)

**Arquivos:**
- `docker-compose.yml`

---

### Task 4.4: Configurar Gradle ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 1h

**Descrição:**
Configurar build.gradle com dependências necessárias.

**Critérios de Aceite:**
- Quarkus 3.8.1
- Hibernate ORM with Panache
- RESTEasy Reactive Jackson
- SmallRye Health
- Hibernate Validator
- Flyway
- PostgreSQL JDBC Driver
- Lombok (se usado)

**Arquivos:**
- `build.gradle`

---

## Fase 5: Testes

### Task 5.1: Testes Unitários - Domain ⏳
**Status**: PENDING  
**Prioridade**: Alta  
**Estimativa**: 3h

**Descrição:**
Criar testes unitários para entidade Job.

**Critérios de Aceite:**
- Classe `JobTest` em `src/test/java/com/mrp/executor/domain/job`
- Testes para:
  - Criação válida de job
  - Validações de campos obrigatórios
  - Validação de prioridade
  - Método `execute()` com status válido
  - Método `execute()` com status inválido
  - Método `markAsCompleted()`
  - Método `markAsFailed()`
  - Método `canBeExecuted()`
- Cobertura > 90%

**Arquivos:**
- `src/test/java/com/mrp/executor/domain/job/JobTest.java`

---

### Task 5.2: Testes Unitários - Application Service ⏳
**Status**: PENDING  
**Prioridade**: Alta  
**Estimativa**: 3h

**Descrição:**
Criar testes unitários para JobApplicationService.

**Critérios de Aceite:**
- Classe `JobApplicationServiceTest`
- Mock de `JobRepository`
- Testes para:
  - Criação de job
  - Listagem de jobs
  - Busca por ID (encontrado e não encontrado)
  - Execução de job
  - Remoção de job
- Verificação de chamadas ao repositório
- Cobertura > 80%

**Arquivos:**
- `src/test/java/com/mrp/executor/application/job/JobApplicationServiceTest.java`

---

### Task 5.3: Testes de Integração - JobResource ✅
**Status**: COMPLETED  
**Prioridade**: Alta  
**Estimativa**: 4h

**Descrição:**
Criar testes de integração para endpoints REST.

**Critérios de Aceite:**
- Classe `MrpExecutorResourceTest` (já existe, atualizar)
- Usa `@QuarkusTest`
- Banco H2 in-memory
- Testes para:
  - POST /v1/jobs (sucesso e validação)
  - GET /v1/jobs
  - GET /v1/jobs/{id} (encontrado e não encontrado)
  - POST /v1/jobs/{id}/execute
  - DELETE /v1/jobs/{id}
  - GET /v1/jobs/stats
- Verificação de status HTTP
- Verificação de corpo de resposta

**Arquivos:**
- `src/test/java/com/mrp/executor/MrpExecutorResourceTest.java`

---

### Task 5.4: Testes de Integração - Repository ⏳
**Status**: PENDING  
**Prioridade**: Média  
**Estimativa**: 2h

**Descrição:**
Criar testes de integração para JobRepositoryPanache.

**Critérios de Aceite:**
- Classe `JobRepositoryPanacheTest`
- Usa `@QuarkusTest`
- Testes para:
  - Save e findById
  - FindAll
  - DeleteById
  - Conversão de JobId
- Verificação de persistência real

**Arquivos:**
- `src/test/java/com/mrp/executor/adapters/repository/JobRepositoryPanacheTest.java`

---

## Fase 6: Documentação

### Task 6.1: Atualizar README.md ⏳
**Status**: PENDING  
**Prioridade**: Média  
**Estimativa**: 1h

**Descrição:**
Atualizar README com informações completas.

**Critérios de Aceite:**
- Descrição do projeto
- Tecnologias utilizadas
- Estrutura de pacotes atualizada
- Instruções de execução
- Exemplos de uso da API
- Comandos Docker

**Arquivos:**
- `README.md`

---

### Task 6.2: Criar ARCHITECTURE.md ✅
**Status**: COMPLETED  
**Prioridade**: Média  
**Estimativa**: 2h

**Descrição:**
Documentar arquitetura do projeto.

**Critérios de Aceite:**
- Visão geral da arquitetura hexagonal
- Diagrama de camadas
- Fluxo de requisição
- Decisões de design
- Padrões utilizados

**Arquivos:**
- `ARCHITECTURE.md`

---

### Task 6.3: Criar API Documentation ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 2h

**Descrição:**
Adicionar documentação OpenAPI/Swagger.

**Critérios de Aceite:**
- Dependência `quarkus-smallrye-openapi` adicionada
- Anotações OpenAPI nos endpoints
- Swagger UI acessível em `/q/swagger-ui`
- Exemplos de request/response

**Arquivos:**
- `build.gradle` (atualizar)
- `src/main/java/com/mrp/executor/adapters/web/JobResource.java` (atualizar)

---

## Fase 7: Melhorias Futuras

### Task 7.1: Adicionar Paginação ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 3h

**Descrição:**
Implementar paginação na listagem de jobs.

**Critérios de Aceite:**
- Query parameters: page, size
- Response com metadados de paginação
- Método `findAll(Pageable)` no repositório

---

### Task 7.2: Adicionar Filtros ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 3h

**Descrição:**
Implementar filtros na listagem de jobs.

**Critérios de Aceite:**
- Filtro por status
- Filtro por tipo
- Filtro por prioridade
- Combinação de filtros

---

### Task 7.3: Adicionar Auditoria ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 4h

**Descrição:**
Implementar auditoria de operações.

**Critérios de Aceite:**
- Eventos de domínio para operações críticas
- Log estruturado de auditoria
- Tabela de auditoria no banco

---

### Task 7.4: Adicionar Métricas ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 3h

**Descrição:**
Implementar métricas de negócio.

**Critérios de Aceite:**
- Contador de jobs criados
- Contador de jobs executados
- Gauge de jobs por status
- Histogram de tempo de execução

---

### Task 7.5: Adicionar Execução Assíncrona ⏳
**Status**: PENDING  
**Prioridade**: Baixa  
**Estimativa**: 8h

**Descrição:**
Implementar execução assíncrona com mensageria.

**Critérios de Aceite:**
- Integração com Kafka ou RabbitMQ
- Producer de eventos de job
- Consumer para processar jobs
- Retry automático

---

## Resumo de Prioridades

### Alta Prioridade (Crítico para MVP)
- ✅ Task 1.1: JobId
- ✅ Task 1.2: JobStatus
- ✅ Task 1.3: Job Entity
- ✅ Task 1.4: JobRepository Interface
- ✅ Task 2.1: CreateJobCommand
- ✅ Task 2.2: JobResponse
- ✅ Task 2.3: JobApplicationService
- ✅ Task 2.4: ErrorResponse
- ✅ Task 2.5: GlobalExceptionMapper
- ✅ Task 3.1: JobRepositoryPanache
- ✅ Task 3.2: JobResource
- ✅ Task 4.1: Migration Flyway
- ✅ Task 4.2: Application Properties
- ✅ Task 4.4: Gradle Configuration
- ✅ Task 5.3: Testes de Integração Resource
- ⏳ Task 5.1: Testes Unitários Domain
- ⏳ Task 5.2: Testes Unitários Application

### Média Prioridade (Importante mas não bloqueante)
- ⏳ Task 1.5: Exceções de Domínio
- ⏳ Task 3.3: Endpoint de Estatísticas
- ⏳ Task 4.3: Docker Compose
- ⏳ Task 5.4: Testes Repository
- ⏳ Task 6.1: Atualizar README

### Baixa Prioridade (Melhorias futuras)
- ⏳ Task 2.6: ExecuteJobCommand
- ⏳ Task 6.3: API Documentation
- ⏳ Task 7.1: Paginação
- ⏳ Task 7.2: Filtros
- ⏳ Task 7.3: Auditoria
- ⏳ Task 7.4: Métricas
- ⏳ Task 7.5: Execução Assíncrona

---

## Dependências entre Tasks

```
1.1 (JobId) → 1.3 (Job) → 1.4 (JobRepository)
1.2 (JobStatus) → 1.3 (Job)
1.3 (Job) → 2.1 (CreateJobCommand)
1.3 (Job) → 2.2 (JobResponse)
1.4 (JobRepository) → 2.3 (JobApplicationService)
2.1, 2.2 → 2.3 (JobApplicationService)
2.3 (JobApplicationService) → 3.2 (JobResource)
1.4 (JobRepository) → 3.1 (JobRepositoryPanache)
3.1 (JobRepositoryPanache) → 4.1 (Migration)
2.4 (ErrorResponse) → 2.5 (GlobalExceptionMapper)
```

---

## Checklist de Conclusão

Antes de considerar o projeto completo, verificar:

- [ ] Todas as tasks de alta prioridade concluídas
- [ ] Testes com cobertura > 70%
- [ ] Migrations Flyway aplicadas com sucesso
- [ ] Aplicação inicia sem erros
- [ ] Todos os endpoints funcionando
- [ ] Validações de entrada funcionando
- [ ] Tratamento de erros funcionando
- [ ] Health checks respondendo
- [ ] Docker Compose funcional
- [ ] README atualizado
- [ ] Arquitetura hexagonal respeitada
- [ ] Injeção por construtor em todas as classes
- [ ] Regras de negócio no domínio
- [ ] Nomenclatura padronizada
