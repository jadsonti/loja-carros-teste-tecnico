# AutoPrime — Teste Técnico (Loja de Carros)

Projeto fullstack de **desenvolvimento + análise de incidente**, usando o domínio de uma loja de carros.

**Autor:** Jadson José Oliveira Silva  
**Stack:** Java 17 · Spring Boot 3 · JPA/H2 · Front HTML/CSS/JS · OpenAPI · JUnit/Mockito

---

## O que este repositório entrega

| Requisito | Onde está |
|-----------|-----------|
| Instruções de execução | Este README |
| API documentada | Swagger UI + tabela de endpoints abaixo |
| Front-end com fluxo completo e validações | pasta `frontend/` |
| Testes unitários/integração (controller) | `src/test/...` |
| Nota técnica (decisões/trade-offs) | [`docs/NOTA_TECNICA.md`](docs/NOTA_TECNICA.md) |
| Análise de incidente | [`docs/ANALISE_INCIDENTE.md`](docs/ANALISE_INCIDENTE.md) |
| Logs de amostra | [`logs-sample/`](logs-sample/) |

---

## Funcionalidades

- Cadastrar, listar, editar e remover veículos
- Filtrar por status e marca
- Reservar veículo disponível
- Registrar venda
- Validações de placa Mercosul, preço, ano e campos obrigatórios
- Logs com `correlationId` (`X-Correlation-Id`)
- Proteção contra reserva concorrente (`@Version` / optimistic lock)

---

## Como executar

### Pré-requisitos

- JDK 17+
- Node.js (apenas para servir o front com um HTTP server simples)

### 1) Subir a API

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

API disponível em: `http://localhost:8080`

- Swagger UI: http://localhost:8080/swagger-ui.html  
- OpenAPI JSON: http://localhost:8080/api-docs  
- H2 Console: http://localhost:8080/h2-console  
  - JDBC URL: `jdbc:h2:mem:lojacarros`  
  - User: `sa` · Password: *(vazio)*

### 2) Subir o front-end

Em outro terminal:

```bash
npx --yes serve frontend -p 5173
```

Abra: http://localhost:5173

> O campo **API** no topo do front já aponta para `http://localhost:8080/api`.

### 3) Rodar os testes

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

---

## Endpoints da API

Base: `/api/veiculos`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/veiculos` | Lista veículos (`status`, `marca`, `modelo` opcionais) |
| `GET` | `/api/veiculos/{id}` | Busca por ID |
| `POST` | `/api/veiculos` | Cadastra veículo |
| `PUT` | `/api/veiculos/{id}` | Atualiza veículo |
| `DELETE` | `/api/veiculos/{id}` | Remove (bloqueado se `VENDIDO`) |
| `POST` | `/api/veiculos/{id}/reservar` | Reserva se `DISPONIVEL` |
| `POST` | `/api/veiculos/{id}/vender` | Marca como `VENDIDO` |

### Exemplo de payload (cadastro)

```json
{
  "marca": "Toyota",
  "modelo": "Corolla",
  "ano": 2022,
  "preco": 120000.00,
  "placa": "ABC1D23",
  "cor": "Prata",
  "quilometragem": 35000,
  "status": "DISPONIVEL"
}
```

### Status possíveis

- `DISPONIVEL`
- `RESERVADO`
- `VENDIDO`

---

## Parte 2 — Análise de incidente

Cenário analisado: **reserva duplicada do mesmo veículo sob concorrência**.

Leia a análise completa em:

- [`docs/ANALISE_INCIDENTE.md`](docs/ANALISE_INCIDENTE.md)

Resumo: duas requisições leram `DISPONIVEL` ao mesmo tempo (race condition). A correção no código usa **optimistic locking (`@Version`)** e retorna HTTP 409 em conflito.

---

## Estrutura do projeto

```text
loja-carros-teste-tecnico/
├── frontend/                 # UI do fluxo completo
├── docs/                     # Nota técnica + análise de incidente
├── logs-sample/              # Logs do cenário de incidente
├── src/main/java/...         # API Spring Boot
└── src/test/java/...         # Testes
```

---

## Contato

Jadson José Oliveira Silva
Tel/Whatsapp: (81) 9 9338-9850
Email: jadsonjose.desenvolvedor@gmail.com  
GitHub: https://github.com/jadsonti
