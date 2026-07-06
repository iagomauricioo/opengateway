### Meu README do projeto:

# OpenGateway

> Camada de abstração open source para integrações com gateways de pagamento.

## O problema

Toda aplicação que processa pagamentos acaba acoplada à API específica de um provedor — PagBank, Asaas, Stripe, Mercado Pago, cada um com sua própria autenticação, payloads, webhooks, códigos de erro e SDK. Trocar de provedor, ou simplesmente suportar mais de um, normalmente exige reescrever boa parte da integração.

## A ideia

O OpenGateway funciona como uma camada intermediária entre a aplicação (ERP, e-commerce, sistema interno) e os provedores de pagamento. A aplicação para de falar com "Stripe" ou "PagBank" e passa a falar apenas com o OpenGateway, através de uma API REST padronizada.

```
ERP
 │
 ▼
OpenGateway
 │
 ├──► PagBank
 ├──► Asaas
 ├──► Stripe
 ├──► Mercado Pago
 └──► Outros
```

A troca de provedor passa a ser uma mudança de configuração, não de código.

## Escopo inicial

O projeto nasce focado **apenas no módulo de pagamentos** (criação e consulta de cobrança PIX, cancelamento, recebimento de webhooks). Recursos como cartão, boleto, assinaturas, filas, gRPC e SDKs multi-linguagem ficam para depois do MVP.

## Stack

| Camada | Escolha |
|---|---|
| Linguagem | Java |
| Framework | Quarkus |
| Persistência | PostgreSQL (via Dev Services em dev) |
| Migrations | Flyway |
| ORM | Hibernate ORM com Panache |
| HTTP client (providers externos) | Quarkus REST Client (Jackson) |
| Resiliência | SmallRye Fault Tolerance (retry, timeout, circuit breaker) |
| Documentação da API | SmallRye OpenAPI |
| Observabilidade | SmallRye Health + Micrometer (Prometheus) + logging JSON |
| Configuração | YAML |
| Empacotamento | Docker (imagem oficial via extensão de container image) |
| Testes | JUnit 5 + REST Assured |

### Por que Quarkus/Java em vez de Go?

A alternativa natural para esse tipo de ferramenta de infraestrutura self-hosted seria Go (mesma família de Docker, Kubernetes, Traefik). Go tem a seu favor a cultura de binário único e a expectativa do ecossistema CNCF. Mas duas coisas pesaram mais na decisão:

1. **Contexto de vida**: casamento, faculdade e busca ativa de vaga dividem a atenção disponível. Aprender uma linguagem nova do zero é um custo real de tempo que Quarkus native evita — a stack, os padrões de CDI/JPA e a operação (Coolify, VPS) já são conhecidos.
2. **Alinhamento com a busca de emprego**: as vagas visadas são Pleno Java/Full Stack. Um projeto open source robusto em Java é prova de competência diretamente relevante para entrevistas; um projeto em Go não é.

Quarkus com compilação nativa (GraalVM) ainda entrega os requisitos que mais importam do objetivo original — binário único e imagem Docker oficial — com startup rápido e footprint de memória competitivo.

### Por que Java em vez de Kotlin?

Mesmo raciocínio: o projeto já nasce em Java no SGN e no Memora, e o mercado de vagas em que o autor está inserido filtra por Java, não Kotlin. Kotlin traria ganhos reais (null-safety, data classes, coroutines), mas nenhum deles compensa o custo de trocar de linguagem num projeto greenfield que já compete por tempo com outras prioridades. Java 17+ com `record` cobre boa parte do ganho de concisão que Kotlin ofereceria para DTOs e objetos de domínio.

### Sobre o banco de dados

O brainstorm original previa SQLite para o MVP. Quarkus não tem extensão oficial de SQLite — o ecossistema Hibernate ORM Panache é voltado a Postgres/MySQL/MariaDB/SQL Server/DB2 — e usar SQLite via JDBC genérico custaria os Dev Services (banco automático em dev/test) e complicaria o build nativo. Por isso a decisão foi começar direto com PostgreSQL.

## Arquitetura: hexagonal (ports & adapters)

```
core/
  domain/      → Payment, Refund, WebhookEvent (structs canônicos)
  ports/       → interface PaymentProvider (a porta)
  usecases/    → CreatePixUseCase, RefundUseCase (orquestram, sem saber de HTTP ou provider concreto)

adapters/
  http/        → handlers REST
  providers/
    pagbank/
    stripe/
    asaas/
  repository/
    postgres/
```

O `core` não importa nada de `adapters`. Isso mantém o domínio testável (mock do `PaymentProvider`) e garante que trocar de provedor seja mesmo só uma questão de configuração.

### Interface do provider, segregada por capability

Em vez de uma única interface gigante que todo provider precisa implementar por completo, a porta principal cobre o essencial e capacidades opcionais ficam em interfaces separadas, verificadas em runtime:

```java
public interface PaymentProvider {
    Payment createPix(PixRequest request);
    Payment getPayment(String id);
    WebhookEvent parseWebhook(byte[] rawBody, Map<String, String> headers);
}

public interface Refunder {
    void refund(String paymentId, long amount);
}

public interface Canceler {
    void cancel(String paymentId);
}
```

Isso deixa explícito na tipagem quando um gateway não suporta determinada operação (ex.: estorno), em vez de estourar um erro genérico em tempo de execução.

### Plugins

Para o MVP, novos providers são adicionados como novos pacotes registrados estaticamente no núcleo — sem depender de Go plugins ou carregamento dinâmico, que trazem complexidade desproporcional nesse estágio. Um sistema de plugins via processos separados (estilo HashiCorp go-plugin, adaptado) fica como possibilidade para depois da v1.0, quando houver contribuidores externos pedindo isso.

### Webhooks

Cada provider implementa `parseWebhook` com duas responsabilidades:
1. Verificar a assinatura/segredo específico do gateway.
2. Traduzir o payload cru para o `WebhookEvent` canônico.

O payload original é preservado em uma coluna de metadata (JSON), para não perder informação específica do provedor que possa ser útil depois, sem forçar isso no schema principal.

### Banco de dados

A tabela `payments` tem campos canônicos comuns (id, provider, status, amount, external_id) mais uma coluna `provider_metadata` (JSON/JSONB) para o que for específico de cada gateway — resolvendo a tensão entre padronizar e não perder funcionalidade específica de cada provedor.

## API (exemplo)

```http
POST /v1/payments/pix
```

```json
{
  "provider": "pagbank",
  "amount": 150,
  "description": "Pedido #123"
}
```

O mesmo endpoint funciona para qualquer provedor configurado; a resposta é sempre no formato canônico.

## Configuração (YAML)

```yaml
providers:
  pagbank:
    token: xxxx
  stripe:
    secret_key: xxxx
  asaas:
    api_key: xxxx
```

Variáveis de ambiente, interface web e integração com vaults externos ficam para etapas futuras.

## Escopo do MVP

- Criar cobrança PIX
- Consultar cobrança
- Cancelar cobrança
- Receber e normalizar webhooks
- API padronizada
- Configuração via YAML
- Docker
- Logs estruturados
- Health check
- Métricas Prometheus (antecipado do backlog original, já vem "de graça" com a extensão)

## Fora do escopo inicial (backlog)

- Cartão, boleto, assinaturas, recorrência
- Dashboard e observabilidade avançada (OpenTelemetry)
- Retry assíncrono e filas
- gRPC
- Geração automática de SDKs (Go, Java, TypeScript, Python) a partir do OpenAPI
- Sistema de plugins dinâmico
- Provider "auto" (seleção automática por taxa/latência/disponibilidade)
- Modelo de monetização (cloud hospedada, dashboard enterprise, suporte, consultoria)

## Diferenciais visados

- **Provider swap**: troca de gateway apenas por configuração.
- **Multi provider**: uma mesma instalação pode operar vários gateways simultaneamente.
- **Provider auto** (futuro): seleção automática de provedor por critério configurável.



---

# COISAS DO QUARKUS

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/opengateway-1.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly
  JAX-RS)
- Flyway ([guide](https://quarkus.io/guides/flyway)): Handle your database schema migrations
- YAML Configuration ([guide](https://quarkus.io/guides/config-yaml)): Use YAML to configure your Quarkus application
- SmallRye Fault Tolerance ([guide](https://quarkus.io/guides/smallrye-fault-tolerance)): Build fault-tolerant network
  services
- Logging JSON ([guide](https://quarkus.io/guides/logging#json-logging)): Add JSON formatter for console logging
- SmallRye Health ([guide](https://quarkus.io/guides/smallrye-health)): Monitor service health
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC
- Micrometer Registry Prometheus ([guide](https://quarkus.io/guides/micrometer)): Enable Prometheus support for
  Micrometer
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI
  for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus
  REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data
  access layer with active record and repository patterns

## Provided Code

### YAML Config

Configure your application with YAML

[Related guide section...](https://quarkus.io/guides/config-reference#configuration-examples)

The Quarkus application configuration is located in `src/main/resources/application.yml`.

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)

### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)

### SmallRye Health

Monitor your application's health using SmallRye Health

[Related guide section...](https://quarkus.io/guides/smallrye-health)