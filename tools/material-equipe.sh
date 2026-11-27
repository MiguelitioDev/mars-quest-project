#!/usr/bin/env bash
# Material interno da equipe (prompts, fichas, planos). Fica no computador de cada integrante, mas NÃO no
# repositório que o professor vê. Rode da raiz do repositório com Git Bash:
#
#   bash tools/material-equipe.sh guardar    copia o material para .material-equipe/ (ignorado pelo Git)
#   bash tools/material-equipe.sh restaurar  devolve ao projeto o que estiver faltando
#   bash tools/material-equipe.sh limpeza    (só o PRIMEIRO a commitar) tira o material do Git e cria o commit
#   bash tools/material-equipe.sh atualizar  guardar + git pull --rebase + restaurar (use no lugar de git pull)
#
# Importante: quando alguém remove os arquivos do repositório, um "git pull" comum APAGA esses arquivos do seu
# computador. Por isso use sempre "atualizar" e rode "guardar" logo depois de clonar.
set -u
cd "$(dirname "$0")/.." || exit 1

LISTA=(equipe AGENTS.md CLAUDE.md PLANO_DO_PROJETO.md BACKLOG_ISSUES.md LEIA-ME-EQUIPE.md)
COPIA=".material-equipe"
MARCA="# --- material interno da equipe (não vai para o professor) ---"

guardar() {
  mkdir -p "$COPIA"
  for item in "${LISTA[@]}"; do
    [ -e "$item" ] || continue
    rm -rf "${COPIA:?}/$item"
    cp -a "$item" "$COPIA/$item"
  done
  echo "OK: material guardado em $COPIA/ (fora do Git)."
}

restaurar() {
  [ -d "$COPIA" ] || { echo "Nada a restaurar: $COPIA/ não existe. (Se os arquivos sumiram, peça uma cópia a quem ainda tem.)"; return 1; }
  for item in "${LISTA[@]}"; do
    if [ -e "$COPIA/$item" ] && [ ! -e "$item" ]; then
      cp -a "$COPIA/$item" "$item"
      echo "restaurado: $item"
    fi
  done
  echo "OK: material restaurado."
}

limpeza() {
  git rev-parse --is-inside-work-tree >/dev/null 2>&1 || { echo "Rode dentro do repositório clonado."; return 1; }
  if [ "$(git branch --show-current)" != "main" ]; then
    echo "A limpeza é feita na branch main. Rode: git switch main"; return 1
  fi
  if [ -n "$(git status --porcelain)" ]; then
    echo "Há alterações não commitadas. Faça commit ou guarde-as antes da limpeza."; return 1
  fi
  guardar || return 1
  git pull --rebase -q || { echo "Falha no git pull --rebase; resolva antes."; return 1; }
  if [ -z "$(git ls-files -- "${LISTA[@]}" 2>/dev/null)" ]; then
    echo "A limpeza já foi feita por outra pessoa. Rode: bash tools/material-equipe.sh atualizar"; return 0
  fi
  git rm -r -q --cached -- "${LISTA[@]}" 2>/dev/null
  if ! grep -qF "$MARCA" .gitignore; then
    { echo ""; echo "$MARCA"; echo ".material-equipe/"; for item in "${LISTA[@]}"; do echo "/$item"; done; } >> .gitignore
  fi
  git add .gitignore
  git commit -q -m "chore: remove material interno da equipe do repositório" \
    && echo "OK: commit criado. Os arquivos continuam no seu computador (agora ignorados). Agora rode: git push"
}

atualizar() {
  guardar || return 1
  git pull --rebase || return 1
  restaurar
}

case "${1:-}" in
  guardar) guardar ;;
  restaurar) restaurar ;;
  limpeza) limpeza ;;
  atualizar) atualizar ;;
  *) sed -n '2,12p' "$0"; exit 2 ;;
esac
