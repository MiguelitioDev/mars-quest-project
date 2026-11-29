# Android e controles por toque

## Duas builds

| Parte | Onde fica |
|---|---|
| Regras, história, telas e desenho | `core`, compartilhado |
| Computador: teclado, mouse e fontes do sistema | `lwjgl3` |
| Celular: lançador, manifesto e nativos | `android` |
| Controles de toque | `core/gdx/ControlesDeToque`, ligado só pelo lançador do celular |
| Comunicação entre as duas | servidor de ranking |

A decisão da equipe é separar desenho e interface por plataforma. Nesta entrega o desenho ainda é compartilhado,
com duas adaptações para o celular: cabeçalho dos sombreadores trocado em tempo de execução e escala maior.

## Controles

| Controle | Efeito |
|---|---|
| Alavanca à esquerda | andar, dirigir e guiar a nave |
| Jato, Turbo | jato do traje, correr e turbo |
| + e - | acelerar e frear (nave e carro) |
| Botões de ação embaixo | pousar, descer, embarcar e interagir, conforme o momento |
| Arrastar fora dos controles | girar a câmera |

Os controles aparecem só durante a partida. Na tela de conta o teclado do aparelho é aberto. A orientação é fixa em
paisagem.

## Compilar o APK

Requer Android SDK com plataforma 35. Defina `ANDROID_HOME` ou crie `local.properties` (não versionado) e rode:

```powershell
.\gradlew.bat android:assembleDebug
```

No aparelho, troque o endereço na tela "Conta e servidor" para o IP do computador. O emulador usa
`http://10.0.2.2:8080`. HTTP sem criptografia é aceito apenas no APK de depuração.

## Limitação desta entrega

O computador da equipe não tem Android SDK, então **o APK não foi gerado** e nada foi testado em aparelho ou
emulador. Evidência (29/11/2026):

```text
> .\gradlew.bat android:assembleDebug
Android SDK não encontrado: o módulo android foi ignorado.
* What went wrong:
Cannot locate tasks that match ':android:assembleDebug' as project 'android' not found in root project 'resgate-orbital'.
BUILD FAILED
```

O que foi verificado:

- `.\gradlew.bat build` sem SDK, no computador: compila e passa os testes.
- `ControlesDeToqueTest` e `LayoutResponsivoTest`: alavanca, botões, vários dedos, escala e cabeçalho do sombreador.
- Uma captura de tela com os controles ligados, em janela de computador.
- No CI do GitHub, que tem Android SDK, o módulo `android` **compilou** nas variantes de depuração e de entrega
  (`compileDebugJavaWithJavac` e `compileReleaseJavaWithJavac`, `BUILD SUCCESSFUL`):
  [execução 46293560880](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46293560880).

Ainda não verificado: empacotar o APK, instalar e jogar em aparelho ou emulador, sombreadores em OpenGL ES,
APIs de Java em Android antigo e desempenho.
