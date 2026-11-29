# Resgate Orbital

Evolução incremental do projeto **Missão Marte Unifor** para a disciplina de Projetos de Arquiteturas de Sistemas
(Java 17, libGDX, Spring Boot e Android).

O jogador inicia dentro da nave, recebe missões de transporte, resgate e evacuação, decola, atravessa o espaço
desviando de asteroides, pousa em regiões de Marte, luas e na Estação Orbital, resgata profissionais a pé e melhora a
nave ao longo da campanha.

## Equipe (Grupo 04 — 2026)

| Integrante | GitHub | Foco principal |
|---|---|---|
| Carlos Levir | [@carloslevi00-lang](https://github.com/carloslevi00-lang) | Gestão, PRs, servidor Spring Boot, áudio, deploy e documentação |
| Lucas Bandeira | [@LucasBandeiraa](https://github.com/LucasBandeiraa) | Domínio, arquitetura em camadas, Gradle, testes e evolução de regras |
| Miguel | [@MiguelitioDev](https://github.com/MiguelitioDev) | Assets 3D/retratos, libGDX, interface 3D, cliente HTTP e Android |

## Gestão do projeto

- **Quadro Kanban (GitHub Project):** https://github.com/users/carloslevi00-lang/projects/1
- **Issues e Milestones:** organizadas de `Fase 0` a `Fase 7` e `Final`, com labels `tipo:analise`,
  `tipo:desenvolvimento`, `tipo:teste` e `tipo:documentacao`.

## Estrutura do repositório

```text
/
├─ README.md                       visão geral do projeto e instruções
├─ docs/                           design do jogo, contratos (domínio e API), decisões e relatórios
├─ assets/                         modelos 3D, retratos e áudios gerados pela equipe
├─ tools/                          programas Java de verificação e geração de assets
├─ .github/                        workflow de CI e template de pull request
└─ fases/                          cada fase é um projeto independente que compila sozinho
   ├─ fase-0-console/              jogo inicial em console Java
   ├─ fase-1-refatoracao/          separação em camadas (SOLID/GRASP) e padrões de projeto
   ├─ fase-2-gradle/               build Gradle Wrapper e testes JUnit 5
   ├─ fase-3-libgdx/               estrutura base libGDX (core + lwjgl3)
   ├─ fase-4-interface-3d/         jogo completo em 3D low-poly
   ├─ fase-5-servidor-ranking/     servidor Spring Boot + cliente integrado ao ranking global
   ├─ fase-6-android/              módulo Android com controles por toque + servidor publicável
   └─ fase-7-evolucao-livre/       melhoria própria integrada e testada
```

## Documentação de referência

- [Design do Jogo](docs/DESIGN_DO_JOGO.md)
- [Contrato do Domínio e Aplicação](docs/CONTRATO_DOMINIO.md)
- [Contrato da API do Ranking](docs/CONTRATO_API.md)

## Verificações rápidas

Na raiz do repositório, com JDK 17:

```bash
java tools/Verificar.java
```

Os sons são gerados por `java tools/audio/GeradorDeSons.java`.

As instruções detalhadas de build e execução de cada etapa ficam no `README.md` de cada pasta em `fases/` conforme
forem entregues.
