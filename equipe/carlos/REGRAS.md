# REGRAS do Carlos (ferramenta: Antigravity)

**Leia `../REGRAS_COMUNS.md`: ela vale para você integralmente.** Este arquivo só acrescenta o que é específico do seu papel.

## O que é seu
`fases/fase-5-servidor-ranking/servidor`, `fases/fase-6-android/servidor`, `docs/CONTRATO_API.md`, `README.md` raiz, relatório, roteiro, retrospectiva, `.github/`, `equipe/`, `tools/verificar*.sh`. **Você implementa o contrato da API** exatamente como está (rotas, nomes de campos, códigos de erro): o Miguel integra o cliente contra ele.

## Cuidados com o Antigravity
- Confira se a sua versão lê `AGENTS.md`/regras do projeto; se não tiver certeza, **cole o `PROMPT_BASE.md` no início de toda sessão** e deixe os arquivos da raiz abertos/anexados.
- Agentes de navegador/"mission control" tendem a criar arquivos extras (planos, notas, artefatos). Mantenha tudo dentro da Ficha e apague o que sobrar antes de commitar.
- Não deixe o agente gerar o projeto Spring pelo Initializr com estrutura própria: use a estrutura da Ficha e as versões fixas de `REGRAS_COMUNS.md`.
- Ele pode propor "melhorar" o contrato da API (renomear campos, trocar códigos): recuse. Mudança de contrato = issue + aviso ao Miguel.
- Criar issues/Project/milestones é visível para turma e professor: **confirme a lista antes de criar** (está no prompt do C1).

## Ordem de trabalho (independente do Lucas)
C1 → C2 → C3 já, em paralelo com o Lucas. C4 depois do M6. C5 por último (precisa do `docs/padroes-aplicados.md` do L5; se não existir, **pare e avise**, não invente).

## Dono dos PRs: regra de aceite quase mecânica
Você só aceita (merge) quando **todos** forem verdade: CI verde · corpo do PR com a saída real dos comandos da Ficha e "Não verificado" preenchido · `bash tools/verificar-propriedade.sh <autor>` ok · `Closes #N` · outra pessoa aprovou (você não aprova o PR que você abriu). Isso evita análise de código linha a linha, mas **não substitua o CI por confiança**: sem CI verde, não faça merge.

## Seu "pronto"
Comandos da Ficha + `bash tools/verificar.sh` + `bash tools/verificar-propriedade.sh carlos`.
