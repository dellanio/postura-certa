---
name: Postura Certa
description: Linha de prumo para o corpo, com aviso na hora do erro
---

<!-- SEED: direção aprovada antes da implementação; rodar /impeccable document de novo quando houver código, para registrar os tokens e componentes reais. -->

# Design System: Postura Certa

## Overview

**Creative North Star: "A linha de prumo"**

Quem levanta parede confere o que está reto com três coisas: prumo, nível e linha de giz. O app faz o mesmo com o corpo. Daí vêm o azul do pó de giz, a linha vertical fina e o tom de ferramenta de medir, sem visual de academia nem de clínica.

A cena que decide tudo: o celular está encostado em um banco, a 2 ou 3 metros, sob luz de teto, e a pessoa está de lado, no meio da série. Ela olha de relance, se olhar. O treino é imagem da câmera em tela cheia com um único número enorme. As outras telas são lidas com o aparelho na mão e podem ter densidade normal.

**O gesto próprio é a linha de prumo:** uma vertical real, desenhada a partir do sensor de gravidade, que aparece na calibração para a pessoa se alinhar (na flexão, vira linha de nível). É função antes de enfeite: a mesma referência corrige o celular apoiado torto.

**Key Characteristics:**
- Azul de giz como cor da marca; verde e vermelho pertencem só às articulações.
- Um número por vez durante a série.
- Movimento só quando existe erro.

## Colors

Estratégia comprometida: o azul ocupa campos inteiros nas telas fora do treino. Valores propostos, com contraste calculado.

### Primary
- **Azul de giz** (#2A46C8): campos da tela inicial, botão principal, linha de prumo no claro. Branco sobre ele: 7,5:1.
- **Giz claro** (#A9B8FF): botão principal e linha de prumo no tema escuro. Sobre o fundo escuro: 9,5:1. O campo da tela inicial, no escuro, é Noite alta.

### Neutral
- **Parede** (#F2F5FC) e **Tinta** (#121A3A): fundo e texto do tema claro, 15,6:1.
- **Noite** (#0D1330) e **Noite alta** (#1A2350): fundo do tema escuro e campos de destaque sobre ele; faixa do contador no treino.
- **Sem leitura** (#C6CFE8): articulação com confiança baixa, sempre em contorno tracejado.

### Semantic
- **Certo** (#4BE39A) e **Errado** (#FF4136): articulações e veredito. Em texto sobre fundo claro usar #0B6B43 e #B3201A.

### Named Rules
**A Regra do Semáforo Reservado.** Verde e vermelho só aparecem para dizer se a execução está certa. Botão, marca, gráfico e ilustração não usam nenhum dos dois.

**A Regra do Segundo Sinal.** Para quem tem deuteranopia, os dois tons ficam a 1,7:1 um do outro. Por isso o erro também é maior, tem anel, pulsa e leva rótulo.

**A Regra do Rótulo Escuro.** Texto sobre #FF4136 é Noite (5,3:1), nunca branco (3,5:1).

## Typography

**Display:** Barlow Condensed, só para números. **Títulos:** Barlow. **Corpo e rótulos:** fonte do sistema (Roboto), na escala do Material 3. As duas Barlow vão embutidas no app, porque ele não acessa a rede.

A Barlow é inspirada em placas de carro e de estrada, feitas para leitura à distância; a versão condensada deixa dois dígitos bem altos na largura do celular.

### Hierarchy
- **Contador do treino:** dígito com 30 mm ou mais de altura (cerca de 190 dp). Medido em dp, não em sp, porque a conta é de distância. A 3 m é o tamanho de um dígito de 5 mm lido a 50 cm.
- **Demais textos:** papéis do Material 3, em sp.

## Layout

Grade de 8 dp, margens de 24 dp. No treino, contador no terço superior e rodapé de uma linha para a nota; o meio da tela fica livre para o corpo. Retrato e paisagem, com o contador na lateral em paisagem.

## Elevation & Depth

Sem sombras. A separação é por tom de superfície. Sobre a câmera, faixa sólida em Noite, sem vidro nem desfoque.

## Shapes

Cantos de 12 dp em superfícies e botões. Linhas do esqueleto com pontas retas, como traço de giz; articulação certa é disco cheio de 10 dp, errada é disco de 22 dp com anel, sem leitura é contorno tracejado. Todo traço sobre a câmera leva contorno escuro, para aparecer em parede clara e em roupa clara.

## Do's and Don'ts

### Do:
- **Do** animar só a articulação errada (escala de 1 a 1,25). Com as animações do sistema removidas, manter o anel parado.
- **Do** escrever o erro como ordem curta: "suba o quadril", "tronco mais alto".
- **Do** dizer "não consigo ver" quando a confiança for baixa.

### Don't:
- **Don't** usar verde ou vermelho fora do veredito.
- **Don't** colocar mais de um texto novo na tela durante a série.
- **Don't** usar medalha, sequência de dias, confete ou elogio automático.
- **Don't** prometer saúde, correção postural ou prevenção de lesão.
