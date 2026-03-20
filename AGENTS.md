# AGENTS_2.md

## Objetivo
Este documento define, de forma mandatória, como agentes de IA devem implementar código em projetos Quarkus, preservando a mesma arquitetura em camadas deste projeto.

Regra principal: **toda implementação nova deve seguir esta estrutura e convenções, sem exceções, salvo instrução explícita do mantenedor**.

## Idioma obrigatório
- O agente de IA deve sempre pensar, se planejar e se comunicar em `pt-BR`.
- Respostas ao usuário, descrições técnicas, commits sugeridos, perguntas de esclarecimento e documentação produzida pelo agente devem ser redigidos em `pt-BR`, salvo instrução explícita em contrário do mantenedor.

## Arquitetura base (padrão a replicar)
Arquitetura em camadas com portas e adaptadores (hexagonal):

1. `domain`: regras de negócio, entidades, value objects, eventos e portas.
2. `application`: orquestração de casos de uso, comandos/DTOs, configuração e tratamento de exceções HTTP.
3. `adapters`: bordas do sistema (web, persistência, mensageria, integrações externas).

Direção de dependência obrigatória:

- `adapters -> application -> domain`
- `domain` **não** depende de `application` nem de `adapters`.
- Implementações de infraestrutura ficam em `adapters` e implementam interfaces (ports) definidas em `domain`.

## Estrutura de pacotes a replicar
Base package sugerido:

`com.example.project`

Subpacotes:

- `adapters.web`: resources REST (JAX-RS).
- `adapters.repository`: implementação JPA/Panache + contracts de persistência.
- `adapters.message`: consumers/producers de eventos.
- `adapters.services`: integrações HTTP com serviços externos.
- `application.transaction`, `application.terminal`, `application.event`: serviços de aplicação e comandos.
- `application.config`: producers/configurações técnicas.
- `application.exception`: padronização de erro HTTP.
- `domain.transaction`, `domain.terminal`, `domain.event`: núcleo de negócio.
- `domain.validations`: validações e constraints de domínio.
- `domain.exception`: exceções de negócio.

## Regras mandatórias por camada

### Domain
- Entidades e value objects modelam comportamento, não apenas dados.
- Toda regra de negócio de domínio deve ficar nas próprias entidades, agregados ou value objects do domínio.
- Não criar classes `*Validator` no domínio para centralizar regra de negócio; validações de negócio devem ser métodos da própria classe de domínio.
- Validators externos devem ser usados apenas para validações técnicas/de borda (ex.: formato de request, Bean Validation, parsing), nunca para substituir comportamento do domínio.
- IDs tipados (`TransactionId`, `StoreId` etc.) como `@Embeddable` quando persistidos.
- Estados e transições de negócio ficam na entidade/agregado.
- Eventos de domínio publicados pelo próprio domínio (via porta de publicação de eventos).
- Portas de saída (ex.: `TransactionRepository`, `CustomerPort`) devem ser interfaces no domínio.
- Validações de regra devem lançar exceções de domínio (`BusinessLogicException` + `Constraint`).

### Application
- Serviços de aplicação com CDI (`@ApplicationScoped`) orquestram fluxo entre domínio e portas.
- Comandos de entrada imutáveis com Lombok (`@Value`, `@AllArgsConstructor`, `@NoArgsConstructor(force = true, access = PRIVATE)`) ou `record` quando adotado no projeto.
- Sem regra de negócio complexa em resources/adapters.
- Conversão para resposta HTTP, paginação e formatação ficam na camada de aplicação/adapters.

### Adapters
- `web`: apenas valida request, chama application service e monta resposta HTTP.
- `repository`: classe `*Jpa`/`*Panache` implementa porta do domínio e delega para tecnologia de persistência.
- `services`: **somente integrações externas** (chamadas REST/HTTP para outros sistemas), como consulta de CPF, cadastro em serviço terceiro, busca de dados mestres etc.
- `services`: adapters devem implementar portas do domínio e delegar chamadas para clients HTTP (`RestClient`), nunca conter regra de negócio de aplicação.
- `message`: consumidores publicam/consomem eventos e registram processamento quando necessário.

## Convenções de código para Quarkus
- Quarkus + CDI (`jakarta.enterprise.context.ApplicationScoped`) com **injeção de dependência obrigatoriamente por construtor**.
- **Não usar `@Inject` em campo ou setter**; dependências devem ser `final` e recebidas no construtor público da classe.
- REST com JAX-RS (`@Path`, `@POST`, `@GET`, `@Consumes`, `@Produces`).
- Validação com Bean Validation (`jakarta.validation`).
- Tratamento de erro via `ExceptionMapper` em `application.exception`.
- Forte uso de Lombok para DTOs/eventos/VOs quando já adotado no projeto.
- Nomes explícitos por intenção:
  - `*Command` para entrada de caso de uso.
  - `*Port` para contrato de integração.
  - `*Adapter` para implementação de integração.
  - `*Repository` (porta) e `*RepositoryJpa`/`*RepositoryPanache` (adapter).
  - classes em `adapters.services` devem usar sufixo `*Adapter` e representar integração externa via HTTP.
  - `*ApplicationService` para caso de uso.
- Endpoints versionados por URI (`/v1`, `/v2`).
- Mensagens de validação internacionalizadas em arquivos `messages_*.properties`.

## Fluxo padrão para nova feature
1. Criar/ajustar modelo no `domain` (entidade, VO, enum, evento, porta).
2. Criar `*Command`(s) e caso de uso em `application`.
3. Criar adapters necessários (`web`, `repository`, `services`, `message`).
4. Criar/ajustar migration Flyway em `src/main/resources/db/migration`.
5. Criar testes unitários nas camadas correspondentes em `src/test/java`.

## Exemplos simples (template Quarkus)

### 1) Porta de domínio
```java
package com.example.project.domain.order;

import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId id);
}
```

### 2) Entidade de domínio
```java
package com.example.project.domain.order;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

@Entity
public class Order {

    @EmbeddedId
    private OrderId id;
    private String description;

    protected Order() {
    }

    public Order(OrderId id, String description) {
        this.id = id;
        this.description = description;
    }

    public OrderId id() {
        return id;
    }

    public String description() {
        return description;
    }
}
```

### 3) Command de aplicação
```java
package com.example.project.application.order;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

@Value
@AllArgsConstructor
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class CreateOrderCommand {
    @NotNull String orderId;
    @NotNull String description;
}
```

### 4) Application Service
```java
package com.example.project.application.order;

import com.example.project.domain.order.Order;
import com.example.project.domain.order.OrderId;
import com.example.project.domain.order.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OrderApplicationService {

    private final OrderRepository repository;

    public OrderApplicationService(OrderRepository repository) {
        this.repository = repository;
    }

    public void create(CreateOrderCommand command) {
        var order = new Order(new OrderId(command.getOrderId()), command.getDescription());
        repository.save(order);
    }
}
```

### 5) Adapter de persistência
```java
package com.example.project.adapters.repository;

import com.example.project.domain.order.Order;
import com.example.project.domain.order.OrderId;
import com.example.project.domain.order.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@ApplicationScoped
public class OrderRepositoryJpa implements OrderRepository {

    private final EntityManager entityManager;

    public OrderRepositoryJpa(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void save(Order order) {
        entityManager.persist(order);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(entityManager.find(Order.class, id));
    }
}
```

### 6) Adapter web (Resource JAX-RS)
```java
package com.example.project.adapters.web;

import com.example.project.application.order.CreateOrderCommand;
import com.example.project.application.order.OrderApplicationService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/v1/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    private final OrderApplicationService service;

    public OrderResource(OrderApplicationService service) {
        this.service = service;
    }

    @POST
    public Response create(@Valid CreateOrderCommand command) {
        service.create(command);
        return Response.noContent().build();
    }
}
```

## Checklist obrigatório para agentes
Antes de finalizar qualquer implementação, o agente deve confirmar:

- A feature respeita a separação `domain/application/adapters`.
- As regras de negócio de domínio estão implementadas nas classes de domínio, e não em classes `*Validator` externas.
- Todas as injeções de dependência foram feitas por construtor (sem `@Inject` em campo/setter).
- Não há regra de negócio relevante em resource/controller.
- Toda integração externa está atrás de uma porta do domínio.
- Exceções de negócio e validações seguem o padrão de constraints.
- Existe teste unitário para o caso de uso principal.
- Se houve persistência nova/alterada, migration Flyway foi criada.

## Política de decisão automática do agente
Na ausência de instrução explícita do mantenedor, o agente deve:

1. Escolher sempre a solução que preserve esta arquitetura.
2. Criar novos componentes no pacote correto, mantendo nomenclatura padrão.
3. Evitar atalhos que quebrem separação de camadas.
4. Priorizar legibilidade e consistência com o código já existente.

Se houver conflito entre pedido e arquitetura, implementar a opção mais próxima possível do pedido **sem violar princípios estruturais centrais**, e documentar a decisão no resultado.
