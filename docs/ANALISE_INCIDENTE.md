# Análise de Incidente — Reserva duplicada de veículo

## Contexto do cenário

A loja AutoPrime reportou um erro recorrente em horário de pico:

> “Dois vendedores conseguem reservar o mesmo carro ao mesmo tempo. O cliente A recebe confirmação de reserva, mas minutos depois o status muda para RESERVADO por outro atendimento.”

O sintoma aparece principalmente quando dois atendentes clicam em **Reservar** quase no mesmo instante para o mesmo `veiculoId`.

## Evidências (logs)

Arquivo de amostra: [`logs-sample/incidente-reserva-concorrente.log`](../logs-sample/incidente-reserva-concorrente.log)

Trechos relevantes:

```text
2026-07-10 14:12:01.102 [http-nio-8080-exec-3] INFO  correlationId=a1b2c3d4 ... Solicitação de reserva id=42 statusAtual=DISPONIVEL
2026-07-10 14:12:01.108 [http-nio-8080-exec-7] INFO  correlationId=e5f6g7h8 ... Solicitação de reserva id=42 statusAtual=DISPONIVEL
2026-07-10 14:12:01.140 [http-nio-8080-exec-3] INFO  correlationId=a1b2c3d4 ... Veículo reservado com sucesso id=42 placa=ABC1D23
2026-07-10 14:12:01.145 [http-nio-8080-exec-7] INFO  correlationId=e5f6g7h8 ... Veículo reservado com sucesso id=42 placa=ABC1D23
```

Observações:

1. Duas threads (`exec-3` e `exec-7`) leram o mesmo status `DISPONIVEL`.
2. Ambas concluíram a reserva com sucesso.
3. Não havia controle de versão / lock otimista no fluxo antigo (simulado no cenário).
4. O `correlationId` diferente confirma duas requisições HTTP distintas, não retry.

## Diagnóstico (causa raiz)

**Race condition (condição de corrida)** no fluxo de reserva:

1. Thread A lê veículo `DISPONIVEL`.
2. Thread B lê veículo `DISPONIVEL` antes de A persistir.
3. Ambas passam na validação de status.
4. Ambas gravam `RESERVADO`.

É um clássico *check-then-act* sem proteção de concorrência.

## Impacto

- Double-booking comercial (dois clientes para o mesmo carro).
- Retrabalho operacional e perda de confiança.
- Possível inconsistência em relatórios de estoque.

## Correção aplicada neste projeto

1. Campo `@Version` na entidade `Veiculo` (optimistic locking).
2. `saveAndFlush` no fluxo de reserva/venda.
3. Captura de `ObjectOptimisticLockingFailureException` convertida em erro de negócio `CONFLITO_CONCORRENCIA` (HTTP 409).
4. Logs de warn/error com `correlationId` para rastreio.
5. Front-end recarrega a lista após conflito e exibe a mensagem ao usuário.

Com isso, a segunda reserva concorrente falha de forma controlada em vez de sobrescrever a primeira.

## Medidas de prevenção

| Camada | Ação |
|--------|------|
| Aplicação | Manter `@Version` + tratamento de conflito |
| Banco | Constraint/unique não resolve status mutável; considerar lock pessimista (`SELECT ... FOR UPDATE`) se o volume exigir |
| API | Retornar 409 com mensagem clara e correlationId |
| Observabilidade | Alertar quando `CONFLITO_CONCORRENCIA` passar de limiar (ex.: > 5/min) |
| Produto | UX: desabilitar botão após clique + refresh automático do card |
| Testes | Teste de concorrência (duas threads reservando o mesmo id) no pipeline |
| Processo | Runbook: se houver double-booking legado, priorizar a reserva com timestamp mais antigo e notificar o segundo cliente |

## Lições aprendidas

- Validar status em memória **não basta** sob concorrência.
- Logs com `correlationId` aceleram a correlação entre threads.
- Erros de negócio previsíveis (409) são melhores que sobrescrita silenciosa.
