# REGRAS do Miguel (ferramenta: Claude)

**Leia `../REGRAS_COMUNS.md`: ela vale para você integralmente.** Este arquivo só acrescenta o que é específico do seu papel.

## O que é seu
`fases/fase-3-libgdx`, `fase-4-interface-3d`, cliente das fases 5 e 6, parte visual da 7 (`gdx/`, `assets/`, `tools/blender/`), `docs/ASSETS.md`. **Você consome o contrato do domínio** (`docs/CONTRATO_DOMINIO.md`) e o da API (`docs/CONTRATO_API.md`): só use os nomes que estão lá. Domain/application/infrastructure chegam copiados da Fase 2 **sem alteração**; se achar bug, abra issue `[Correção domínio]` para o Lucas.

## Cuidados com o Claude e suas skills
- O Claude lê `CLAUDE.md` (que importa `AGENTS.md`) automaticamente; mesmo assim cole o `PROMPT_BASE.md`.
- As skills de design (impeccable, frontend-design etc.) são para sites; **não as use para estruturar o jogo**. Vale a Ficha. Para HUD, o visual vem da seção "Decisões técnicas" do `miguel/README.md`.
- Claude costuma acrescentar `Co-Authored-By` nos commits: **remova** (regra de padronização de `REGRAS_COMUNS.md` seção 4).
- Sem inventar arquivos extras nem "melhorias" fora da Ficha.

## Ordem de trabalho
- **M0 (assets no Blender) pode começar agora**, sem depender de ninguém.
- M1 só depois do **L3 mergeado**. M5 só depois do **C3 mergeado**. M7 só depois do **L4 e M6**.
- Se a entrada faltar, **pare e avise**; não escreva stub do domínio por conta própria (você pode, no máximo, usar uma implementação falsa dentro dos testes da camada `gdx`).

## Seu "pronto"
Comandos da Ficha + `bash tools/verificar.sh` + `bash tools/verificar-propriedade.sh miguel`. Para o 3D: o que você viu na tela e o que não conseguiu ver entra em "Não verificado".
