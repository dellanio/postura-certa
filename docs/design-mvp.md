# Design do MVP

Estado: **aprovado em 23/12/2026**. Produto em [PRODUCT.md](../PRODUCT.md), direção visual em [DESIGN.md](../DESIGN.md). As faixas de ângulo são ponto de partida, ainda sem calibração com movimento real.

## Abordagem

| Opção | Troca | Escolha |
|---|---|---|
| Um módulo Android só | Mais simples de montar, mas as regras só se testam junto com o Android | |
| Módulo Android + módulo de análise em Kotlin puro | Um módulo a mais; contagem, regras e nota são testadas na JVM, sem câmera | **Proposta** |
| Classificador treinado no lugar das regras | Precisa de dados rotulados e não explica o erro | Descartada: as regras são determinísticas |

```
app/        Android: camera/ pose/ audio/ data/ ui/{home,calibration,workout,summary,history,theme}
  src/debug/  gravador de pose: exporta só os pontos, sem imagem
analysis/   Kotlin puro: geometria, filtro, contador, regras, nota
  ExerciseConfig.kt   único arquivo com todas as faixas
docs/  scripts/  gradle/libs.versions.toml
```

`app` entrega à análise um quadro com instante, 33 pontos, confiança e direção da gravidade, por meio da interface `PoseSource`; o MediaPipe fica atrás dela. A análise devolve estado (ângulos, fase, articulações com erro) e eventos (repetição, erro, sem leitura).

## Medição

- Ângulos em 2D, em pixels (as coordenadas normalizadas são corrigidas pela proporção da imagem). A profundidade estimada pelo modelo não é usada.
- Só o lado do corpo mais visível. Do outro lado os pontos ficam ocultos, então "corpo inteiro visível" quer dizer cabeça, ombro, cotovelo, punho, quadril, joelho e tornozelo **desse lado**.
- A vertical vem do sensor de gravidade, para o celular torto não virar "tronco inclinado".
- Filtro One Euro nos pontos. Todos os tempos usam o relógio do quadro, não a contagem de quadros.
- Confiança abaixo de 0,5 em um ponto necessário por mais de 0,3 s: "não consigo ver", e nada é julgado. Repetição com mais de 30% do tempo sem leitura conta, mas fica sem nota.

## Contagem e erros

180° é articulação esticada. A repetição começa quando o ângulo cai abaixo de **volta**, vale se passar por **conta** e fecha quando sobe de novo por **volta**; a distância entre os dois é a histerese. Repetição inteira em menos de 0,6 s é descartada. Tudo o que é "por repetição" usa essa janela.

| | Agachamento | Flexão | Rosca |
|---|---|---|---|
| Articulação principal | joelho | cotovelo | cotovelo |
| Conta / volta | ≤ 125° / ≥ 155° | ≤ 120° / ≥ 150° | ≤ 85° / ≥ 140° |
| Amplitude boa | ≤ 95° | ≤ 95° | ≤ 60° em cima; ≥ 150° embaixo, medido logo antes de a repetição começar |
| Avisa "rasa" ou "curta" | > 110° | > 110° | > 75° em cima ou < 135° embaixo |
| Erro sustentado (liga / desliga) | tronco a mais de 50° / 45° da vertical | dobra ombro-quadril-tornozelo de mais de 20° / 15° com o quadril abaixo da linha, ou 25° / 20° acima | ângulo entre braço e tronco a mais de 25° / 18° do calibrado |
| Erro por repetição | rasa | curta | curta; tronco variou mais de 15° |
| Só vale se | de lado; tornozelo parado | de lado; corpo a menos de 35° da horizontal | de lado; tornozelo parado; joelho ≥ 150° |

- Entre "boa" e "avisa" a nota cai, mas o app não toca o sino: a folga cobre o erro de medida.
- "De lado": distância entre os ombros na imagem de até 35% do tronco. "Tornozelo parado": deslocamento de até 20% do tronco. Se a condição cair no meio, a repetição em andamento é descartada e a contagem pausa.
- **Erro sustentado** acende a articulação e toca o sino depois de 0,5 s contínuos. Orçamento: 0,5 s de persistência, mais cerca de 0,3 s de filtro, pose e áudio; sobra pouco para o limite de 1 s.
- **Erro por repetição** só existe quando a repetição fecha, então o sino toca nesse momento e a articulação fica destacada por 1 s.
- No máximo um aviso a cada 2 s, somando os dois tipos; erro que continua repete o aviso nesse ritmo. Aviso barrado toca assim que o prazo vencer, se o erro ainda existir; senão é descartado. Sino primeiro, frase curta depois.
- Início da série, pausa e "não consigo ver" têm tons próprios, diferentes do sino. No modo desligado, nada toca.
- **Nota:** 100, menos até 40 pela amplitude (linear entre "boa" e "conta") e menos 30 por tipo de outro erro ocorrido, com piso em 0.

**Flexão é o maior risco.** Dill et al. (2023, doi 10.1515/cdbme-2023-1141) mediram, com o MediaPipe Pose, erro de 9° a 14° no joelho durante o agachamento e de 15° a 35° no cotovelo durante a flexão. A folga de 25° entre "conta" e "boa" pode não bastar. Se o cotovelo falhar na etapa 1, a contagem passa a usar a distância ombro-punho dividida pelo comprimento do tronco. Se isso também falhar, a flexão sai do MVP e os outros dois seguem.

## Fluxo

Câmera frontal por padrão, porque a traseira esconde a tela; a troca fica na calibração. Retrato para agachamento e rosca, paisagem para flexão.

1. **Inicial:** exercício, desenho de posicionamento, som (sino e voz, só sino, desligado).
2. **Calibração:** esqueleto e linha de prumo (na flexão, linha de nível). A pessoa toca em "Começar" ainda perto do celular e se afasta; com o corpo visível, de lado e estável por 2 s, vem a contagem 3-2-1 falada e a série começa sozinha.
3. **Treino:** contador, esqueleto, nota da última repetição no rodapé. Termina pelo botão ou após 8 s sem ninguém no quadro. Sair da posição pausa a contagem.
4. **Resumo:** total, nota média, melhor e pior repetição, erros com frequência, uma dica (do erro mais frequente).
5. **Histórico:** data, exercício, repetições, nota média. Guarda só números.

Voz: a do sistema, apenas se houver voz pt-BR instalada que funcione sem rede; se não houver, só o sino.

## Ambiente verificado

Um projeto descartável, fora deste repositório, compilou com Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0, KSP 2.3.16, Compose BOM 2026.12.00, CameraX 1.7.0, Room 2.8.5, MediaPipe 1.5.0, Robolectric 4.18.1 e Roborazzi 1.82.0 (compileSdk 37.1, targetSdk 36, minSdk 30). Teste de JVM, captura de tela Compose, lint, debug e release passaram.

- **Tamanho:** release arm64 de 33,6 MB num projeto de teste, com o R8 ligado e o modelo Full de 9,4 MB dentro. O projeto ainda compila sem R8 e fica maior; ligar o R8 é decisão da versão de distribuição. O `litertlm-android` é dependência opcional e não entra no APK.
- **Permissões:** além de `INTERNET` e `ACCESS_NETWORK_STATE`, chegam por dependência `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` e `FOREGROUND_SERVICE_DATA_SYNC`. Excluir `com.google.android.play:ai-delivery` e remover as duas de rede deixou só as de `FOREGROUND_SERVICE`, que também serão removidas. O teste automático compara o APK final com uma lista permitida (câmera), em vez de procurar nomes proibidos.
- **Logger do MediaPipe:** sem `ACCESS_NETWORK_STATE`, agendar o envio gera `SecurityException` no Android 14+. A biblioteca captura a exceção e só registra um aviso. Falta confirmar no aparelho.
- **Modelo:** baixado no build de `storage.googleapis.com`, com SHA-256 fixo (`5134a3aad27a58b93da0088d431f366da362b44e3ccfbe3462b3827a839011b1`), fora do Git.

Não verificado: fps, rastreamento, contagem, câmera e áudio. Só o aparelho prova.

## Etapas e critérios

| Etapa | Entrega | Passa quando |
|---|---|---|
| 0 | Projeto, testes, CI | build, testes, lint e lista de permissões passam |
| 1 (portão) | Câmera, esqueleto, medidor de fps, gravador de pose | mediana de 20 fps ou mais por 3 min no Galaxy S23; em cada exercício, os sete pontos do lado visível lidos em 90% dos quadros e, em 10 repetições gravadas, 45° ou mais entre o ângulo esticado e o dobrado em todas |
| 2 | Contador do agachamento | 3 séries de 10 sem erro e nenhuma repetição contada em 60 s andando e se posicionando |
| 3 | Erros, sino, articulação vermelha | erro provocado acende a articulação certa e soa em menos de 1 s, contado do início do erro sustentado ou do fim da repetição |
| 4 | Flexão e rosca | mesmos critérios das etapas 2 e 3 |
| 5 | Resumo e histórico | os números batem com a série feita |

O Galaxy S23 é topo de linha de 2023: passar nele não prova desempenho em aparelho médio.
