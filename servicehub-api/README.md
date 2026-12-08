# ServiceHub API

API REST para catálogo de serviços, ordens de serviço e avaliações. Projeto Java 21 / Spring Boot, PostgreSQL, JPA, Flyway e JWT.

## Requisitos

- Docker e Docker Compose (recomendado para executar a stack completa), ou Java 21 e PostgreSQL.
- Um `JWT_SECRET` aleatório com pelo menos 32 bytes.

## Executar com Docker

1. Copie `.env.example` para `.env`.
2. Altere `DB_PASSWORD` e `JWT_SECRET`. Para criar o ADMIN inicial, mantenha `ADMIN_EMAIL` e `ADMIN_PASSWORD` preenchidos com credenciais fortes; para não criar automaticamente um administrador, deixe ambos vazios.
3. Execute `docker compose up -d --build`.
4. A API ficará disponível em `http://localhost:8090`; Swagger em `/docs`, OpenAPI em `/api-docs` e saúde em `/actuator/health`.
5. Para acompanhar: `docker compose logs -f api`. Para parar sem apagar os dados: `docker compose down`. O volume `servicehub_postgres_data` mantém o banco.

## Executar localmente

Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` e `CORS_ALLOWED_ORIGINS` no ambiente. Depois execute `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). O PostgreSQL precisa estar disponível e acessível.

## Testes

Execute `./mvnw verify` (Windows: `mvnw.cmd verify`). Os testes de integração existentes usam Testcontainers e precisam de Docker. A suíte de regras RN01–RN13 ainda precisa ser completada; consulte `../docs/diagnostico.md` e `../docs/pendencias-validacao.md` antes de considerar a entrega validada.

## Configuração

| Variável | Finalidade |
|---|---|
| `DB_URL` | JDBC URL do PostgreSQL |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciais do banco |
| `JWT_SECRET` | Segredo HS256, mínimo 32 bytes |
| `CORS_ALLOWED_ORIGINS` | Origens separadas por vírgula; padrão `http://localhost:5173` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Credenciais para bootstrap do primeiro ADMIN |
| `ADMIN_NAME` | Nome do ADMIN inicial |

As migrações V1 e V2 foram preservadas. A evolução do schema está em V3.
