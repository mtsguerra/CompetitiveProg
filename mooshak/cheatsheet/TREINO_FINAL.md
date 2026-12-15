# TREINO FINAL — usar cada código da folha (15/12, antes das 16:00)

**Objetivo:** não é aprender, é **treinar a mão**: achar o modelo, achar a base/trecho na folha
**impressa**, copiar e mudar só as linhas certas. Um exercício por modelo, **ordenados pela chance de
cair** (os `★★★` primeiro). Todos são **novos** (não estão no `TREINO.md`) e inspirados em problemas reais.
Os exemplos foram gerados por soluções de referência; os de M3, M5, M6 e M8 também foram conferidos com
força bruta.

**Como fazer (tempo é curto):**
- **F1–F6 (`★★★`): codar de verdade**, cronometrado, só com a folha impressa. Rode todos os exemplos.
- **F7–F16: no papel, 3 min cada:** escreva `M?`, a base, e **só as linhas que mudam**. Depois confira com
  o bloco **Revisão** do exercício. Se sobrar tempo, code os `★★`.
- Cada exercício tem uma **Revisão**: as armadilhas que o enunciado esconde. **Leia só depois** de tentar.

| # | Modelo | Chance | Tempo |
|---|---|---|---|
| F1 | M9 · Fuga do incêndio | ★★★ | 25 min |
| F2 | M13 · Passagem com desconto | ★★★ | 20 min |
| F3 | M1 · Corretor com custos | ★★★ | 15 min |
| F4 | M2 · Cortar a vara (com vários casos) | ★★★ | 20 min |
| F5 | M4 · Formas de dar o troco | ★★★ | 10 min |
| F6 | M3 · Caixas dentro de caixas | ★★★ | 15 min |
| F7 | M11 · Ordem das disciplinas | ★★ | 15 min |
| F8 | M14 · Buracos de minhoca | ★★ | 15 min |
| F9 | M15 · Alunos e projetos | ★★ | 20 min |
| F10 | M5 · Senhas de três letras | ★★ | 15 min |
| F11 | M7 · Pedras com jogadas fixas | ★★ | 10 min |
| F12 | M12 · Provando equivalências | ★ | 15 min |
| F13 | M8 · Soma dos dígitos divisível | ★ | 20 min |
| F14 | M10 · Cadeado de quatro rodas | ★ | 15 min |
| F15 | M6 · Lojas na avenida | ★ | 15 min |
| F16 | M16 · Ligar as aldeias | ★ | 15 min |

---

## F1 · M9 · Fuga do incêndio `★★★` — 25 min
*Inspirado em:* UVa 11624 *Fire!*

Um prédio é um grid `R × C` com `#` (parede), `.` (livre), **um** `J` (o João) e zero ou mais `F`
(focos de incêndio). A cada minuto o João anda para uma célula vizinha (4 direções) e, ao mesmo tempo,
o fogo se espalha de cada célula em chamas para as 4 vizinhas que não são parede. O João **não pode**
entrar numa célula que pega fogo no mesmo minuto em que ele chegaria ou antes. Ele escapa quando, estando
numa célula da **borda**, dá mais um passo para fora do grid.

**Entrada:** `R C` e as `R` linhas do grid. **Saída:** o menor número de minutos para escapar
(o passo para fora conta), ou `IMPOSSIBLE`. **Limites:** `1 ≤ R, C ≤ 1000`.

Exemplo 1:
```
4 4
####
#JF#
#..#
#..#
```
→
```
3
```
Exemplo 2:
```
3 5
#####
#J.F#
##.##
```
→
```
IMPOSSIBLE
```
Exemplo 3:
```
5 7
#######
#J....#
#.###.#
#.....F
#.#####
```
→
```
4
```

**Na folha:** PC040 (BFS com várias fontes, para o tempo do fogo) **+** o trecho "de S até E" do M9 (BFS do João).

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- "No mesmo minuto ou antes" = o João só entra se `fogo == -1` (nunca chega) **ou** `tempoJoão + 1 < fogo`.
- O João pode **já começar na borda**: a resposta é 1.
- `F` também é obstáculo para o João no minuto 0. Parede bloqueia o fogo **e** o João.
</details>

## F2 · M13 · Passagem com desconto `★★★` — 20 min
*Inspirado em:* CSES 1195 *Flight Discount*

Há `n` cidades e `m` voos **de mão única** `a b c` (de `a` para `b`, preço `c`). Você tem **um** cupom
que, usado em um voo, faz o preço dele virar `c / 2` (divisão inteira). Qual o menor preço para ir da
cidade `1` à cidade `n`?

**Entrada:** `n m` e `m` linhas `a b c`. **Saída:** o menor preço, ou `-1` se não dá para chegar.
**Limites:** `n ≤ 1e5`, `m ≤ 2e5`, `c ≤ 1e9`.

Exemplo 1:
```
3 4
1 2 3
2 3 1
1 3 7
2 1 5
```
→
```
2
```
Exemplo 2:
```
4 4
1 2 10
2 4 10
1 3 3
3 4 30
```
→
```
15
```
Exemplo 3:
```
3 1
1 2 5
```
→
```
-1
```

**Na folha:** Trecho "SOMA com até k estradas grátis" do M13 (PC045) **+** a linha "K descontos (paga metade)".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- `k = 1` fixo (não é lido). Voos **dirigidos** → `buildGraph(n, edges, true)`.
- `c ≤ 1e9` e até `n - 1` voos: a soma passa de `int` → `best` e a fila em `long`.
- Pode não usar o cupom: a resposta é o menor entre as camadas `0` e `1`.
</details>

## F3 · M1 · Corretor com custos `★★★` — 15 min
*Inspirado em:* CSES 1639 *Edit Distance* (com custos)

Inserir uma letra custa `I`, apagar custa `D` e trocar uma letra por outra custa `S`. Para cada par de
palavras `a b`, qual o menor custo para transformar `a` em `b`?

**Entrada:** `I D S`, depois `q` e `q` linhas `a b`. **Saída:** um custo por linha.
**Limites:** `|a|, |b| ≤ 2000`, custos `≤ 1000`.

Exemplo 1:
```
1 1 1
2
kitten sitting
abc abc
```
→
```
3
0
```
Exemplo 2:
```
2 3 4
1
abc ab
```
→
```
3
```
Exemplo 3:
```
1 5 10
1
ab ba
```
→
```
6
```

**Na folha:** `edit` da seção 8 **+** a linha "operações com custos diferentes" do M1.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Trocar pode ser **mais caro** que apagar + inserir (exemplo 3: `ab → ba` custa 6, não 20).
- Um `dp` **novo por par** (tamanhos diferentes).
- Quem é "inserir" e quem é "apagar": no `edit`, `delete` anda em `a` (`i + 1`) e `insert` anda em `b` (`j + 1`).
</details>

## F4 · M2 · Cortar a vara (com vários casos) `★★★` — 20 min
*Inspirado em:* UVa 10003 *Cutting Sticks*

Uma vara de comprimento `L` precisa ser cortada nas posições dadas (distâncias a partir da ponta
esquerda, em ordem crescente). Cortar um pedaço custa o **comprimento desse pedaço**. A ordem dos
cortes muda o custo total: qual o menor?

**Entrada:** vários casos; cada um tem `L`, depois `c` e as `c` posições. A entrada termina com `L = 0`.
**Saída:** `O custo mínimo é X.` por caso. **Limites:** `L < 1000`, `c < 50`.

Exemplo 1:
```
100
3
25 50 75
10
4
4 5 7 8
0
```
→
```
O custo mínimo é 200.
O custo mínimo é 22.
```

**Na folha:** Trecho "cortar vara" do M2 **+** "custo = soma" no `aux` do PC027.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- O laço de casos é `while (true)` com `L == 0 → break` (não há número de casos no início).
- Leia `L` **e** `c` **e** as posições: foi exatamente o bug do seu `m221`.
- O ponto final faz parte da saída: `"O custo mínimo é " + x + "."`.
</details>

## F5 · M4 · Formas de dar o troco `★★★` — 10 min
*Inspirado em:* CSES 1636 *Coin Combinations II*

Há `n` moedas de valores distintos (pode usar quantas quiser de cada). De quantas formas dá para
formar o valor `x`? A ordem **não** importa (`2+3` e `3+2` são a mesma forma). Resposta mod `1e9+7`.

**Entrada:** `n x` e os `n` valores. **Saída:** o número de formas. **Limites:** `n ≤ 100`, `x ≤ 1e6`.

Exemplo 1:
```
3 9
2 3 5
```
→
```
3
```
Exemplo 2:
```
2 7
2 4
```
→
```
0
```
Exemplo 3:
```
4 100
1 5 10 25
```
→
```
242
```

**Na folha:** Linha "quantas formas (ordem não importa)" do M4.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Moeda **por fora**, valor por dentro (se trocar os `for`, conta `2+3` e `3+2` separados).
- `dp` em `long` e `% MOD` a cada soma. Impossível → `0` (não `-1`).
</details>

## F6 · M3 · Caixas dentro de caixas `★★★` — 15 min
*Inspirado em:* LeetCode 354 *Russian Doll Envelopes* / UVa 437

Há `n` caixas `(w, h)` (sem girar). A caixa A cabe dentro da B se `wA < wB` **e** `hA < hB`
(estritamente). Qual o maior número de caixas que dá para encaixar uma dentro da outra?

**Entrada:** `n` e `n` linhas `w h`. **Saída:** o maior encaixe. **Limites:** `n ≤ 1e5`.

Exemplo 1:
```
5
5 4
6 4
6 7
2 3
3 5
```
→
```
3
```
Exemplo 2:
```
4
1 1
1 2
1 3
2 2
```
→
```
2
```

**Na folha:** Trecho "envelopes" do M3 (usa o `getMaxSeqAsc` do PC028).

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Largura igual **não** encaixa: por isso o desempate é altura **decrescente** (exemplo 2 testa isso: resposta 2, não 3).
- `n ≤ 1e5` → precisa do `tail` (O(n log n)); o O(n²) estoura.
</details>

## F7 · M11 · Ordem das disciplinas `★★` — 15 min
*Inspirado em:* CSES 1679 *Course Schedule*

Há `n` disciplinas e `m` pré-requisitos `a b` (`a` tem que vir antes de `b`). Imprima uma ordem para
fazer todas; se houver várias, a **menor lexicográfica**. Se não existe, `IMPOSSIBLE`.

**Entrada:** `n m` e `m` linhas `a b`. **Saída:** a ordem (separada por espaço) ou `IMPOSSIBLE`.
**Limites:** `n ≤ 1e5`, `m ≤ 2e5`.

Exemplo 1:
```
5 3
1 2
3 1
4 5
```
→
```
3 1 2 4 5
```
Exemplo 2:
```
3 3
1 2
2 3
3 1
```
→
```
IMPOSSIBLE
```
Exemplo 3:
```
4 2
4 1
4 2
```
→
```
3 4 1 2
```

**Na folha:** `topoSort` da seção 8 **+** `buildNeighbors(n, readEdges(m, false), true, false)`.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Pré-requisito repetido: o `HashSet` já ignora (senão o `count` fica errado).
- Imprimir com `StringBuilder`/espaços, não `ArrayList.toString()` (que põe `[` e `,`).
</details>

## F8 · M14 · Buracos de minhoca `★★` — 15 min
*Inspirado em:* UVa 558 *Wormholes*

Há `n` sistemas estelares `0..n-1` e `m` buracos de minhoca **de mão única** `a b t`: atravessar leva
`t` anos (pode ser **negativo**: volta no tempo). Partindo do sistema `0`, dá para voltar no tempo
indefinidamente (existe um ciclo de tempo total negativo alcançável a partir do 0)?

**Entrada:** `T` casos; cada um com `n m` e `m` linhas `a b t`. **Saída:** `possible` ou `not possible`.
**Limites:** `n ≤ 1000`, `m ≤ 2000`.

Exemplo 1:
```
2
3 3
0 1 1000
1 2 15
2 1 -42
4 4
0 1 10
1 2 20
2 3 30
3 0 -60
```
→
```
possible
not possible
```

**Na folha:** Trecho "Bellman-Ford do MÍNIMO" do M14 **+** a linha "só existe ciclo?".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Salas **0..n-1**: `distances[0] = 0` (o `readEdges` e o `buildNeighbors` já servem).
- Não precisa da BFS até `n`: basta a rodada extra achar **alguma** aresta que ainda melhora.
- `distances`, `edges` **novos por caso**.
</details>

## F9 · M15 · Alunos e projetos `★★` — 20 min
*Inspirado em:* CSES 1696 *School Dance* (com capacidades)

Há `W` alunos e `J` projetos. O projeto `j` aceita até `cap[j]` alunos e cada aluno entra em no máximo
um projeto. Há `m` pares `a p` (o aluno `a` aceita o projeto `p`). Quantos alunos, no máximo, ficam com
projeto?

**Entrada:** `W J m`, os `J` valores `cap`, e `m` linhas `a p` (a partir de 1).
**Saída:** o máximo de alunos alocados. **Limites:** `W, J ≤ 500`, `m ≤ 1e4`.

Exemplo 1:
```
3 2 4
2 1
1 1
2 1
3 1
3 2
```
→
```
3
```
Exemplo 2:
```
4 3 5
1 1 1
1 1
2 1
3 2
4 2
4 3
```
→
```
3
```

**Na folha:** Trecho "W trabalhadores × J tarefas" do M15 **+** a linha "cada um pode pegar c itens".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- A capacidade é do **projeto** (lado direito): muda o `addEdge(W + j, sink, ...)`, não o da fonte.
- Os `cap` vêm **antes** dos pares na entrada.
</details>

## F10 · M5 · Senhas de três letras `★★` — 15 min
*Inspirado em:* variação do trecho A/B (contagem com estado)

Uma senha tem `n` letras, cada uma `A`, `B` ou `C`, e **nunca** tem mais de `k` letras iguais seguidas.
Quantas senhas existem? Resposta mod `1e9+7`.

**Entrada:** `T` e `T` linhas `n k`. **Saída:** uma resposta por linha. **Limites:** `n ≤ 1000`, `1 ≤ k ≤ n`.

Exemplo 1:
```
3
3 2
1 1
4 1
```
→
```
24
3
24
```

**Na folha:** Trecho "A/B sem mais de k iguais seguidas" do M5.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Muda o alfabeto: `for (c < 3)`, `dp[n + 1][3][k + 1]` e a primeira letra pode ser qualquer uma das **3**.
- `dp` novo por caso (`n` e `k` mudam).
</details>

## F11 · M7 · Pedras com jogadas fixas `★★` — 10 min
*Inspirado em:* AtCoder DP K *Stones*

Há uma pilha de `n` pedras e um conjunto `S` de jogadas: em cada vez, o jogador tira exatamente `y`
pedras para algum `y ∈ S` com `y ≤` pedras restantes. Quem não consegue jogar **perde**. Os dois jogam
de forma ótima e o primeiro começa: quem ganha?

**Entrada:** `m` e os `m` valores de `S`; depois `q` e `q` valores `n`. **Saída:** `Primeiro` ou `Segundo`
por linha. **Limites:** `n ≤ 1e5`, `m ≤ 100`.

Exemplo 1:
```
2
2 3
4
1
2
3
4
```
→
```
Segundo
Primeiro
Primeiro
Primeiro
```
Exemplo 2:
```
3
1 3 4
3
7
10
2
```
→
```
Segundo
Primeiro
Segundo
```

**Na folha:** Trecho "pedras" do M7 **+** a linha "conjunto S".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- `S` pode não ter o `1`: com `n` pequeno ninguém joga (exemplo 1: `n = 1` → `Segundo`).
- Saída em português, não `first/second`.
</details>

## F12 · M12 · Provando equivalências `★` — 15 min
*Inspirado em:* UVa 12167 *Proving Equivalences*

Há `n` afirmações e `m` implicações já provadas `a b` (`a ⇒ b`). Quer-se mostrar que todas são
equivalentes (cada uma implica todas as outras, direta ou indiretamente). Qual o **menor número de
implicações novas** que é preciso provar?

**Entrada:** `T` casos; cada um com `n m` e `m` linhas `a b` (a partir de 1). **Saída:** um número por caso.
**Limites:** `n ≤ 2e4`, `m ≤ 5e4`.

Exemplo 1:
```
2
4 0
3 2
1 2
1 3
```
→
```
4
2
```

**Na folha:** PC043 (só o Kosaraju e o `dag`) **+** trecho "estradas a acrescentar" do M12.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Não há moedas: apague a leitura de `coins` e a DP do fim.
- Imprima **só** `toAdd` (o trecho imprime `nComp toAdd`). `m = 0` acontece (exemplo: 4 → 4).
- Vários casos: `comp`, `stack`, `visited` novos por caso.
</details>

## F13 · M8 · Soma dos dígitos divisível `★` — 20 min
*Inspirado em:* SPOJ/LightOJ (soma dos dígitos divisível por K)

Quantos inteiros `x` com `a ≤ x ≤ b` têm a **soma dos dígitos** divisível por `K`?

**Entrada:** `T` e `T` linhas `a b K`. **Saída:** uma resposta por linha.
**Limites:** `1 ≤ a ≤ b ≤ 1e18`, `1 ≤ K ≤ 100`.

Exemplo 1:
```
3
1 20 5
1 100 7
10 99 10
```
→
```
3
13
9
```

**Na folha:** Trecho "soma dos dígitos = S" do M8 **+** a linha "soma divisível por K".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Guarde `soma % K`: a chamada passa `(soma + d) % K`, a base testa `soma == 0`, o memo é `[len][K][2]` e o corte `soma > S` **sai** (o resto sobe e desce).
- `a ≥ 1`, então `f(a - 1)` funciona sem caso especial.
</details>

## F14 · M10 · Cadeado de quatro rodas `★` — 15 min
*Inspirado em:* LeetCode 752 *Open the Lock*

Um cadeado tem 4 rodas com os dígitos `0..9` e começa em `0000`. Um movimento gira **uma** roda uma
posição para cima ou para baixo (`9 → 0` e `0 → 9` valem). Algumas combinações são **proibidas** (o
cadeado trava se passar por elas). Qual o menor número de movimentos até o alvo?

**Entrada:** o alvo, `d` e as `d` combinações proibidas. **Saída:** o mínimo ou `-1`.

Exemplo 1:
```
0202
5
0201 0101 0102 1212 2002
```
→
```
6
```
Exemplo 2:
```
8888
8
8887 8889 8878 8898 8788 8988 7888 9888
```
→
```
-1
```
Exemplo 3:
```
0009
1
8888
```
→
```
1
```

**Na folha:** PC041 (BFS com `String`) **+** a linha "só o número de movimentos" do M10.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- São **8** vizinhos (4 rodas × 2 sentidos): gere com um laço, não com 8 `if`.
- Se `0000` é proibido → `-1` direto. Nunca coloque proibidas na fila.
</details>

## F15 · M6 · Lojas na avenida `★` — 15 min
*Inspirado em:* variação do PC034 (pegar/pular)

Há `n` terrenos numa avenida, o terreno `i` dá lucro `v[i]` (pode ser **negativo**). A rede quer abrir
**exatamente** `b` lojas, com índices a pelo menos `g` de distância entre si. Qual o maior lucro total?

**Entrada:** `n b g` e os `n` lucros. **Saída:** o maior lucro, ou `IMPOSSIBLE`.
**Limites:** `n ≤ 1e4`, `b ≤ 100`, `|v[i]| ≤ 1000`.

Exemplo 1:
```
6 2 2
3 -1 4 1 -5 9
```
→
```
13
```
Exemplo 2:
```
5 3 3
1 2 3 4 5
```
→
```
IMPOSSIBLE
```
Exemplo 3:
```
4 2 1
-3 -1 -2 -7
```
→
```
-3
```

**Na folha:** Trecho "k posições com custos lidos" do M6 **+** a linha "maximizar".

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- Lucros negativos: `-1` **é** uma resposta possível → o memo precisa de outra sentinela (`Integer.MIN_VALUE`).
- "Exatamente b" com lucros negativos pode obrigar a pegar prejuízo (exemplo 3: `-3`).
- `gap = g` (distância entre **índices**), não `g + 1`.
- Impossível: o `rec` devolve `-10000000`, mas somado a lucros vira `-9999991` etc. Teste `answer < -5000000` (respostas reais ficam ≥ `-100000`), não `== -10000000`.
</details>

## F16 · M16 · Ligar as aldeias `★` — 15 min
*Inspirado em:* CSES 1675 *Road Reparation* (com estradas existentes)

Há `n` aldeias. `e` estradas **já existem** (custo zero) e há `m` estradas candidatas `a b c`. Qual o
menor custo para que todas as aldeias fiquem ligadas?

**Entrada:** `n e m`, as `e` linhas `a b` e as `m` linhas `a b c`. **Saída:** o custo ou `IMPOSSIBLE`.
**Limites:** `n ≤ 1e5`, `m ≤ 2e5`.

Exemplo 1:
```
4 1 3
1 2
2 3 5
3 4 2
1 4 9
```
→
```
7
```
Exemplo 2:
```
5 0 3
1 2 1
2 3 1
4 5 1
```
→
```
IMPOSSIBLE
```

**Na folha:** `kruskal` da seção 8 **+** a linha "alguns cabos já existem" do M16.

<details><summary><b>Revisão</b> (leia depois de tentar)</summary>

- As existentes entram no `UnionFind` **antes** do laço e **contam** no `count` (senão `count == n - 1` falha).
- Soma em `long`.
</details>
