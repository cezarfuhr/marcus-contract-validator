# Open Finance Contract Validator

Sistema automatizado de validação de contratos Open Finance Brasil contra schemas oficiais do BACEN.

## 📋 Visão Geral

O **Open Finance Contract Validator** é uma solução empresarial para validação de contratos de APIs bancárias (Pix, pagamentos, contas, cartões) contra schemas oficiais do Open Finance Brasil. O sistema identifica inconsistências, campos obrigatórios faltantes e tipos incorretos, fornecendo relatórios detalhados de conformidade com histórico de auditoria completo.

### Características Principais

- ✅ **Validação automática** contra schemas Open Finance Brasil v2.x
- ✅ **4 schemas suportados**: PIX_PAYMENT_V2, ACCOUNT_V2, CREDIT_CARD_V2, PAYMENT_V2
- ✅ **API REST síncrona** com latência p99 < 200ms
- ✅ **Rate limiting**: 100 requisições/minuto por IP
- ✅ **Cache Redis** para schemas (TTL 1h)
- ✅ **Auditoria completa** com PostgreSQL
- ✅ **Logs estruturados** em JSON com correlation IDs
- ✅ **Métricas Prometheus** (validações, latência, cache hit rate)
- ✅ **Health checks** e observabilidade completa
- ✅ **Docker Compose** para execução local

## 🏗️ Arquitetura

### Microserviços

```
┌──────────────────────────────────────────────────┐
│            API Gateway (Port 8080)                │
│  - Routing & Rate Limiting (Bucket4j)            │
│  - Correlation IDs & Logging                     │
└──────────────────────────────────────────────────┘
                       ↓
┌──────────────────────────────────────────────────┐
│      Validation Service (Port 8081)              │
│  - JSON Schema Validation (NetworkNT)            │
│  - Open Finance Business Rules                   │
│  - Schema Registry with Redis Cache             │
└──────────────────────────────────────────────────┘
                       ↓
┌────────────┬──────────────┬─────────────────────┐
│ PostgreSQL │    Redis     │  Schema Registry    │
│ (Audits)   │   (Cache)    │  (4 schemas v2.x)   │
└────────────┴──────────────┴─────────────────────┘
```

### Stack Tecnológica

- **Backend**: Java 17, Spring Boot 3.2.0
- **Validação**: NetworkNT JSON Schema Validator 1.0.87
- **Banco de Dados**: PostgreSQL 15, Flyway Migrations
- **Cache**: Redis 7
- **Rate Limiting**: Bucket4j 8.x
- **Observabilidade**: Micrometer + Prometheus, Logback JSON
- **Documentação**: SpringDoc OpenAPI (Swagger UI)
- **Containerização**: Docker, Docker Compose

## 🚀 Quick Start

### Pré-requisitos

- **Docker** >= 24.x
- **Docker Compose** >= 2.x
- **Maven** >= 3.9 (opcional, para build local)
- **Java** >= 17 (opcional, para execução local)

### Executar com Docker Compose

```bash
# 1. Clonar repositório
git clone https://github.com/cezarfuhr/marcus-contract-validator.git
cd marcus-contract-validator

# 2. Iniciar todos os serviços
docker-compose up -d

# 3. Verificar status
docker-compose ps

# 4. Acompanhar logs
docker-compose logs -f validation-service
```

### Acessar Serviços

- **API Gateway**: http://localhost:8080
- **Validation Service**: http://localhost:8081
- **Swagger UI (Gateway)**: http://localhost:8080/swagger-ui.html
- **Swagger UI (Validation)**: http://localhost:8081/swagger-ui.html
- **Métricas Prometheus**: http://localhost:8081/actuator/prometheus
- **Health Check**: http://localhost:8080/actuator/health

## 📖 API Endpoints

### 1. Validar Contrato

**POST** `/api/v1/contracts/validate`

```bash
curl -X POST http://localhost:8080/api/v1/contracts/validate \
  -H "Content-Type: application/json" \
  -d '{
    "schema_type": "PIX_PAYMENT_V2",
    "contract": {
      "data": {
        "paymentId": "TXpRMU5UZzFNamMxT1RreFl6SXo",
        "endToEndId": "E12345678202201011234567890123456",
        "amount": "100.00",
        "currency": "BRL"
      }
    }
  }'
```

**Resposta (200 OK - Válido)**:
```json
{
  "validation_id": "VAL-1700419530316-a1b2c3d4",
  "schema_type": "PIX_PAYMENT_V2",
  "status": "VALID",
  "timestamp": "2025-11-19T18:55:30.316Z",
  "validation_time_ms": 150,
  "details": {
    "errors": [],
    "warnings": [],
    "fields_validated": 15,
    "cache_hit": true
  }
}
```

**Resposta (200 OK - Inválido)**:
```json
{
  "validation_id": "VAL-1700419531470-x7y8z9a1",
  "schema_type": "PIX_PAYMENT_V2",
  "status": "INVALID",
  "timestamp": "2025-11-19T18:55:31.470Z",
  "validation_time_ms": 180,
  "details": {
    "errors": [
      {
        "field": "data.amount",
        "error": "Amount must be a positive decimal with 2 decimal places",
        "actual_value": "100",
        "expected_type": "string (pattern: ^\\d+\\.\\d{2}$)"
      }
    ],
    "warnings": [
      {
        "field": "data.localInstrument",
        "message": "Optional field not provided - defaults may be applied"
      }
    ],
    "fields_validated": 15,
    "cache_hit": false
  }
}
```

### 2. Consultar Histórico

**GET** `/api/v1/contracts/validations?schema_type=PIX_PAYMENT_V2&status=INVALID&page=0&size=20`

```bash
curl "http://localhost:8080/api/v1/contracts/validations?schemaType=PIX_PAYMENT_V2&status=INVALID&page=0&size=20"
```

**Resposta**:
```json
{
  "content": [
    {
      "validation_id": "VAL-1700419531470-x7y8z9a1",
      "schema_type": "PIX_PAYMENT_V2",
      "status": "INVALID",
      "timestamp": "2025-11-19T18:55:31.470Z",
      "error_count": 1,
      "warning_count": 1
    }
  ],
  "page": 0,
  "size": 20,
  "total_elements": 150,
  "total_pages": 8
}
```

### 3. Listar Schemas Suportados

**GET** `/api/v1/contracts/schemas`

```bash
curl http://localhost:8080/api/v1/contracts/schemas
```

**Resposta**:
```json
{
  "schemas": [
    {
      "type": "PIX_PAYMENT_V2",
      "version": "2.1.0",
      "description": "Iniciação de pagamento Pix",
      "spec_url": "https://openfinance-brasil.github.io/areadesenvolvedor/#pix"
    },
    {
      "type": "ACCOUNT_V2",
      "version": "2.0.0",
      "description": "Consulta de contas bancárias",
      "spec_url": "https://openfinance-brasil.github.io/areadesenvolvedor/#contas"
    }
  ]
}
```

## 🧪 Testes

### Executar Testes Localmente

```bash
# Todos os testes
mvn clean test

# Testes com cobertura (JaCoCo)
mvn clean verify

# Ver relatório de cobertura
open validation-service/target/site/jacoco/index.html
```

### Estrutura de Testes

```
Cobertura target: 85%+

- Testes Unitários (~90 testes)
  - Services: ContractValidationService, SchemaRegistryService
  - Validators: JsonSchemaValidator, OpenFinanceValidator
  - Mappers e DTOs

- Testes de Integração (~40 testes)
  - Controllers: MockMvc tests
  - Repositories: TestContainers (PostgreSQL, Redis)
  - Cache: Integration tests

- Testes E2E (~5 testes)
  - Fluxos completos (gateway → service → DB)
  - Rate limiting
  - Cache hit/miss scenarios
```

## 📊 Observabilidade

### Logs Estruturados (JSON)

```json
{
  "timestamp": "2025-11-19T18:55:30.316Z",
  "level": "INFO",
  "service": "validation-service",
  "trace_id": "a1b2c3d4e5f6",
  "thread": "http-nio-8081-exec-1",
  "logger": "com.openfinance.validation.service.ContractValidationService",
  "message": "Contract validation completed",
  "context": {
    "validation_id": "VAL-2025-001",
    "schema_type": "PIX_PAYMENT_V2",
    "status": "VALID",
    "validation_time_ms": 150
  }
}
```

### Métricas Prometheus

```bash
# Acessar métricas
curl http://localhost:8081/actuator/prometheus
```

**Métricas principais**:
- `validations_total`: Total de validações
- `validations_valid`: Validações com sucesso
- `validations_invalid`: Validações com erros
- `validation_duration_seconds`: Latência (p50, p95, p99)
- `cache_hits_total`: Cache hits
- `cache_misses_total`: Cache misses

### Health Checks

```bash
curl http://localhost:8081/actuator/health
```

**Resposta**:
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "redis": { "status": "UP" },
    "diskSpace": { "status": "UP" }
  }
}
```

## 🛠️ Desenvolvimento Local

### Build sem Docker

```bash
# Build completo
mvn clean package

# Executar PostgreSQL e Redis localmente
docker-compose up -d postgres redis

# Executar validation-service
cd validation-service
mvn spring-boot:run

# Executar api-gateway (em outro terminal)
cd api-gateway
mvn spring-boot:run
```

### Acessar Banco de Dados

```bash
docker exec -it openfinance-postgres psql -U admin -d openfinance_validator

# Consultar validações
SELECT * FROM validations ORDER BY timestamp DESC LIMIT 10;

# Consultar audit logs
SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 10;
```

## 🐳 Docker Commands

```bash
# Rebuild específico
docker-compose up -d --build validation-service

# Ver logs
docker-compose logs -f

# Parar serviços
docker-compose down

# Parar e remover volumes
docker-compose down -v

# Limpar tudo
docker-compose down -v --rmi all
```

## 📁 Estrutura do Projeto

```
openfinance-contract-validator/
├── api-gateway/                  # Microserviço Gateway
│   ├── src/main/java/
│   │   └── com/openfinance/gateway/
│   │       ├── controller/       # GatewayController
│   │       ├── filter/           # RateLimitFilter, CorrelationIdFilter
│   │       └── config/           # WebClientConfig
│   ├── Dockerfile
│   └── pom.xml
│
├── validation-service/           # Microserviço de Validação
│   ├── src/main/java/
│   │   └── com/openfinance/validation/
│   │       ├── controller/       # ValidationController, SchemaController
│   │       ├── service/          # ContractValidationService, SchemaRegistryService
│   │       ├── validator/        # JsonSchemaValidator, OpenFinanceValidator
│   │       ├── repository/       # ValidationRepository, AuditLogRepository
│   │       ├── domain/           # Entities (Validation, AuditLog)
│   │       ├── dto/              # DTOs (Request, Response, etc)
│   │       ├── exception/        # GlobalExceptionHandler
│   │       └── config/           # CacheConfig, JacksonConfig, etc
│   ├── src/main/resources/
│   │   ├── schemas/              # pix_payment_v2.json, account_v2.json, etc
│   │   ├── db/migration/         # Flyway migrations
│   │   ├── application.yml
│   │   └── logback-spring.xml
│   ├── Dockerfile
│   └── pom.xml
│
├── docker-compose.yml            # Orquestração de serviços
├── pom.xml                       # Parent POM
├── README.md                     # Este arquivo
└── .gitignore
```

## 🔒 Segurança

- ✅ **Rate Limiting**: 100 req/min por IP (Bucket4j)
- ✅ **Input Validation**: Bean Validation em todos os endpoints
- ✅ **Containers non-root**: Execução com usuário `spring:spring`
- ✅ **Health checks**: Liveness e readiness probes
- ✅ **LGPD**: Não armazena dados sensíveis (PII) dos contratos

## 📈 Performance

- **Latência p99**: < 200ms (target)
- **Throughput**: 100+ validações/segundo
- **Cache hit rate**: ~80% (após warm-up)
- **Connection pool**: HikariCP (max 10 conexões)

## 🤝 Contribuindo

1. Fork o projeto
2. Crie uma branch (`git checkout -b feature/nova-funcionalidade`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova funcionalidade'`)
4. Push para a branch (`git push origin feature/nova-funcionalidade`)
5. Abra um Pull Request

## 📝 Licença

Este projeto está sob a licença Apache 2.0 - veja o arquivo [LICENSE](LICENSE) para detalhes.

## 📧 Contato

Projeto Open Finance Contract Validator - [@cezarfuhr](https://github.com/cezarfuhr)

Link do Projeto: [https://github.com/cezarfuhr/marcus-contract-validator](https://github.com/cezarfuhr/marcus-contract-validator)

---

**Desenvolvido com ❤️ usando Java 17 + Spring Boot 3.2.0**
