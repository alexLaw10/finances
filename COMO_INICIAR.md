# Como iniciar o Sistema Financeiro

Manual rápido pra subir o app do zero. Precisa de **2 terminais** — backend
e frontend ficam rodando em foreground (travam o terminal enquanto ativos).

## 0. Pré-requisitos: variáveis de ambiente

O backend não sobe sem essas duas — nenhuma das duas fica em arquivo do
projeto, só na variável de ambiente do seu shell (**uma vez só**):

```bash
echo 'export ANTHROPIC_API_KEY="sua-key-aqui"' >> ~/.zshrc
echo 'export JWT_SECRET="sua-string-aleatoria-longa-aqui"' >> ~/.zshrc
source ~/.zshrc
```

- `ANTHROPIC_API_KEY`: pega em [console.anthropic.com](https://console.anthropic.com)
  (aba Billing precisa ter crédito) — pro assistente de chat funcionar.
- `JWT_SECRET`: qualquer string longa e aleatória (ex: `openssl rand -hex 32`)
  — assina o login. **Trocar o valor derruba todo mundo logado** (o cookie
  de quem já tá logado vira inválido), então defina uma vez e não mexa mais.

## 1. PostgreSQL

```bash
pg_isready
```

Se não responder "accepting connections":

```bash
brew services start postgresql@18
```

## 2. Backend (terminal 1)

```bash
cd /Users/alexjunior/Documents/projetos/financeiro/backend
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw spring-boot:run
```

Sobe em `http://localhost:8080`. Espera aparecer `Started DespesasApiApplication`.
`Ctrl+C` pra parar.

## 3. Frontend (terminal 2)

```bash
cd /Users/alexjunior/Documents/projetos/financeiro/frontend
npm start
```

Sobe em `http://localhost:4200`. `Ctrl+C` pra parar.

> ⏱️ Às vezes o `ng serve` demora bastante pra compilar (contenção de I/O
> do host) — se ficar parado em "Building..." por um tempo, é normal,
> só esperar.

## 4. Login

O app agora pede autenticação. Acesse `http://localhost:4200`, ele
redireciona pro login sozinho. Usa a conta já cadastrada, ou "Criar conta"
pra uma nova (dados de cada conta ficam isolados).

---

## Problemas comuns

**Backend não sobe / porta 8080 ocupada** — provavelmente uma instância
antiga ainda rodando:
```bash
pkill -9 -f DespesasApiApplication
pkill -9 -f "spring-boot:run"
```

**Mudei uma dependência no `pom.xml` e o backend não reflete** — o
`spring-boot-devtools` só faz *hot-restart* pra mudanças de código-fonte,
não pra dependências novas no Maven. Precisa matar o processo (comando
acima) e rodar `./mvnw spring-boot:run` de novo do zero.

**Assistente responde erro de "credit balance too low"** — a
`ANTHROPIC_API_KEY` está válida mas sem crédito. Resolve em
[console.anthropic.com/settings/billing](https://console.anthropic.com/settings/billing).

**Frontend com erro estranho depois de puxar mudanças** — limpa o cache
do Angular:
```bash
rm -rf frontend/.angular/cache
```

## Onde ficam os dados

Tudo no Postgres local, banco `financeiro`, sem senha (usuário do SO). Pra
inspecionar direto:
```bash
psql -U alexjunior -d financeiro
```
