# C2 — Servidor: usuários e autenticação

**Objetivo:** servidor Spring Boot independente com cadastro, login (senha com hash) e token.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-05-servidor-nucleo`
- **Issues:** 27, 28
- **Entradas:** `docs/CONTRATO_API.md`; JDK 17.
- **Saídas exatas:**
  - `fases/fase-5-servidor-ranking/servidor/` com `settings.gradle`, `build.gradle`, wrapper 9.8.2, pacote `br.unifor.resgateorbital.servidor` (subpacotes `controller`, `service`, `repository`, `dto`, `dominio`, `seguranca`, `erro`)
  - `AuthController`, `AuthService`, `UsuarioRepository`, `Usuario`, `RegistroRequest`, `LoginRequest`, `RegistroResponse`, `LoginResponse`, `JwtService`, `FiltroDeToken`, `ErroPadrao`, `TratadorGlobalDeErros`, `SaudeController`
  - testes `AuthControllerTest`, `JwtServiceTest` · `.gitignore` do servidor · `fases/fase-5-servidor-ranking/README.md`
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/servidor/` e `fases/fase-5-servidor-ranking/README.md`.
- **Verificação (rodar e colar a saída real):** `./gradlew test` · `./gradlew bootRun` com `MISSAOMARTE_JWT_SEGREDO` só na sessão e `curl` de registro, login e `/api/saude` com dados fictícios · subir sem a variável e mostrar a falha clara · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** o contrato precisar mudar, ou o Spring Boot 4.1.2 não compilar com Java 17.
- **Commits (mensagens exatas, nesta ordem):**
  1. `chore(servidor): cria projeto Spring Boot com Gradle e H2`
  2. `feat(servidor): adiciona entidade, repositório e DTOs de usuário`
  3. `feat(servidor): registro com validação e senha em hash`
  4. `feat(servidor): login e emissão de token`
  5. `feat(servidor): filtro de autenticação por token`
  6. `feat(servidor): erros padronizados e verificação de saúde`
  7. `test(servidor): cobre registro, login e autorização`

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C2-servidor-nucleo.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Crie o servidor independente (não depende de nada do cliente) seguindo exatamente docs/CONTRATO_API.md. H2 em arquivo (MISSAOMARTE_DADOS, padrão local fora do Git). BCrypt; nunca logar nem retornar senha ou token. Segredo do token somente em MISSAOMARTE_JWT_SEGREDO, sem valor padrão. Entidades JPA nunca saem na API. Testes usam valores fictícios definidos no próprio teste.
```
