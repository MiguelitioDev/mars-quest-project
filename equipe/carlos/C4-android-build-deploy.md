# C4 — Android (build e config) e servidor publicável (issues 28, 29, 30)

**Quando:** depois do M6 (toque no Android do Miguel) ou em paralelo para preparar o SDK. Branch: `feat/fase-06-build-deploy`.

## Preparação (manual)
Instalar só o necessário: **Android command-line tools**, plataforma **android-35** e **build-tools 34.0.0** (sem Android Studio, se quiser economizar espaço), e definir `ANDROID_HOME` (ou `local.properties`, **que não vai para o Git**). Sem SDK, o desktop continua compilando e a limitação é documentada com evidência.

## Prompt
```text
Tarefa (Fase 6, Sprint C4): cuidar da configuração de build do Android e do servidor publicável em fases/fase-6-android/.

Faça:
1. Verificar se há Android SDK (ANDROID_HOME ou local.properties). Se NÃO houver, não instale nada sem eu confirmar; documente a limitação com a saída real do comando. Se houver, rodar ./gradlew :android:assembleDebug e registrar o resultado (caminho do APK, tamanho).
2. Endereço do servidor configurável no app sem segredo embutido: padrão para emulador (10.0.2.2:8080), campo/preferência para trocar, HTTPS opcional. Documentar.
3. Servidor publicável: configuração por variáveis de ambiente (porta, MISSAOMARTE_JWT_SEGREDO, MISSAOMARTE_DADOS), endpoint /api/saude, persistência do H2 em volume/diretório configurável, e servidor/DEPLOY.md com o passo a passo. NÃO publicar em nuvem (só obrigatório se o professor exigir) e NÃO colocar segredos em arquivos.
4. Garantir que o servidor só aceite outros aparelhos da rede quando eu configurar o endereço explicitamente (documentar o risco).
5. docs/android.md: requisitos do SDK, como gerar e instalar o APK debug, teste em emulador/aparelho e o que ficou sem verificar.
Mostre os resultados reais dos comandos. Commits pequenos.
```

## Commits (usar estas mensagens exatas, nesta ordem)
1. `build(android): documenta requisitos do SDK e verificação do ambiente`
2. `feat(android): endereço do servidor configurável sem segredos`
3. `feat(servidor): configuração por variáveis de ambiente e health check`
4. `docs(servidor): DEPLOY.md com persistência e porta`
5. `docs(android): evidência do build do APK ou da limitação`

## Critérios de aceite
- [ ] APK debug gerado **ou** limitação do ambiente documentada com a saída real.
- [ ] Endereço do servidor configurável, sem segredo no app.
- [ ] `DEPLOY.md` com variáveis, porta, health check e persistência.

## FICHA DE ENTREGA (manda mais que o prompt)
- **Entradas:** M6 mergeado (`fases/fase-6-android/cliente`); servidor da Fase 5.
- **Saídas exatas:** `fases/fase-6-android/servidor/` copiado da Fase 5 e acrescido de configuração por variáveis de ambiente, `/api/saude` e `DEPLOY.md`; `fases/fase-6-android/servidor/README.md`; `docs/android.md`. (O `README.md` da pasta `fase-6-android` é do Miguel, no M6.) O módulo `android` e o código do app são do Miguel (não editar); só config de build/endereço se combinado em issue.
- **Verificação (colar saída):** `echo %ANDROID_HOME%` e conteúdo de `local.properties` (sem versionar) · `./gradlew :android:assembleDebug` no cliente (se houver SDK; senão a saída real do erro como evidência) · `./gradlew test` no servidor · `bash tools/verificar.sh`.
- **Só pode mexer em:** `fases/fase-6-android/servidor/`, `docs/android.md`.
- **Parar e avisar se:** precisar **instalar** o Android SDK (pedir confirmação ao Miguel, pois é download grande).
- **Branch:** `feat/fase-06-build-deploy`
