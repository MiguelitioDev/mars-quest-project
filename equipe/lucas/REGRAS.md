# REGRAS do Lucas (ferramenta: Codex)

**Leia `../REGRAS_COMUNS.md`: ela vale para você integralmente.** Este arquivo só acrescenta o que é específico do seu papel.

## O que é seu
`fases/fase-0-console`, `fase-1-refatoracao`, `fase-2-gradle`; regras da Fase 7; `docs/CONTRATO_DOMINIO.md`, `decisoes.md`, `padroes-aplicados.md`, `perguntas-apresentacao.md`. **Você implementa o contrato do domínio**: os nomes de `docs/CONTRATO_DOMINIO.md` são obrigatórios e exatos, pois o Miguel programa o 3D contra eles.

## Cuidados com o Codex
- O Codex lê `AGENTS.md` da raiz automaticamente. Mesmo assim cole o `PROMPT_BASE.md` no início da sessão.
- Se ele sugerir reorganizar pacotes, trocar nomes ou criar "módulos utilitários" fora da Ficha: recuse. A estrutura da Ficha e do contrato é fixa.
- Ele costuma comitar junto e/ou adicionar rodapé de coautor: commite por conta própria, com as mensagens exatas da Ficha, uma ideia por commit.
- Não deixe a IA "melhorar" o contrato. Se achar que algo no contrato está errado, abra issue e avise o Miguel antes de mudar qualquer assinatura.

## Ordem de trabalho (independente do Carlos)
L1a → L1b → L2 → L3 (nessa ordem, sem pular) → esperar M6 e C4 → L4 → L5. Você não depende de nada do Carlos de L1a a L3. **Avise o Miguel assim que o L3 for mergeado.**

## Seu "pronto"
Os mesmos comandos de verificação da Ficha de cada sprint passando, mais `bash tools/verificar.sh` e `bash tools/verificar-propriedade.sh lucas`.
