# Nota técnica — decisões, trade-offs e melhorias

## Escopo entregue

Módulo ponta a ponta de **loja de carros (AutoPrime)**:

- Cadastro, edição, listagem, remoção, reserva e venda de veículos
- Persistência em H2 (modo PostgreSQL) via Spring Data JPA
- Front-end funcional com validações
- Logs mínimos com `correlationId`
- OpenAPI/Swagger
- Testes unitários (service) e de controller (MockMvc)
- Análise de incidente de reserva concorrente

## Decisões técnicas

| Decisão | Motivo |
|---------|--------|
| Java 17 + Spring Boot 3.5 | Alinhado a stack corporativa moderna e ao perfil do candidato |
| H2 em memória | Zero setup para o avaliador; `MODE=PostgreSQL` aproxima dialeto real |
| DTO + Bean Validation | Contrato claro da API e validação na borda |
| `@Version` (optimistic lock) | Resolve o incidente de double-booking sem lock pessimista pesado |
| Front estático (HTML/CSS/JS) | Fluxo completo sem build complexo; fácil de inspecionar |
| Exception handler global | Respostas de erro padronizadas + correlationId |
| Placa Mercosul (regex) | Regra de negócio realista e testável |

## Trade-offs

1. **H2 vs PostgreSQL real**  
   Facilita execução local, mas não cobre índices/locks reais de produção. Mitigação: dialeto PostgreSQL + nota de migração futura.

2. **Optimistic lock vs pessimistic lock**  
   Optimistic é mais simples e performático sob baixa contenção. Em pico extremo de reservas no mesmo item, `SELECT FOR UPDATE` pode ser melhor.

3. **Front sem framework**  
   Menos overhead e entrega rápida. Em produto real, Vue/React + design system escalariam melhor.

4. **Sem autenticação**  
   Fora do escopo do desafio. Em produção seria obrigatório (JWT/OAuth2 + auditoria de quem reservou).

## Possíveis melhorias futuras

- Migrar para PostgreSQL + Flyway/Liquibase
- Paginação e ordenação na listagem
- Histórico de mudanças de status (event sourcing leve ou tabela de auditoria)
- Teste de integração com Testcontainers
- Autenticação e perfil (vendedor/gerente)
- Métricas Micrometer + alerta de conflitos de concorrência
- Upload de fotos do veículo
- Soft delete em vez de remoção física

## Como o projeto demonstra boas práticas

- Separação em camadas (controller → service → repository)
- Validações no front **e** no back
- Tratamento explícito de erros de negócio
- Logs úteis para diagnóstico (não apenas stacktrace)
- Documentação de API e de incidente
- Testes cobrindo caminhos felizes e de falha
