# 📒 Agenda Telefônica — Projeto Integrador II-A

> **PUC Goiás — Análise e Desenvolvimento de Sistemas (EaD)**

Este é o nosso projeto da disciplina! É uma aplicação em **Java** que guarda e
gerencia contatos telefônicos fazendo o famoso **CRUD** (Criar, Ler, Atualizar e
Apagar). Os contatos ficam salvos de verdade num banco de dados **PostgreSQL**,
e a conversa entre o Java e o banco acontece pelo **JDBC**.

A ideia é simples: rodar o programa, aparecer um menu no terminal e ir escolhendo
as opções para mexer nos contatos. 😄

---

## 1. 🎯 O que a aplicação faz

Cada contato tem **nome**, **telefone** e **e-mail**. Pelo menu do console dá pra:

| Opção | O que faz                     | CRUD       |
|:-----:|-------------------------------|------------|
| 1     | Adicionar um novo contato     | **C**reate |
| 2     | Listar todos os contatos      | **R**ead   |
| 3     | Buscar um contato pelo nome   | **R**ead   |
| 4     | Atualizar um contato          | **U**pdate |
| 5     | Remover um contato existente  | **D**elete |
| 0     | Sair do programa              | —          |

> 💡 A proposta pedia os métodos `adicionarContato`, `removerContato`,
> `buscarContato` e `listarContatos`. Como o objetivo fala em **"CRUD completo"**,
> também criamos o **Atualizar** (`atualizarContato`) para fechar o **U**pdate.

---

## 2. 🗂️ Estrutura do projeto

```
agenda-telefonica/
├── src/
│   ├── Contato.java            # Etapa I  - o modelo (nome, telefone, email)
│   ├── ConexaoBD.java          # a conexão JDBC com o PostgreSQL
│   ├── AgendaTelefonica.java   # Etapa II - os métodos do CRUD (SQL)
│   └── AgendaTeste.java        # Etapa III - o main + o menu
├── lib/
│   └── postgresql-42.7.4.jar   # driver JDBC do PostgreSQL
├── sql/
│   └── agenda.sql              # dump do banco já populado (entregável)
├── Dockerfile                  # receita pra montar a imagem do app Java
├── docker-compose.yml          # sobe o banco + o app juntos (jeito fácil)
├── compilar-e-rodar.sh         # script Linux / macOS (jeito manual)
├── compilar-e-rodar.bat        # script Windows (jeito manual)
└── README.md                   # este arquivo :)
```

---

## 3. 🐳 Rodando com Docker Compose (jeito recomendado)

A forma **mais prática e profissional** de executar o projeto é com Docker Compose.
Elimina a necessidade de instalar Java 17, PostgreSQL e configurar variáveis de ambiente
na máquina local — tudo roda isolado em containers.

### Arquitetura do Docker Compose

O arquivo [`docker-compose.yml`](docker-compose.yml) define **dois serviços**:

| Serviço | Imagem | Função | Porta |
|---------|--------|--------|-------|
| `banco` | `postgres:16` | Banco de dados PostgreSQL com tabela `contatos` | 5432 |
| `app` | (build from Dockerfile) | Aplicação Java com menu interativo | — |

**Características importantes:**

- ✅ O banco é criado automaticamente com dados de exemplo ([`sql/agenda.sql`](sql/agenda.sql))
- ✅ O serviço `app` só inicia depois que o banco está **saudável** (`service_healthy`)
- ✅ A conexão entre os containers usa o hostname `banco` (DNS interno do Docker)
- ✅ Os dados persistem em um volume mesmo após desligar os containers
- ✅ Variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`) já estão configuradas

### Passo 1 — Subir o banco de dados

Dentro da pasta `agenda-telefonica/`, execute:

```bash
docker compose up -d banco
```

Isso:
- Baixa a imagem PostgreSQL 16 (se não tiver localmente)
- Cria e inicia o container `banco`
- Executa o script `sql/agenda.sql` para criar a tabela e popular os dados iniciais
- Roda em background (`-d`)

### Passo 2 — Rodar a aplicação

Execute a aplicação de forma interativa (necessário para o menu funcionar):

```bash
docker compose run --rm app
```

Isso:
- Compila o código Java (via `Dockerfile`)
- Inicia um novo container `app` com stdin/tty conectado ao seu terminal
- Exibe o menu interativo da Agenda Telefônica
- Remove o container ao sair (`--rm`)

Agora você pode navegar no menu e testar todas as operações CRUD. ✅

### Passo 3 — Encerrar a execução

Quando terminar:

```bash
docker compose down
```

Isso:
- Para e remove os containers
- **Preserva** os dados no volume (próxima execução começa com os dados modificados)

Para resetar tudo e começar do zero:

```bash
docker compose down -v
```

> O `-v` remove também os volumes persistentes, apagando todos os dados do banco.

### Debugando problemas com Docker

Se o banco não conectar ou o app não rodar:

```bash
# Ver status dos containers
docker compose ps

# Ver logs do PostgreSQL
docker compose logs banco

# Ver logs da aplicação
docker compose logs app

# Executar comandos no banco manualmente
docker compose exec banco psql -U postgres -d agenda -c "SELECT * FROM contatos;"
```

---

## 4. 🛠️ Rodando sem Docker (instalação local)

Alternativa para quem prefere executar direto na máquina ou trabalhar em um ambiente
de produção real. Requer configuração manual de dependências.

### Pré-requisitos

- **JDK 17 ou superior** — comandos `java` e `javac` acessíveis no terminal/prompt
- **PostgreSQL 12+** — servidor rodando localmente ou remotamente
- Driver JDBC — já incluído em `lib/postgresql-42.7.4.jar`

### Passo 1 — Preparar o banco de dados

Conecte-se ao PostgreSQL e execute:

```bash
# Criar banco de dados
psql -U postgres -c "CREATE DATABASE agenda;"

# Importar schema e dados de exemplo
psql -U postgres -d agenda -f sql/agenda.sql

# Verificar se a tabela foi criada
psql -U postgres -d agenda -c "SELECT * FROM contatos;"
```

### Passo 2 — Configurar conexão com o banco

**Padrão da aplicação:**
- Host: `localhost`
- Porta: `5432`
- Banco: `agenda`
- Usuário: `postgres`
- Senha: `postgres`

Se a sua configuração for diferente, configure via **variáveis de ambiente** (recomendado):

```bash
# Linux / macOS
export DB_URL="jdbc:postgresql://SEU_HOST:5432/agenda"
export DB_USER="seu_usuario"
export DB_PASSWORD="sua_senha"

# Windows (Prompt)
set DB_URL=jdbc:postgresql://SEU_HOST:5432/agenda
set DB_USER=seu_usuario
set DB_PASSWORD=sua_senha
```

Ou edite diretamente em [`src/ConexaoBD.java`](src/ConexaoBD.java) (linhas 10-12).

### Passo 3 — Compilar e executar

**Opção A: Scripts automatizados (recomendado)**

- **Linux / macOS:**
  ```bash
  bash compilar-e-rodar.sh
  ```

- **Windows:** Duplo clique em `compilar-e-rodar.bat` (ou execute no Prompt de Comando)

**Opção B: Comandos manuais**

```bash
# Criar diretório para classes compiladas
mkdir -p bin

# Compilar (Linux/macOS — note o ':' no classpath)
javac -cp "lib/postgresql-42.7.4.jar" -d bin src/*.java

# Executar (Linux/macOS)
java -cp "bin:lib/postgresql-42.7.4.jar" AgendaTeste

# Compilar e executar no Windows (`;` no classpath)
javac -cp "lib\postgresql-42.7.4.jar" -d bin src\*.java
java -cp "bin;lib\postgresql-42.7.4.jar" AgendaTeste
```

### Os scripts de compilação e execução

#### Script Linux/macOS: [`compilar-e-rodar.sh`](compilar-e-rodar.sh)

```bash
#!/usr/bin/env bash
# Script para compilar e executar a Agenda Telefonica (Linux / macOS).
set -e  # Para na primeira linha com erro

DIR="$(cd "$(dirname "$0")" && pwd)"  # Obtém o diretório do script
cd "$DIR"  # Muda para aquele diretório

JAR="lib/postgresql-42.7.4.jar"  # Referência curta do driver

echo ">> Compilando..."
mkdir -p bin  # Cria a pasta bin se não existir
javac -cp "$JAR" -d bin src/*.java  # Compila todos os .java

echo ">> Executando..."
# No Linux/macOS, o separador de classpath é ':'
java -cp "bin:$JAR" AgendaTeste  # Executa a classe principal
```

**O que acontece:**
1. `set -e` — Se qualquer comando falhar, o script inteiro para (segurança)
2. Obtém o diretório do script (funciona independente de onde foi chamado)
3. Cria a pasta `bin/` se não existir
4. **Compila** todos os arquivos `.java` de `src/` para `bin/`
5. **Executa** a classe `AgendaTeste` com o classpath correto

#### Script Windows: [`compilar-e-rodar.bat`](compilar-e-rodar.bat)

```batch
@echo off
REM Script para compilar e executar a Agenda Telefonica (Windows).
REM Uso: clique duas vezes ou execute "compilar-e-rodar.bat"

cd /d "%~dp0"  REM Muda para o diretório do script (mesmo em outras unidades)

set JAR=lib\postgresql-42.7.4.jar  REM Referência curta do driver

echo ^>^> Compilando...
if not exist bin mkdir bin  REM Cria a pasta bin se não existir
javac -cp "%JAR%" -d bin src\*.java  REM Compila todos os .java
if errorlevel 1 goto fim  REM Se houver erro, pula para 'fim'

echo ^>^> Executando...
REM No Windows, o separador de classpath é ';'
java -cp "bin;%JAR%" AgendaTeste  REM Executa a classe principal

:fim  REM Rótulo para pular quando há erro
pause  REM Mantém a janela aberta para ler a mensagem
```

**O que acontece:**
1. `@echo off` — Não mostra os comandos sendo executados (só o output)
2. `cd /d "%~dp0"` — Muda para o diretório do script (funciona com outras unidades também)
3. Cria a pasta `bin/` se não existir
4. **Compila** todos os arquivos `.java` de `src/` para `bin/`
5. Se houver erro na compilação, pula para `:fim` e não tenta executar
6. **Executa** a classe `AgendaTeste`
7. `pause` — Mantém a janela do Prompt aberta para você ver o resultado

### Diferenças importantes entre os ambientes

| Aspecto | Docker Compose | Linux/macOS | Windows |
|---------|---|---|---|
| **Isolamento** | ✅ Completo (containers) | ❌ Máquina local | ❌ Máquina local |
| **Instalação necessária** | Docker + Compose | JDK 17 + PostgreSQL | JDK 17 + PostgreSQL |
| **Separador classpath** | — | `:` (dois-pontos) | `;` (ponto-e-vírgula) |
| **Reprodutibilidade** | ✅ Sempre igual | ⚠️ Depende da config local | ⚠️ Depende da config local |
| **Velocidade de startup** | ~5-10s | ~1-2s | ~1-2s |

---

## 5. 🛡️ Tratamento de exceções (critério de avaliação)

A gente cuidou pra aplicação **não quebrar feio** com erros do usuário:

- Digitou **letra no lugar de número** no menu → mostra um aviso e continua.
- **Nome vazio ou contato nulo** → `IllegalArgumentException` com mensagem clara.
- **Contato que não existe** ao buscar/atualizar/remover → avisa direitinho.
- **Erro no banco** (sem conexão, SQL etc.) → `RuntimeException` tratada e exibida.

Outro cuidado importante: todas as consultas usam **`PreparedStatement`**, que
protege contra **SQL Injection**. 🔒

---

## 6. 🎬 Roteiro sugerido para o vídeo

Mostre o **CRUD completo** explicando como se fosse pra um colega novo no projeto:

1. Mostre o banco e o `agenda.sql` (a estrutura + os dados).
2. Suba tudo com Docker (`docker compose up -d banco` e `docker compose run --rm app`).
3. **Listar** (opção 2) — aparecem os contatos já cadastrados.
4. **Adicionar** (opção 1) — cadastre um contato novo e liste de novo.
5. **Buscar** (opção 3) — procure pelo nome.
6. **Atualizar** (opção 4) — mude o telefone/e-mail.
7. **Remover** (opção 5) — apague um contato e liste pra comprovar.
8. Pra fechar, mostre no banco (`SELECT * FROM contatos;`) que as mudanças
   ficaram salvas de verdade. 💪
