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
| Tiro e Arma (Fase 7) | atirar e trocar de arma |
| Botões de ação embaixo | pousar, descer, embarcar e interagir, conforme o momento |
| Arrastar fora dos controles | girar a câmera |

Os controles aparecem só durante a partida. Na tela de conta o teclado do aparelho é aberto. A orientação é fixa em
paisagem. Requer Android 8 (API 26) ou mais novo.

## Baixar o APK pronto

O APK da Fase 7 está na [versão `jogar`](https://github.com/MiguelitioDev/mars-quest-project/releases/tag/jogar);
passos em [COMO_JOGAR.md](COMO_JOGAR.md).

## Compilar o APK

Requer Android SDK com plataforma 35. Defina `ANDROID_HOME` ou crie `local.properties` (não versionado) e rode:

```powershell
.\gradlew.bat android:assembleDebug
```

No aparelho, troque o endereço na tela "Conta e servidor" para o IP do computador. O emulador usa
`http://10.0.2.2:8080`. HTTP sem criptografia é aceito apenas no APK de depuração.

## Verificação em emulador (29/11/2026)

Os computadores da equipe não têm Android SDK; o APK é montado pelo GitHub. O fluxo `.github/workflows/jogar.yml`
instala os APKs das Fases 6 e 7 em um emulador (API 30), joga missões por roteiro, abre o jogo como o jogador abriria
e confere que ele está desenhando, sem exceção fatal. Na [execução 46331128463](https://github.com/MiguelitioDev/mars-quest-project/actions/runs/46331128463) (29/11/2026), o APK da Fase 6 concluiu o capítulo 1, o da Fase 7 concluiu os capítulos 1 e 4, e os dois abriram sem erro.

Falhas que só o emulador mostrou, já corrigidas:

- o motor de expressões do Android recusava uma chave solta no ranking local e o jogo fechava;
- o sombreador do holograma precisava declarar a extensão `GL_OES_standard_derivatives`.

Também corrigido: aspas curvas e reticências viravam quadrados com a fonte usada no celular.

## Limitações

- Nenhum teste em celular físico: desempenho, aquecimento e conforto do toque não foram avaliados.
- As dicas de teclado continuam aparecendo na tela do celular e não há botão para mudar o clima.
- O APK é de depuração, assinado com uma chave nova a cada montagem: para atualizar, desinstale a versão anterior.
