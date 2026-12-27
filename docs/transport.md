# Guia Teórico: Problema de Transporte

Este documento explica, sem exigir conhecimento prévio, o que é o Problema de Transporte, como o algoritmo implementado neste projeto o resolve (Canto Noroeste e método MODI) e como cada conceito aparece no código. Ele é complementar ao Javadoc: aqui está a visão geral; nas classes, os detalhes de implementação.

> O Problema de Transporte é um caso particular da Programação Linear. Se você ainda não leu o [guia do Simplex](simplex.md), vale começar por ele: vários conceitos (base, custo reduzido, pivô, degeneração) reaparecem aqui com outra aparência.

## Sumário

1. [O que é o Problema de Transporte](#1-o-que-é-o-problema-de-transporte)
2. [O modelo matemático](#2-o-modelo-matemático)
3. [Balanceamento: origem e destino fictícios](#3-balanceamento-origem-e-destino-fictícios)
4. [Visão geral do algoritmo](#4-visão-geral-do-algoritmo)
5. [Solução inicial: o Canto Noroeste](#5-solução-inicial-o-canto-noroeste)
6. [A base como grafo: nós, arestas e árvore](#6-a-base-como-grafo-nós-arestas-e-árvore)
7. [Potenciais u e v: o método MODI](#7-potenciais-u-e-v-o-método-modi)
8. [Custos reduzidos e teste de otimalidade](#8-custos-reduzidos-e-teste-de-otimalidade)
9. [O circuito de compensação e o valor de θ](#9-o-circuito-de-compensação-e-o-valor-de-θ)
10. [Exemplo completo resolvido](#10-exemplo-completo-resolvido)
11. [Maximização](#11-maximização)
12. [Degeneração](#12-degeneração)
13. [Interpretação dos resultados](#13-interpretação-dos-resultados)
14. [Limitações conhecidas](#14-limitações-conhecidas)
15. [Glossário](#15-glossário)
16. [Mapa entre teoria e código](#16-mapa-entre-teoria-e-código)

---

## 1. O que é o Problema de Transporte

Imagine uma empresa com **fábricas** (origens) que precisam abastecer **lojas** (destinos). Cada fábrica tem uma quantidade limitada de produtos, cada loja precisa de uma quantidade determinada, e enviar uma unidade de uma fábrica específica para uma loja específica tem um **custo de frete** diferente. A pergunta é:

> Quanto enviar de cada origem para cada destino, de forma que toda a demanda seja atendida e o custo total de transporte seja o **menor possível**?

O mesmo modelo serve para outras situações: distribuir carga entre servidores e usuários, alocar tarefas a equipes, escoar produção entre armazéns. Também é possível **maximizar** em vez de minimizar, caso os valores representem lucro por unidade enviada.

Todo problema de transporte pode ser resolvido pelo Simplex, mas ele tem uma estrutura especial: todos os coeficientes das restrições são 0 ou 1. Isso permite um algoritmo mais enxuto, que trabalha diretamente sobre uma **tabela** de origens e destinos, em vez de uma matriz com variáveis de folga e artificiais.

Este guia usa um exemplo único do início ao fim. Os valores da tabela são o **custo unitário** de enviar de uma origem para um destino:

```
              D1    D2    D3   | Oferta
O1            10    15    20   |  100
O2            12    25    18   |   80
O3            16    14    24   |   20
Demanda      100    50    60
```

---

## 2. O modelo matemático

Um problema de transporte tem estes elementos:

| Elemento | Descrição | Exemplo |
|---|---|---|
| **Origens** (*m*) | Pontos que fornecem o produto. | Fábricas O1, O2, O3 |
| **Destinos** (*n*) | Pontos que recebem o produto. | Lojas D1, D2, D3 |
| **Oferta** ($o_i$) | Quantidade disponível na origem *i*. | O1 tem 100 unidades |
| **Demanda** ($d_j$) | Quantidade necessária no destino *j*. | D2 precisa de 50 unidades |
| **Custo unitário** ($c_{ij}$) | Custo de enviar uma unidade de *i* para *j*. | De O2 para D3, 18 |
| **Alocação** ($x_{ij}$) | Quantidade enviada de *i* para *j*. É o que se quer descobrir. | $x_{23}$ |

Na forma de minimização:

$$
\begin{aligned}
\text{Min } & Z = \sum_{i=1}^{m} \sum_{j=1}^{n} c_{ij}\,x_{ij} \\
\text{sujeito a } & \sum_{j=1}^{n} x_{ij} = o_i \quad (i = 1,\dots,m) \\
& \sum_{i=1}^{m} x_{ij} = d_j \quad (j = 1,\dots,n) \\
& x_{ij} \ge 0
\end{aligned}
$$

Em palavras: toda a oferta de cada origem é distribuída, toda a demanda de cada destino é atendida, e nenhuma quantidade é negativa.

> **Importante:** estas equações só têm solução quando a oferta total é igual à demanda total. Quando não são iguais, o projeto **balanceia** o problema automaticamente (seção 3).

**Uma equação redundante.** São *m + n* equações, mas somar todas as equações das origens dá o mesmo resultado que somar todas as das destinos (ambas valem a oferta total, que é igual à demanda total). Logo, uma equação é consequência das outras e apenas *m + n − 1* são independentes. Por isso uma solução básica tem exatamente **m + n − 1** variáveis básicas, número que reaparece em todo o guia.

**Solução inteira.** Se todas as ofertas e demandas são números inteiros, existe sempre uma solução ótima com alocações inteiras. Não é preciso nenhum tratamento especial para isso.

**Limites do projeto.** O formulário aceita de 2 a 12 origens e de 2 a 12 destinos. Ofertas e demandas devem ser finitas e maiores que zero, e os custos devem ser números finitos (podem ser negativos ou decimais).

---

## 3. Balanceamento: origem e destino fictícios

Na prática, a oferta total raramente é igual à demanda total. O algoritmo resolve isso criando uma linha ou coluna **fictícia**, de custo zero, que absorve a diferença:

| Situação | O que o projeto faz | Significado das quantidades fictícias |
|---|---|---|
| Oferta total > demanda total | Cria um **destino fictício** com demanda igual à sobra. | Quantidade enviada ao destino fictício = **oferta não utilizada** na origem. |
| Demanda total > oferta total | Cria uma **origem fictícia** com oferta igual à falta. | Quantidade recebida da origem fictícia = **demanda não atendida** no destino. |
| Oferta total = demanda total | Nada. | — |

A comparação usa uma tolerância ($\varepsilon = 10^{-9}$), então somas que diferem apenas por erro de ponto flutuante (por exemplo, $0{,}1 + 0{,}2$ contra $0{,}3$) são tratadas como iguais.

No exemplo da seção 1, a oferta total é 200 e a demanda total é 210. O projeto cria a **origem fictícia O4**, com oferta 10 e custo zero para todos os destinos:

```
              D1    D2    D3   | Oferta
O1            10    15    20   |  100
O2            12    25    18   |   80
O3            16    14    24   |   20
O4 (fict.)     0     0     0   |   10
Demanda      100    50    60
```

> **Atenção ao custo zero:** o modelo não penaliza deixar uma demanda sem atender (ou uma oferta sem usar). O algoritmo escolhe, de forma ótima, **quem fica de fora**: na minimização, tende a deixar sem atendimento onde o frete seria mais caro.

---

## 4. Visão geral do algoritmo

O algoritmo tem duas etapas:

1. **Solução inicial:** uma distribuição viável qualquer, obtida pelo método do **Canto Noroeste** (seção 5).
2. **Melhoria por iterações (método MODI):** a cada passo, verifica-se se existe uma rota ainda não usada que reduziria o custo. Se existir, ela entra na solução e o custo cai. Se não existir, a solução é ótima.

Cada iteração do MODI executa:

1. calcular os **potenciais** $u$ e $v$ (seção 7);
2. calcular o **custo reduzido** $\Delta$ de cada célula não usada (seção 8);
3. se nenhum $\Delta$ for negativo, **parar**: solução ótima;
4. senão, escolher a célula de menor $\Delta$ (a que **entra**);
5. encontrar o **circuito** e calcular o **θ** (seção 9);
6. ajustar as alocações ao longo do circuito; uma célula **sai** da base;
7. voltar ao passo 1.

### A relação com o Simplex

O MODI é o Simplex **especializado** para esta estrutura. Quem leu o guia do Simplex reconhece cada peça:

| Simplex | Transporte |
|---|---|
| Variáveis básicas (uma por restrição) | Células básicas (*m + n − 1*) |
| Coeficientes da linha Z | Custos reduzidos $\Delta$ das células não básicas |
| Coluna pivô: coeficiente mais negativo | Célula que entra: menor $\Delta$ |
| Teste da razão | Valor de θ |
| Linha pivô (variável que sai) | Célula que sai da base |
| Pivoteamento (eliminação de Gauss-Jordan) | Ajuste das alocações ao longo do circuito |
| Big-M para achar a base inicial | Desnecessário: o Canto Noroeste já gera uma base viável |

Como a base inicial é sempre viável e o problema balanceado tem região viável limitada, **o transporte nunca é inviável nem ilimitado**. Por isso não existem esses status aqui.

---

## 5. Solução inicial: o Canto Noroeste

O método começa na célula do canto superior esquerdo da tabela e, a cada passo, envia o máximo possível:

1. Na célula atual *(i, j)*, aloque $\min(\text{oferta restante de } i,\ \text{demanda restante de } j)$.
2. Subtraia essa quantidade da oferta e da demanda.
3. Se a oferta de *i* esgotou, desça para a próxima origem. Se a demanda de *j* esgotou, avance para o próximo destino.
4. Repita até percorrer toda a tabela.

O nome vem do ponto de partida (o "canto noroeste" do mapa). **O método ignora os custos**: ele garante uma solução viável, não uma solução boa. Por isso costuma precisar de algumas iterações do MODI.

**Empate.** Quando a oferta e a demanda se esgotam ao mesmo tempo, o algoritmo avança **uma única posição** (para o próximo destino). A célula seguinte recebe alocação **0** e continua sendo básica. Isso garante que a base tenha sempre *m + n − 1* células, mesmo nos empates. Esse é um dos caminhos pelos quais surge a **degeneração** (seção 12).

No exemplo (com a origem fictícia O4):

| Passo | Célula | Cálculo | Alocação | O que esgotou |
|---|---|---|---|---|
| 1 | (O1, D1) | $\min(100, 100)$ | 100 | oferta **e** demanda (empate) |
| 2 | (O1, D2) | $\min(0, 50)$ | 0 | oferta de O1 |
| 3 | (O2, D2) | $\min(80, 50)$ | 50 | demanda de D2 |
| 4 | (O2, D3) | $\min(30, 60)$ | 30 | oferta de O2 |
| 5 | (O3, D3) | $\min(20, 30)$ | 20 | oferta de O3 |
| 6 | (O4, D3) | $\min(10, 10)$ | 10 | oferta e demanda (fim) |

```
              D1    D2    D3   | Oferta
O1           100    0*         |  100
O2                  50    30   |   80
O3                        20   |   20
O4                        10   |   10
Demanda      100    50    60

* célula básica com alocação 0 (degenerada)
```

São 6 células básicas, ou seja, *m + n − 1 = 4 + 3 − 1*. O custo desta solução, usando os custos originais, é $100 \cdot 10 + 0 \cdot 15 + 50 \cdot 25 + 30 \cdot 18 + 20 \cdot 24 = 3270$ (a origem fictícia custa zero).

---

## 6. A base como grafo: nós, arestas e árvore

Esta é a ideia que torna o algoritmo eficiente, e ela é apenas **outro jeito de desenhar a mesma tabela**.

### Nó, aresta e grafo bipartido

Um **grafo** é um conjunto de pontos (**nós**) ligados por linhas (**arestas**). Aqui:

- cada **origem** é um nó (O1, O2, …);
- cada **destino** é um nó (D1, D2, …);
- cada **célula** *(i, j)* da tabela é uma aresta possível entre a origem *i* e o destino *j*.

Como as arestas só ligam uma origem a um destino (nunca duas origens entre si, nem dois destinos), o grafo é **bipartido**: tem dois grupos de nós e as arestas só atravessam de um grupo ao outro.

Uma **célula básica é uma aresta desenhada**. Uma célula não básica é uma aresta que não existe. A base do exemplo da seção 5 fica assim (o número sobre cada aresta é a alocação):

```mermaid
graph LR
    O1((O1)) ---|100| D1((D1))
    O1 ---|0| D2((D2))
    O2((O2)) ---|50| D2
    O2 ---|30| D3((D3))
    O3((O3)) ---|20| D3
    O4((O4)) ---|10| D3
```

### Árvore

Uma **árvore** é um grafo com duas propriedades:

- **Conectado:** é possível ir de qualquer nó a qualquer outro andando pelas arestas.
- **Sem ciclos:** não existe caminho que volte ao ponto de partida sem repetir uma aresta.

Toda árvore com *N* nós tem exatamente *N − 1* arestas. Aqui há *m + n* nós, logo uma árvore tem *m + n − 1* arestas. **Essa é a razão do número *m + n − 1* de células básicas** (já visto na seção 2): a base é o conjunto mínimo de rotas que liga todas as origens e todos os destinos sem formar voltas.

- Com **menos** arestas, algum nó fica solto e não é possível calcular seu potencial. O solver lança `IllegalStateException` ("Base inválida").
- Com **mais** arestas, aparece um ciclo, e as equações de potenciais podem se contradizer.

### O que a estrutura de árvore permite

1. **Calcular $u$ e $v$ percorrendo a árvore** (seção 7). Como só há um caminho entre dois nós, cada potencial é determinado de uma única maneira.
2. **Encontrar o circuito** (seção 9). Ao acrescentar uma aresta entre dois nós que já estão ligados, forma-se **exatamente um** ciclo: a nova aresta mais o único caminho que já existia entre seus dois extremos.

---

## 7. Potenciais u e v: o método MODI

O **MODI** (*Modified Distribution*, também chamado método dos multiplicadores ou método *u-v*) associa um número a cada nó do grafo:

- um **potencial $u_i$** para cada origem;
- um **potencial $v_j$** para cada destino.

Eles são calculados de modo que, **em toda célula básica**:

$$u_i + v_j = c_{ij}$$

**Intuição.** Pense em $u_i + v_j$ como o **custo implícito** de levar uma unidade da origem *i* ao destino *j* usando apenas as rotas que já existem na solução. Ele é o "preço" que a solução atual atribui a essa ligação. Nas células básicas, esse preço coincide com o custo real. Nas não básicas, pode ser maior ou menor, e a diferença é justamente o que o algoritmo investiga (seção 8). Tecnicamente, os potenciais são as **variáveis duais** do problema.

### Como calcular

São *m + n* incógnitas, mas só *m + n − 1* equações (uma por aresta da árvore). Sobra uma liberdade, então o algoritmo fixa **$u_1 = 0$** (a escolha é arbitrária; qualquer valor levaria aos mesmos custos reduzidos). A partir daí, percorre-se a árvore:

1. Em O1 ($u_1 = 0$), as arestas levam a D1 e D2: $v_1 = 10 - 0 = 10$ e $v_2 = 15 - 0 = 15$.
2. De D2 sai a aresta para O2: $u_2 = 25 - 15 = 10$.
3. De O2 sai a aresta para D3: $v_3 = 18 - 10 = 8$.
4. De D3 saem as arestas para O3 e O4: $u_3 = 24 - 8 = 16$ e $u_4 = 0 - 8 = -8$.

```mermaid
graph LR
    O1(["O1<br/>u = 0"]) ---|10| D1(["D1<br/>v = 10"])
    O1 ---|15| D2(["D2<br/>v = 15"])
    O2(["O2<br/>u = 10"]) ---|25| D2
    O2 ---|18| D3(["D3<br/>v = 8"])
    O3(["O3<br/>u = 16"]) ---|24| D3
    O4(["O4<br/>u = -8"]) ---|0| D3
```

O número sobre cada aresta é o custo da célula, e em todas vale $u + v = c$.

### Como o código faz

O percurso é uma **busca em largura** (BFS): uma fila de nós a visitar. O código tira o primeiro nó da fila, calcula o potencial dos vizinhos ainda não visitados (`NaN` marca "ainda sem valor") e os coloca no fim da fila. Como é uma árvore, nenhum nó recebe dois valores diferentes. Se a fila acabar e sobrar algum `NaN`, a base não era conectada e o cálculo é interrompido com erro.

---

## 8. Custos reduzidos e teste de otimalidade

Para cada célula **não básica** *(i, j)*, compara-se o custo real com o custo implícito:

$$\Delta_{ij} = c_{ij} - u_i - v_j$$

O $\Delta_{ij}$ é o **custo reduzido** (o equivalente aos coeficientes da linha Z no Simplex). Seu significado é direto:

- $\Delta_{ij} < 0$: o custo real da rota é **menor** que o custo implícito. Enviar unidades por ela **reduz o custo total** em $|\Delta_{ij}|$ por unidade. Vale a pena usá-la.
- $\Delta_{ij} > 0$: a rota é mais cara que o caminho implícito. Usá-la aumentaria o custo.
- $\Delta_{ij} = 0$: a rota seria indiferente (ver seção 13).

Na solução inicial do exemplo:

| Célula | Cálculo ($c - u - v$) | $\Delta$ |
|---|---|---|
| (O1, D3) | $20 - 0 - 8$ | 12 |
| (O2, D1) | $12 - 10 - 10$ | −8 |
| (O3, D1) | $16 - 16 - 10$ | −10 |
| **(O3, D2)** | $14 - 16 - 15$ | **−17** |
| (O4, D1) | $0 - (-8) - 10$ | −2 |
| (O4, D2) | $0 - (-8) - 15$ | −7 |

**Regra de escolha:** entra na base a célula de **menor** $\Delta$ (a mais negativa). Aqui, a (O3, D2). Em caso de empate entre células, vale a primeira na ordem das linhas.

**Teste de otimalidade:** se **nenhum** $\Delta$ for negativo, nenhuma rota nova pode melhorar a solução, e ela é ótima.

> **Quanto o custo muda:** ao mover θ unidades pela célula que entra, o custo total varia em $\theta \times \Delta$. Na primeira iteração do exemplo, $\theta = 20$ e $\Delta = -17$, logo o custo cai $340$ (de 3270 para 2930), como se verá adiante.

---

## 9. O circuito de compensação e o valor de θ

Escolhida a célula que entra, é preciso enviar uma quantidade por ela **sem desequilibrar nenhuma oferta ou demanda**. Isso exige compensar o aumento em outras células, e a compensação segue um **circuito**.

### O circuito

Na árvore da base, ligar a nova aresta (O3, D2) cria um único ciclo: a nova aresta mais o caminho que já existia entre O3 e D2, que é O3 → D3 → O2 → D2. As quatro células do ciclo formam o circuito.

Os sinais **alternam** ao longo do ciclo, começando por + na célula que entra:

```mermaid
graph LR
    O2((O2)) ---|"−θ (50)"| D2((D2))
    O3((O3)) -.->|"+θ (entra)"| D2
    O3 ---|"−θ (20)"| D3((D3))
    O2 ---|"+θ (30)"| D3
```

Cada nó do ciclo tem exatamente duas arestas nele: uma que **ganha** θ e outra que **perde** θ. Por isso a soma de cada linha e de cada coluna da tabela não muda, ou seja, ofertas e demandas continuam sendo respeitadas.

### O valor de θ

θ é a quantidade que se pode mover até que uma célula de sinal **−** chegue a zero (nenhuma alocação pode ficar negativa):

$$\theta = \min \{\, x_{ij} : \text{células do circuito com sinal } - \,\}$$

No exemplo, $\theta = \min(20, 50) = 20$ (é o equivalente do teste da razão do Simplex).

### Atualização e célula que sai

Somam-se θ às células de sinal + e subtrai-se θ das de sinal −:

| Célula | Sinal | Antes | Depois |
|---|---|---|---|
| (O3, D2) | + (entra) | 0 | 20 |
| (O3, D3) | − | 20 | **0** → sai da base |
| (O2, D3) | + | 30 | 50 |
| (O2, D2) | − | 50 | 30 |

A célula de sinal − que chegou a zero **sai da base**, e a base volta a ter *m + n − 1* células (a árvore volta a ser árvore). Sempre existe ao menos uma célula assim, pois θ é justamente o menor valor entre elas.

**Empate.** Se várias células de sinal − chegarem a zero juntas, todas ficam com alocação 0, mas **somente uma sai**: a de menor linha e, em seguida, menor coluna. As demais permanecem básicas com valor 0, o que caracteriza uma solução **degenerada** (seção 12).

---

## 10. Exemplo completo resolvido

Continuação do exemplo das seções anteriores (custo inicial: 3270).

### Iteração 1

- Potenciais: $u = (0,\ 10,\ 16,\ -8)$ e $v = (10,\ 15,\ 8)$.
- Entra a célula **(O3, D2)**, com $\Delta = -17$.
- Circuito: (O3, D2)+, (O3, D3)−, (O2, D3)+, (O2, D2)−. θ = 20. Sai (O3, D3).

```
              D1    D2    D3
O1           100    0*
O2                  30    50
O3                  20
O4                        10
```

Custo: $1000 + 0 + 750 + 900 + 280 = 2930$ (queda de $20 \times 17 = 340$).

### Iteração 2

- Potenciais: $u = (0,\ 10,\ -1,\ -8)$ e $v = (10,\ 15,\ 8)$.
- Custos reduzidos das células não básicas:

| Célula | Cálculo | $\Delta$ |
|---|---|---|
| (O1, D3) | $20 - 0 - 8$ | 12 |
| **(O2, D1)** | $12 - 10 - 10$ | **−8** |
| (O3, D1) | $16 - (-1) - 10$ | 7 |
| (O3, D3) | $24 - (-1) - 8$ | 17 |
| (O4, D1) | $0 - (-8) - 10$ | −2 |
| (O4, D2) | $0 - (-8) - 15$ | −7 |

- Entra **(O2, D1)**. Circuito: (O2, D1)+, (O2, D2)−, (O1, D2)+, (O1, D1)−. θ = $\min(30, 100) = 30$. Sai (O2, D2).

```
              D1    D2    D3
O1            70    30
O2            30          50
O3                  20
O4                        10
```

Custo: $700 + 450 + 360 + 900 + 280 = 2690$ (queda de $30 \times 8 = 240$). Repare que a célula (O1, D2), que era degenerada (alocação 0), passou a ser útil.

### Verificação final

- Potenciais: $u = (0,\ 2,\ -1,\ -16)$ e $v = (10,\ 15,\ 16)$.
- Custos reduzidos: (O1, D3) = 4, (O2, D2) = 8, (O3, D1) = 7, (O3, D3) = 9, (O4, D1) = 6 e (O4, D2) = 1.

**Todos positivos: a solução é ótima**, e o custo mínimo é **2690**.

### Rotas da solução

| Origem | Destino | Quantidade | Custo unitário | Subtotal |
|---|---|---|---|---|
| O1 | D1 | 70 | 10 | 700 |
| O1 | D2 | 30 | 15 | 450 |
| O2 | D1 | 30 | 12 | 360 |
| O2 | D3 | 50 | 18 | 900 |
| O3 | D2 | 20 | 14 | 280 |
| **Total** | | | | **2690** |

Ajuste do balanceamento: a origem fictícia envia 10 unidades a D3. Isso significa que **D3 recebe 50 das 60 unidades pedidas** (10 ficam sem atendimento). Essa rota não é um frete real e não entra no custo total.

---

## 11. Maximização

Quando os valores da tabela representam **lucro** (e não custo), o objetivo é maximizar. O projeto usa a mesma equivalência do Simplex: maximizar o lucro é minimizar o lucro com sinal trocado. Na prática:

- internamente, os valores são multiplicados por −1 e o algoritmo roda como uma minimização;
- o valor total é recalculado ao final com os valores **originais**;
- $u$, $v$ e $\Delta$ são **exibidos com o sinal original**, para coincidir com os números digitados.

Consequência para a leitura das tabelas:

| | Minimização | Maximização |
|---|---|---|
| Entra na base | célula de menor $\Delta$ (negativo) | célula de **maior** $\Delta$ (positivo) |
| Solução é ótima quando | todos os $\Delta \ge 0$ | todos os $\Delta \le 0$ |
| Significado de $\Delta$ | quanto o custo cai por unidade | quanto o lucro sobe por unidade |

Exemplo: lucros `[[6, 8, 10], [8, 12, 13]]`, ofertas (30, 40) e demandas (20, 30, 20). O Canto Noroeste dá lucro 700. Na primeira iteração, a célula (O1, D3) tem $\Delta = +1$ (a maior) e entra com θ = 10, levando ao lucro **710**, que é ótimo.

---

## 12. Degeneração

Uma solução é **degenerada** quando alguma célula básica tem alocação **zero**, ou seja, quando existe uma aresta na árvore que "não carrega nada". Ela surge de duas formas:

1. **Empate no Canto Noroeste:** oferta e demanda se esgotam juntas (como em O1 e D1 no exemplo), e a próxima célula básica fica com 0.
2. **Empate no θ:** várias células de sinal − chegam a zero na mesma iteração, e só uma sai (seção 9).

O efeito prático é um pivô com **θ = 0**: a célula entra, mas nenhuma quantidade se move, e o custo **não muda** naquela iteração. Isso não é um erro: a base muda e a iteração seguinte costuma voltar a melhorar o custo.

O risco teórico é a **ciclagem**: em casos raros, uma sequência de pivôs com θ = 0 pode voltar a uma base já visitada e repetir indefinidamente. O projeto não implementa regra anticiclagem; em vez disso, limita o algoritmo a **1000 iterações**. Ao atingir o limite, a página exibe o status "Degeneração", com as iterações realizadas até ali.

> Atingir o limite **não prova** que houve ciclagem: prova apenas que o limite foi excedido. Na prática, com no máximo 12×12 células, é extremamente raro.

---

## 13. Interpretação dos resultados

### Status

| Status | Significado | Como o algoritmo detecta |
|---|---|---|
| **OPTIMAL** | Solução ótima. | Nenhum custo reduzido a melhorar e nenhuma célula não básica com $\Delta = 0$. |
| **MULTIPLE_OPTIMAL** | Há ao menos uma célula não básica com $\Delta = 0$. Em geral, existem outras soluções com o mesmo valor total. | Alguma célula não básica tem $\Delta$ dentro da tolerância de zero. |
| **DEGENERATE_CYCLING** | O limite de 1000 iterações foi atingido sem convergir. | Lançada como `TransportationConvergenceException` e tratada pelo `GlobalExceptionHandler`. |

Não há status de inviável ou ilimitado (seção 4).

**Exemplo de múltiplas soluções.** Se todos os custos forem iguais (por exemplo, 1) em um problema 2×2 com ofertas (10, 10) e demandas (10, 10), qualquer distribuição custa 20. A solução encontrada é uma delas, e a célula não usada tem $\Delta = 0$: usá-la levaria a outra solução de mesmo custo. O status "Múltiplas Soluções" avisa que a resposta exibida não é a única.

### Rotas

Uma **rota** representa uma alocação positiva da solução final. Cada rota guarda origem, destino, quantidade, custo unitário e se é **fictícia**. O subtotal é `quantidade × custo unitário`.

- Rotas **reais** (entre origem e destino reais) formam o custo total.
- Rotas **fictícias** são os ajustes do balanceamento: "oferta não utilizada" (destino fictício) ou "demanda não atendida" (origem fictícia). Não entram no custo total.
- Só aparecem rotas com quantidade maior que a tolerância; alocações zero (inclusive as degeneradas) não viram rotas.

### Como ler o passo a passo da página

Cada iteração mostra **o estado antes do pivô**: as alocações atuais, os potenciais $u$ e $v$, os custos reduzidos $\Delta$ das células não básicas, a célula que entra, o circuito com os sinais, θ e a célula que sai. O resultado da troca aparece na iteração seguinte.

- A primeira iteração ("Canto Noroeste") não tem $u$, $v$ nem $\Delta$, pois ainda não foram calculados.
- A última ("Final") não tem pivô: ela serve como **prova da otimalidade**, mostrando que todos os $\Delta$ têm o sinal correto.
- O valor exibido em cada iteração é o custo (ou lucro) do estado mostrado, sem as rotas fictícias.

---

## 14. Limitações conhecidas

- **Sem regra anticiclagem.** O algoritmo escolhe sempre a célula de menor $\Delta$ (desempate pela ordem das linhas) e limita-se a 1000 iterações. O status "Degeneração" significa apenas que o limite foi atingido.
- **`MULTIPLE_OPTIMAL` pode ser um falso positivo.** Em uma solução degenerada, uma célula não básica com $\Delta = 0$ pode levar a um pivô com θ = 0, que não produz uma solução diferente. O status indica *possibilidade* de outras soluções, não certeza.
- **Só um método de solução inicial.** O Canto Noroeste ignora os custos e tende a exigir mais iterações do que o Custo Mínimo ou o método de Vogel (não implementados).
- **Custo zero nas fictícias.** O modelo não permite atribuir uma penalidade a oferta não utilizada ou demanda não atendida.
- **Sem rotas proibidas ou capacidades.** Não é possível proibir uma rota nem limitar a quantidade enviada por ela, e não há transbordo (envio passando por pontos intermediários).
- **Tamanho limitado a 12 × 12** e ofertas e demandas estritamente positivas (zero é rejeitado na validação).
- **Tolerância numérica.** Diferenças menores que $10^{-9}$ são tratadas como zero. Com ofertas e demandas decimais, erros de ponto flutuante são possíveis, e a exibição converte números em frações apenas quando o denominador é até 10000.
- **Uma só solução exibida.** Mesmo com múltiplas soluções ótimas, a página mostra apenas uma delas.

---

## 15. Glossário

| Termo | Definição |
|---|---|
| **Origem** | Ponto que fornece o produto (linha da tabela). |
| **Destino** | Ponto que recebe o produto (coluna da tabela). |
| **Oferta** | Quantidade disponível em uma origem. |
| **Demanda** | Quantidade necessária em um destino. |
| **Custo unitário** | Custo (ou lucro, na maximização) de enviar uma unidade de uma origem a um destino. |
| **Alocação** | Quantidade enviada por uma célula. |
| **Rota** | Alocação positiva da solução final, com origem, destino, quantidade e custo unitário. |
| **Balanceamento** | Igualar oferta total e demanda total criando uma origem ou destino fictício. |
| **Origem fictícia** | Linha criada quando a demanda excede a oferta; representa a demanda não atendida. |
| **Destino fictício** | Coluna criada quando a oferta excede a demanda; representa a oferta não utilizada. |
| **Canto Noroeste** | Método que gera a solução inicial começando pela célula superior esquerda, ignorando custos. |
| **Célula básica** | Célula que faz parte da base (aresta da árvore); pode ter alocação positiva ou zero. |
| **Célula não básica** | Célula fora da base; tem alocação zero e não é uma rota. |
| **Base** | Conjunto das *m + n − 1* células básicas. |
| **Grafo** | Conjunto de nós ligados por arestas. |
| **Grafo bipartido** | Grafo com dois grupos de nós (origens e destinos) em que as arestas só ligam um grupo ao outro. |
| **Árvore** | Grafo conectado e sem ciclos; com *N* nós, tem *N − 1* arestas. |
| **MODI** | *Modified Distribution*: método que calcula os potenciais $u$ e $v$ e os custos reduzidos para melhorar a solução. |
| **Potenciais ($u$, $v$)** | Valores associados a origens e destinos, tais que $u + v = c$ nas células básicas (variáveis duais). |
| **Custo reduzido ($\Delta$)** | $c - u - v$ de uma célula não básica; indica quanto o total varia por unidade enviada por ela. |
| **Célula que entra** | Célula não básica escolhida para entrar na base (menor $\Delta$ na minimização). |
| **Célula que sai** | Célula de sinal − do circuito que chega a zero e deixa a base. |
| **Circuito** | Ciclo formado pela célula que entra e o caminho da árvore entre seus extremos, com sinais alternados. |
| **θ** | Quantidade movida pelo circuito: o menor valor entre as células de sinal −. |
| **Degeneração** | Situação em que uma célula básica tem alocação zero. |
| **Ciclagem** | Repetição indefinida de bases, possível em soluções degeneradas. |
| **Solução ótima** | Solução cujo total não pode ser melhorado. |
| **Múltiplas soluções** | Mais de uma alocação com o mesmo valor ótimo. |

---

## 16. Mapa entre teoria e código

| Conceito | Onde está no código |
|---|---|
| Modelo do problema (custos, ofertas, demandas, tipo de otimização) e validações | `TransportationProblem`, `OptimizationType` |
| Balanceamento e origem ou destino fictício | `TransportationSolver#createTableau`, `BalanceInfo`, `BalanceType` |
| Estado interno (custos, alocações, base, potenciais, custos reduzidos) | `TransportationTableau` |
| Solução inicial (Canto Noroeste) | `TransportationSolver#northwestCorner` |
| Laço principal e limite de 1000 iterações | `TransportationSolver#iterate` |
| Potenciais $u$ e $v$ (BFS na árvore da base) | `TransportationSolver#modifiedDistribution`, `Node` (registro privado) |
| Custos reduzidos | `TransportationSolver#calculateReducedCosts` |
| Escolha da célula que entra | `TransportationSolver#findEnteringCell` |
| Circuito de compensação | `TransportationSolver#findCircuit`, `CircuitStep` |
| θ, atualização das alocações e célula que sai | `TransportationSolver#applyCircuit`, `PivotStep` |
| Status `OPTIMAL` e `MULTIPLE_OPTIMAL` | `TransportationSolver#getStatusResult`, `TransportationStatusResult` |
| Registro passo a passo exibido na página | `TransportationIteration`, `IterationCell` |
| Rotas e custo total | `TransportationSolver#getResult`, `TransportationRoute` |
| Cabeçalho da tabela (rótulos, custos, ofertas e demandas) | `TransportationSolver#buildTableauHeader`, `TableauHeader` |
| Resultado final | `TransportationResult` |
| Limite de iterações atingido | `TransportationConvergenceException`, `GlobalExceptionHandler` |
| Formatação de números e tolerância | `MathHelper` |
| Cópia profunda das matrizes | `ArrayHelper` |
| Formulário e rotas web | `WebController`, `transport.html`, `dynamic-table.js` |
| Página de resultado | `transport-result.html` |

---

Para experimentar na prática, acesse a rota `/transport` da aplicação e preencha o formulário com o seu próprio problema de transporte.