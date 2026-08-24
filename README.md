# Sistema Financeiro

Projeto pessoal de controle financeiro: Dashboard, Despesas, Dívidas e
Projetos, com CRUD real ponta a ponta.

- `backend/` — API em **Spring Boot 4** (Java 21), Maven, **PostgreSQL**.
- `frontend/` — **Angular 21**, standalone components + signals, sem NgModules.

## Pré-requisitos

- PostgreSQL rodando localmente (Homebrew: `brew services start postgresql@18`)
  com um banco `financeiro` criado (`createdb financeiro` ou
  `psql -c "CREATE DATABASE financeiro;"`).
- Java 21+ (`JAVA_HOME` apontando pra ele) e Node/npm pro frontend.

## Rodando o backend

```bash
cd backend
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
./mvnw spring-boot:run
```

API sobe em `http://localhost:8080`, conectando em
`jdbc:postgresql://localhost:5432/financeiro` (usuário do SO, sem senha —
ver `application.properties`). O Hibernate cria/atualiza as tabelas sozinho
(`ddl-auto=update`); os seeders (`*DataSeeder`) só populam dados de exemplo
na primeira vez que rodam contra um banco vazio.

### Despesas

| Método | Rota                          | Descrição                                       |
|--------|-------------------------------|--------------------------------------------------|
| GET    | `/api/despesas`               | Lista (filtros: `mes`, `status`, `categoria`)     |
| GET    | `/api/despesas/resumo`        | Totais + pendências do mês (usado na Dashboard)   |
| POST   | `/api/despesas`               | Cria despesa                                      |
| PUT    | `/api/despesas/{id}`          | Atualiza despesa                                  |
| PATCH  | `/api/despesas/{id}/status`   | Troca só o status (Pago/Pendente/Em atraso)        |
| DELETE | `/api/despesas/{id}`          | Remove despesa                                    |
| POST   | `/api/despesas/{id}/nota-fiscal` | Anexa nota fiscal (multipart, guardada no banco) |
| GET    | `/api/despesas/{id}/nota-fiscal` | Baixa/visualiza a nota fiscal anexada          |
| DELETE | `/api/despesas/{id}/nota-fiscal` | Remove o anexo                                 |

Dados de exemplo: Agosto/2026 completo (fixas + cartões, igual ao mockup
original); Setembro a Dezembro/2026 com as mesmas fixas projetadas, todas
pendentes.

### Dívidas e Projetos

Mesmo padrão CRUD (`/api/dividas`, `/api/projetos`), com cronograma de
parcelas e métricas livres (rótulo/valor) respectivamente — ver os
`*Service`/`*Controller` correspondentes.

### Assistente (chat com a Claude)

| Método | Rota                    | Descrição                                             |
|--------|-------------------------|--------------------------------------------------------|
| POST   | `/api/assistente/chat`  | `{sessionId, mensagem}` → `{resposta}`                  |

O `AssistenteService` conversa com a API da Claude (`claude-opus-5`) usando
**tool use**: cada tool mapeia 1:1 pra uma operação dos services existentes
(criar/listar/atualizar/excluir despesas, dívidas e projetos, mais o resumo
do mês). O histórico da conversa fica em memória por `sessionId` — reinicia
se o backend reiniciar.

Precisa da variável de ambiente `ANTHROPIC_API_KEY` (gerada em
[console.anthropic.com](https://console.anthropic.com)) antes de subir o
backend:

```bash
export ANTHROPIC_API_KEY=sk-ant-...
```

A key nunca vai pro frontend — todo o tráfego com a Claude passa pelo
backend. Sem a key configurada, o endpoint responde `502` com uma mensagem
explicando o problema (ver `GlobalExceptionHandler`).

## Rodando o frontend

```bash
cd frontend
npm start   # ng serve, http://localhost:4200
```

Rotas: `/dashboard` (padrão), `/despesas`, `/dividas`, `/projetos`,
`/assistente`. CORS liberado só pra `localhost:4200` em `WebConfig`.

## Próximos passos sugeridos

1. Autenticação (hoje a API está aberta).
2. Migrations versionadas (Flyway/Liquibase) em vez de `ddl-auto=update`.
3. Remover os seeders quando o banco tiver dados reais.
4. Storage externo pra nota fiscal se os anexos crescerem muito (hoje fica
   como `bytea` na própria tabela `despesa`, ok pra uso pessoal).
