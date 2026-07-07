# OpenGateway

Camada de abstração open source para gateways de pagamento. Uma API, múltiplos provedores.

```
Sua aplicação → OpenGateway → PagBank / Asaas / AbacatePay / ...
```

Trocar de provedor é mudança de configuração, não de código.

## Stack

Java 21 · Quarkus · PostgreSQL · Flyway · Docker

## Quick Start

```bash
./mvnw quarkus:dev
```

A aplicação sobe em `http://localhost:8080` com banco PostgreSQL via Dev Services (Docker necessário).

## Criar cobrança PIX

```http
POST /v1/payments/pix
Content-Type: application/json
```

```json
{
  "provider": "asaas",
  "amount": 150.00,
  "description": "Pedido #123",
  "clientName": "João Silva",
  "clientCpfCnpj": "12345678909",
  "clientEmail": "joao@email.com"
}
```

Resposta:

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "provider": "asaas",
    "status": "PENDING",
    "amount": 150.00,
    "description": "Pedido #123",
    "externalId": "pay_abc123",
    "pixPayload": "00020126360014BR.GOV.BCB.PIX...",
    "pixImageBase64": "iVBORw0KGgoAAAANSUhEUgAA...",
    "createdAt": "2026-07-06T20:00:00",
    "updatedAt": "2026-07-06T20:00:00"
  }
}
```

O campo `pixPayload` é o copia e cola do PIX. O `pixImageBase64` é o QR Code gerado automaticamente.

## Provedores disponíveis

| Provider | `"provider"` |
|----------|--------------|
| Asaas | `asaas` |
| PagBank | `pagbank` |
| AbacatePay | `abacatepay` |

## Configuração

```yaml
providers:
  asaas:
    token: ${ASAAS_TOKEN}
  pagbank:
    token: ${PAGBANK_TOKEN}
  abacatepay:
    token: ${ABACATEPAY_TOKEN}
```

## Licença

MIT
