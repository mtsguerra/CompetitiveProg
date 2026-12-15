# TREINO — aprender a resolver USANDO a cheatsheet

**Para que serve:** na prova você não vai inventar algoritmo; vai **reconhecer o modelo, copiar a
solução da CHEATSHEET e mudar poucas linhas**. Este arquivo treina exatamente isso.
Cada problema diz qual modelo (`M1`–`M16`, seção 3 da CHEATSHEET) e qual solução-base (`PCxxx`)
usar. Todos os exemplos foram **calculados por um programa de referência** e, quando possível,
conferidos com **força bruta** em centenas de casos aleatórios.

**Sumário:** `A` Previsões (o que deve cair) · `B` Como treinar com a folha · `C` Reconhecimento
rápido (2 min por item) · `D` Problemas por modelo (42) · `E` Simulados de prova · `F` Respostas do `C`

---

## A. Previsões — o que deve cair (palpite fundamentado, não informação)
O Contest #2 cobre **DP I, DP II, Grafos I e Grafos II** em 5 problemas. Os conjuntos semanais
são versões Mooshak de problemas clássicos (UVa, CSES, SPOJ, MIUP), e o contest deve seguir o mesmo
estilo: **1–2 de DP, 1 de Grafos I, 1–2 de Grafos II**, possivelmente um "misturado" (BFS + DP, como o PC034).

| Chance | Método | Por quê | Modelo | Treino |
|---|---|---|---|---|
| ★★★ muito alta | **BFS em grid** (passos, várias fontes, componentes) | aparece em 4 dos problemas (PC034, 038, 040, 042) | M9 | 9.1–9.3 |
| ★★★ | **Dijkstra** (grafo ou grid; com estado extra) | PC044 e PC045; é o centro de Grafos II | M13 | 13.1–13.4 |
| ★★★ | **DP clássica** de sequências: mochila, LIS, LCS/edição, intervalo | DP I inteiro é isso | M1–M4 | 1.x–4.x |
| ★★ alta | **Ordenação topológica** (Kahn) | PC039; fácil de variar ("IMPOSSIBLE", lexicográfica) | M11 | 11.1 |
| ★★ | **Bellman-Ford** / ciclo negativo | PC046 | M14 | 14.1 |
| ★★ | **Fluxo / emparelhamento** | PC047 | M15 | 15.1–15.2 |
| ★★ | **Contagem com memo** / jogos | PC033, PC035 | M5, M7 | 5.x, 7.x |
| ★ média | **SCC** (Kosaraju) + DP no DAG | PC043 | M12 | 12.1 |
| ★ | **DP de dígitos** | PC037 | M8 | 8.x |
| ★ | **BFS em estados** | PC041 | M10 | 10.1 |
| ★ | **MST** (Kruskal) | está no tema (CF 160D) mas não nos PC | M16 | 16.1 |

**Variações que mais aparecem em prova** (e que a folha cobre com 1–3 linhas): mínimo ↔ máximo;
"exatamente" ↔ "no máximo"; módulo `1e9+7`; imprimir `-1`/`IMPOSSIBLE`; vários casos de teste;
salas 0..N-1 ↔ 1..N; grafo dirigido ↔ não dirigido; custo na aresta ↔ na célula; orçamento K.

---

## B. Como treinar com a cheatsheet (o método)
**Regra de ouro:** nunca comece do zero. Comece **colando a solução-base** e altere.

### O ciclo de 6 passos (use em TODO problema, inclusive na prova)
1. **Pista (1 min):** sublinhe no enunciado as palavras da tabela da seção 2 da CHEATSHEET.
2. **Modelo (1 min):** escreva `M? / PCxxx` no papel. Na dúvida entre dois, leia as tabelas "o que mudar" dos dois.
3. **Diferenças (3 min):** compare **entrada, saída, objetivo (min/max/contar), limites** com o PCxxx.
   Liste as diferenças. Cada uma é uma linha da tabela "o que mudar" ou uma linha da leitura.
4. **Copiar e mudar:** cole a base. Mude **primeiro a leitura** e depois a lógica, uma diferença por vez.
5. **Testar:** os exemplos, depois o menor caso (n = 1, grid 1×1), depois o impossível (`-1`).
6. **Registrar (30 s):** escreva na margem da folha: "PCxxx + mudei X". É isso que fixa.

### Ficha de cada problema (copie no caderno)
```
Problema: ____   Modelo: M__   Base: PC___   Tempo: __ min
Diferenças: 1) ______ 2) ______ 3) ______
Linhas mudadas: ______
Erro que cometi: ______   (se repetir 2x → escreva na seção 9 da folha)
```

### Três tipos de treino
| Tipo | Como | Quando |
|---|---|---|
| **Reconhecer** | seção `C`: só diga modelo + base, sem codar | 10 min, antes de dormir e de manhã |
| **Copiar e mudar** | seção `D`: com a folha aberta, cronometrado | o grosso do tempo |
| **Simulado** | seção `E`: 3 problemas em 1h30, só com a folha impressa | amanhã de manhã |

**Marcadores:** `★` muda 1–3 linhas · `★★` muda a leitura e um trecho · `★★★` junta duas ideias / muda o estado.

---

## C. Reconhecimento rápido (só diga `M?` + base; respostas na seção `F`)
1. "Dado um tabuleiro com `S`, `E` e paredes, qual o menor número de passos?"
2. "Há N tarefas e pares (a, b): a antes de b. Imprima uma ordem válida, a menor lexicográfica."
3. "Duas palavras; qual o menor número de operações para transformar uma na outra?"
4. "N cidades, estradas com pedágio; pode usar no máximo K cupons que zeram um pedágio."
5. "Quantos inteiros entre a e b têm a soma dos dígitos divisível por 7?"
6. "Pilhas numa fila; juntar duas vizinhas custa a soma delas. Custo mínimo para ficar uma só."
7. "Dois jogadores tiram 1, 3 ou 4 fichas; quem não pode jogar perde. Quem ganha?"
8. "N alunos, M projetos; cada aluno lista os projetos que aceita; cada projeto aceita 1 aluno. Máximo de alunos alocados."
9. "Grafo dirigido; o jogador pode passar várias vezes; cada aresta soma pontos (podem ser negativos). Maior pontuação, ou -1 se infinita."
10. "Mapa de letras; quantas regiões conexas de cada letra?"
11. "Itens com peso e valor, k cópias de cada; capacidade W; valor máximo."
12. "Conectar todas as N casas com cabos de custo mínimo."
13. "Sequência; maior subsequência que sobe e depois desce."
14. "Rede de cidades com mão única; quantas 'regiões' onde todos se alcançam?"
15. "Grid de números; menor soma de um caminho do canto ao canto andando nas 4 direções."
16. "Quantas sequências de A e B de tamanho n sem 3 letras iguais seguidas?"

---

## D. Problemas por modelo

### M1 — Duas sequências: tomar/pular (base PC026, ex29)

#### 1.1 Harmonia com exatamente K pares `★★★` — 25 min
Igual ao PC026, mas Alice e Bob escolhem **exatamente K** notas cada (na ordem original). Maximize a
soma dos produtos. Garante-se `K ≤ min(n, m)`. **Entrada:** `n`, a sequência de Alice; `m`, a de Bob; `K`.
**Exemplos:**

```
4
2 1 -2 5
3
3 0 -6
2
```
→ `18`

```
4
2 1 -2 5
3
3 0 -6
1
```
→ `15`

```
5
1 -1 2 -2 3
4
-1 2 -3 1
3
```
→ `13`
**Mude (se travar):** estado ganha `c` = pares já formados; base `c == 0 → 0`; estados impossíveis = `-∞`
(não some neles); tomar o par vem da camada `c - 1`. *(Você já está nele: termine sem olhar a resposta.)*

#### 1.2 Harmonia podendo não tocar nada `★` — 5 min
Igual ao PC026, mas agora é permitido escolher **zero** pares (harmonia 0).
**Exemplos:**

```
4
2 1 -2 5
3
3 0 -6
```
→ `18`

```
3
-1 -2 -3
2
4 5
```
→ `0`

```
3
-2 3 -1
3
-4 -5 2
```
→ `16`
**Mude:** o valor inicial do `dp` (tabela do M1).

#### 1.3 Melodia comum (LCS de números) `★` — 10 min
Duas sequências de inteiros. Tamanho da maior subsequência **comum**. **Entrada:** `n`, A; `m`, B.
**Exemplos:**

```
7
1 3 4 1 2 1 3
7
3 4 1 2 1 3 5
```
→ `6`

```
3
5 6 7
3
1 2 3
```
→ `0`
**Mude:** PC026 com `+1` só quando `a[i-1] == b[j-1]`, ou o `lcs` da seção 8 com `int[]`.

#### 1.4 Distância de edição `★` — 10 min
`T` pares de strings; menor nº de inserções/remoções/trocas para transformar a 1ª na 2ª.
**Exemplos:**

```
3
kitten sitting
sunday saturday
abc abc
```
→
```
3
3
0
```
**Mude:** nada no `edit` (seção 8): treine só a leitura de vários casos.

#### 1.5 Palíndromo só com inserções `★` — 10 min
`T` strings; menor nº de **inserções** para cada uma virar palíndromo.
**Exemplos:**

```
4
abcd
aab
racecar
abcda
```
→
```
3
1
0
2
```
**Mude:** `n - lcs(s, reverso(s))`; confira com o PC029 sem o `replace` (deve dar o mesmo).

---

### M2 — DP em intervalo (base PC027)

#### 2.1 Cortar a vara `★★` — 20 min
Vara de comprimento `L` com `c` posições de corte (crescentes). Cortar um pedaço de comprimento `x`
custa `x`. Custo total mínimo. **Entrada:** `L c` e as posições.
**Exemplos:**

```
10 3
2 4 7
```
→ `20`

```
100 3
25 50 75
```
→ `200`

```
7 4
1 3 4 5
```
→ `16`
**Mude:** linha "cortar vara" do M2.

#### 2.2 Multiplicação de matrizes `★★` — 20 min
`n` matrizes; a `i` tem dimensões `p[i-1] × p[i]`. Multiplicar `p×q` por `q×r` custa `p·q·r`.
Custo mínimo. **Entrada:** `n` e `p0..pn`.
**Exemplos:**

```
3
10 30 5 60
```
→ `4500`

```
4
40 20 30 10 30
```
→ `26000`

```
1
10 20
```
→ `0`
**Mude:** linha "matrizes" do M2 (sem prefixo).

#### 2.3 Juntar pilhas `★` — 10 min
`n` pilhas numa fila; juntar duas **vizinhas** custa a **soma** das duas (a nova pilha tem essa soma).
Custo mínimo para ficar uma só. **Entrada:** `n` e os tamanhos.
**Exemplos:**

```
4
4 1 1 4
```
→ `18`

```
3
1 2 3
```
→ `9`

```
5
3 1 4 1 5
```
→ `32`
**Mude:** o PC027 quase inteiro; o custo de juntar é `soma[i..j]` (sem `% 100`).

#### 2.4 Cortes em palíndromos `★★` — 20 min
`T` strings; menor nº de cortes para que todo pedaço seja palíndromo.
**Exemplos:**

```
4
aab
abc
racecar
abacdc
```
→
```
1
2
0
1
```
**Mude:** linha "partir string em palíndromos" do M2.

---

### M3 — LIS (base PC028)

#### 3.1 Bitônica `★` — 10 min
Maior subsequência estritamente crescente e depois estritamente decrescente; os lados **podem ter
tamanhos diferentes** (um lado pode ser só o pico). **Entrada:** `n` e a sequência.
**Exemplos:**

```
8
1 11 2 10 4 5 2 1
```
→ `6`

```
6
12 11 40 5 3 1
```
→ `5`

```
6
80 60 30 40 20 10
```
→ `5`

```
3
1 2 3
```
→ `3`
**Mude:** uma linha (M3, "bitônica").

#### 3.2 Crescente de soma máxima `★★` — 15 min
Subsequência estritamente crescente de **soma** máxima. `n ≤ 2000`, valores positivos.
**Exemplos:**

```
7
1 101 2 3 100 4 5
```
→ `106`

```
4
3 4 5 10
```
→ `22`

```
4
10 5 4 3
```
→ `10`
**Mude:** o `tail` não serve para soma: use a linha O(n²) do M3.

#### 3.3 Não-decrescente `★` — 10 min
`T` casos; tamanho da maior subsequência **não-decrescente** (`≤`).
**Exemplos:**

```
3
6
1 3 3 2 2 4
4
5 5 5 5
5
5 4 3 2 1
```
→
```
4
4
1
```
**Mude:** linha "não-estrita" do M3 (só a busca binária).

#### 3.4 Envelopes `★★` — 20 min
`n` envelopes `(largura, altura)`. Um cabe no outro se **as duas** medidas forem estritamente menores.
Maior cadeia de envelopes um dentro do outro.
**Exemplos:**

```
4
5 4
6 4
6 7
2 3
```
→ `3`

```
3
1 1
1 2
1 3
```
→ `1`

```
5
2 2
3 3
4 4
3 5
5 6
```
→ `4`
**Mude:** linha "pares (a, b)" do M3: ordenação + `getMaxSeqAsc` nas alturas.

---

### M4 — Mochila e moedas (base PC031 + seção 8)

#### 4.0 PC030 Making Change `★★★` — 40 min (o da lista que falta)
Roteiro: (1) trabalhe em unidades de 5c, lendo `"0.95"` como texto; (2) você paga com as suas moedas
(limitadas) → `minCoinsBounded`; o lojista devolve com ilimitadas → `minCoinsUnbounded`; (3) teste todo
total pago `t ≥ preço`: `pay[t] + change[t - preço]`; (4) a entrada termina com `0 0 0 0 0 0`.
Exemplos do enunciado: `2 4 2 2 1 0 0.95` → `2`; `2 4 2 0 1 0 0.55` → `3`.

#### 4.1 Mochila 0/1 `★` — 10 min
`n W`; os `n` pesos; os `n` valores. Cada item **uma vez**. Valor máximo com peso total `≤ W`.
**Exemplos:**

```
4 7
1 3 4 5
1 4 5 7
```
→ `9`

```
3 5
6 7 8
10 10 10
```
→ `0`

```
3 50
10 20 30
60 100 120
```
→ `220`
**Mude:** PC031 sem o laço de bundles (linha "0/1" do M4).

#### 4.2 Formas de pagar (combinações) `★` — 10 min
`n X` e `n` moedas ilimitadas. Quantas **combinações** (ordem não importa) somam `X`, mod `1e9+7`.
**Exemplos:**

```
3 9
2 3 5
```
→ `3`

```
2 4
1 2
```
→ `3`

```
1 3
2
```
→ `0`
**Mude:** linha "quantas formas (ordem não importa)".

#### 4.3 Formas de pagar (sequências) `★` — 5 min
Igual ao 4.2, mas a **ordem importa** (`1+2` e `2+1` são diferentes).
**Exemplos:**

```
3 9
2 3 5
```
→ `8`

```
2 4
1 2
```
→ `5`

```
3 4
1 2 3
```
→ `7`
**Mude:** troque a ordem dos dois `for` do 4.2. Compare as respostas com o 4.2.

#### 4.4 Moedas limitadas, mínimo `★` — 10 min
`n X`; `n` valores; `n` quantidades. Menor nº de moedas que soma exatamente `X`, ou `-1`.
**Exemplos:**

```
3 18
1 5 10
3 2 1
```
→ `5`

```
2 9
2 5
2 1
```
→ `3`

```
2 3
2 5
2 1
```
→ `-1`

```
3 6
1 3 4
5 5 5
```
→ `2`
**Mude:** nada no `minCoinsBounded`: leitura + `INF → -1`.

#### 4.5 Moedas ilimitadas, mínimo `★` — 5 min
`n X` e `n` moedas ilimitadas. Menor nº de moedas, ou `-1`. (O guloso falha no 1º exemplo.)
**Exemplos:**

```
3 6
1 3 4
```
→ `2`

```
1 3
2
```
→ `-1`

```
4 63
1 5 10 25
```
→ `6`

#### 4.6 Pagar com troco (mini PC030) `★★` — 20 min
Você tem `c1 c3 c4` moedas de valor 1, 3 e 4; o lojista tem infinitas de 1, 3 e 4. Você paga `≥ preço`,
ele devolve o troco com o mínimo de moedas. Minimize as moedas que **trocam de mãos**. **Entrada:** `c1 c3 c4 preço`.
**Exemplos:**

```
2 1 1 5
```
→ `2`

```
2 1 1 6
```
→ `3`

```
0 0 2 5
```
→ `3`
**Faça depois do 4.0** (mesma estrutura).

---

### M5 — Contagem com estado (base PC033)

#### 5.1 Sem k iguais seguidos `★★` — 15 min
`T` casos `n k`: quantas strings de tamanho `n` com letras `A`/`B` **não** têm mais de `k` letras iguais
seguidas? Mod `1e9+7`.
**Exemplos:**

```
4
3 1
4 2
5 5
10 3
```
→
```
2
10
32
548
```
**Mude:** estado = `(posição, última letra, quantas iguais seguidas)` (linha do M5).

#### 5.2 Caminhos no grid `★` — 10 min
Grid `r × c` com `.` livre e `#` bloqueado. Quantos caminhos do canto superior esquerdo ao inferior
direito andando só para **baixo** ou para a **direita**? Mod `1e9+7`.
**Exemplos:**

```
3 3
...
.#.
...
```
→ `2`

```
3 4
....
.#..
..#.
```
→ `2`

```
2 2
.#
#.
```
→ `0`

---

### M6 — Escolher k itens com espaçamento (base PC034, `rec`)

#### 6.1 k postes `★` — 10 min
`n b g` e os `n` custos. Escolha **exatamente `b`** posições com índices distantes **pelo menos `g`**
(se escolheu `i`, a próxima é `≥ i + g`). Custo mínimo ou `-1`.
**Exemplos:**

```
6 2 3
5 1 3 2 4 6
```
→ `5`

```
5 3 2
1 1 1 1 1
```
→ `3`

```
4 3 2
1 2 3 4
```
→ `-1`
**Mude:** apague as BFS do PC034; `distances` = custos lidos; `-1` se der o "infinito".

#### 6.2 Ladrão de casas `★` — 10 min
`n` valores (podem ser negativos); escolha casas **não vizinhas** (quantas quiser, até nenhuma). Soma máxima.
**Exemplos:**

```
5
2 7 9 3 1
```
→ `12`

```
4
-1 -2 -3 -4
```
→ `0`

```
6
5 -1 5 -1 5 10
```
→ `20`
**Mude:** linha "house robber" do M6.

---

### M7 — Jogos (base PC035)

#### 7.1 Tirar 1..k pedras `★` — 10 min
`T` casos `n k`: há `n` pedras; cada jogada tira de 1 a `k`; **quem não pode jogar perde**. Imprima
`first` se quem começa ganha, senão `second`.
**Exemplos:**

```
5
1 1
2 1
4 3
5 3
10 4
```
→
```
first
second
second
first
second
```
**Mude:** estado é só `n`: `boolean[] win` (linha do M7). Depois ache o padrão (`n % (k+1)`).

#### 7.2 Jogadas de um conjunto `★` — 10 min
`m` e os `m` valores permitidos; `T` e `T` valores de `n`. Mesma regra do 7.1.
**Exemplos:**

```
3
1 3 4
7
1 2 3 4 5 6 7
```
→
```
first
second
first
first
first
first
second
```

---

### M8 — DP de dígitos (base PC037)

#### 8.1 Soma dos dígitos `★★` — 20 min
`T` casos `a b S`: quantos inteiros em `[a, b]` têm a soma dos dígitos decimais igual a `S`?
**Exemplos:**

```
3
1 100 5
10 1000 10
1 1000000 27
```
→
```
6
63
55252
```
**Mude:** linha "decimal" do M8 e depois os 7 passos da linha "soma dos dígitos = S" (na ordem).

#### 8.2 Sem dígitos vizinhos iguais `★★` — 20 min
`T` casos `a b` (`a ≥ 1`): quantos inteiros em `[a, b]` **não** têm dois dígitos vizinhos iguais?
**Exemplos:**

```
4
1 20
100 200
1 1000
55 66
```
→
```
19
81
819
10
```
**Mude:** estado = último dígito (cuidado com zeros à esquerda: `started`).

#### 8.3 Exatamente k uns `★` — 10 min
`T` casos `a b k`: quantos inteiros em `[a, b]` têm exatamente `k` dígitos `1` em binário?
**Exemplos:**

```
3
1 10 2
1 100 3
64 127 7
```
→
```
5
33
1
```
**Mude:** o PC037 contando só os uns; base `uns == k`.

---

### M9 — Grid: BFS / flood fill (bases PC038, PC040, PC042)

#### 9.1 Ilhas `★` — 15 min
`h w` e o grid (`#` terra, `.` água), 4 direções. Número de ilhas e tamanho da maior.
**Exemplos:**

```
5 5
##..#
#...#
..#..
....#
##.##
```
→ `5 3`

```
2 4
....
....
```
→ `0 0`
**Mude:** PC038: só começa a BFS em `#`; a BFS devolve o tamanho.

#### 9.2 Labirinto `★` — 10 min
`h w` e o grid com `S`, `E`, `.` e `#`. Menor nº de passos de `S` a `E`, ou `-1`.
**Exemplos:**

```
5 7
S.#....
..#.##.
....#..
.##...#
...#..E
```
→ `10`

```
3 3
S#E
.#.
.#.
```
→ `-1`
**Mude:** PC040 com uma fonte só (`S`); `#` é parede.

#### 9.3 Lagos `★★` — 15 min
`h w` e o grid (`#` terra, `.` água). Um **lago** é uma região de água que **não toca a borda**. Quantos lagos?
**Exemplos:**

```
5 6
######
#..#.#
######
#.....
######
```
→ `2`

```
4 4
####
#..#
#..#
####
```
→ `1`

```
3 3
...
.#.
...
```
→ `0`
**Mude:** PC042: região sem `border` = conta.

---

### M10 — BFS em estados (base PC041)

#### 10.1 Jarras de água `★★` — 20 min
Jarras de capacidades `A` e `B` (começam vazias); alvo `T`. Operações, nesta ordem:
`a` encher A, `b` encher B, `c` esvaziar A, `d` esvaziar B, `e` despejar A→B, `f` despejar B→A.
Imprima o menor nº de operações até alguma jarra ter `T` litros e, na linha seguinte, a sequência
(a menor lexicográfica entre as mais curtas); `-1` se impossível. **Entrada:** `A B T`.
**Exemplos:**

```
3 5 4
```
→
```
6
bfcfbf
```

```
2 6 5
```
→ `-1`

```
4 3 2
```
→
```
4
bfbf
```
**Mude:** estado `a + "," + b`; seis operações no lugar de A/B/C; teste de parada `a == T || b == T`.

---

### M11 — Ordenação topológica (base PC039)

#### 11.1 Pré-requisitos `★★` — 15 min
`n m` e `m` pares `a b` (a tarefa `a` vem antes da `b`), tarefas `1..n`. Imprima a ordem válida
**lexicograficamente menor** (separada por espaços) ou `IMPOSSIBLE` se houver ciclo.
**Exemplos:**

```
5 4
1 2
3 2
2 4
5 4
```
→ `1 3 2 5 4`

```
3 3
1 2
2 3
3 1
```
→ `IMPOSSIBLE`

```
4 0
```
→ `1 2 3 4`
**Mude:** use o `topoSort` da seção 8 (nós 1..n); só escreva a leitura dos pares e a saída (`null` → `IMPOSSIBLE`). Para treinar mais: refaça a partir do PC039 trocando letras por números.

---

### M12 — SCC (base PC043)

#### 12.1 Regiões e estradas novas `★★` — 20 min
`n m` e `m` estradas dirigidas `a b`. Imprima o número de SCCs e o **menor número de estradas a
acrescentar** para que todos alcancem todos.
**Exemplos:**

```
5 5
1 2
2 1
2 3
3 4
4 3
```
→ `3 2`

```
3 3
1 2
2 3
3 1
```
→ `1 0`

```
4 2
1 2
3 4
```
→ `4 2`
**Mude:** linha "quantas arestas adicionar" do M12 (conte componentes sem entrada e sem saída no DAG).

---

### M13 — Dijkstra (bases PC044, PC045)

#### 13.1 Menor caminho em grafo `★` — 15 min
`n m` e `m` estradas **não dirigidas** `a b w` (salas 1..n). Menor custo de 1 até n, ou `-1`.
**Exemplos:**

```
5 6
1 2 2
2 5 5
1 3 1
3 4 1
4 5 2
2 3 1
```
→ `4`

```
4 2
1 2 3
3 4 1
```
→ `-1`
**Mude:** PC044 com o laço de vizinhos trocado por `graph.get(node)` (M13).

#### 13.2 K pedágios grátis `★★★` — 25 min
Como o 13.1, e na última linha `K`: até `K` estradas podem ser usadas **de graça**. Menor custo.
**Exemplos:**

```
4 4
1 2 10
2 4 10
1 3 1
3 4 30
1
```
→ `1`

```
4 4
1 2 10
2 4 10
1 3 1
3 4 30
0
```
→ `20`

```
4 4
1 2 10
2 4 10
1 3 1
3 4 30
2
```
→ `0`
**Mude:** PC045 com a linha "soma com K grátis" do M13 (PQ mínima, `+`, 2ª transição custa 0).

#### 13.3 Maior gargalo `★★` — 15 min
Como o 13.1, mas o valor de um caminho é a **menor** capacidade de suas estradas; maximize.
`-1` se não houver caminho.
**Exemplos:**

```
4 5
1 2 5
2 4 3
1 3 4
3 4 6
2 3 2
```
→ `4`

```
3 1
1 2 7
```
→ `-1`
**Mude:** PC045 com `k = 0` (só a 1ª transição) e salas 1..n.

#### 13.4 Contar caminhos mínimos `★★` — 20 min
`n m` e `m` estradas **dirigidas** `a b w`. Imprima o menor custo de 1 a n e **quantos** caminhos
têm esse custo (mod `1e9+7`), ou `-1`.
**Exemplos:**

```
4 5
1 2 1
1 3 1
2 4 1
3 4 1
1 4 3
```
→ `2 2`

```
3 2
1 2 5
2 3 5
```
→ `10 1`
**Mude:** `dijkstra` da seção 8 + o comentário "count shortest paths".

---

### M14 — Bellman-Ford (base PC046)

#### 14.1 High Score do mínimo `★★` — 15 min
Como o PC046, mas o **menor** score de 1 até n; `-1` se puder ser arbitrariamente pequeno.
**Exemplos:**

```
4 5
1 2 -3
2 4 1
1 3 2
3 4 -7
1 4 -4
```
→ `-5`

```
4 5
1 2 1
2 3 -2
3 2 1
3 4 1
1 4 5
```
→ `-1`

```
4 4
1 4 2
1 2 1
2 3 -5
3 2 1
```
→ `2`
**Mude:** linha "mínimo com ciclo negativo" do M14 (3 trocas).

---

### M15 — Fluxo (base PC047)

#### 15.1 Trabalhadores e tarefas `★` — 15 min
`W J m` e `m` pares `w j` (o trabalhador `w` sabe fazer a tarefa `j`; ambos a partir de 1). Cada um
faz no máximo uma tarefa e cada tarefa por no máximo um. Máximo de tarefas feitas.
**Exemplos:**

```
3 3 4
1 1
1 2
2 1
3 1
```
→ `2`

```
3 3 5
1 1
1 2
2 2
2 3
3 3
```
→ `3`
**Mude:** PC047: numeração dos nós (`w-1` e `W + j - 1`), imprime `flow`.

#### 15.2 Trabalhadores com capacidade `★` — 5 min
Como o 15.1, mas depois de `W J m` vem uma linha com `W` capacidades (quantas tarefas cada um pode fazer).
**Exemplos:**

```
2 4 5
2 1
1 1
1 2
1 3
2 3
2 4
```
→ `3`
**Mude:** `addEdge(source, w, cap[w])`.

---

### M16 — MST (seção 8)

#### 16.1 Cabos `★` — 10 min
`n m` e `m` cabos possíveis `a b custo`. Custo mínimo para ligar todas as casas, ou `IMPOSSIBLE`.
**Exemplos:**

```
4 5
1 2 1
2 3 4
3 4 2
1 4 3
1 3 5
```
→ `6`

```
4 2
1 2 1
3 4 1
```
→ `IMPOSSIBLE`
**Mude:** `kruskal` da seção 8 (já devolve `-1`).

---

## E. Simulados de prova (só com a folha impressa, cronometrado)
Faça um por vez. Mesma regra da prova: **30 min travado → passa para o próximo**. Depois corrija e
preencha a ficha da seção `B` para cada um.

| Simulado | Problemas | Tempo | Cobre |
|---|---|---|---|
| **S1** (hoje) | 2.1, 9.2, 13.1 | 1h | DP I + Grafos I + Grafos II, todos `★`/`★★` |
| **S2** (amanhã cedo) | 3.4, 5.1, 11.1, 14.1 | 1h30 | uma de cada tema |
| **S3** (se der tempo) | 1.1, 8.1, 12.1, 13.2, 15.1 | 2h30 | "prova completa", com os `★★★` |

**Depois de cada simulado:** quantos passaram de primeira? Qual erro se repetiu? Se foi erro de
leitura ou de borda → anote na seção 9 da CHEATSHEET.

---

## F. Respostas do reconhecimento rápido (seção C)
1 M9/PC040 (uma fonte) · 2 M11/PC039 · 3 M1/`edit` · 4 M13/PC045 (soma com K grátis) · 5 M8/PC037
(estado = soma % 7) · 6 M2/PC027 (custo = soma) · 7 M7/PC035 (estado = n) · 8 M15/PC047 ·
9 M14/PC046 · 10 M9/PC038 · 11 M4/PC031 · 12 M16/Kruskal · 13 M3/PC028 (L + R − 1) ·
14 M12/PC043 · 15 M13/PC044 · 16 M5/PC033 (estado com "iguais seguidas")
