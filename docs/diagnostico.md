# Diagnóstico de aderência — ServiceHub API

**Base de comparação:** `Mapa.pdf` (Mapa de Construção, versão 1.2) e `servicehub_schema.sql` recebidos para o Ciclo 3.

**Projeto analisado:** snapshot `servicehub-api` do repositório `servicehub-atualizado`, branch `main`, commit-base `67b7726` (`Implementa seguranca JWT e testes automatizados`).

## 1. Resumo executivo

O projeto já possui uma fundação Spring Boot com Java 21, Spring Data JPA, PostgreSQL, Flyway, Spring Security, JWT, BCrypt, DTOs iniciais e testes. Entretanto, a implementação ainda representa uma API inicial de usuários/autenticação. O domínio principal do mapa — catálogo de serviços, ordens de serviço e avaliações — ainda não está implementado.

**Conclusão:** a base pode ser aproveitada, mas ainda não atende ao contrato funcional nem aos critérios de aceite do mapa. A refatoração deve preservar as migrações antigas e avançar por novas migrações e módulos.

## 2. O que já existe

- Aplicação Spring Boot e Java 21.
- PostgreSQL configurado como banco de dados.
- Flyway habilitado e `spring.jpa.hibernate.ddl-auto=validate`.
- Entidade `User` com nome, e-mail, hash de senha, papel, telefone, bio, avatar, estado ativo e timestamps.
- Repositório e serviço básicos de usuários.
- Login com BCrypt e emissão de JWT HS256.
- Spring Security stateless e autorização por papel habilitada.
- DTOs de entrada iniciais e validação com Bean Validation.
- Configuração inicial do Swagger/OpenAPI.
- Testes de controller, service e repositório com Testcontainers no projeto.

## 3. Divergências e lacunas

| Área | Estado encontrado | Adequação necessária |
|---|---|---|
| Versionamento | Rotas usam `/api/auth` e `/api/users` | Todas as rotas devem usar `/api/v1` |
| Cadastro | Cadastro em `/api/users`; papel fixado como CLIENT | Criar `POST /auth/register`; aceitar somente CLIENT ou PROVIDER |
| Login | Resposta contém `token` | Contrato exige `accessToken`, `tokenType` e `expiresIn` |
| JWT | Expiração configurada em 1 hora; claims `sub` e `role` | Expiração de 24 horas; claims `sub`, `uid`, `roles`, `iat`, `exp` |
| Segurança do token | Decoder valida assinatura, mas não consulta usuário ativo a cada requisição | Validar conta ativa em toda requisição autenticada |
| Usuários | CRUD básico; retorna entidade JPA; exclusão física | DTOs de resposta, escopo próprio/ADMIN, soft delete e rotas role/active |
| Serviços | Não encontrados | Criar entidade, repositório, serviço, DTOs, controller e regras RN04, RN05 e RN12 |
| Ordens | Não encontradas | Criar entidade e fluxo completo, preço congelado, permissões e máquina de estados |
| Avaliações | Não encontradas | Criar entidade e endpoints; uma avaliação por ordem concluída |
| Banco | Somente tabelas/migrações de users | Criar novas migrações para `services`, `service_requests`, `reviews` e restrições do schema final |
| Erros | Handler cobre validação e retorna mapa próprio | Padronizar erros em RFC 9457 `ProblemDetail` |
| Paginação | Listagens retornam `List` | Paginação com padrão 20 e máximo 100 |
| CORS | Não configurado conforme o mapa | Origens explícitas por variável de ambiente; permitir `http://localhost:5173` |
| Rastreio | Não há header global identificado | Adicionar `X-Request-Id` em todas as respostas |
| Operação | Sem Compose/Dockerfile/Actuator identificados | Adicionar API + PostgreSQL, healthcheck e volume persistente |
| Documentação | OpenAPI inicial | `/docs`, `/api-docs`, contratos e status codes completos |
| CI | Workflow GitHub Actions não identificado no snapshot | Pipeline executando `mvn verify` |
| Testes | Testes iniciais de autenticação/usuários | Cobrir RN01–RN13, rotas protegidas e integração PostgreSQL real |

## 4. Banco de dados de referência

O arquivo `servicehub_schema.sql` define o estado final com quatro tabelas:

1. `users`: identidade, papel, dados de perfil, senha BCrypt e exclusão lógica.
2. `services`: serviços publicados por usuários PROVIDER.
3. `service_requests`: contratações, status e cópia do preço no momento da contratação.
4. `reviews`: avaliação única por ordem, com nota de 1 a 5.

O conjunto de categorias de serviço definido pelo schema contém 21 valores: `LIMPEZA`, `DIARISTA`, `ENCANAMENTO`, `ELETRICA`, `JARDINAGEM`, `PINTURA`, `MARCENARIA`, `PEDREIRO`, `DEDETIZACAO`, `AR_CONDICIONADO`, `CHAVEIRO`, `MONTAGEM_MOVEIS`, `MUDANCA`, `SUPORTE_TECNICO`, `MANUTENCAO_COMPUTADORES`, `DESENVOLVIMENTO_SOFTWARE`, `REDES_E_INFRAESTRUTURA`, `SEGURANCA_DIGITAL`, `RECUPERACAO_DE_DADOS`, `CONSULTORIA_TI` e `OUTROS`.

**Cuidados obrigatórios:** não editar `V1` nem `V2`; criar migrações posteriores. As FKs usam `ON DELETE RESTRICT`; os registros relacionados devem ser preservados por exclusão lógica. O schema também exige `CHECK` para papel, categoria, status, preço, rating e e-mail normalizado.

## 5. Regras de negócio que precisam ser implementadas e testadas

- **RN01:** e-mail único sem diferenciar maiúsculas/minúsculas.
- **RN02:** senha somente como BCrypt; nunca retornar senha ou hash.
- **RN03:** cadastro aceita CLIENT/PROVIDER; apenas ADMIN altera papel.
- **RN04:** o prestador do serviço é sempre o usuário autenticado.
- **RN05:** somente dono ou ADMIN altera/desativa serviço.
- **RN06:** CLIENT/PROVIDER podem abrir ordem; não podem contratar o próprio serviço; serviço precisa estar ativo.
- **RN07:** `totalPrice` preserva o preço do serviço na criação da ordem.
- **RN08:** transições de status seguem a máquina de estados do mapa.
- **RN09:** somente o cliente da ordem concluída pode avaliá-la, uma vez.
- **RN10:** não excluir logicamente usuário/serviço com ordens PENDING, ACCEPTED ou IN_PROGRESS.
- **RN11:** desativar usuário desativa seus serviços; usuário inativo não autentica e JWT antigo deixa de funcionar.
- **RN12:** serviço inativo não aparece ao público; dono e ADMIN ainda podem consultá-lo.
- **RN13:** usuário vê apenas seu perfil e ordens das quais participa; ADMIN vê tudo.

## 6. Ordem de implementação

1. Banco: migrações novas e entidades JPA compatíveis com `ddl-auto=validate`.
2. Contrato: `/api/v1`, DTOs de entrada/saída, paginação, `Location`, validação e `ProblemDetail`.
3. Segurança: cadastro, login, `/auth/me`, claims JWT, usuário ativo por requisição, CORS e ADMIN inicial por ambiente.
4. Serviços: catálogo, filtros, propriedade, soft delete e visibilidade.
5. Ordens: criação, preço congelado, consulta por participação e máquina de estados.
6. Avaliações: regras de conclusão, autoria e unicidade.
7. Operação e entrega: Actuator, Dockerfile, Compose, volume, `.env.example`, README e CI.
8. Testes: um ou mais testes identificados para cada RN01–RN13, além dos testes web e de integração PostgreSQL.

## 7. Restrições de implementação

- Não alterar migrações Flyway já existentes.
- Não usar entidades JPA diretamente nos contratos HTTP.
- Não aceitar `id`, `role`, `providerId`, `clientId` ou `status` de criação quando o mapa determina que esses valores vêm da autenticação ou da regra de negócio.
- Não inserir segredos no Git; usar `.env` local e `.env.example` sem valores secretos.
- Não declarar conformidade até executar os testes e validar o fluxo completo.

## 8. Limitação da validação inicial

A execução de `./mvnw test` neste ambiente não foi concluída porque o Maven Wrapper tentou baixar a distribuição Maven e o download falhou. Não há, portanto, resultado de testes que permita afirmar que a suíte passa. A validação deverá ser repetida em ambiente com Maven/distribuição disponível e acesso às dependências.

## 9. Atualização após a primeira rodada de refatoração

O diagnóstico acima registra o estado encontrado antes das alterações. No snapshot de trabalho atual já foram adicionados os quatro modelos JPA, enums, V3, DTOs, controllers e serviços para o catálogo, ordens e avaliações; autenticação `/api/v1/auth/register|login|me`; endpoints de usuários; regras de domínio principais; JWT com `uid`/`roles`; CORS, `X-Request-Id`, ProblemDetail, paginação, Actuator, Docker Compose, bootstrap opcional de ADMIN e CI. O schema original recebido foi preservado em `docs/reference/servicehub_schema.sql`.

**O que ainda impede declarar aderência:** a compilação/testes não foram executados, a V3 não foi aplicada em PostgreSQL, faltam testes identificados RN01–RN13, testes completos de segurança/contrato e a documentação OpenAPI detalhada por endpoint. O estado exato está em `docs/pendencias-validacao.md`. A primeira tentativa de `./mvnw test` falhou antes de iniciar o Maven porque não conseguiu baixar a distribuição Maven 3.9.16; portanto, não há resultado de testes.
