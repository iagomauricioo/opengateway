# OpenGateway Architecture & Coding Standards

Este documento serve como diretriz ("steering") para orientar o desenvolvimento e manter os padrões de arquitetura do projeto.

---

## 1. Arquitetura Hexagonal (Ports & Adapters)
* **Core:** Não deve depender de nenhuma tecnologia de infraestrutura (JAX-RS, JPA, REST Clients, Jackson, etc.). Ele contém apenas o domínio puro, portas (interfaces) e casos de uso.
* **Adapters:** Implementam as portas (interfaces do Core) conectando a aplicação ao banco de dados, APIs de pagamento ou endpoints HTTP.

---

## 2. Padrões de Projeto (Design Patterns)

### A. Value Objects (VOs) no Domínio
* Toda propriedade do domínio que necessita de validação de formato ou consistência deve ser um Value Object (VO).
* O VO deve ser autovalidável no construtor. Se for inválido, deve lançar `IllegalArgumentException` ou `DomainValidationException`.
* Exemplo: `ClientName`, `CpfCnpj`, `PaymentAmount`.

### B. Builder Pattern
* Entidades e DTOs com mais de 3 parâmetros opcionais ou complexos devem disponibilizar uma classe interna estática `Builder` para construção.
* Evitar o uso de construtores gigantes ou mutabilidade via setters em lote.

### C. Strategy Pattern para Provedores
* Novos provedores de pagamento devem implementar a porta `PaymentProvider` e declarar seu nome único via `getProviderName()`.
* A resolução do provedor no `CreatePixUseCase` deve ser dinâmica em runtime usando injeção de `Instance<PaymentProvider>`.

### D. Tratamento de Erros via Exception Mapper Centralizado
* Controllers/Resources HTTP não devem conter blocos de `try-catch` para erros comuns de negócio e validação.
* Validações e fluxos excepcionais devem propagar exceções específicas como `DomainValidationException`, `IllegalArgumentException`, `PaymentNotFoundException` (404) ou `ProviderIntegrationException` (502).
* Todas as exceções do domínio e adapters devem ser mapeadas de forma centralizada em `GlobalExceptionHandler` utilizando a anotação `@ServerExceptionMapper` do Quarkus REST.

### E. Conversão DTO -> Domain (toDomain)
* DTOs HTTP de entrada devem conter métodos de mapeamento (como `toDomain()`) que instanciam os Value Objects e constroem os records do Core, limpando a lógica do Controller.

### F. Testes de Arquitetura (ArchUnit)
* Regras e restrições arquiteturais (como o desacoplamento do Core em relação a pacotes de infraestrutura/adapters) devem ser validadas e mantidas estritamente por meio de testes automatizados com ArchUnit (ex: `ArchitectureTest.java`).

### G. Envelope de Resposta Padronizado (ApiResponse)
* Toda resposta da API HTTP (tanto para rotas de sucesso quanto para capturas de exceções no Exception Handler) deve ser envelopada utilizando o objeto genérico `ApiResponse<T>`. Isso garante que o cliente receba sempre uma estrutura consistente com os atributos `data`, `success` e `error`.
