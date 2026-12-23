# Product

<!-- impeccable:product-schema 1 -->

> Escrito a partir da especificação aprovada para o MVP. O que é inferência está marcado como **(inferido)**; o que ainda depende de decisão está marcado como **(em aberto)**.

## Platform

android

## Stack

Kotlin, Jetpack Compose (Material 3), CameraX, MediaPipe Pose Landmarker (variante Full, 33 pontos), Room. Projeto Gradle com um módulo Android e um módulo de análise em Kotlin puro.

## Users

Quem treina sozinho, em casa ou na academia, com o celular apoiado a 2 ou 3 metros e o corpo de lado para a câmera. Durante a série a pessoa não consegue tocar no aparelho e mal vê a tela **(inferido)**.

## Product Purpose

Acompanhar a execução do exercício ao vivo, contar repetições e avisar o erro na hora em que ele acontece. Dá certo quando a contagem bate com a da pessoa e quando o aviso chega a tempo de corrigir a repetição seguinte.

## Positioning

O aviso chega **durante** a série, no próprio aparelho, sem enviar nenhuma imagem para fora dele. Analisar um vídeo depois não entrega isso.

## Operating Context

- Antes: escolher o exercício, apoiar o celular, afastar-se, calibrar.
- Durante: som é o canal principal; a tela serve ao contador, legível de longe, e à articulação destacada.
- Depois: resumo da série com o celular na mão.

## Capabilities and Constraints

- Três exercícios, todos com câmera de lado: agachamento, flexão de braço, rosca direta com halter.
- Cinco telas: inicial, calibração, treino, resumo, histórico local.
- 100% offline: o app não declara permissão de rede e nenhum quadro da câmera é gravado ou enviado.
- Regras determinísticas por faixa de ângulo, todas em um único arquivo de configuração. Sem IA generativa.
- Uma pessoa por vez no quadro, celular parado.
- O modelo não tem pontos entre ombros e quadril: o app mede inclinação do tronco, não curvatura da coluna.
- De lado, o app não enxerga desvio lateral do joelho.
- Quando a confiança é baixa, o app diz que não consegue ver; não julga.
- Fora do MVP: login, nuvem, rede social, outros exercícios, iOS, pagamento, vídeo enviado, personal trainer, dieta.

## Brand Commitments

- Nome: Postura Certa.
- Idioma: português do Brasil.
- Tom **(inferido)**: técnico e direto, frase curta, verbo no imperativo ("suba o quadril"). Sem bronca e sem elogio automático.

## Evidence on Hand

Nenhuma medida própria de fps, contagem ou precisão. Não há depoimentos, usuários nem números de uso: não inventar.

## Product Principles

1. Na dúvida, calar. Um alarme falso custa mais confiança do que um erro perdido.
2. O som resolve a série; a tela resolve o antes e o depois.
3. Contar e julgar são coisas separadas: repetição curta conta e recebe nota baixa.
4. Medir só o que a câmera de lado enxerga, e dizer o que ela não enxerga.
5. Nenhuma promessa de saúde ou de prevenção de lesão, em nenhum texto.

## Accessibility & Inclusion

- Certo e errado nunca dependem só de cor: tamanho, forma, rótulo e som também mudam.
- Respeitar a opção do sistema de remover animações e a escala de fonte nas telas de leitura.
- Alvos de toque de pelo menos 48 dp; TalkBack nas telas fora do treino.
