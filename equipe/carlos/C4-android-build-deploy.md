# C4 — Build do APK e servidor publicável

**Objetivo:** APK de debug (ou evidência da limitação) e servidor pronto para publicação.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Branch:** `feat/fase-06-build-deploy`
- **Issues:** 35
- **Entradas:** M6 mergeado.
- **Saídas exatas:**
  - `fases/fase-6-android/servidor/` copiado da Fase 5, configurado por variáveis de ambiente, com `/api/saude`, `README.md` e `DEPLOY.md`
  - `docs/android.md` (SDK, gerar e instalar APK, resultado real, o que não foi verificado)
- **Só pode mexer em:** `fases/fase-6-android/servidor/`, `docs/android.md`.
- **Verificação (rodar e colar a saída real):** verificar `ANDROID_HOME`/`local.properties` · `./gradlew :android:assembleDebug` no cliente se houver SDK (senão a saída real do erro) · `./gradlew test` no servidor · `bash tools/verificar.sh` · `bash tools/verificar-propriedade.sh carlos`
- **Parar e avisar se:** for preciso **instalar** o Android SDK (download grande: combinar com o Miguel).
- **Commits (mensagens exatas, nesta ordem):**
  1. `build(android): documenta requisitos do SDK e verificação do ambiente`
  2. `feat(servidor): configuração por variáveis de ambiente e saúde`
  3. `docs(servidor): guia de publicação com persistência e porta`
  4. `docs(android): evidência do build do APK ou da limitação`
- **Depois do merge:** avisar o Lucas (destrava o L4).

## PROMPT (cole depois do `equipe/PROMPT_BASE.md`)
```text
Execute a sprint descrita em equipe/carlos/C4-android-build-deploy.md. Leia a Ficha desse arquivo, docs/DESIGN_DO_JOGO.md e os contratos antes de começar.

Cuide do build Android e do servidor publicável conforme a Ficha, sem editar o código do app. Não publique em nuvem e não grave segredos em arquivos. Explique o risco de aceitar conexões da rede.
```
