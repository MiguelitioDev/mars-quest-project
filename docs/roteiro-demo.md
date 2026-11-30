# Roteiro de Demonstração — Resgate Orbital (10 a 15 minutos)

**Tempo-alvo:** 12 a 14 minutos (deixando 1 a 3 minutos de folga para perguntas da banca).
**Integrantes:** Lucas Bandeira (arquitetura, domínio e testes), Miguel (3D, Android e Fase 7), Carlos Levir (servidor, segurança, CI, gestão e entrega).

## Preparação antes de começar (5 minutos antes)

1. Abrir 3 terminais posicionados na raiz de `mars-quest-project/`:
   - **Terminal A (Servidor):** pronto em `fases/fase-5-servidor-ranking/servidor` com `MISSAOMARTE_JWT_SEGREDO` definida só na sessão (nunca mostrar valor real em arquivo).
   - **Terminal B (Jogo):** pronto em `fases/fase-7-evolucao-livre/cliente` (e janela de backup em `fases/fase-2-gradle`).
   - **Terminal C (Verificação/Testes):** pronto na raiz para rodar `java tools/Verificar.java` e `./gradlew test`.
2. Abrir no navegador o repositório no GitHub e o quadro Kanban: https://github.com/users/carloslevi00-lang/projects/1.
3. Deixar `fases/fase-5-servidor-ranking/servidor` **ligado** antes da parte online e confirmar `curl -s http://localhost:8080/api/saude` → `{"status":"ok"}`.

---

## Sequência minuto a minuto

| Bloco | Tempo | Quem fala | O que mostrar ao vivo |
|---|---:|---|---|
| **1. Visão geral e console (Fase 2)** | 0:00 – 2:00 | Lucas | Apresentar a evolução em camadas (Fases 0 → 2): domínio puro sem libGDX, `SessaoDeJogo`, `Campanha`, 8 locais e 10 imprevistos. Rodar rapidamente o roteiro determinístico no console em `fases/fase-2-gradle` (`./gradlew run -q --console=plain --args='--semente 42 --local BASE_ARES --missao RESGATE --dificuldade NORMAL --imprevistos nao' < exemplos/entrada-nucleo.txt`). |
| **2. Jogo 3D da Fase 7** | 2:00 – 6:30 | Miguel | Executar `./gradlew lwjgl3:run` em `fases/fase-7-evolucao-livre/cliente`. Mostrar: (a) **Nova campanha** com a abertura animada em 3D (apaga o progresso salvo); (b) **oficina na pista** e bancada da nave; (c) **armas** (teclas `1`, `2`, `3` e tiro com clique esquerdo ou `R`) contra os ciborgues com barra de vida; (d) entrar em **"Modo apresentação" → capítulo 4** para demonstrar o **chefão** em Olympus Mons; (e) pressionar a tecla **`Y`** para alternar o **clima** (redemoinho, chuva de meteoros, tempestade solar e neve) ao vivo. |
| **3. Servidor ligado (conta e ranking global)** | 6:30 – 9:00 | Carlos | Com o servidor Spring Boot rodando (`GET /api/saude`), abrir no cliente **Conta e servidor**, criar conta ou entrar com credenciais de demonstração (token JWT em memória, senha em hash BCrypt no H2 em arquivo), registrar uma conclusão e exibir o **Ranking global** preenchido. Mostrar brevemente o contrato em `docs/CONTRATO_API.md` e `fases/fase-5-servidor-ranking/docs/API.md`. |
| **4. Servidor desligado (resiliência e modo local)** | 9:00 – 10:00 | Carlos | Parar o servidor no Terminal A (`Ctrl+C`), voltar à tela de **Ranking / Conta** no cliente e demonstrar que a interface **não trava**, exibe o **aviso de servidor indisponível** e mantém o **ranking local** funcionando no modo convidado/offline. |
| **5. Testes automatizados e qualidade** | 10:00 – 12:00 | Lucas e Carlos | Rodar `java tools/Verificar.java` na raiz e mostrar `./gradlew test` (destacando a cobertura de regras puras, cliente 3D, controles de toque da Fase 6, evolução da Fase 7 e segurança/endpoints do servidor). Citar brevemente as limitações honestas documentadas no relatório. |
| **6. Gestão no GitHub Project e fechamento** | 12:00 – 13:30 | Carlos | Mostrar o GitHub Project (colunas `Backlog`, `Em andamento`, `Em revisão`, `Concluído`), milestones `Fase 0` a `Final`, PRs com CI verde e histórico de contribuições dos três integrantes. Abrir para perguntas (13:30 – 15:00). |

---

## Plano B (contingência)

- **Se o 3D ou OpenGL travar no projetor:** alternar para janela menor (`F11` sai da tela cheia) ou executar o roteiro automático de capturas (`-Proteiro=... -Pcapturas=...`) e apresentar o console da Fase 2 + testes JUnit passando.
- **Se a porta `8080` estiver ocupada na máquina da apresentação:** subir o servidor com `PORT=18080` e iniciar o cliente com `-Dresgate.servidor=http://localhost:18080` (ou alterar na tela **Conta e servidor**).
- **Se não houver internet na sala:** o jogo e o servidor funcionam 100% em `localhost`; usar o histórico local (`git log --stat`, `git shortlog -sn --no-merges`) e os documentos em `docs/` para mostrar a gestão.
- **Sobre o celular Android:** mostrar o APK instalado em um aparelho, se houver; ele está na [versão `jogar`](https://github.com/MiguelitioDev/mars-quest-project/releases/tag/jogar) e a janela para compartilhar a tela no Meet é explicada em `docs/COMO_JOGAR.md`. Dizer com clareza o que foi testado: emulador no GitHub (`docs/android-toque.md`) e, só se tiver sido feito, o aparelho físico.
