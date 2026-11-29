# Documentação da API — Servidor de Ranking (Resgate Orbital)

API REST em Spring Boot 4.1.2 (Java 17) que implementa integralmente o contrato
[docs/CONTRATO_API.md](../../../docs/CONTRATO_API.md).

- **Base local:** `http://localhost:8080`
- **Formato:** JSON (`application/json`), UTF-8
- **Autenticação:** JWT no cabeçalho `Authorization: Bearer <token>`

## Variáveis de ambiente

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `MISSAOMARTE_JWT_SEGREDO` | **Sim** | _(nenhum)_ | Segredo HMAC-SHA256 (mínimo 32 bytes) para assinar tokens JWT |
| `MISSAOMARTE_DADOS` | Não | `./dados/resgateorbital` | Caminho do arquivo de banco H2 (fora do Git) |
| `PORT` | Não | `8080` | Porta HTTP de escuta do servidor |

O servidor não inicia se `MISSAOMARTE_JWT_SEGREDO` estiver ausente ou tiver menos de 32 bytes.

## Valores de domínio aceitos

- `dificuldade`: `FACIL`, `NORMAL`, `DIFICIL`
- `local`: `BASE_ARES`, `OLYMPUS_MONS`, `VALLES_MARINERIS`, `POLO_SUL`, `PLANICIE_HELLAS`, `FOBOS`, `DEIMOS`,
  `ESTACAO_ORBITAL`
- `tipoMissao`: `TRANSPORTE`, `RESGATE`, `EVACUACAO`

## Endpoints e exemplos com `curl` (dados fictícios)

### 1. Verificação de saúde (`GET /api/saude`, público)

```bash
curl -s http://localhost:8080/api/saude
```

Resposta `200 OK`:

```json
{ "status": "ok" }
```

### 2. Cadastro de jogador (`POST /api/auth/registro`, público)

Regras: `usuario` de 3 a 20 caracteres (`A-Z`, `a-z`, `0-9`, `_`), único; `senha` com mínimo de 8 caracteres
(armazenada apenas como hash BCrypt, nunca retornada nem registrada em log).

```bash
curl -s -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"usuario":"ana_exemplo","senha":"sua-senha-ficticia"}'
```

Resposta `201 Created`:

```json
{ "id": 1, "usuario": "ana_exemplo" }
```

### 3. Login (`POST /api/auth/login`, público)

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usuario":"ana_exemplo","senha":"sua-senha-ficticia"}'
```

Resposta `200 OK`:

```json
{ "token": "<token-ficticio>", "expiraEmSegundos": 3600 }
```

### 4. Registrar partida (`POST /api/partidas`, autenticado)

Validações: enums válidos (`dificuldade`, `local`, `tipoMissao`), `pontuacao >= 0`, `passageirosResgatados >= 0`,
`duracaoSegundos > 0`.

```bash
curl -s -X POST http://localhost:8080/api/partidas \
  -H "Authorization: Bearer <token-ficticio>" \
  -H "Content-Type: application/json" \
  -d '{"dificuldade":"NORMAL","local":"POLO_SUL","tipoMissao":"RESGATE","pontuacao":420,"passageirosResgatados":3,"duracaoSegundos":310}'
```

Resposta `201 Created`:

```json
{ "id": 7, "pontuacao": 420, "registradaEm": "2026-12-01T10:00:00Z" }
```

### 5. Histórico do jogador (`GET /api/partidas/minhas`, autenticado)

Retorna apenas as partidas do usuário identificado no token, da mais recente para a mais antiga.

```bash
curl -s http://localhost:8080/api/partidas/minhas \
  -H "Authorization: Bearer <token-ficticio>"
```

Resposta `200 OK`:

```json
[
  {
    "id": 7,
    "dificuldade": "NORMAL",
    "local": "POLO_SUL",
    "tipoMissao": "RESGATE",
    "pontuacao": 420,
    "passageirosResgatados": 3,
    "duracaoSegundos": 310,
    "registradaEm": "2026-12-01T10:00:00Z"
  }
]
```

### 6. Ranking global (`GET /api/ranking`, público)

Parâmetros opcionais:
- `limite`: padrão `10`, mínimo `1`, máximo efetivo `50` (valores acima de 50 são limitados a 50).
- `dificuldade`: filtra por `FACIL`, `NORMAL` ou `DIFICIL`.
- `local`: filtra por um dos 8 locais válidos.
- `tipoMissao`: filtra por `TRANSPORTE`, `RESGATE` ou `EVACUACAO`.

Ordenação: maior `pontuacao` primeiro; em caso de empate, vence o registro com data `registradaEm` mais antiga.

```bash
curl -s "http://localhost:8080/api/ranking?limite=10&dificuldade=NORMAL"
```

Resposta `200 OK`:

```json
[
  {
    "posicao": 1,
    "usuario": "ana_exemplo",
    "pontuacao": 420,
    "dificuldade": "NORMAL",
    "local": "POLO_SUL",
    "tipoMissao": "RESGATE"
  }
]
```

## Formato padrão de erros

Todas as falhas retornam o mesmo envelope JSON:

```json
{
  "codigo": "VALIDACAO",
  "mensagem": "Dados inválidos",
  "campos": [
    { "campo": "senha", "erro": "mínimo de 8 caracteres" }
  ]
}
```

| HTTP | Código | Situação |
|---|---|---|
| `400` | `VALIDACAO` | Corpo malformado, enum desconhecido ou campo/parâmetro fora das regras |
| `401` | `NAO_AUTENTICADO` | Credenciais incorretas, token ausente, inválido ou expirado |
| `404` | `NAO_ENCONTRADO` | Rota ou recurso inexistente |
| `409` | `CONFLITO` | Nome de usuário já cadastrado |
| `500` | `ERRO_INTERNO` | Erro inesperado (sem detalhes internos na resposta) |

## Limitações conhecidas

- **Ausência de validação anti-trapaça no servidor:** o servidor **não executa a lógica da simulação do jogo**. Ele
  valida apenas a autenticação do jogador, os tipos/enums aceitos e os limites básicos dos campos (`pontuacao >= 0`,
  `passageirosResgatados >= 0`, `duracaoSegundos > 0`), não sendo capaz de comprovar se uma pontuação enviada pelo
  cliente foi obtida de forma legítima durante a partida.
- **Banco embarcado:** o uso de H2 em arquivo atende o escopo acadêmico e de demonstração local, mas não substitui
  um SGBD dedicado em cenários de alta concorrência em produção.
