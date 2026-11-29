# Fase 5 — Servidor e Ranking Global

Servidor Spring Boot independente responsável pela autenticação de jogadores, registro de partidas e ranking global
do projeto **Resgate Orbital**, implementado conforme [docs/CONTRATO_API.md](../../docs/CONTRATO_API.md).

Documentação completa dos endpoints, exemplos `curl` e limitações: [docs/API.md](docs/API.md).

## Requisitos

- Java 17 (JDK 17)
- Gradle Wrapper 9.8.2 (incluído em `servidor/`)

## Variáveis de ambiente

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `MISSAOMARTE_JWT_SEGREDO` | **Sim** | _(nenhum)_ | Segredo HMAC-SHA256 (mínimo 32 bytes) para assinar tokens JWT |
| `MISSAOMARTE_DADOS` | Não | `./dados/resgateorbital` | Caminho do arquivo de banco H2 (fora do Git) |
| `PORT` | Não | `8080` | Porta HTTP do servidor |

O servidor recusa iniciar se `MISSAOMARTE_JWT_SEGREDO` não estiver definida.

## Build e testes

Na pasta `fases/fase-5-servidor-ranking/servidor`:

```bash
./gradlew build
./gradlew test
```

No Windows (PowerShell):

```powershell
.\gradlew.bat build
.\gradlew.bat test
```

## Como executar

### Linux / macOS / Git Bash

```bash
cd fases/fase-5-servidor-ranking/servidor
MISSAOMARTE_JWT_SEGREDO="segredo-ficticio-para-sessao-local-32chars" ./gradlew bootRun
```

### Windows (PowerShell)

```powershell
cd fases\fase-5-servidor-ranking\servidor
$env:MISSAOMARTE_JWT_SEGREDO="segredo-ficticio-para-sessao-local-32chars"
.\gradlew.bat bootRun
```

## Endpoints disponíveis

- `POST /api/auth/registro` — cadastra usuário (3–20 caracteres alfanuméricos/`_`, senha ≥ 8 caracteres com hash BCrypt)
- `POST /api/auth/login` — autentica e emite token JWT (`Authorization: Bearer <token>`)
- `POST /api/partidas` — registra uma partida do jogador autenticado (`201`)
- `GET /api/partidas/minhas` — lista o histórico de partidas do jogador autenticado
- `GET /api/ranking` — consulta o ranking global público (com `limite` até 50 e filtros opcionais)
- `GET /api/saude` — verificação de saúde (`{"status": "ok"}`)
