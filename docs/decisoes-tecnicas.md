# Decisões técnicas — ServiceHub API

## ADR-001 — Migrações Flyway incrementais

- **Problema:** o banco atual já possui as migrações V1 e V2 e o mapa proíbe editar migrações antigas.
- **Decisão:** preservar V1 e V2 e criar novas migrações para alcançar o schema final.
- **Consequência:** ambientes já migrados podem atualizar sem reescrever o histórico; dados existentes precisam ser verificados antes de novas constraints.

## ADR-002 — Exclusão lógica e integridade referencial

- **Problema:** excluir fisicamente usuários ou serviços pode apagar ou invalidar o histórico de ordens e avaliações.
- **Decisão:** representar exclusão por `is_active = false` e manter FKs com `ON DELETE RESTRICT`.
- **Consequência:** o histórico é preservado; a aplicação precisa bloquear desativação quando houver ordens ativas e aplicar as regras de visibilidade.

## ADR-003 — DTOs de resposta e entrada

- **Problema:** retornar entidades JPA expõe detalhes internos e pode permitir mass assignment.
- **Decisão:** controllers recebem DTOs específicos e devolvem DTOs de resposta; entidades permanecem nas camadas de persistência e domínio.
- **Consequência:** há mais classes de mapeamento, mas o contrato HTTP fica explícito e não expõe hashes, campos internos ou relacionamentos indevidos.
