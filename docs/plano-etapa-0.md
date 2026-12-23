# Plano da etapa 0: projeto que compila, testes e CI

**Objetivo:** um app instalável, com a tela inicial, análise em Kotlin puro e verificações automáticas rodando no computador e no GitHub.

**Arquitetura:** dois módulos Gradle. `:analysis` não conhece Android. `:app` tem interface, tema e, nas próximas etapas, câmera e pose. A lista de permissões é conferida no APK final, não no manifesto de origem.

**Tecnologias:** Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00, MediaPipe 1.5.0, JUnit 4, Robolectric 4.18.1, Roborazzi 1.82.0.

**Especificação:** [design-mvp.md](design-mvp.md), [PRODUCT.md](../PRODUCT.md), [DESIGN.md](../DESIGN.md).

## Regras globais

- `applicationId` e pacote: `br.com.posturacerta`. `compileSdk` 37.1, `targetSdk` 36, `minSdk` 30, ABI `arm64-v8a`, bytecode Java 17, JDK 21 para compilar.
- Textos em português do Brasil, em `strings.xml`, sem promessa de saúde.
- Verde e vermelho só para veredito de execução. Sem cor dinâmica do sistema.
- APK final sem `INTERNET`; permissões aceitas: `android.permission.CAMERA` e `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (interna do AndroidX).
- Dados do app fora do backup do Android, que os mandaria para a nuvem.
- Nada de CameraX, Room ou modelo de pose ainda: entram na etapa que os usa.

## Foco de revisão

1. Fonte do sistema em 200%: a tela inicial rola e nenhum texto é cortado (tarefa 2).
2. Tema escuro: contraste mantido em todos os pares de cor (tarefa 2).
3. Celular deitado: o conteúdo continua alcançável (tarefa 2).
4. Dois pontos na mesma posição: `jointAngle` devolve nulo, não `NaN` (tarefa 1).
5. Uma dependência futura traz permissão nova: o build falha e diz qual (tarefa 3).

---

### Tarefa 1: projeto Gradle e ângulo de articulação

**Arquivos:** criar `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, wrapper, `.gitattributes` (`gradlew` sempre com LF, `*.bat` com CRLF), `analysis/build.gradle.kts`, `analysis/src/main/kotlin/br/com/posturacerta/analysis/Geometry.kt`; teste em `analysis/src/test/kotlin/br/com/posturacerta/analysis/GeometryTest.kt`.

**Produz:** `data class Point(val x: Double, val y: Double)`, em pixels; `fun jointAngle(a: Point, vertex: Point, c: Point): Double?`, em graus de 0 a 180, nulo quando `a` ou `c` coincide com o vértice.

- [x] Montar o Gradle e escrever o teste:

```kotlin
@Test fun `articulacao esticada mede 180 graus`() = assertEquals(180.0, jointAngle(Point(0.0, 0.0), Point(0.0, 10.0), Point(0.0, 20.0))!!, 1e-9)
@Test fun `angulo reto mede 90 graus`() = assertEquals(90.0, jointAngle(Point(0.0, 0.0), Point(0.0, 10.0), Point(10.0, 10.0))!!, 1e-9)
@Test fun `articulacao fechada mede zero`() = assertEquals(0.0, jointAngle(Point(5.0, 0.0), Point(0.0, 0.0), Point(9.0, 0.0))!!, 1e-9)
@Test fun `lado para o qual o corpo aponta nao muda o angulo`() // espelhar x em -x dá o mesmo valor, com 1e-9
@Test fun `pontos coincidentes nao tem angulo`() = assertNull(jointAngle(Point(1.0, 1.0), Point(1.0, 1.0), Point(2.0, 2.0)))
```

- [x] `./gradlew :analysis:test`. Esperado: falha por `jointAngle` ausente.
- [x] Implementar com `atan2` do produto vetorial e do produto escalar, que não perde precisão perto de 0° e 180°.
- [x] `./gradlew :analysis:test`. Esperado: `BUILD SUCCESSFUL`, 5 testes.
- [x] Commit.

### Tarefa 2: tela inicial e tema

**Arquivos:** criar `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `res/values/{strings,themes}.xml`, `res/font/barlow_semibold.ttf` com licença em `licenses/Barlow-OFL.txt`, ícone vetorial, `MainActivity.kt`, `ui/theme/Theme.kt`, `ui/home/HomeScreen.kt`, `analysis/.../Exercise.kt`; testes `ThemeContrastTest.kt`, `HomeScreenTest.kt`, `HomeScreenshotTest.kt`; imagens em `app/src/test/screenshots/`.

**Produz:** `enum class Exercise { SQUAT, PUSH_UP, BICEPS_CURL }` em `:analysis`; `@Composable fun PosturaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)`; `LightColors` e `DarkColors` (`ColorScheme`); `@Composable fun HomeScreen(modifier: Modifier = Modifier)`.

A tela lista os três exercícios e o que o app acompanha em cada um. Os itens ainda não são botões, porque a calibração chega na etapa 1, e a tela diz isso.

- [x] Testes: todo par texto/fundo dos dois temas com contraste de 4,5:1 ou mais; os três nomes ("Agachamento", "Flexão de braço", "Rosca direta") aparecem; com fonte em 200% e em paisagem, dá para rolar até "Rosca direta"; nenhum item é clicável.
- [x] `./gradlew :app:testDebugUnitTest`. Esperado: falha por `HomeScreen` e `LightColors` ausentes.
- [x] Implementar com as cores do DESIGN.md, Barlow SemiBold nos títulos e a fonte do sistema no corpo; tela de borda a borda com os recuos do sistema.
- [x] `./gradlew :app:testDebugUnitTest`. Esperado: passa.
- [x] `./gradlew :app:recordRoborazziDebug` para claro, escuro, fonte 200% e paisagem; abrir cada imagem e corrigir o que estiver errado.
- [x] Commit.

### Tarefa 3: offline imposto no APK

**Arquivos:** modificar `app/build.gradle.kts` e `AndroidManifest.xml`; criar `res/xml/data_extraction_rules.xml`.

**Produz:** tarefas `verifyDebugPermissions` e `verifyReleasePermissions`, ligadas ao `check`, que rodam `aapt2 dump permissions` no APK e falham listando cada permissão fora da lista aceita.

- [x] Adicionar `tasks-vision` 1.5.0 e a verificação, sem tocar no manifesto.
- [x] `./gradlew :app:verifyDebugPermissions`. Esperado: falha listando `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` e `FOREGROUND_SERVICE_DATA_SYNC`.
- [x] Excluir `com.google.android.play:ai-delivery`; remover no manifesto as permissões restantes com `tools:node="remove"`; desligar backup e transferência entre aparelhos.
- [x] `./gradlew :app:verifyDebugPermissions :app:verifyReleasePermissions`. Esperado: passa.
- [x] Commit.

### Tarefa 4: CI e README

**Arquivos:** criar `.github/workflows/ci.yml`; modificar `README.md`.

- [x] Workflow em pull request e em push na `main`, só leitura no repositório, ações fixadas por SHA, JDK 21: `./gradlew check verifyRoborazziDebug assembleDebug`. Em falha, publicar relatórios e diferenças de imagem.
- [x] README: o que é, estado, como compilar e instalar no Windows e no Linux, como testar, privacidade, limitações conhecidas.
- [x] `./gradlew check verifyRoborazziDebug assembleDebug` a partir de um clone limpo. Esperado: passa.
- [x] Commit, push, PR e CI verde no GitHub.
