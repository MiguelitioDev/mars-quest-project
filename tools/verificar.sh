#!/usr/bin/env bash
# Verificações estáticas comuns a todas as fases. Rode na raiz do repositório: bash tools/verificar.sh
# Sai com código 1 se algo violar as regras de equipe/REGRAS_COMUNS.md.
set -u
cd "$(dirname "$0")/.." || exit 1
falhas=0
falha() { echo "FALHA: $1"; falhas=$((falhas + 1)); }

[ -d fases ] || { echo "OK: ainda não há pasta fases/"; exit 0; }

# 1. com.badlogic proibido em domain/application/infrastructure
achou=$(grep -rln "com\.badlogic" fases --include=*.java 2>/dev/null | grep -E "/(domain|application|infrastructure)/" || true)
[ -z "$achou" ] || falha "com.badlogic em camada de regra:"$'\n'"$achou"

# 2. arquivos que nunca devem ser versionados
achou=$(git ls-files fases 2>/dev/null | grep -E "(^|/)(build|\.gradle|out)/|(^|/)local\.properties$|(^|/)ranking\.json$|\.mv\.db$|\.trace\.db$|(^|/)\.env$" || true)
[ -z "$achou" ] || falha "arquivos que não devem ser versionados:"$'\n'"$achou"

# 3. segredos literais (testes podem usar valores fictícios)
achou=$(grep -rnEi "(password|senha|secret|segredo|token|api[_-]?key|jwt)[a-z_]*[\"']?[[:space:]]*[:=][[:space:]]*[\"'][^\"'\$\{][^\"']{7,}[\"']" fases \
  --include=*.java --include=*.properties --include=*.yml --include=*.yaml --include=*.gradle --include=*.json --include=*.md 2>/dev/null \
  | grep -v "/src/test/" | grep -viE "exemplo|fict[ií]cio|\\\$\{|<[a-z_]+>|sua-senha|changeme" || true)
[ -z "$achou" ] || falha "possível segredo no código:"$'\n'"$achou"

# 4. identificadores Java com acentos
achou=$(LC_ALL=C grep -rnE "(class|interface|enum|record|void|int|long|float|double|boolean|String)[[:space:]]+[A-Za-z0-9_]*[^ -~[:space:]]" fases --include=*.java 2>/dev/null || true)
[ -z "$achou" ] || falha "identificador Java com acento:"$'\n'"$achou"

# 5. System.out fora de console/main
achou=$(grep -rln "System\.out" fases --include=*.java 2>/dev/null | grep -vE "/console/|/lwjgl3/|/src/test/|Main\.java$" || true)
[ -z "$achou" ] || falha "System.out fora da camada console:"$'\n'"$achou"

# 6. Thread.sleep e relógio do sistema em camadas de regra
achou=$(grep -rnE "Thread\.sleep|System\.(currentTimeMillis|nanoTime)|Instant\.now|LocalDateTime\.now" fases --include=*.java 2>/dev/null \
  | grep -E "/(domain|application)/" | grep -v "/src/test/" || true)
[ -z "$achou" ] || falha "relógio/sleep em domain/application:"$'\n'"$achou"

# 7. toda fase tem README
for d in fases/*/; do
  [ -f "${d}README.md" ] || falha "falta README.md em ${d}"
done

# 8. entidade JPA exposta em controller
achou=$(grep -rlE "@RestController" fases --include=*.java 2>/dev/null | xargs -r grep -lE "import .*\.(entidade|entity|modelo)\." 2>/dev/null || true)
[ -z "$achou" ] || falha "controller importa entidade (use DTO):"$'\n'"$achou"

if [ "$falhas" -eq 0 ]; then echo "OK: verificações estáticas passaram."; exit 0; fi
echo "Total de falhas: $falhas"; exit 1
