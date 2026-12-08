# ServiceHub API

API REST para catálogo de serviços, ordens de serviço e avaliações. Java 21, Spring Boot, PostgreSQL, JPA, Flyway e JWT.

## Executar com Docker Compose

1. Na raiz do repositório, copie `.env.example` para `.env`.
2. Altere `DB_PASSWORD` e `JWT_SECRET` (segredo aleatório com pelo menos 32 bytes). Configure `ADMIN_EMAIL` e `ADMIN_PASSWORD` fortes para criar o primeiro administrador automaticamente.
3. Execute `docker compose up -d --build`.
4. A API ficará em `http://localhost:8090`; Swagger em `/docs`, OpenAPI em `/api-docs` e saúde em `/actuator/health`.
5. Acompanhe com `docker compose logs -f api`. Para parar sem apagar dados: `docker compose down`. O volume `servicehub_postgres_data` preserva o banco.

## Executar localmente

Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` e `CORS_ALLOWED_ORIGINS` no ambiente. Inicie PostgreSQL e execute `cd servicehub-api` e `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

## Testes

Na pasta `servicehub-api`, execute `./mvnw verify` (Windows: `mvnw.cmd verify`). Os testes de integração usam Testcontainers e precisam de Docker. A suíte específica RN01–RN13 ainda precisa ser completada. Consulte `docs/pendencias-validacao.md`.

## Estrutura

- `servicehub-api/`: aplicação Maven e migrações Flyway.
- `docs/`: diagnóstico, decisões técnicas, schema SQL recebido e pendências de validação.
- `.github/workflows/ci.yml`: pipeline Maven no GitHub Actions.

**Atenção:** este pacote é um snapshot de trabalho ainda não validado por compilação/testes nem por execução da V3 em PostgreSQL. Não substitua seu projeto sem revisar o diff e seguir as pendências de `docs/pendencias-validacao.md`.
