# Rider — Backend

API REST + eventos para gerenciamento de corridas (estilo Uber), monolito Spring Boot 4 com Kafka, Redis e SSE.

## Stack

- **Java 21** · Spring Boot 4.0.6
- **PostgreSQL 16** (persistência) com migrations via **Flyway**
- **Redis 7** (cache de corridas em andamento)
- **Apache Kafka 4** em modo KRaft (eventos de domínio)
- **SSE** (Server-Sent Events) para notificações em tempo real
- **Jackson 3** (`tools.jackson`) para serialização Kafka
- **Lombok** para boilerplate de entidades/DTOs
- **JUnit 5 + Mockito + AssertJ** para testes

## Arquitetura

Monolito modular organizado por bounded context dentro de `modules/`:

```
com.pge.rider
├── config/                  → KafkaConfig, RedisConfig, CorsConfig
├── modules/
│   ├── user/                → User (identidade base)
│   ├── client/              → ClientProfile (perfil cliente)
│   ├── driver/              → DriverProfile (perfil motorista)
│   ├── ride/                → núcleo do domínio + eventos Kafka
│   └── notifications/       → SSE + Kafka listener
└── shared/exception/        → GlobalExceptionHandler + erros
```

**User + Profile** separa identidade de papel — a mesma pessoa pode ser cliente e motorista. O `@MapsId` faz `client_profiles.user_id` ser PK e FK ao mesmo tempo.

**Optimistic locking** (`@Version`) no aceite de corrida evita race condition entre motoristas.

**Kafka** desacopla domínio (`ride`) da notificação (`notifications`) — pronto pra extração em microsserviço.

**Redis** mantém o status de corridas em andamento (TTL de 24h), reduzindo carga de leitura no Postgres.

## Pré-requisitos

- Docker + Docker Compose
- (Apenas para dev local sem Docker) JDK 21 + Maven

## Subindo com Docker

```bash
docker-compose up -d
```

Sobe 6 containers:

| Serviço | Porta | URL |
|---|---|---|
| backend | 8080 | http://localhost:8080 |
| frontend | 4200 | http://localhost:4200 |
| postgres | 5432 | — |
| redis | 6379 | — |
| kafka | 9092 | — |
| kafka-ui | 8090 | http://localhost:8090 |

Aguarde ~30s para todos ficarem `healthy`:

```bash
docker-compose ps
```

## Rodando localmente (sem container do backend)

Suba apenas a infra:

```bash
docker-compose up -d postgres redis kafka kafka-ui
```

Rode a aplicação:

```bash
./mvnw spring-boot:run
```

## Configuração

Variáveis principais (em `application.yml` ou ENV):

| ENV | Default | Descrição |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/rider` | URL Postgres |
| `SPRING_DATASOURCE_USERNAME` | `rider` | usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `rider` | senha do banco |
| `SPRING_DATA_REDIS_HOST` | `localhost` | host do Redis |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | broker do Kafka |
| `APP_RIDE_TIMEOUT_SECONDS` | `60` | tempo antes de cancelar corrida pendente |
| `APP_RIDE_SCHEDULER_INTERVAL_MS` | `30000` | intervalo do scheduler de timeout |

## Endpoints

| Método | Path | Body | Descrição |
|---|---|---|---|
| GET | `/api/clients` | — | lista clientes |
| GET | `/api/clients/{id}` | — | busca cliente |
| GET | `/api/drivers` | — | lista motoristas |
| POST | `/api/rides` | `{userId, origem, destino}` | cria corrida |
| GET | `/api/rides` | — | lista corridas pendentes |
| GET | `/api/rides/{id}` | — | busca corrida (lê de Redis se IN_PROGRESS) |
| POST | `/api/rides/{id}/accept` | `{driverUserId}` | motorista aceita |
| POST | `/api/rides/{id}/complete` | `{driverUserId}` | motorista finaliza |
| POST | `/api/rides/{id}/cancel` | `{driverUserId}` | cancela corrida |
| GET | `/api/notifications/drivers/{id}/stream` | — | stream SSE (`text/event-stream`) |

## Eventos Kafka

Tópico: `ride-events`

| Event Type | Quando |
|---|---|
| `RIDE_CREATED` | nova corrida criada |
| `RIDE_ACCEPTED` | motorista aceita |
| `RIDE_COMPLETED` | corrida finalizada |
| `RIDE_CANCELLED` | corrida cancelada |
| `RIDE_TIMEOUT` | corrida expirou sem ser aceita |

## Dados mockados (V2 do Flyway)

| ID | Nome | Perfil |
|---|---|---|
| 1 | Eduardo Cliente | Cliente |
| 2 | Marcos Motorista | Motorista (CNH 12345678901) |
| 3 | Juliana Motorista | Motorista (CNH 98765432109) |

## Testes

```bash
./mvnw test
```

Cobre:
- `RideServiceTest` (10 cenários: criar, aceitar, finalizar, cancelar, ownership, cache)
- `RideControllerTest` (5 cenários: 201, 400 validação, 404, 409)

## Tratamento de erros

`@RestControllerAdvice` centraliza handlers. Mapa:

| Exceção | HTTP |
|---|---|
| `ResourceNotFoundException` | 404 |
| `BusinessException` | 409 |
| `MethodArgumentNotValidException` | 400 (com `fieldErrors`) |
| `OptimisticLockingFailureException` | 409 |
| `Exception` | 500 |

Resposta padronizada:

```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "Corrida não encontrada: 999",
  "path": "/api/rides/999",
  "fieldErrors": []
}
```

## Comandos úteis

```bash
docker-compose logs -f backend      # logs em tempo real
docker-compose restart backend      # reiniciar só o back
docker-compose down                 # parar tudo (mantém dados)
docker-compose down -v              # parar e apagar dados
docker exec -it rider-postgres psql -U rider -d rider
docker exec -it rider-redis redis-cli
```
