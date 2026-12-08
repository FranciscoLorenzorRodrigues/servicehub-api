# Pendências de validação — ServiceHub API

Este documento acompanha a refatoração com base no `Mapa.pdf` v1.2 e no `servicehub_schema.sql` entregue.

## Implementado no snapshot de trabalho

- Entidades JPA e enums para `users`, `services`, `service_requests` e `reviews`.
- Migração Flyway V3 incremental, preservando V1 e V2.
- DTOs para cadastro/login, usuários, serviços, ordens e avaliações.
- Rotas `/api/v1` de autenticação, usuários, serviços, ordens, avaliações e `/info`.
- JWT HS256 com claims `sub`, `uid`, `roles`, `iat`, `exp`, duração configurada para 24h e validação de usuário ativo por requisição.
- Regras de domínio principais RN01–RN13 implementadas nos serviços; ainda precisam de testes dedicados.
- BCrypt, CORS configurável, `X-Request-Id`, ProblemDetail, paginação com limite 100, Actuator, Compose, volume persistente, healthchecks, bootstrap opcional de ADMIN e workflow de CI.
- Documentação inicial de execução e decisões técnicas.

## Não validado / pendente

1. **Compilação e testes:** não foi possível executar Maven neste ambiente. O Maven Wrapper falhou ao baixar a distribuição Maven 3.9.16 por indisponibilidade de acesso ao repositório. Nenhum resultado de `test` ou `verify` foi obtido.
2. **Migração V3:** não foi executada contra PostgreSQL real. Validar em banco descartável e também em banco com usuários existentes; não aplicar sobre dados importantes sem backup.
3. **RN01–RN13:** criar testes unitários identificados com o código RN no nome ou `@DisplayName`, conforme o mapa.
4. **Web/security:** criar testes de contrato para todas as rotas, incluindo 401 sem token, 403 por papel/propriedade, 404, 409, Location e ProblemDetail.
5. **Contrato de paginação:** confirmar o formato de resposta e os filtros com exemplos reais no Swagger.
6. **Docker:** executar `docker compose up -d --build`, verificar os healthchecks, persistência após `down`/`up` e fluxo ponta a ponta.
7. **OpenAPI:** complementar descrições, exemplos e códigos de resposta por endpoint; a configuração atual habilita Swagger e bearer JWT, mas não documenta ainda toda a matriz de status codes.
8. **Segurança:** revisar o bootstrap de ADMIN e o tratamento de falhas de autenticação/autorizações após executar os testes.

## Importante

Este snapshot é uma implementação de trabalho, não uma declaração de conformidade final. Não substituir o projeto local nem fazer merge sem primeiro rodar `mvnw verify`, testar V3 num banco descartável e revisar o diff.
