# MRP EXECUTOR - ESPECIFICAÇÃO DE REQUISITOS CONSOLIDADA

## 1. CONTEXTO DO PROJETO

**Projeto:** Simulador de Compras (MRP) - Marca Oncoprod  
**Código:** SIAP-2023-0016  
**Patrocinador:** Sergio Chibante  
**Líder:** Juliana Logli

**Objetivo:** Automatizar o planejamento de necessidades de materiais (medicamentos) com base em parâmetros operacionais, logísticos e regulatórios. Hoje o processo é feito manualmente via planilhas Excel, com dados extraídos de diversos sistemas.

---

## 2. ARQUITETURA GERAL

A solução é composta por **7 componentes** independentes (conforme diagrama de arquitetura):

| Componente | Tecnologia | Responsabilidade |
|---|---|---|
| **Frontend** | React.js + Next.js 14 + TypeScript + Material UI | Portal web customizado |
| **BFF** | Node.js + Express.js + TypeScript | Proxy/transformação de chamadas, validação JWT |
| **Core** | Java 21 + Quarkus | Contratos, premissas, pedidos, relatórios, alta med., user config |
| **Dados Mestres** | Java 21 + Quarkus | Produto, CD (dados de materiais e CDs) |
| **MRP Executor** | Java 21 + Quarkus | **Cálculo do MRP** (foco deste documento) |
| **Agendador** | Java 21 + Quarkus | Orquestração de frequência de execução |
| **Integrador de Dados** | Java 21 + Quarkus | Integrações SAP/TOTVS/KRAFT via Private Link |

**Stack Backend:** Java 21, Quarkus, Hibernate + Panache, PostgreSQL, Redis  
**Infra:** Azure (AKS), Docker, Azure DevOps, Azure Key Vault  
**Autenticação:** Keycloak (OIDC + RBAC)  
**Monitoramento:** Datadog (APM, logs, tracing OpenTelemetry)

---

## 3. AMBIENTE LOCAL - DOCKER COMPOSE

### 3.1 Estrutura de Serviços

O projeto utiliza Docker Compose para orquestração local de todos os serviços necessários:

```
simulador-tools (docker-compose.yml)
├── Zookeeper        (porta 2181)
├── Kafka            (porta 9092 / 29092)
├── Kafka UI         (porta 9000)
├── Keycloak         (porta 7001)
├── Redis            (porta 6380)
└── PostgreSQL       (porta 5433)
```

### 3.2 Como Iniciar o Ambiente

#### Pré-requisitos
- Docker Desktop instalado e rodando
- Docker Compose v2.x ou superior
- Mínimo 4GB de memória disponível

#### Comando para Iniciar
```bash
# No diretório com docker-compose.yml
docker-compose up -d

# Verificar status
docker-compose ps

# Ver logs de um serviço específico
docker-compose logs -f postgres
docker-compose logs -f kafka
```

#### Comando para Parar
```bash
docker-compose down

# Com limpeza de volumes (cuidado!)
docker-compose down -v
```

---

## 4. CONFIGURAÇÕES DE CONEXÃO

### 4.1 Banco de Dados (PostgreSQL)

| Parâmetro | Valor |
|---|---|
| **Host** | `localhost` (local) ou `postgres` (dentro de container) |
| **Porta** | `5433` |
| **Database** | `simulador` |
| **Usuário** | `simulador` |
| **Senha** | `simulador` |
| **Driver** | `org.postgresql.Driver` |

#### Connection String (Local)
```
jdbc:postgresql://localhost:5433/simulador
```

#### Connection String (Container)
```
jdbc:postgresql://postgres:5432/simulador
```

#### Exemplo em application.properties (Quarkus)
```properties
quarkus.datasource.jdbc.url=jdbc:postgresql://postgres:5432/simulador
quarkus.datasource.username=simulador
quarkus.datasource.password=simulador
quarkus.datasource.jdbc.driver=org.postgresql.Driver

# Pool de Conexões
quarkus.datasource.jdbc.max-size=20
quarkus.datasource.jdbc.min-size=5

# Validação de Conexão
quarkus.datasource.jdbc.validation-query=SELECT 1
quarkus.datasource.jdbc.validation-interval=30000
```

#### Teste de Conexão (psql)
```bash
# Do host local
psql -h localhost -p 5433 -U simulador -d simulador -c "SELECT 1"

# Dentro do container
docker exec -it postgres psql -U simulador -d simulador -c "SELECT 1"
```

---

### 4.2 Cache (Redis)

| Parâmetro | Valor |
|---|---|
| **Host** | `localhost` (local) ou `redis` (dentro de container) |
| **Porta** | `6380` |
| **Database** | `0` (padrão) |
| **Password** | Não requer (configuração padrão) |

#### Connection String (Local)
```
redis://localhost:6380
```

#### Connection String (Container)
```
redis://redis:6379
```

#### Exemplo em application.properties (Quarkus)
```properties
# Redis Client
quarkus.redis.hosts=redis:6379

# TTL padrão para cache de dados mestres (em segundos)
quarkus.redis.ttl=3600

# Persistência (opcional)
quarkus.redis.persistence=false
```

#### Exemplo em application.yaml
```yaml
quarkus:
  redis:
    hosts: "redis:6379"
    timeout: "30s"
    max-pool-size: 10
  cache:
    type: redis
```

#### Teste de Conexão (redis-cli)
```bash
# Do host local (via container)
docker exec -it redis redis-cli -p 6379 ping

# Resultado esperado: PONG
```

---

### 4.3 Message Broker (Kafka)

| Parâmetro | Valor |
|---|---|
| **Bootstrap Servers** | `kafka:29092` (container) ou `localhost:9092` (local) |
| **Zookeeper** | `zookeeper:2181` (container) ou `localhost:2181` (local) |
| **Partições Padrão** | 1 (pode aumentar conforme necessário) |
| **Replication Factor** | 1 (desenvolvimento) |

#### Connection String (Container)
```
kafka:29092
```

#### Connection String (Local)
```
localhost:9092
```

#### Exemplo em application.properties (Quarkus)
```properties
# Kafka Producer
kafka.bootstrap.servers=kafka:29092
kafka.acks=all
kafka.retries=3
kafka.batch.size=16384
kafka.linger.ms=10

# Kafka Consumer
mp.messaging.incoming.eventos.connector=smallrye-kafka
mp.messaging.incoming.eventos.topic=mrp-eventos
mp.messaging.incoming.eventos.bootstrap.servers=kafka:29092
mp.messaging.incoming.eventos.group.id=mrp-executor-group
mp.messaging.incoming.eventos.auto.offset.reset=earliest
```

#### Tópicos Esperados (auto-created)
- `mrp-execucao` - Eventos de execução do MRP
- `mrp-resultados` - Resultados processados
- `mrp-erros` - Erros durante execução

#### Monitorar Kafka (UI)
```
http://localhost:9000
```

---

### 4.4 Autenticação (Keycloak)

| Parâmetro | Valor |
|---|---|
| **Host** | `localhost:7001` (local) ou `keycloak:8180` (container) |
| **Realm** | `simulador` (criar manualmente) |
| **Admin Username** | `admin` |
| **Admin Password** | `admin` |
| **Client ID** | `mrp-executor` |
| **Client Secret** | (gerar no console) |

#### Console Administrativo
```
http://localhost:7001
Usuário: admin
Senha: admin
```

#### Exemplo em application.properties (Quarkus + OIDC)
```properties
# OpenID Connect
quarkus.oidc.auth-server-url=http://keycloak:8180/realms/simulador
quarkus.oidc.client-id=mrp-executor
quarkus.oidc.credentials.secret=${KEYCLOAK_SECRET}
quarkus.oidc.token.audience=account
```

---

## 5. RESPONSABILIDADES DO MRP EXECUTOR

O MRP Executor é o microsserviço responsável por:

1. **Receber requisição** do Agendador (com parâmetros de frequência)
2. **Consultar base de dados** (todos os dados integrados necessários)
3. **Executar os cálculos** do MRP (definidos na seção 6)
4. **Salvar os resultados** na base de dados
5. **Expor endpoint REST** paginado para consulta dos resultados

**Volume esperado:** ~15.000 registros por ciclo de processamento

---

## 6. PARÂMETROS DE ENTRADA (via Agendador)

Conforme a tela "Frequência Execução do MRP" (seção 3.2.5.6 do escopo):

| Campo | Tipo | Descrição |
|---|---|---|
| `centrosDistribuicao` | Lista de códigos | CDs habilitados para MRP (ex: DF22, ES21, ES22) |
| `categoriaMaterialOncoprod` | String | Categoria de materiais Oncoprod |
| `periodicidade` | Enum | Único, Diário, Semanal, Quinzenal, Mensal |
| `dataInicialExecucao` | Date | Data início da execução (ex: 20/03/2026) |
| `dataFinalExecucao` | Date (nullable) | Data fim (em branco = execução contínua) |
| `suspenderSabados` | Boolean | Suspender execução aos Sábados |
| `suspenderDomingos` | Boolean | Suspender execução aos Domingos |
| `suspenderFeriados` | Boolean | Suspender execução em Feriados Nacionais |

### Endpoint de Entrada (sugestão)

```json
POST /v1/mrp/executar
{
  "centrosDistribuicao": ["DF22", "ES21", "ES22"],
  "categoriaMaterialOncoprod": "ONCOLOGICOS",
  "dataExecucao": "2026-03-20"
}
```

---

## 7. DADOS DE ENTRADA PARA O CÁLCULO

O MRP Executor precisa consultar os seguintes conjuntos de dados (integrados pelo Integrador de Dados):

### 7.1 Dados de Materiais (3.2.1) — 53 campos

Código Material SAP, Código Legado, Descrição, Tipo de Compra, CD Compra, Fornecedor, Subsortimento, Bandeira GMR, UF/Região Fornecedor, NCM, Isenções (compra/venda), Origem, PIS/Cofins, Status, Geladeira, Transporte Refrigerado, Psico (controlado/não), Categoria Anvisa, Categoria Material, Tipo Material, Categoria Oncoprod, Antibiótico, Exclusivo Hospitalar, EAN, Curva, Substância Ativa, Venda Futura, Forma Farmacêutica, Concentração, Qtd Embalagem, Comprador(a), Gestor, Gerente, Peso Nível de Serviço, Rota, Regras de Compras (Intercompany/Cross Automático/Direto), Preço Fábrica (ZPB0), Repasse (ZRIC), Descontos ZRA1/ZRA2/ZRA3, Preço Máximo Consumidor (YPMC).

### 7.2 Dados do CD (3.2.2) — 4 campos

Código CD SAP, Descrição CD, CNPJ, Código CD Totvs.

### 7.3 Dados de Estoque do Material (3.2.3) — 22 campos

Código Material, CD, Depósito (exceto 015), Qtd Estoque Livre (depósitos 001+009 - Venda Futura), Qtd Controle Qualidade, Lote, Data Vencimento Lote, Saldo Pulmão (depósito 016), Saldo Pulmão CQ, Saldo Venda Futura (ZTBLSD0803_ESTOQ), Saldo Consignação, Saldo Trânsito (ZMMT0039A), Saldo Pendência Entrega (ZMMT0047), Saldo Transferência (ZMMT0039A), Qtd Menor Validade, Data Menor Validade, Qtd Estoque Segurança Premissa, Qtd Máxima Estoque Premissa, Dias Estoque Premissa, Saldo Estoque Público (depósito 201), Lead Time Externo, Lead Time Interno.

### 7.4 Dados de Consumo do Material (3.2.4) — 17 campos

Código Material, CD, Demanda ajustada últimos 5/4/3/2/1 meses, Forecast, Demanda mês atual, Pedidos em Reserva Público (ZTBLSD0000 + KNA1 ZPJ4), Pedidos em Reserva Privado (ZPF1/ZPJ1/ZPJ2), Demanda Consignado últimos 5/4/3/2/1 meses e mês atual (NFs tipo VC, CFOP 5114/6114, válidas ZFUNC=1).

### 7.5 Dados de Premissas (3.2.5.1)

Nível acatado (Material/CD → Material → CD → Fornecedor/CD → Fornecedor → Bandeira GMR/CD → Bandeira GMR → Curva), Qtd Estoque Segurança, Qtd Máxima Estoque, Dias de Estoque, Considerar Consignado (Sim/Não).

### 7.6 Dados de Contratos Vigentes (3.2.5.4)

Início/Fim Vigência, Cliente, Material, Quantidade a Consumir por Ano/Mês.

### 7.7 Dados de CDs (3.2.5.2)

Tipo Pedido (Compra/Transferência), CD Pulmão ou Abastecido via CD Pulmão, CDs consumidores, CDs para somar estoque.

---

## 8. CÁLCULOS DO MRP EXECUTOR

### 8.1 Cálculos de Preço (3.2.6.20)

| ID | Cálculo | Fórmula |
|---|---|---|
| 8.1.1 | **Preço Fábrica sem Repasse** | `PrecoFabrica - (PrecoFabrica * (Repasse / 100))` |
| 8.1.2 | **Preço Líquido** | `PrecoFabSemRepasse - (PrecoFabSemRepasse * ((ZRA1 * ZPB0) + (ZRA2 * ZPB0)) / 100)` |

### 8.2 Cálculos de Estoque (3.2.6.21)

| ID | Cálculo | Fórmula |
|---|---|---|
| 8.2.1 | **Preço Fábrica sem Repasse** | Mesmo 8.1.1 |
| 8.2.2 | **Preço Líquido** | Mesmo 8.1.2 |
| 8.2.3 | **Qtd a repor s/ Consignado** | `(Forecast * (DiasEstoquePremissa + 30) / 30) - SaldoConsignacao`. Se resultado > QtdMaxEstoquePremissa → zerar |
| 8.2.4 | **Qtd a repor c/ Consignado** | `(Forecast * (DiasEstoquePremissa + 30) / 30) + SaldoConsignacao`. Se resultado > QtdMaxEstoquePremissa → zerar |
| 8.2.5 | **Estoque Total Livre** | `QtdEstoqueLivre + QtdControleQualidade + SaldoConsignacao` |
| 8.2.6 | **Estoque Total** | `QtdEstoqueLivre + QtdCQ + SaldoPulmao + SaldoPulmaoCQ + SaldoConsignacao + SaldoTransito + SaldoPendenciaEntrega + SaldoTransferencia` |
| 8.2.7 | **R$ Estoque Total** | `EstoqueTotal * PrecoLiquido` |
| 8.2.8 | **Saldo Bloqueado** | `ZBRTB_PREA_005.FATOR * ConsumoVendaMediaDiaria` (se regra vigente, senão 0) |
| 8.2.9 | **Dias Estoque Livre** | `(QtdEstoqueLivre + QtdCQ) / (Forecast / 30)` |
| 8.2.10 | **Dias Estoque c/ Consignação** | `EstoqueTotal / (Forecast / 30)` |
| 8.2.11 | **Dias Estoque Simulado** | `(QtdEstoqueLivre + QtdCQ + SaldoPendEntrega + SaldoTransferencia + SaldoPulmao + SaldoPulmaoCQ) / (Forecast / 30)` |
| 8.2.12 | **Estoque Projetado s/ Consignado** | `EstoqueTotal + SaldoPendEntrega + SaldoTransferencia + QtdReporSemConsignado - SaldoFaltaVender`. Min = 0 |
| 8.2.13 | **Dias Estoque Projetado s/ Consignado** | `EstoqueProjetadoSemConsignado / (Forecast / 30)`. Min = 0 |
| 8.2.14 | **Estoque Projetado c/ Consignado** | `EstoqueTotal + SaldoPendEntrega + SaldoTransferencia + QtdReporComConsignado - SaldoFaltaVender`. Min = 0 |
| 8.2.15 | **Dias Estoque Projetado c/ Consignado** | `EstoqueProjetadoComConsignado / (Forecast / 30)`. Min = 0 |
| 8.2.16 | **Qual Premissa Acatou** | Busca hierárquica: 1º Material/CD → 2º Material → 3º CD → 4º Fornecedor/CD → 5º Fornecedor → 6º Bandeira GMR/CD → 7º Bandeira GMR → 8º Curva |
| 8.2.17 | **Status Estoque Segurança Atual** | Se `EstoqueTotalLivre < EstoqueSegurancaPremissa` → "Abaixo da Quantidade do Estoque de Segurança da Premissa" |
| 8.2.18 | **Status Estoque Segurança Projetada** | Se `EstoqueProjetadoSemConsignado < EstoqueSegurancaPremissa` → sinalizar |
| 8.2.19 | **Qtd Máxima Estoque Atual** | Se `EstoqueTotalLivre > QtdMaxEstoque` → "Acima da Quantidade do Estoque Máximo da Premissa" |
| 8.2.20 | **Qtd Máxima Estoque Projetada** | Se `EstoqueProjetadoSemConsignado > QtdMaxEstoque` → sinalizar |
| 8.2.21 | **Risco Falta Estoque 30 dias** | Se `DiasEstoqueComConsignacao < 30` → "Alto", senão "Baixo" |
| 8.2.22 | **Risco Falta Estoque 60 dias** | Se `DiasEstoqueComConsignacao < 60` → "Alto", senão "Baixo" |
| 8.2.23 | **Lead-Time Total** | `LeadTimeExterno + LeadTimeInterno` |

### 8.3 Cálculos de Consumo (3.2.6.22)

| ID | Cálculo | Fórmula |
|---|---|---|
| 8.3.1 | **Preço Fábrica sem Repasse** | Mesmo 8.1.1 |
| 8.3.2 | **Consumo Médio Diário** | `DemandaMesAtual / 30` |
| 8.3.3 | **Venda Média Consignação** | `(DemandaConsignado3m + DemandaConsignado2m + DemandaConsignado1m) / 3` |
| 8.3.4 | **Qtd Falta Vender** | `Forecast - DemandaMesAtual`. Min = 0 |
| 8.3.5 | **Venda Real Projetada** | `DemandaMesAtual / DiasUteisDoMes * DiasUteisFaltantes` |
| 8.3.6 | **Variação Forecast/Venda Real** | `(DemandaMesAtual / Forecast) * 100`. Arredondar 2 casas |
| 8.3.7 | **Valor Total Líquido** | `Proposta * PrecoLiquido` |

### 8.4 Campo Proposta (3.2.6.23)

| Condição da Premissa (Considerar Consignado) | Valor Inicial do campo "Proposta" |
|---|---|
| **Sim** | Qtd a repor c/ Consignado (8.2.4) |
| **Não** | Qtd a repor s/ Consignado (8.2.3) |

### 8.5 Distribuição por CD (3.2.6.24)

Ao calcular a quantidade total a repor por material, o MRP Executor deve gravar em memória a **porcentagem que cada CD representa** do total. Quando o usuário altera a proposta na visão por Material, o sistema redistribui proporcionalmente para cada CD.

---

## 9. ENDPOINT DE SAÍDA (Resultados do MRP)

```json
GET /v1/mrp/resultados?dataMrp=2026-03-20&pagina=1&tamanhoPagina=100

Resposta:
{
"dados": [
{
"material": { /* todos os 53 campos de 7.1 */ },
"cd": { /* 4 campos de 7.2 */ },
"estoque": { /* 22 campos de 7.3 */ },
"consumo": { /* 17 campos de 7.4 */ },
"premissa": { /* campos de 7.5 */ },
"contrato": { /* campos de 7.6 se vigente */ },
"calculosPreco": { /* 8.1.1, 8.1.2 */ },
"calculosEstoque": { /* 8.2.1 a 8.2.23 */ },
"calculosConsumo": { /* 8.3.1 a 8.3.7 */ },
"proposta": 150,
"premissaAcatada": "MATERIAL_CD",
"porcentagemCd": 0.35
}
],
"paginacao": {
"paginaAtual": 1,
"totalPaginas": 150,
"totalRegistros": 15000,
"registrosPorPagina": 100
}
}
```

---

## 10. REGRAS ESPECIAIS DO CD PULMÃO

Quando um CD é classificado como **CD Pulmão**:
- Considerar apenas saldo do **depósito 016** para Estoque Livre e CQ
- Somar demanda dos CDs consumidores selecionados
- Somar estoque dos CDs selecionados

Quando um CD é **Abastecido via CD Pulmão**:
- Somar saldos dos CDs Pulmão selecionados em: Estoque Livre, CQ, Pendência Entrega, Trânsito

---

## 11. PROGRAMA DE LIMPEZA DE DADOS (3.2.6.25)

Job em background com parâmetros:
- **Data Referência Inicial:** data base para considerar dados
- **Quantidade de Meses a Manter:** calcula data de corte = `hoje - (meses * 30)`
- **Regra:** deletar todos os registros do MRP anteriores à data de corte
- **Validações:** meses > 0, data de corte não pode ser futura

---

## 12. CONSIDERAÇÕES DE PERFORMANCE

| Aspecto | Solução |
|---|---|
| Consulta BD | Índices nos campos de filtro; SELECT apenas campos necessários |
| Cálculos | Processamento em lote; evitar loops aninhados |
| Persistência | Bulk insert ao invés de inserts individuais |
| Paginação | Cursor-based (recomendado) ou offset-based |
| Timeout | Limite de ~60s para 15k registros |
| Cache | Redis para dados mestres e premissas (baixa volatilidade) |

---

## 13. RASTREABILIDADE

O MRP Executor deve gravar para cada execução:
- Data/hora da execução
- Parâmetros utilizados
- Quantidade sugerida original pelo MRP
- Se alterada: novo valor, usuário, data/hora, **motivo** (obrigatório)
- Número da Requisição de Compra/Transferência retornada do SAP

---

## 14. ARQUITETURA DE CÓDIGO (AGENTS.md)

O MRP Executor segue arquitetura **hexagonal** (portas e adaptadores):

```
domain/          → Entidades, VOs, portas, regras de negócio
application/     → Casos de uso, commands, config, exception handlers
adapters/
  ├── web/       → Resources JAX-RS (endpoints REST)
  ├── repository/→ JPA/Panache (implementa portas do domínio)
  ├── services/  → Integrações HTTP externas (SAP, etc.)
  └── message/   → Consumidores/produtores de eventos
```

**Regras obrigatórias:**
- Injeção de dependência por construtor (sem `@Inject` em campo)
- Regras de negócio no domínio (entidades/VOs), nunca em validators externos
- Portas como interfaces no domínio
- Adapters implementam as portas
- Flyway para migrations
- **PREFERÊNCIA: Usar anotações (@Getter, @AllArgsConstructor) ao invés de getters/setters manuais**

### 14.1 Padrão de Classes: Anotações vs Getters/Setters (PREFERIDO)

**PREFERÊNCIA: Usar anotações + Construtor ao invés de Getters/Setters**

O projeto segue uma arquitetura **limpa e idiomática** para Java/Quarkus. Quando criar classes de domínio, DTOs e entidades:

#### ✅ PADRÃO RECOMENDADO (com Lombok + Construtor)

```java
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import io.quarkus.hibernate.orm.panache.PanacheEntity;

@AllArgsConstructor
@Getter
@ToString
public class Material extends PanacheEntity {
    
    private String codigoSap;
    private String descricao;
    private String categoriaOncoprod;
    private BigDecimal precoFabrica;
    
    // O Lombok gera automaticamente:
    // - Construtor com todos os parâmetros (via @AllArgsConstructor)
    // - Getters para cada campo (via @Getter)
    // - toString() (via @ToString)
}
```

**O que cada anotação faz:**

| Anotação | Função | Benefício |
|---|---|---|
| `@AllArgsConstructor` | Gera construtor com todos os atributos como parâmetros | Imutabilidade por padrão; força injeção explícita de dependências |
| `@Getter` | Cria métodos getter para cada atributo privado | Evita boilerplate repetitivo; menos código a manter |
| `@ToString` | Gera automático o método `toString()` | Facilita logs e debug; melhor rastreabilidade |
| `@Slf4j` | (opcional) Injeta logger automático | Padroniza logging sem duplicação de código |

#### ❌ EVITAR (Getters/Setters manuais + sem construtor)

```java
// NÃO FAÇA ISTO:
public class Material {
    private String codigoSap;
    private String descricao;
    
    public String getCodigoSap() { return codigoSap; }
    public void setCodigoSap(String codigoSap) { this.codigoSap = codigoSap; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    // Sem construtor = instâncias inconsistentes
}
```

**Por que evitar:** Código repetitivo, sem construtor claro, risco de estados inconsistentes, getter/setter manual é anti-padrão moderno.

#### 📋 Exemplo Completo: Classe de Domínio com Validação

```java
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import java.math.BigDecimal;

@AllArgsConstructor
@Getter
@ToString
public class CentroDistribuicao extends PanacheEntity {
    
    private String codigoSap;          // Identificador único (SAP)
    private String descricao;          // Nome descritivo
    private String cnpj;               // Número de cadastro
    private String tipoCD;             // Regional, Pulmão, etc
    private Boolean isPulmao;          // Flag de CD Pulmão
    
    // Construtor adicional com validações (se necessário)
    public CentroDistribuicao(String codigoSap, String descricao, Boolean isPulmao) {
        if (codigoSap == null || codigoSap.isBlank()) {
            throw new IllegalArgumentException("Código SAP não pode ser vazio");
        }
        this.codigoSap = codigoSap;
        this.descricao = descricao;
        this.isPulmao = isPulmao != null ? isPulmao : false;
    }
}
```

#### 🔧 Exemplo: DTO com Builder (para requisições HTTP)

```java
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class MRPExecutionRequestDTO {
    
    private List<String> centrosDistribuicao;
    private String categoriaMaterial;
    private String periodicidade;
    private LocalDate dataInicial;
    private LocalDate dataFinal;
    private Boolean suspenderSabados;
    
    // @Builder gera builder automático:
    // MRPExecutionRequestDTO.builder()
    //     .centrosDistribuicao(Arrays.asList("DF22"))
    //     .categoriaMaterial("ONCOLOGIA")
    //     .build();
}
```

#### 🏗️ Resumo das Vantagens

| Aspecto | Anotações (Lombok) | Getters/Setters Manual |
|---|---|---|
| **Linhas de código** | ~10-15 linhas | ~50+ linhas |
| **Manutenção** | Automática ao adicionar campo | Manual (fácil esquecer) |
| **Imutabilidade** | Fácil (sem `@Setter`) | Difícil (muitos setters) |
| **Construtores** | Automáticos (`@AllArgsConstructor`) | Raro/ausente |
| **Rastreabilidade** | `@ToString` padrão | Precisa implementar |
| **Legibilidade** | Alta (claro o intento) | Baixa (muito boilerplate) |

---

### 14.2 Dependências Necessárias (pom.xml)

Adicione ao seu `pom.xml` para usar Lombok em Quarkus:

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
    <scope>provided</scope>
</dependency>

<!-- Para Quarkus + Lombok (processamento de anotação) -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-lombok</artifactId>
</dependency>
```

---

### 14.3 Regra para Serviços e Adapters

Em **services**, **repositories** e **resources** (REST endpoints), siga o mesmo padrão:

```java
// ✅ Recomendado: Construtor + Injeção
@ApplicationScoped
public class MRPExecutorService {
    
    private final MaterialRepository materialRepository;
    private final EstoqueRepository estoqueRepository;
    private final RedisCache cache;
    
    @Inject
    public MRPExecutorService(MaterialRepository materialRepository,
                              EstoqueRepository estoqueRepository,
                              RedisCache cache) {
        this.materialRepository = materialRepository;
        this.estoqueRepository = estoqueRepository;
        this.cache = cache;
    }
    
    public List<MRPResultado> executarMRP(MRPExecutionRequest request) {
        // Lógica aqui
    }
}
```

**Benefícios:**
- ✅ Dependências claras no construtor (evita surpresas)
- ✅ Fácil testar com mock (injetar dependências fake)
- ✅ Sem `@Inject` em campo (anti-padrão)
- ✅ Imutabilidade das dependências (`final`)

---

## 15. MIGRAÇÃO E INICIALIZAÇÃO DO BANCO DE DADOS

### 15.1 Flyway Configuration

Arquivo: `src/main/resources/db/migration/V1__initial_schema.sql`

```sql
-- Tabela de Materiais
CREATE TABLE IF NOT EXISTS material (
                                        id BIGSERIAL PRIMARY KEY,
                                        codigo_sap VARCHAR(20) NOT NULL UNIQUE,
    codigo_legado VARCHAR(20),
    descricao VARCHAR(255) NOT NULL,
    categoria_oncoprod VARCHAR(50),
    tipo_compra VARCHAR(50),
    preco_fabrica NUMERIC(15,4),
    repasse NUMERIC(10,4),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Tabela de Centros de Distribuição
CREATE TABLE IF NOT EXISTS centro_distribuicao (
                                                   id BIGSERIAL PRIMARY KEY,
                                                   codigo_sap VARCHAR(20) NOT NULL UNIQUE,
    descricao VARCHAR(255) NOT NULL,
    cnpj VARCHAR(18),
    codigo_totvs VARCHAR(20),
    tipo_cd VARCHAR(50),
    is_pulmao BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Tabela de Estoques
CREATE TABLE IF NOT EXISTS estoque (
                                       id BIGSERIAL PRIMARY KEY,
                                       material_id BIGINT NOT NULL,
                                       cd_id BIGINT NOT NULL,
                                       qtd_estoque_livre NUMERIC(15,4),
    qtd_controle_qualidade NUMERIC(15,4),
    saldo_pulmao NUMERIC(15,4),
    saldo_consignacao NUMERIC(15,4),
    saldo_transito NUMERIC(15,4),
    saldo_pendencia_entrega NUMERIC(15,4),
    lead_time_externo INT,
    lead_time_interno INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES material(id),
    FOREIGN KEY (cd_id) REFERENCES centro_distribuicao(id)
    );

-- Tabela de Resultados MRP
CREATE TABLE IF NOT EXISTS mrp_resultado (
                                             id BIGSERIAL PRIMARY KEY,
                                             data_execucao DATE NOT NULL,
                                             material_id BIGINT NOT NULL,
                                             cd_id BIGINT NOT NULL,
                                             qtd_proposta NUMERIC(15,4),
    premissa_acatada VARCHAR(50),
    percentual_cd NUMERIC(10,4),
    dias_estoque_projetado NUMERIC(10,2),
    risco_falta_30_dias VARCHAR(20),
    risco_falta_60_dias VARCHAR(20),
    status_estoque_seguranca VARCHAR(100),
    valor_total_liquido NUMERIC(15,4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES material(id),
    FOREIGN KEY (cd_id) REFERENCES centro_distribuicao(id)
    );

-- Índices para Performance
CREATE INDEX idx_material_categoria ON material(categoria_oncoprod);
CREATE INDEX idx_material_codigo_sap ON material(codigo_sap);
CREATE INDEX idx_estoque_material_cd ON estoque(material_id, cd_id);
CREATE INDEX idx_mrp_resultado_data ON mrp_resultado(data_execucao);
CREATE INDEX idx_mrp_resultado_material_cd ON mrp_resultado(material_id, cd_id, data_execucao);
```

#### Aplicar Migrações
```bash
# Automático ao iniciar a aplicação Quarkus
./mvnw quarkus:dev

# Ou manualmente:
./mvnw flyway:migrate
```

### 15.2 Validação de Schema

Após iniciar o docker-compose, validar tabelas:

```bash
# Conectar ao PostgreSQL
docker exec -it postgres psql -U simulador -d simulador

# Listar tabelas
\dt

# Descrever tabela
\d+ material

# Sair
\q
```

---

## 16. CONEXÃO ENTRE COMPONENTES (EXEMPLO)

### 16.1 Docker Compose Network

Todos os serviços estão na rede `kafka-network`. Comunicação interna:

```
mrp-executor (container) → postgres:5432  (não localhost:5433)
mrp-executor (container) → redis:6379    (não localhost:6380)
mrp-executor (container) → kafka:29092   (não localhost:9092)
```

### 16.2 Variáveis de Ambiente (Exemplo)

Arquivo: `.env` (raiz do projeto)

```bash
# Database
DB_HOST=postgres
DB_PORT=5432
DB_NAME=simulador
DB_USER=simulador
DB_PASSWORD=simulador

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# Kafka
KAFKA_BOOTSTRAP_SERVERS=kafka:29092

# Keycloak
KEYCLOAK_URL=http://keycloak:8180
KEYCLOAK_REALM=simulador
KEYCLOAK_CLIENT_ID=mrp-executor
KEYCLOAK_SECRET=${SECRET_KEYCLOAK}
```

### 16.3 Docker Compose para Aplicação Quarkus

```yaml
version: '3.9'

services:
  # ... (zookeeper, kafka, postgres, redis, keycloak)

  mrp-executor:
    build:
      context: ./mrp-executor
      dockerfile: Dockerfile
    container_name: mrp-executor
    depends_on:
      - postgres
      - redis
      - kafka
    environment:
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:postgresql://postgres:5432/simulador
      QUARKUS_DATASOURCE_USERNAME: simulador
      QUARKUS_DATASOURCE_PASSWORD: simulador
      QUARKUS_REDIS_HOSTS: redis:6379
      KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      QUARKUS_LOG_LEVEL: INFO
    ports:
      - "8081:8080"
    networks:
      - kafka-network

networks:
  kafka-network:
    driver: bridge
```

---

## 17. CHECKLIST DE INICIALIZAÇÃO LOCAL

- [ ] Docker Desktop rodando
- [ ] `docker-compose up -d` executado com sucesso
- [ ] Verificar status: `docker-compose ps` (todos em "Up")
- [ ] PostgreSQL acessível em `localhost:5433`
- [ ] Redis acessível em `localhost:6380` (redis-cli ping)
- [ ] Kafka acessível em `localhost:9092`
- [ ] Kafka UI disponível em `http://localhost:9000`
- [ ] Keycloak disponível em `http://localhost:7001` (admin/admin)
- [ ] Flyway migrations executadas ao iniciar aplicação
- [ ] Schema criado em PostgreSQL (tabelas visíveis via psql)
- [ ] Aplicação Quarkus iniciando sem erros de conexão
- [ ] Endpoints REST respondendo (e.g., GET `/v1/mrp/resultados`)

---

## 18. TROUBLESHOOTING

| Problema | Solução |
|---|---|
| Porta 5433 já em uso | `docker-compose down` e verificar processos: `lsof -i :5433` |
| PostgreSQL lento ao iniciar | Aumentar timeout no docker-compose (depends_on + healthcheck) |
| Kafka com erro de replicação | Verificar `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1` (local) |
| Redis sem persistência | Adicionar volume: `redis-data:/data` em volumes |
| Keycloak não inicia | Verificar limite de memória Docker |
| Erro ao conectar do host | Usar `localhost:PORTA` (não nome do container) |

---

**Última atualização:** 2026-03-20  
**Versão:** 1.0 - Consolidada com Docker Compose