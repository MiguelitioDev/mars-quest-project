# Contrato da API do ranking (acordado entre Carlos e Miguel)

Base: `http://localhost:8080`. Formato JSON, UTF-8. Mudou algo aqui → abrir issue e avisar os dois.

## Autenticação
| Método | Rota | Corpo | Resposta |
|---|---|---|---|
| POST | `/api/auth/registro` | `{ "usuario": "ana", "senha": "..." }` | `201 { "id": 1, "usuario": "ana" }` |
| POST | `/api/auth/login` | `{ "usuario": "ana", "senha": "..." }` | `200 { "token": "...", "expiraEmSegundos": 3600 }` |

Regras: usuário 3 a 20 caracteres (letras, números, `_`), único; senha mínimo 8 caracteres, guardada só como hash; token no cabeçalho `Authorization: Bearer <token>`.

## Partidas e ranking
| Método | Rota | Auth | Corpo / resposta |
|---|---|---|---|
| POST | `/api/partidas` | sim | `{ "dificuldade": "NORMAL", "local": "POLO_SUL", "tipoMissao": "RESGATE", "pontuacao": 420, "passageirosResgatados": 3, "duracaoSegundos": 310 }` → `201 { "id": 7, "pontuacao": 420, "registradaEm": "2026-12-01T10:00:00Z" }` |
| GET | `/api/partidas/minhas` | sim | `200 [ { id, dificuldade, local, tipoMissao, pontuacao, passageirosResgatados, duracaoSegundos, registradaEm } ]` |
| GET | `/api/ranking?limite=10&dificuldade=NORMAL` | não | `200 [ { posicao, usuario, pontuacao, dificuldade, local, tipoMissao } ]` |
| GET | `/api/saude` | não | `200 { "status": "ok" }` |

`dificuldade`: `FACIL`, `NORMAL`, `DIFICIL`. `local`: `BASE_ARES`, `OLYMPUS_MONS`, `VALLES_MARINERIS`, `POLO_SUL`, `PLANICIE_HELLAS`, `FOBOS`, `DEIMOS`, `ESTACAO_ORBITAL`. `tipoMissao`: `TRANSPORTE`, `RESGATE`, `EVACUACAO`. Mesmos nomes do contrato do domínio.

## Erros (formato único)
```json
{ "codigo": "VALIDACAO", "mensagem": "Dados inválidos", "campos": [ { "campo": "senha", "erro": "mínimo de 8 caracteres" } ] }
```
Códigos: `VALIDACAO` (400), `NAO_AUTENTICADO` (401), `CONFLITO` (409, usuário já existe), `NAO_ENCONTRADO` (404), `ERRO_INTERNO` (500, sem detalhes internos).

## Limitação a documentar
O servidor **não executa a lógica do jogo**, então não verifica se a pontuação enviada pelo cliente é legítima.
