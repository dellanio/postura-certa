# Postura Certa

App Android que acompanha a execução do exercício pela câmera do celular, conta as repetições e avisa o erro na hora em que ele acontece. Tudo roda no aparelho, sem internet.

**Estado: em construção.** Hoje o app abre e mostra a tela inicial. Ainda não há câmera, contagem nem avisos.

| Etapa | Conteúdo | Situação |
|---|---|---|
| 0 | Projeto que compila, testes e CI | pronta |
| 1 | Câmera e esqueleto ao vivo, medidor de fps | |
| 2 | Contador do agachamento | |
| 3 | Regras de erro, sino e articulação em vermelho | |
| 4 | Flexão de braço e rosca direta | |
| 5 | Resumo e histórico | |

O desenho completo está em [docs/design-mvp.md](docs/design-mvp.md); o produto, em [PRODUCT.md](PRODUCT.md); a direção visual, em [DESIGN.md](DESIGN.md).

## Como rodar

Precisa de JDK 21, Android SDK com a plataforma 37.1 e o build-tools 37.0.0, e um celular arm64 com Android 11 ou mais novo, com a depuração USB ligada.

O Gradle encontra o SDK pela variável `ANDROID_HOME` ou pelo arquivo `local.properties`, que não entra no Git. No Windows, escreva o caminho com barras normais: `sdk.dir=C:/Users/voce/AppData/Local/Android/Sdk`.

Windows (PowerShell):

```powershell
.\gradlew.bat installDebug
```

Linux e macOS:

```bash
./gradlew installDebug
```

## Como testar

```bash
./gradlew check
```

Roda os testes na JVM, o lint e a conferência de permissões. Não precisa de celular nem de emulador.

As telas são comparadas com as imagens de `app/src/test/screenshots`, gravadas no Linux. Em outro sistema a letra pode sair com pixels diferentes; quem decide é a CI.

```bash
./gradlew verifyRoborazziDebug   # compara
./gradlew recordRoborazziDebug   # grava de novo, depois de mudar uma tela de propósito
```

## Organização

- `app/`: Android, com as telas e, nas próximas etapas, câmera, pose e som.
- `analysis/`: Kotlin puro, com ângulos, contagem e regras. Não depende do Android.

As faixas de ângulo vão ficar todas em `analysis/.../ExerciseConfig.kt`, a partir da etapa 2.

## Privacidade

O app não tem permissão de internet, e sem ela o Android recusa qualquer conexão. As bibliotecas do MediaPipe pedem essa permissão; o projeto a retira. `check`, `assembleDebug` e `installDebug` conferem o APK pronto e falham se aparecer qualquer permissão fora da lista aceita. O app também fica fora do backup em nuvem.

## Limitações conhecidas

- Só celulares arm64. Emulador x86 e Chromebook não instalam.
- Desempenho e precisão da pose ainda não foram medidos em nenhum aparelho.

## Licenças

A fonte Barlow usa a [SIL Open Font License 1.1](licenses/Barlow-OFL.txt).
