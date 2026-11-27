#!/usr/bin/env bash
# Confere se a branch atual só altera arquivos permitidos ao autor (tabela em equipe/REGRAS_COMUNS.md, seção 2).
# Uso: bash tools/verificar-propriedade.sh lucas|carlos|miguel   [base=origin/main]
set -u
autor="${1:-}"; base="${2:-origin/main}"
cd "$(dirname "$0")/.." || exit 1
case "$autor" in
  lucas)
    permitido='^(fases/fase-0-console/|fases/fase-1-refatoracao/|fases/fase-2-gradle/|docs/(CONTRATO_DOMINIO|decisoes|padroes-aplicados|perguntas-apresentacao|melhoria|gradle|auditoria)[^/]*\.md$|fases/fase-7-evolucao-livre/README\.md$|fases/fase-7-evolucao-livre/.*/(domain|application)/|fases/fase-7-evolucao-livre/(README|build\.gradle|settings\.gradle|gradlew|gradle/)|fases/fase-7-evolucao-livre/.*/src/test/|fases/fase-7-evolucao-livre/(cliente|servidor)/)' ;;
  miguel)
    permitido='^(fases/fase-3-libgdx/|fases/fase-4-interface-3d/|fases/fase-5-servidor-ranking/cliente/|fases/fase-6-android/cliente/|fases/fase-7-evolucao-livre/.*/(gdx|assets)/|fases/fase-7-evolucao-livre/.*/src/test/.*/gdx/|assets/(modelos|retratos)/|tools/blender/|fases/fase-6-android/README\.md$|docs/ASSETS\.md$|docs/(DESIGN_DO_JOGO|ciclo-de-vida-libgdx|tutorial-interface-3d|android-toque|melhoria-visual)[^/]*\.md$)' ;;
  carlos)
    permitido='^(fases/fase-5-servidor-ranking/(servidor/|README\.md|docs/)|fases/fase-6-android/servidor/|assets/audio/|tools/audio/|README\.md$|\.github/|equipe/|tools/verificar|tools/material-equipe\.sh$|LEIA-ME-EQUIPE\.md$|\.gitignore$|\.editorconfig$|AGENTS\.md$|CLAUDE\.md$|PLANO_DO_PROJETO\.md$|BACKLOG_ISSUES\.md$|docs/(CONTRATO_API|android|ASSETS_AUDIO|relatorio|roteiro-demo|roteiro-apresentacao|retrospectiva|checklist-entrega|checklist-qa|diagramas|dados-de-teste)[^/]*\.(md|pdf)$)' ;;
  *) echo "Uso: $0 lucas|carlos|miguel [base]"; exit 2 ;;
esac
git rev-parse --verify "$base" >/dev/null 2>&1 || { echo "Base '$base' não encontrada (faça git fetch)."; exit 2; }
fora=$(git diff --name-only "$base"...HEAD | grep -vE "$permitido" || true)
if [ -z "$fora" ]; then echo "OK: só há arquivos permitidos para $autor."; exit 0; fi
echo "FALHA: arquivos fora da propriedade de $autor:"; echo "$fora"
echo "Se for correção de domínio, siga a exceção da seção 2 (issue + Lucas). Caso contrário, abra issue para o dono."
exit 1
