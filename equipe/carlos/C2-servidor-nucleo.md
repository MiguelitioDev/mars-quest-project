# C2 — Servidor: núcleo, usuários e autenticação (issues 20, 21)

**Objetivo:** servidor Spring Boot independente com cadastro, login (senha com hash) e token. Pasta: `fases/fase-5-servidor-ranking/servidor/`. Branch: `feat/fase-05-servidor-nucleo`. Contrato: `docs/CONTRATO_API.md` (não mude sem avisar o Miguel).

## Prompt
```text
Tarefa (Fase 5, Sprint C2): criar em fases/fase-5-servidor-ranking/servidor/ um servidor Spring Boot INDEPENDENTE (não depende de nenhum código do cliente), Java 17, Gradle Wrapper, seguindo EXATAMENTE docs/CONTRATO_API.md para as rotas /api/auth/registro, /api/auth/login e /api/saude.

Faça:
1. Projeto Gradle com Spring Boot (use a versão estável mais recente compatível com Java 17; confira em start.spring.io), Web, Validation, Security (ou verificação de token equivalente), Data JPA e H2 em arquivo (caminho por variável de ambiente MISSAOMARTE_DADOS, com padrão local fora do Git).
2. Camadas: controller → service → repository. Entidades JPA NUNCA saem na API: use DTOs (records) de entrada e saída.
3. Senha com hash (BCrypt). Nunca logar nem retornar senha ou token. Regras de validação do contrato (usuário 3–20, senha mínimo 8, usuário único → 409).
4. Token (JWT) assinado com segredo vindo SOMENTE de MISSAOMARTE_JWT_SEGREDO; se faltar, falhar ao subir com mensagem clara (sem valor padrão no código). Expiração configurável. Validar token em filtro/interceptor.
5. Tratamento global de erros no formato do contrato (códigos VALIDACAO, NAO_AUTENTICADO, CONFLITO, ERRO_INTERNO, sem stack trace na resposta).
6. Testes (JUnit 5 + Spring Test/MockMvc): registro ok, usuário duplicado, validação, login ok, login errado, rota protegida sem token, token inválido/expirado. Testes usam segredo fictício definido no próprio teste.
7. .gitignore garantindo que arquivos de dados e propriedades locais não sejam versionados.
Rode ./gradlew test e ./gradlew bootRun (com a variável definida só na sessão) e mostre o resultado real, incluindo um curl de registro e login com dados de teste. Commits pequenos, um por camada.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `chore(servidor): cria projeto Spring Boot com Gradle e H2`
2. `feat(servidor): adiciona entidade Usuario, repositório e DTOs`
3. `feat(servidor): registro de usuário com validação e senha em hash`
4. `feat(servidor): login e emissão de token JWT`
5. `feat(servidor): filtro de autenticação por token`
6. `feat(servidor): tratamento global de erros padronizado`
7. `test(servidor): cobre registro, login e autorização`

## Critérios de aceite
- [ ] Rotas do contrato funcionando; erros no formato padronizado.
- [ ] Senha só em hash; nada de segredo no código/logs; servidor não sobe sem `MISSAOMARTE_JWT_SEGREDO`.
- [ ] Nenhuma entidade JPA na resposta.
- [ ] `./gradlew test` passa.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** `docs/CONTRATO_API.md`; JDK 17.
- **Saídas exatas:** `fases/fase-5-servidor-ranking/servidor/` com `settings.gradle`, `build.gradle`, wrapper 9.8.2, pacote `br.unifor.resgateorbital.servidor` com subpacotes `controller`, `service`, `repository`, `dto`, `dominio` (entidades JPA), `seguranca`, `erro`; classes `AuthController`, `AuthService`, `UsuarioRepository`, `Usuario`, `RegistroRequest`, `LoginRequest`, `RegistroResponse`, `LoginResponse`, `JwtService`, `FiltroDeToken`, `ErroPadrao`, `TratadorGlobalDeErros`, `SaudeController`; testes `AuthControllerTest`, `JwtServiceTest`; `.gitignore` do servidor; `fases/fase-5-servidor-ranking/README.md` mínimo (requisitos e comandos do servidor; o Miguel documenta o cliente em `cliente/README.md`).
- **Verificação (colar saída):** `./gradlew test` · com `MISSAOMARTE_JWT_SEGREDO` definido só na sessão: `./gradlew bootRun` e `curl` de registro, login e `/api/saude` com dados fictícios · subir **sem** a variável e mostrar a falha com mensagem clara · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-5-servidor-ranking/servidor/` e `fases/fase-5-servidor-ranking/README.md`.
- **Parar e avisar se:** o contrato precisar mudar (não mude sozinho) ou se a versão do Spring Boot da lista não compilar com Java 17.
- **Branch:** `feat/fase-05-servidor-nucleo`
