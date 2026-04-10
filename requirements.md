# Requisitos - MRP Executor

## Visão Geral do Produto

O MRP Executor é uma aplicação backend para gerenciamento e execução de jobs de planejamento de requisitos de materiais (Material Requirements Planning). A aplicação permite criar, listar, executar e monitorar jobs de MRP através de uma API REST.

## Objetivos do Sistema

1. Fornecer API REST para gerenciamento de jobs MRP
2. Garantir execução controlada e rastreável de jobs
3. Manter histórico de execuções e estados
4. Permitir priorização de jobs
5. Fornecer visibilidade sobre status e estatísticas

## Requisitos Funcionais

### RF01 - Criar Job
**Descrição:** O sistema deve permitir a criação de um novo job MRP.

**Entrada:**
- Nome do job (obrigatório, não vazio)
- Tipo do job (obrigatório, não vazio)
- Prioridade (obrigatório, valor numérico)

**Processamento:**
- Gerar ID único para o job
- Validar campos obrigatórios
- Validar regras de negócio (nome, tipo e prioridade válidos)
- Definir status inicial como PENDING
- Persistir job no banco de dados

**Saída:**
- Job criado com ID gerado
- Status HTTP 201 (Created)
- Location header com URI do recurso criado

**Regras de Negócio:**
- Nome não pode ser vazio ou nulo
- Tipo não pode ser vazio ou nulo
- Prioridade deve ser maior que zero
- Status inicial sempre PENDING

### RF02 - Listar Todos os Jobs
**Descrição:** O sistema deve permitir listar todos os jobs cadastrados.

**Entrada:** Nenhuma

**Processamento:**
- Buscar todos os jobs no banco de dados
- Converter entidades para DTOs de resposta

**Saída:**
- Lista de jobs com seus atributos
- Status HTTP 200 (OK)
- Lista vazia se não houver jobs

**Atributos Retornados:**
- ID do job
- Nome
- Tipo
- Prioridade
- Status atual
- Data de criação
- Data de última atualização

### RF03 - Buscar Job por ID
**Descrição:** O sistema deve permitir buscar um job específico pelo seu ID.

**Entrada:**
- ID do job (UUID)

**Processamento:**
- Buscar job no banco de dados pelo ID
- Converter entidade para DTO de resposta

**Saída:**
- Dados do job encontrado
- Status HTTP 200 (OK)
- Status HTTP 404 (Not Found) se job não existir

### RF04 - Executar Job
**Descrição:** O sistema deve permitir iniciar a execução de um job.

**Entrada:**
- ID do job a ser executado

**Processamento:**
- Buscar job pelo ID
- Verificar se job pode ser executado (status PENDING)
- Mudar status para RUNNING
- Registrar timestamp de início
- Persistir alterações

**Saída:**
- Status HTTP 204 (No Content) em caso de sucesso
- Status HTTP 404 (Not Found) se job não existir
- Status HTTP 422 (Unprocessable Entity) se job não puder ser executado

**Regras de Negócio:**
- Job só pode ser executado se estiver com status PENDING
- Ao executar, status muda para RUNNING
- Data de atualização deve ser registrada

### RF05 - Marcar Job como Concluído
**Descrição:** O sistema deve permitir marcar um job como concluído com sucesso.

**Entrada:**
- ID do job

**Processamento:**
- Buscar job pelo ID
- Verificar se job está em execução (status RUNNING)
- Mudar status para COMPLETED
- Registrar timestamp de conclusão
- Persistir alterações

**Saída:**
- Status HTTP 204 (No Content)

**Regras de Negócio:**
- Job só pode ser marcado como concluído se estiver RUNNING
- Status final: COMPLETED

### RF06 - Marcar Job como Falho
**Descrição:** O sistema deve permitir marcar um job como falho.

**Entrada:**
- ID do job
- Mensagem de erro (opcional)

**Processamento:**
- Buscar job pelo ID
- Verificar se job está em execução (status RUNNING)
- Mudar status para FAILED
- Registrar mensagem de erro
- Registrar timestamp de falha
- Persistir alterações

**Saída:**
- Status HTTP 204 (No Content)

**Regras de Negócio:**
- Job só pode ser marcado como falho se estiver RUNNING
- Status final: FAILED
- Mensagem de erro deve ser armazenada para auditoria

### RF07 - Remover Job
**Descrição:** O sistema deve permitir remover um job do sistema.

**Entrada:**
- ID do job

**Processamento:**
- Buscar job pelo ID
- Remover job do banco de dados

**Saída:**
- Status HTTP 204 (No Content) se removido com sucesso
- Status HTTP 404 (Not Found) se job não existir

**Regras de Negócio:**
- Jobs em qualquer status podem ser removidos
- Remoção é permanente (sem soft delete)

### RF08 - Obter Estatísticas de Jobs
**Descrição:** O sistema deve fornecer estatísticas agregadas sobre os jobs.

**Entrada:** Nenhuma

**Processamento:**
- Contar jobs por status
- Calcular totais

**Saída:**
- Total de jobs
- Quantidade por status (PENDING, RUNNING, COMPLETED, FAILED)
- Status HTTP 200 (OK)

## Requisitos Não Funcionais

### RNF01 - Performance
**Descrição:** O sistema deve responder requisições em tempo adequado.

**Critérios:**
- Listagem de jobs: < 500ms para até 1000 registros
- Criação de job: < 200ms
- Busca por ID: < 100ms
- Execução de job: < 150ms

### RNF02 - Disponibilidade
**Descrição:** O sistema deve estar disponível para uso.

**Critérios:**
- Uptime de 99% em ambiente de produção
- Health checks respondendo em < 50ms
- Graceful shutdown em caso de parada

### RNF03 - Escalabilidade
**Descrição:** O sistema deve suportar crescimento de carga.

**Critérios:**
- Suportar até 10.000 jobs cadastrados
- Suportar até 100 requisições simultâneas
- Pool de conexões configurável

### RNF04 - Manutenibilidade
**Descrição:** O código deve ser fácil de manter e evoluir.

**Critérios:**
- Arquitetura hexagonal bem definida
- Separação clara de responsabilidades
- Código autodocumentado
- Testes automatizados com cobertura > 70%

### RNF05 - Segurança
**Descrição:** O sistema deve validar entradas e tratar erros adequadamente.

**Critérios:**
- Validação de entrada em todas as camadas
- Tratamento centralizado de exceções
- Logs de auditoria para operações críticas
- Sem exposição de stack traces em produção

### RNF06 - Observabilidade
**Descrição:** O sistema deve fornecer visibilidade sobre seu estado.

**Critérios:**
- Health checks (liveness e readiness)
- Logs estruturados
- Métricas de negócio (jobs executados, taxa de sucesso)

### RNF07 - Portabilidade
**Descrição:** O sistema deve ser executável em diferentes ambientes.

**Critérios:**
- Containerização com Docker
- Configuração por variáveis de ambiente
- Suporte a múltiplos bancos de dados (PostgreSQL, H2 para testes)

### RNF08 - Conformidade Arquitetural
**Descrição:** O código deve seguir os padrões arquiteturais definidos.

**Critérios:**
- Arquitetura hexagonal respeitada
- Dependências fluindo na direção correta (adapters → application → domain)
- Regras de negócio no domínio
- Injeção de dependência por construtor
- Nomenclatura padronizada

## Modelo de Dados

### Entidade: Job

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| id | JobId (UUID) | Sim | Identificador único do job |
| name | String | Sim | Nome descritivo do job |
| type | String | Sim | Tipo/categoria do job |
| priority | Integer | Sim | Prioridade de execução (maior = mais prioritário) |
| status | JobStatus | Sim | Status atual (PENDING, RUNNING, COMPLETED, FAILED) |
| createdAt | LocalDateTime | Sim | Data/hora de criação |
| updatedAt | LocalDateTime | Sim | Data/hora da última atualização |

### Estados do Job (JobStatus)

```
PENDING → RUNNING → COMPLETED
                  → FAILED
```

**PENDING**: Job criado, aguardando execução
**RUNNING**: Job em execução
**COMPLETED**: Job concluído com sucesso
**FAILED**: Job falhou durante execução

## API REST

### Base URL
```
/v1/jobs
```

### Endpoints

#### POST /v1/jobs
Cria um novo job.

**Request Body:**
```json
{
  "name": "MRP Run Q1 2024",
  "type": "PLANNING",
  "priority": 1
}
```

**Response:** 201 Created
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "MRP Run Q1 2024",
  "type": "PLANNING",
  "priority": 1,
  "status": "PENDING",
  "createdAt": "2024-03-20T10:30:00",
  "updatedAt": "2024-03-20T10:30:00"
}
```

#### GET /v1/jobs
Lista todos os jobs.

**Response:** 200 OK
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "MRP Run Q1 2024",
    "type": "PLANNING",
    "priority": 1,
    "status": "PENDING",
    "createdAt": "2024-03-20T10:30:00",
    "updatedAt": "2024-03-20T10:30:00"
  }
]
```

#### GET /v1/jobs/{id}
Busca job por ID.

**Response:** 200 OK (mesmo formato do POST)

**Response:** 404 Not Found
```json
{
  "message": "Job not found",
  "status": 404
}
```

#### POST /v1/jobs/{id}/execute
Executa um job.

**Response:** 204 No Content

**Response:** 422 Unprocessable Entity
```json
{
  "message": "Job cannot be executed in current status",
  "status": 422
}
```

#### DELETE /v1/jobs/{id}
Remove um job.

**Response:** 204 No Content

#### GET /v1/jobs/stats
Retorna estatísticas dos jobs.

**Response:** 200 OK
```json
{
  "total": 100,
  "pending": 20,
  "running": 5,
  "completed": 70,
  "failed": 5
}
```

## Validações

### Validações de Entrada (Bean Validation)
- `name`: @NotNull, @NotBlank
- `type`: @NotNull, @NotBlank
- `priority`: @NotNull, @Min(1)

### Validações de Negócio (Domain)
- Nome não pode ser vazio após trim
- Tipo não pode ser vazio após trim
- Prioridade deve ser maior que zero
- Job só pode ser executado se status for PENDING
- Job só pode ser marcado como concluído/falho se status for RUNNING

## Tratamento de Erros

### Códigos HTTP

| Código | Situação |
|--------|----------|
| 200 | Operação de consulta bem-sucedida |
| 201 | Recurso criado com sucesso |
| 204 | Operação bem-sucedida sem conteúdo de retorno |
| 400 | Erro de validação de entrada (Bean Validation) |
| 404 | Recurso não encontrado |
| 422 | Erro de regra de negócio |
| 500 | Erro interno do servidor |

### Formato de Erro Padronizado

```json
{
  "message": "Descrição do erro",
  "status": 400,
  "errors": [
    "name: must not be blank",
    "priority: must be greater than 0"
  ]
}
```

## Persistência

### Banco de Dados
- **Desenvolvimento/Produção**: PostgreSQL 15+
- **Testes**: H2 in-memory

### Migrations
- Ferramenta: Flyway
- Localização: `src/main/resources/db/migration`
- Nomenclatura: `V{version}__{description}.sql`

### Tabela: jobs

```sql
CREATE TABLE jobs (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    priority INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_priority ON jobs(priority DESC);
```

## Configuração

### Propriedades da Aplicação

**application.properties** (comum)
```properties
quarkus.application.name=mrp-executor
quarkus.http.port=8080
```

**application-dev.properties** (desenvolvimento)
```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=mrp
quarkus.datasource.password=mrp123
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/mrpdb
quarkus.hibernate-orm.database.generation=none
quarkus.flyway.migrate-at-start=true
```

## Dependências Principais

- Quarkus 3.8.1
- Hibernate ORM with Panache
- RESTEasy Reactive Jackson
- SmallRye Health
- Hibernate Validator
- Flyway
- PostgreSQL JDBC Driver

## Casos de Uso Principais

### UC01 - Criar e Executar Job
1. Cliente cria job via POST /v1/jobs
2. Sistema valida entrada e cria job com status PENDING
3. Cliente executa job via POST /v1/jobs/{id}/execute
4. Sistema muda status para RUNNING
5. Processamento externo ocorre
6. Sistema marca job como COMPLETED ou FAILED

### UC02 - Monitorar Jobs
1. Cliente lista jobs via GET /v1/jobs
2. Cliente verifica estatísticas via GET /v1/jobs/stats
3. Cliente consulta job específico via GET /v1/jobs/{id}

### UC03 - Gerenciar Jobs
1. Cliente cria múltiplos jobs com diferentes prioridades
2. Cliente executa jobs conforme necessidade
3. Cliente remove jobs antigos via DELETE /v1/jobs/{id}

## Restrições e Premissas

### Restrições
- Java 17 ou superior obrigatório
- PostgreSQL 15+ para produção
- Quarkus 3.8.1 como framework base

### Premissas
- Jobs são executados por processo externo (não há execução automática)
- Não há autenticação/autorização nesta versão
- Não há paginação na listagem (será adicionada futuramente)
- Não há busca/filtros avançados nesta versão
- Execução de job é síncrona (não há fila assíncrona)

## Roadmap Futuro

### Versão 1.1
- Paginação na listagem de jobs
- Filtros por status, tipo e prioridade
- Ordenação customizável

### Versão 1.2
- Autenticação e autorização
- Auditoria completa de operações
- Soft delete de jobs

### Versão 2.0
- Execução assíncrona com fila de mensagens
- Retry automático para jobs falhados
- Agendamento de jobs (cron)
- Notificações de conclusão
