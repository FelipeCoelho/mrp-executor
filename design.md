# Design da Arquitetura - MRP Executor

## Visão Geral

O MRP Executor é uma aplicação Quarkus que implementa arquitetura hexagonal (portas e adaptadores) para execução de jobs de planejamento de requisitos de materiais (MRP). A arquitetura garante separação clara de responsabilidades e independência do domínio em relação à infraestrutura.

## Princípios Arquiteturais

### 1. Arquitetura Hexagonal (Portas e Adaptadores)

A aplicação é organizada em três camadas com direção de dependência bem definida:

```
adapters → application → domain
```

- **Domain**: Núcleo de negócio isolado, sem dependências externas
- **Application**: Orquestração de casos de uso e coordenação
- **Adapters**: Implementações de infraestrutura (web, persistência, integrações)

### 2. Inversão de Dependência

O domínio define interfaces (portas) que são implementadas pelos adapters. Isso permite que o núcleo de negócio permaneça independente de frameworks e tecnologias específicas.

### 3. Separação de Responsabilidades

Cada camada tem responsabilidades bem definidas e não deve conter lógica que pertence a outra camada.

## Estrutura de Camadas

### Domain Layer (Camada de Domínio)

**Responsabilidades:**
- Modelar conceitos de negócio através de entidades e value objects
- Implementar regras de negócio dentro das próprias entidades
- Definir portas (interfaces) para comunicação com o mundo externo
- Gerenciar estados e transições de negócio
- Lançar exceções de domínio quando regras são violadas

**Componentes:**

1. **Entidades** (`Job`)
   - Contêm identidade única
   - Encapsulam comportamento e regras de negócio
   - Gerenciam seu próprio ciclo de vida e transições de estado
   - Validam invariantes no construtor e métodos

2. **Value Objects** (`JobId`)
   - Imutáveis e sem identidade própria
   - Representam conceitos do domínio
   - Implementados como `@Embeddable` quando persistidos

3. **Enums de Domínio** (`JobStatus`)
   - Representam estados válidos do domínio
   - Podem conter lógica de transição de estados

4. **Portas de Saída** (`JobRepository`)
   - Interfaces que definem contratos de comunicação
   - Implementadas pelos adapters
   - Permitem que o domínio permaneça agnóstico de infraestrutura

**Regras de Implementação:**
- Entidades validam suas próprias regras no construtor
- Métodos de negócio (ex: `execute()`, `markAsCompleted()`) ficam na entidade
- Não criar classes `*Validator` separadas para regras de domínio
- IDs tipados como `@Embeddable` para type safety

### Application Layer (Camada de Aplicação)

**Responsabilidades:**
- Orquestrar casos de uso coordenando domínio e portas
- Receber comandos de entrada e convertê-los para operações de domínio
- Gerenciar transações
- Converter entidades de domínio em DTOs de resposta
- Tratar exceções e convertê-las em respostas HTTP apropriadas

**Componentes:**

1. **Application Services** (`JobApplicationService`)
   - Anotados com `@ApplicationScoped`
   - Recebem dependências por construtor (final)
   - Orquestram fluxo entre domínio e repositórios
   - Gerenciam transações com `@Transactional`

2. **Commands** (`CreateJobCommand`)
   - Imutáveis (records ou `@Value` do Lombok)
   - Representam intenção de operação
   - Validados com Bean Validation (`@NotNull`, `@NotBlank`, etc.)

3. **Response DTOs** (`JobResponse`)
   - Imutáveis (records)
   - Representam dados para saída
   - Contêm método estático `from()` para conversão de entidade

4. **Exception Handlers** (`GlobalExceptionMapper`)
   - Implementam `ExceptionMapper<Exception>`
   - Convertem exceções em respostas HTTP padronizadas
   - Tratam validações e exceções de negócio

**Regras de Implementação:**
- Injeção de dependência exclusivamente por construtor
- Commands imutáveis com validação declarativa
- Sem lógica de negócio complexa (delegar para domínio)
- Conversão de entidade para DTO na camada de aplicação

### Adapters Layer (Camada de Adaptadores)

**Responsabilidades:**
- Implementar portas definidas pelo domínio
- Integrar com frameworks e tecnologias externas
- Validar entrada técnica (formato, parsing)
- Expor APIs REST
- Persistir dados

**Componentes:**

1. **Web Adapters** (`JobResource`)
   - Resources JAX-RS com `@Path`
   - Validam entrada com Bean Validation
   - Chamam application services
   - Montam respostas HTTP
   - Endpoints versionados (`/v1/jobs`)

2. **Repository Adapters** (`JobRepositoryPanache`)
   - Implementam portas de repositório do domínio
   - Delegam para JPA/Panache
   - Convertem entre entidades JPA e domínio quando necessário
   - Anotados com `@ApplicationScoped`

3. **Service Adapters** (futuro: integrações externas)
   - Implementam portas de integração do domínio
   - Usam `RestClient` para chamadas HTTP
   - Sufixo `*Adapter`
   - Apenas para integrações externas (não regras de negócio)

**Regras de Implementação:**
- Resources apenas validam e delegam
- Repositórios implementam interfaces do domínio
- Injeção por construtor com dependências final
- Sem lógica de negócio nos adapters

## Fluxo de Requisição

```
1. HTTP Request
   ↓
2. JobResource (adapter web)
   - Valida entrada (Bean Validation)
   - Extrai dados do request
   ↓
3. JobApplicationService (application)
   - Inicia transação
   - Converte command em operação de domínio
   ↓
4. Job (domain entity)
   - Executa regras de negócio
   - Valida invariantes
   - Muda estado
   ↓
5. JobRepository (domain port)
   ↓
6. JobRepositoryPanache (adapter repository)
   - Persiste no banco de dados
   ↓
7. JobResponse (application DTO)
   - Converte entidade para resposta
   ↓
8. HTTP Response
```

## Padrões de Design Utilizados

### 1. Dependency Injection (Injeção de Dependência)
- CDI do Jakarta EE
- Injeção exclusivamente por construtor
- Dependências declaradas como `final`

### 2. Repository Pattern
- Interface no domínio (`JobRepository`)
- Implementação no adapter (`JobRepositoryPanache`)
- Abstrai detalhes de persistência

### 3. Command Pattern
- Commands imutáveis representam intenções
- Validados declarativamente
- Desacoplam entrada HTTP do domínio

### 4. DTO Pattern
- Response objects para saída
- Conversão explícita de entidade para DTO
- Evita exposição de entidades de domínio

### 5. Exception Mapping
- `ExceptionMapper` centraliza tratamento de erros
- Converte exceções em respostas HTTP padronizadas
- `ErrorResponse` padroniza formato de erro

## Convenções de Nomenclatura

| Tipo | Sufixo/Prefixo | Exemplo | Localização |
|------|----------------|---------|-------------|
| Entidade | - | `Job` | `domain.job` |
| Value Object | `Id` | `JobId` | `domain.job` |
| Enum de Domínio | `Status`, `Type` | `JobStatus` | `domain.job` |
| Porta de Repositório | `Repository` | `JobRepository` | `domain.job` |
| Porta de Integração | `Port` | `NotificationPort` | `domain.*` |
| Command | `Command` | `CreateJobCommand` | `application.job` |
| Response DTO | `Response` | `JobResponse` | `application.job` |
| Application Service | `ApplicationService` | `JobApplicationService` | `application.job` |
| Repository Adapter | `RepositoryPanache` ou `RepositoryJpa` | `JobRepositoryPanache` | `adapters.repository` |
| Web Resource | `Resource` | `JobResource` | `adapters.web` |
| Service Adapter | `Adapter` | `NotificationAdapter` | `adapters.services` |

## Tecnologias e Frameworks

### Core
- **Java 17**: Linguagem base
- **Quarkus 3.8.1**: Framework principal
- **Gradle 8.6**: Build tool

### Web
- **JAX-RS (RESTEasy Reactive)**: REST endpoints
- **Jackson**: Serialização JSON
- **Bean Validation**: Validação declarativa

### Persistência
- **Hibernate ORM with Panache**: ORM simplificado
- **PostgreSQL**: Banco de dados
- **Flyway**: Migrations de banco

### Observabilidade
- **SmallRye Health**: Health checks

## Decisões de Design

### 1. IDs Tipados como Value Objects
**Decisão:** Usar `JobId` como `@Embeddable` ao invés de String/UUID direto.

**Razão:**
- Type safety em tempo de compilação
- Encapsula lógica de geração de ID
- Facilita mudanças futuras no formato de ID
- Torna o código mais expressivo

### 2. Records para Commands e Responses
**Decisão:** Usar Java records para DTOs imutáveis.

**Razão:**
- Imutabilidade por padrão
- Menos boilerplate
- Semântica clara de "dados puros"
- Compatível com Bean Validation

### 3. Regras de Negócio nas Entidades
**Decisão:** Métodos de negócio (`execute()`, `markAsCompleted()`) vivem na entidade `Job`.

**Razão:**
- Domínio rico ao invés de anêmico
- Encapsulamento de comportamento
- Facilita testes unitários
- Evita lógica espalhada em services

### 4. Injeção por Construtor
**Decisão:** Todas as dependências injetadas via construtor, nunca por campo.

**Razão:**
- Dependências explícitas e obrigatórias
- Facilita testes (não precisa de container CDI)
- Imutabilidade (campos final)
- Melhor para análise estática

### 5. Versionamento de API
**Decisão:** Endpoints versionados na URI (`/v1/jobs`).

**Razão:**
- Permite evolução da API sem quebrar clientes
- Clareza sobre versão em uso
- Facilita deprecação gradual

## Extensibilidade

### Adicionando Nova Entidade

1. Criar entidade no `domain.{contexto}`
2. Criar value object para ID
3. Criar porta de repositório
4. Criar commands e responses em `application.{contexto}`
5. Criar application service
6. Criar adapter de repositório em `adapters.repository`
7. Criar resource em `adapters.web`
8. Criar migration Flyway

### Adicionando Integração Externa

1. Criar porta no domínio (interface `*Port`)
2. Criar adapter em `adapters.services` (classe `*Adapter`)
3. Implementar usando `RestClient` do Quarkus
4. Injetar porta no application service

### Adicionando Validação de Negócio

1. Adicionar método de validação na própria entidade
2. Lançar exceção de domínio se regra violada
3. Tratar exceção no `GlobalExceptionMapper`

## Qualidade e Testes

### Estratégia de Testes

- **Testes Unitários**: Domínio e application services
- **Testes de Integração**: Resources com banco H2
- **Testes de Contrato**: Validação de API

### Cobertura Esperada

- Domain: 100% (regras críticas)
- Application: 80%+ (casos de uso)
- Adapters: 70%+ (integração)

## Segurança

### Validação em Camadas

1. **Adapter Web**: Validação técnica (formato, tipo)
2. **Application**: Validação de comando (Bean Validation)
3. **Domain**: Validação de regras de negócio

### Tratamento de Erros

- Exceções de validação → HTTP 400
- Exceções de negócio → HTTP 422
- Recurso não encontrado → HTTP 404
- Erros internos → HTTP 500

## Performance

### Otimizações

- Panache para queries simplificadas
- Transações gerenciadas por `@Transactional`
- Lazy loading configurado adequadamente
- Índices no banco para queries frequentes

## Observabilidade

### Health Checks

- `/q/health/live`: Liveness probe
- `/q/health/ready`: Readiness probe

### Métricas (futuro)

- Contadores de jobs executados
- Tempo de execução de jobs
- Taxa de sucesso/falha

## Evolução Futura

### Próximos Passos

1. Adicionar eventos de domínio para auditoria
2. Implementar mensageria para jobs assíncronos
3. Adicionar cache para consultas frequentes
4. Implementar retry pattern para falhas transientes
5. Adicionar métricas e tracing distribuído
