# Fase 6: Android

- `cliente/`: o jogo da Fase 5 com o módulo `android` e controles por toque. O computador continua funcionando.
- Servidor: o mesmo de `../fase-5-servidor-ranking/servidor`.

## Comandos (em `cliente/`, com JDK 17)

```powershell
.\gradlew.bat build
```

```powershell
.\gradlew.bat test
```

```powershell
.\gradlew.bat lwjgl3:run
```

APK (requer Android SDK com plataforma 35):

```powershell
.\gradlew.bat android:assembleDebug
```

Detalhes, controles e a limitação desta entrega (APK não gerado) em [docs/android-toque.md](../../docs/android-toque.md).
