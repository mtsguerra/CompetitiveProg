# CHEATSHEET — Contest #2 (DP I · DP II · Grafos I · Grafos II) — no MEU estilo

**Sumário:** `0` Como usar na prova · `1` Esqueleto, IO, `Node` e grafos ·
`2` Pista → modelo · **`3` PREVISÕES: 16 modelos + o que mudar** ·
`4` DP I (PC026–031) · `5` DP II (PC033–037) · `6` Grafos I (PC038–043) ·
`7` Grafos II (PC044–047) · `8` Templates extra · `9` Bugs + complexidades

**Como esta folha funciona:** todo problema da lista (menos o PC030, que está na seção 8) tem a **solução completa** (seções 4–7),
compilada e testada com os exemplos do enunciado, no meu estilo (`BufferedReader` + `next()`,
`dp` top-down cheio de `-1`, `Node(from, to, weight)`, Javadoc com ideia + complexidade).
Comentários e Javadocs em português; nomes de variáveis como no meu código.
Na prova: **ache o modelo (seção 2/3) → copie a solução → mude só as linhas da tabela "o que mudar"**.
Os blocos de código omitem o cabeçalho (imports, `in`, `st`, `out`, `next()`), que está na seção 1.

---

## 0. Como usar na prova (3h30 · 5 problemas · 100 pts · parcial)
1. **15 min:** leia os 5. Para cada um escreva ao lado: **modelo M? da seção 3** (ou "?").
2. Comece pelo que é **quase igual** a um PCxxx (só ajustar leitura/saída).
3. Em cada problema: copie o modelo → mude as linhas → rode o exemplo → caso n=1 → caso máximo.
4. **Travou 30–40 min?** Entregue uma força bruta (subtarefa pequena dá pontos) e vá ao próximo.
5. Antes de submeter: releia a **seção 9 (bugs)**: `long`, `out.close()`, `dp` resetado por caso, 0..N-1 vs 1..N.

---

## 1. Esqueleto, IO, `Node` e construção de grafos
```java
import java.io.*;
import java.util.*;

class exNN{
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    static class Node{
        int from;
        int to;
        int weight;
        Node(int from, int to, int weight){
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    static int[] dx = {1, -1, 0, 0};                    // 4 direções do grid
    static int[] dy = {0, 0, 1, -1};

    /**
     * Ideia: ...
     * Tempo: O(...)   Espaço: O(...)
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        int n = Integer.parseInt(next());
        // ...
        out.close();                                    // sem isso nada é impresso!
    }
}
```
**Leitura:** palavra/linha de grid sem espaços → `next()` (ou `next().toCharArray()`).
Linha com espaços → `in.readLine()`. Até EOF: `while ((line = in.readLine()) != null)`.
Vários casos: `int cases = Integer.parseInt(next()); for (int z = 0; z < cases; z++){ ... }`.
**Recursão funda** (≥ 1e4 níveis: DFS em grafo grande): rode tudo numa Thread (ver PC043).

**Grafos — padrão único: leio as arestas numa `ArrayList<Node> edges` (`readEdges`) e monto o
que o algoritmo pede com uma destas funções.** Todas criam as salas de `0` até `nRooms`, então
servem para salas **0..n-1** e **1..n** sem mudar nada.

| Preciso de | Chamada | Usado em |
|---|---|---|
| ler as arestas | `ArrayList<Node> edges = readEdges(nEdges, weighted);` | todos |
| vizinhos **sem** peso | `buildNeighbors(nRooms, edges, directed, false)` | BFS, Kahn, SCC (PC043, PC046) |
| grafo **invertido** | `buildNeighbors(nRooms, edges, true, true)` | Kosaraju (PC043) |
| vizinhos **com** peso | `buildGraph(nRooms, edges, directed)` | Dijkstra (PC045, seção 8) |
| vizinhos com **id da aresta** | `buildWithIds(nRooms, edges)` | pontes (seção 8) |
| lista de arestas pura | `edges` direto | Bellman-Ford (PC046), Kruskal, fluxo (PC047) |

```java
// (1) lê nEdges arestas "from to" (ou "from to weight") para a lista edges
static ArrayList<Node> readEdges(int nEdges, boolean weighted) throws IOException{
    ArrayList<Node> edges = new ArrayList<>();
    for (int i = 0; i < nEdges; i++){
        int from = Integer.parseInt(next());
        int to = Integer.parseInt(next());
        int weight = 1;
        if (weighted) weight = Integer.parseInt(next());
        edges.add(new Node(from, to, weight));
    }
    return edges;
}

// (2) vizinhos SEM peso (BFS / DFS / Kahn / SCC); reversed = grafo invertido
static HashMap<Integer, HashSet<Integer>> buildNeighbors(int nRooms,
        ArrayList<Node> edges, boolean directed, boolean reversed){
    HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
    for (int i = 0; i <= nRooms; i++){
        map.put(i, new HashSet<>());              // TODAS as salas, senão get() dá null
    }
    for (Node edge : edges){
        int from = edge.from;
        int to = edge.to;
        if (reversed){
            from = edge.to;
            to = edge.from;
        }
        map.get(from).add(to);
        if (!directed) map.get(to).add(from);
    }
    return map;
}

// (3) vizinhos COM peso (Dijkstra): a lista de cada sala guarda os Node que saem dela
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms,
        ArrayList<Node> edges, boolean directed){
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    for (int i = 0; i <= nRooms; i++){
        graph.put(i, new ArrayList<>());
    }
    for (Node edge : edges){
        graph.get(edge.from).add(edge);
        if (!directed) graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
    }
    return graph;
}

// (4) vizinhos com o ID da aresta, {vizinho, id} (pontes: aceita arestas paralelas)
static HashMap<Integer, ArrayList<int[]>> buildWithIds(int nRooms, ArrayList<Node> edges){
    HashMap<Integer, ArrayList<int[]>> adj = new HashMap<>();
    for (int i = 0; i <= nRooms; i++){
        adj.put(i, new ArrayList<>());
    }
    for (int id = 0; id < edges.size(); id++){
        Node edge = edges.get(id);
        adj.get(edge.from).add(new int[]{edge.to, id});
        adj.get(edge.to).add(new int[]{edge.from, id});
    }
    return adj;
}
```
**Grafos escondidos:** grid (`dx/dy`, PC038/040/042/044) · estado = String (PC041) · letras
`c - 'A'` (PC039) · (sala, k usados) = `best[sala][k]` (PC045) · componentes = nós (PC043).

---

## 2. Pista no enunciado → modelo (seção 3) → solução
| Pista | Modelo | Base |
|---|---|---|
| duas sequências, "subsequência", parear, produto, LCS, transformar | M1 | PC026 / PC029 |
| juntar vizinhos, ordem das operações, parênteses, cortar | M2 | PC027 |
| crescente, "sobe e desce", maior subsequência ordenada | M3 | PC028 |
| orçamento/capacidade, cópias, moedas, troco | M4 | PC031 |
| "quantas sequências/maneiras" com regras, turnos | M5 | PC033 |
| escolher k colunas/itens com distância mínima | M6 | PC034 |
| jogo, 2 jogadores, "winning/losing position" | M7 | PC035 |
| "quantos números em [a, b]" com propriedade dos dígitos | M8 | PC037 |
| grid: contar regiões (ilhas, lagos, países), a maior região, ciclos `/` `\` | M9 | PC038 / PC042 |
| grid: menor nº de passos, espalhar, várias fontes | M9 | PC040 |
| puzzle, configurações, "menor nº de movimentos" + sequência | M10 | PC041 |
| ordem a partir de comparações, dependências, pré-requisitos | M11 | PC039 |
| ciclos dirigidos, "pode voltar", coletar valores no caminho | M12 | PC043 |
| menor custo, pesos ≥ 0 (grid ou grafo) | M13 | PC044 |
| gargalo (maximizar o mínimo) / orçamento K de "melhorias" | M13 | PC045 |
| pesos negativos, "arbitrariamente grande", ciclo | M14 | PC046 |
| emparelhar, todos recebem, capacidades, caminhos disjuntos | M15 | PC047 |
| conectar tudo com custo mínimo, "aresta em alguma/toda MST" | M16 | seção 8 |

**Pares que confundem (decida com a pergunta, nunca por "esse modelo já apareceu"):**

| Par | Pergunta que decide |
|---|---|
| M1 × M2 | **quantas sequências?** duas → M1 · uma fila que junta/corta → M2 |
| M9 × M10 | **o nó é só uma célula (l, c)?** → M9 (S, E, paredes) · tem algo a mais (litros, chave) → M10 |
| M4 × M13 | **tem grafo?** salas + estradas → M13 · só itens + capacidade → M4 |
| M3 × M5 | **tamanho ou contagem?** a maior → M3 · quantas → M5 |
| M5 × M8 | **tem limite a, b?** inteiros em [a, b] → M8 · strings de tamanho n → M5 |

**Os limites confirmam:** n ≤ 20 → força bruta/bitmask · n ≤ 400 → O(n³) (M2) · n ≤ 5000 → O(n²) (M1, M3 soma) · n ≤ 1e5–1e6 → O(n log n) ou O(V+E) (M3, M9, M13) · a, b até 1e18 → M8.

---

## 3. PREVISÕES — o que deve cair e o que mudar no modelo
> O contest usa os **mesmos temas** dos conjuntos #6–#9: o mais provável são problemas **iguais ou
> variações** destes. Cada modelo tem: o título (a técnica), **Quando usar** (como o enunciado
> soa e os limites típicos), **Ideia** (o estado/transição em uma frase), **Base** (a solução completa nas seções
> 4–8) e a tabela **variação → o que mudar**. Nada parecido: fluxograma no fim desta seção.

### M1 — DP em duas sequências (LCS, produto escalar, edição)
**Quando usar:** a entrada tem **duas** sequências (números ou strings) e a pergunta fala de pares na ordem original: "subsequência comum", "parear", "produto escalar", "transformar A em B" (inserir/remover/trocar). Palíndromo também: é a string contra o reverso dela. Limites típicos n, m ≤ ~5000.  
**Ideia:** `dp[i][j]` = melhor resposta usando os `i` primeiros de A e os `j` primeiros de B. Em cada célula: **parear** `a[i-1]` com `b[j-1]`, ou **pular** um de A, ou pular um de B.  
**Base:** PC026 (números) · PC029 (uma string só, olhando as duas pontas) · `lcs` / `edit` na seção 8.  
**Não confundir com M2:** pergunte **quantas sequências?** **Duas** (transformar A em B, comparar A com B) → M1, e `i` e `j` andam em sequências **diferentes**. **Uma** fila que você junta ou corta → M2.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| **LCS** (maior parte comum) de números | PC026: o `fill` e o `takeBoth` | (1) apague o `Arrays.fill(..., Integer.MIN_VALUE)`: o `dp` fica 0 (zero pares em comum é válido). (2) `takeBoth = Long.MIN_VALUE; if (alice[i-1] == bob[j-1]) takeBoth = dp[i-1][j-1] + 1;` → opção proibida = `MIN` e o `Math.max` final não muda (meu m113) |
| LCS de **strings** | — | `lcs` da seção 8 (`dp` cheio de `-1`), ou o item acima com `a.charAt(i - 1) == b.charAt(j - 1)` |
| pode escolher **zero** pares | PC026: o `fill` e o `takeBoth` | apague o `fill` (0 = "nenhum par, permitido") e use `takeBoth = dp[i-1][j-1] + currentProduct` (o `Math.max(currentProduct, ...)` vira sobra) (meu m112) |
| **mínimo** em vez de máximo | PC026: `fill` e os 3 `Math.max` | `Integer.MIN_VALUE` → `Integer.MAX_VALUE` e `Math.max` → `Math.min` nos três. O `dp` é `long`: `MAX_VALUE` de `int` + produto não estoura |
| **exatamente K** pares | código pronto na seção 8 | camadas `dp[l][i][j]` (`l` = pares): **pular** lê da camada `l` (não muda a conta), **parear** lê de `l - 1` (antes eu tinha um par a menos). Camada 0 = 0; `Long.MIN_VALUE` = impossível; resposta `dp[K][n][m]` (meu m111) |
| **no máximo K** / **de 1 a K** | resposta do item acima | mesmo código; resposta = maior `dp[l][n][m]` com `l` de **0** (ou **1**) até `K` |
| transformar A em B | `edit` (seção 8) | `dp[a.length() + 1][b.length() + 1]` cheio de `-1`; `edit(0, 0, a, b, dp)`. Vários casos: `dp` novo por caso (meu m114) |
| operações com **custos diferentes** | `edit`: bases e o `return` | `return (b.length() - j) * cIns;` e `return (a.length() - i) * cRem;`; no fim `Math.min(cTroca + replace, Math.min(cRem + delete, cIns + insert))` |
| palíndromo com inserir/remover/trocar | — | PC029 sem mudar nada |
| palíndromo **só inserções** (ou só remoções) | PC029: o `return` final | apague a linha do `replace` e use `1 + Math.min(insert, delete)`. Inserir e remover custam o mesmo aqui (dá `n - lcs(s, reverso)`) |
| maior **subsequência palindrômica** | — | `lcs(0, 0, s, new StringBuilder(s).reverse().toString(), dp)` |

### M2 — DP em intervalo
**Quando usar:** **uma** fila e operações que juntam vizinhos (ou cortam) até sobrar um. O custo de cada operação depende do que já foi juntado, então **a ordem muda o total** (misturas, cortar vara, multiplicar matrizes, parênteses). Limite típico n ≤ ~200–400, porque é O(n³).  
**Ideia:** `aux(i, j)` = melhor custo do intervalo `[i..j]`. Teste todo `k` como a **última** operação: `aux(i, k) + aux(k+1, j) + custo de juntar os dois lados`.  
**Base:** PC027 (Mixtures).  
**Não confundir com M1:** aqui `i` e `j` são as duas pontas da **mesma** fila (`aux(i, j)` = o pedaço `[i..j]`). Se o enunciado tem **duas** palavras/listas, é M1.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| juntar vizinhos, custo = **soma** dos dois | PC027: dentro do `for (k)` | apague os dois `% 100` e troque `leftColor * rightColor` por `prefix[j + 1] - prefix[i]` (o tamanho do bloco que nasce). Trecho abaixo |
| **cortar vara** (`L c` e as posições) | PC027: a `main` | cortar é juntar **ao contrário**: desfazer um corte = juntar dois pedaços, e o custo é o tamanho do pedaço. Monte os **comprimentos** dos pedaços e use o item acima. Trecho abaixo |
| multiplicação de **matrizes** (`n` e `p0..pn`) | PC027: a `main` e o custo | sem `prefix`: leia `p[0..n]`, passe `p` no lugar do `prefix`, chame `aux(0, n - 1, p, dp)`. Custo no trecho abaixo (`(long)` antes de multiplicar) |
| **maximizar** | PC027: `minSmoke` | `long minSmoke = Long.MIN_VALUE;` e `if (total > minSmoke)` |
| partir string em **palíndromos** (mín. de cortes) | PC027: começo do `aux` e o custo | 1ª linha do `aux`: `if (ehPalindromo(s, i, j)) return 0;` (laço comparando as pontas); custo de cada `k`: `aux(i, k) + aux(k + 1, j) + 1` |
| vários casos de teste | PC027: a `main` | mantenha `prefix` e `dp` criados **dentro** do laço de casos |

**Trecho pronto — custo = soma (no `for (k)` do `aux`):**
```java
long total = aux(i, k, prefix, dp)
        + aux(k + 1, j, prefix, dp)
        + prefix[j + 1] - prefix[i];           // custo = tamanho do bloco juntado
```

**Trecho pronto — cortar vara (a `main` inteira; `aux` com o custo acima):**
```java
int L = Integer.parseInt(next());
int c = Integer.parseInt(next());
int[] pos = new int[c + 2];                         // 0, os c cortes, L
for (int i = 1; i <= c; i++){
    pos[i] = Integer.parseInt(next());
}
pos[c + 1] = L;
int n = c + 1;                                      // c cortes = c + 1 pedaços
int[] prefix = new int[n + 1];
for (int t = 0; t < n; t++){
    prefix[t + 1] = prefix[t] + (pos[t + 1] - pos[t]);   // tamanho do pedaço t
}
long[][] dp = new long[n][n];
for (int i = 0; i < n; i++){
    Arrays.fill(dp[i], -1);
}
out.println(aux(0, n - 1, prefix, dp));
```

**Trecho pronto — matrizes (o custo dentro do `for (k)`):**
```java
long total = aux(i, k, p, dp)
        + aux(k + 1, j, p, dp)
        + (long) p[i] * p[k + 1] * p[j + 1];    // (p[i] x p[k+1]) vezes (p[k+1] x p[j+1])
```

### M3 — Maior subsequência crescente (LIS)
**Quando usar:** pede o **tamanho** (ou a soma) da maior subsequência **ordenada**: crescente, "sobe e depois desce", caixas ou envelopes um dentro do outro. Os escolhidos não precisam ser vizinhos. n até 1e5–1e6 → `tail` O(n log n); soma ou imprimir → O(n²), n ≤ ~5000.  
**Ideia:** `getMaxSeqAsc(nums, reverse)` devolve, para cada `i`, o tamanho da maior subsequência **estritamente** crescente que **termina** em `i` (vindo da esquerda ou da direita).  
**Base:** PC028 (Wavio).  
**Não confundir com M5:** o enunciado pede o **tamanho** (a maior/melhor) → M3. Se pede **quantas** sequências existem → M5.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| só a maior crescente (LIS) | PC028: a `main` | só `getMaxSeqAsc(nums, false)`; resposta = maior valor do vetor (não precisa do `reverse`) |
| **bitônica** (lados de tamanhos diferentes) | PC028: o `currentWavio` | `leftToRight[k] + rightToLeft[k] - 1` no lugar de `2 * Math.min(...) - 1` (o pico conta uma vez só) |
| **não-estrita** (`≤`) | `getMaxSeqAsc`: o `while` | troque o `if / else if / else` inteiro por `if (toCompare <= curr) left = mid + 1; else right = mid - 1;` (procura a primeira posição **>** curr) |
| estritamente **decrescente** | antes de chamar | `for (int i = 0; i < m; i++) nums[i] = -nums[i];` |
| **soma** máxima (n ≤ ~5000) | troque o `getMaxSeqAsc` | o `tail` troca o número grande pelo pequeno (bom para tamanho, péssimo para soma). Use O(n²). Trecho abaixo (meu m322) |
| **envelopes** / caixas `(w, h)` | a `main` | ordene por `w` e, no empate, `h` **decrescente**; LIS estrita nas alturas. Trecho abaixo |
| imprimir a subsequência | versão O(n²) | guarde `parent[i] = j` quando `best[i]` melhora; comece no maior e siga `parent` |

**Trecho pronto — soma máxima (substitui o `getMaxSeqAsc`):**
```java
// best[i] = maior SOMA de uma subseq. ESTRITAMENTE crescente que termina em i
static long[] getMaxSumAsc(int[] nums){
    int m = nums.length;
    long[] best = new long[m];
    for (int i = 0; i < m; i++){
        best[i] = nums[i];                          // só ele mesmo
        for (int j = 0; j < i; j++){
            if (nums[j] < nums[i]){                 // nums[i] pode vir depois de nums[j]
                best[i] = Math.max(best[i], best[j] + nums[i]);
            }
        }
    }
    return best;                                    // resposta = maior best[i]
}
```

**Trecho pronto — envelopes (a `main`; usa o `getMaxSeqAsc` do PC028):**
```java
int n = Integer.parseInt(next());
int[][] env = new int[n][2];                        // {largura, altura}
for (int i = 0; i < n; i++){
    env[i][0] = Integer.parseInt(next());
    env[i][1] = Integer.parseInt(next());
}
// largura crescente; largura igual -> altura DECRESCENTE (não deixa encaixar iguais)
Arrays.sort(env, (x, y) -> x[0] != y[0] ? x[0] - y[0] : y[1] - x[1]);
int[] heights = new int[n];
for (int i = 0; i < n; i++){
    heights[i] = env[i][1];
}
int[] len = getMaxSeqAsc(heights, false);            // LIS estrita nas alturas
int answer = 0;
for (int i = 0; i < n; i++){
    answer = Math.max(answer, len[i]);
}
out.println(answer);
```

### M4 — Mochila (knapsack) e moedas
**Quando usar:** itens com **custo** e **valor** e um limite total (orçamento, capacidade, peso); cópias de cada item; moedas e troco; "de quantas formas pagar X". Sinal: o limite W é pequeno (≤ ~1e5) e cabe como índice de `dp[w]`.  
**Ideia:** `dp[w]` = melhor valor usando orçamento `w`. `w` **descendo** = cada item uma vez; `w` **subindo** = ilimitado. Cópias: pacotes 1, 2, 4, … (binary splitting).  
**Base:** PC031 (Book Shop II) · `minCoinsBounded` / `minCoinsUnbounded` na seção 8.  
**Não confundir com M13:** aqui "peso" é o **custo de um item**, não de uma aresta. Sem cidades/salas ligadas por estradas, só itens + capacidade → M4.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| **0/1** (uma cópia de cada) | PC031: o laço dos bundles | apague o `for (int b = 1; quant > 0; b <<= 1)` e use direto `for (int w = budget; w >= prices[i]; w--) dp[w] = Math.max(dp[w], dp[w - prices[i]] + sizes[i]);` (descendo = cada item uma vez) |
| **ilimitado** | o mesmo laço | `w` **subindo**: `for (int w = prices[i]; w <= budget; w++)` (subindo = o item pode ser usado de novo) |
| preço **exatamente** W | PC031: o `dp` | `Arrays.fill(dp, Integer.MIN_VALUE); dp[0] = 0;` e só atualize se `dp[w - preço] != Integer.MIN_VALUE`. No fim, `MIN` → impossível |
| **mínimo de moedas** | seção 8 | `minCoinsBounded(values, counts, X)[X]` (limitadas) ou `minCoinsUnbounded(values, X)[X]`; resultado `>= INF` → `-1` |
| **PC030** (pago com as minhas, troco ilimitado) | seção 8 | `pay = minCoinsBounded(...)`, `change = minCoinsUnbounded(...)`; resposta = menor `pay[t] + change[t - preço]` para todo `t >= preço` com os dois `< INF`. Valores em unidades de 5c |
| **quantas formas** (ordem não importa) | novo laço | `long[] dp = new long[X + 1]; dp[0] = 1;` e `for (int coin : coins) for (int v = coin; v <= X; v++) dp[v] = (dp[v] + dp[v - coin]) % MOD;` |
| quantas formas (**ordem importa**) | o laço acima | troque os `for`: `v` por fora e `coin` por dentro, com `if (coin <= v)` |
| W enorme, valores pequenos | inverta o `dp` | `dp[v]` = menor preço para juntar valor `v`; resposta = maior `v` com `dp[v] <= budget` |

### M5 — Contar sequências com regras (DP de contagem)
**Quando usar:** "de quantas maneiras" / "quantas sequências" de tamanho n (muitas vezes **mod 1e9+7**), com regras locais: no máximo k iguais seguidas, quem pode vir depois de quem, turnos, um nunca passa o outro. **Não** há intervalo [a, b] de números.  
**Ideia:** estado = o mínimo que preciso saber para continuar (quanto cada um já usou, de quem é a vez). Base: terminou certo → `1`. Resposta = **soma** sobre as jogadas válidas.  
**Base:** PC033 (Football Teams).  
**Não confundir com M3:** M5 responde **quantas**; se pede a **maior** sequência, é M3.  
**Não confundir com M8:** M5 monta sequências **livres** de tamanho `n`. Se pede "quantos **números** entre `a` e `b`", é M8.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| resposta **mod** `1e9+7` | PC033: as duas somas | `acc = (acc + solve(...)) % MOD;` (e `static final long MOD = 1000000007L;`) |
| sem limite de seguidos | PC033: a chamada | chame com `maxSeq = half` |
| strings de A/B **sem mais de k iguais seguidas** | troque o `solve` | o estado vira (posição, última letra, quantas iguais seguidas). Trecho abaixo |
| caminhos no grid (só ↓ e →) com `#` | iterativo, sem `solve` | `dp[0][0] = 1`; para cada célula: `#` → 0, senão `(dp[i-1][j] + dp[i][j-1]) % MOD` (só os vizinhos que existem) |
| "depois de X só pode vir Y" | estado | estado `(posição, último)`; some sobre os próximos permitidos (igual ao trecho, trocando a regra) |

**Trecho pronto — A/B sem mais de k iguais seguidas:**
```java
// last = última letra (0 = A, 1 = B); run = quantas iguais seguidas no fim
static long solve(int pos, int last, int run, int n, int k, long[][][] dp){
    if (pos == n) return 1;
    if (dp[pos][last][run] != -1) return dp[pos][last][run];
    long acc = 0;
    for (int c = 0; c < 2; c++){
        int newRun = 1;                             // letra diferente: começa sequência nova
        if (c == last) newRun = run + 1;
        if (newRun <= k){
            acc = (acc + solve(pos + 1, c, newRun, n, k, dp)) % MOD;
        }
    }
    return dp[pos][last][run] = acc;
}
// main: dp = new long[n + 1][2][k + 1] cheio de -1;
//       resposta = (solve(1, 0, 1, ...) + solve(1, 1, 1, ...)) % MOD  (1ª letra A ou B)
```

### M6 — Escolher k posições com distância mínima (pegar/pular)
**Quando usar:** escolher **k** posições numa linha (pontes, postes, lojas) com **distância mínima g** entre as escolhidas, somando o custo de cada uma; ou "não pode pegar dois vizinhos". Estado = (quantos faltam, onde estou).  
**Ideia:** `rec(b, c)` = custo mínimo para colocar `b` itens a partir da coluna `c`: **pular** (`c + 1`) ou **pegar** (`custo[c] + rec(b - 1, c + gap)`).  
**Base:** função `rec` do PC034 (Bridge Building). A BFS do PC034 só serve para calcular o custo de cada coluna.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| custo de cada posição **já vem na entrada** | PC034: a `main` | apague `flood`, `land`, `northFarthest/southFarthest`; `distances` = os valores lidos. Trecho abaixo |
| distância mínima `g` entre **índices** | o `gap` | `gap = g`. No PC034 era `minimumSpace + 1` porque "separadas por s colunas" = índices distantes `s + 1` |
| impossível → `-1` | depois do `rec` | o `rec` devolve `10000000` quando não cabe: `if (answer >= 10000000) answer = -1;` |
| **maximizar** | `rec` | `if (c >= cols) return -10000000;` e `Math.max(skip, take)`; o `-1` do memo continua ok se os custos forem ≥ 0 |
| quantos quiser, **sem vizinhos** (house robber) | troque o `rec` | estado só `c`. Se os valores podem ser negativos, o `-1` do memo colide com respostas: use `Long.MIN_VALUE`. Trecho abaixo |

**Trecho pronto — k posições com custos lidos (a `main`; `rec` igual ao PC034):**
```java
int n = Integer.parseInt(next());
int b = Integer.parseInt(next());
int g = Integer.parseInt(next());
int[] distances = new int[n];                       // custo de cada posição (lido)
for (int i = 0; i < n; i++){
    distances[i] = Integer.parseInt(next());
}
int[][] dp = new int[b + 1][n];
for (int[] row : dp) Arrays.fill(row, -1);
int answer = rec(b, 0, dp, distances, g, n);         // gap = g: próximo índice >= i + g
if (answer >= 10000000) answer = -1;                 // não coube: impossível
out.println(answer);
```

**Trecho pronto — house robber:**
```java
// maior soma escolhendo posições NÃO vizinhas a partir de c (pode não escolher nenhuma)
static long rob(int c, int[] val, long[] dp){
    if (c >= val.length) return 0;
    if (dp[c] != Long.MIN_VALUE) return dp[c];     // MIN = não calculado (-1 é resposta)
    long skip = rob(c + 1, val, dp);
    long take = val[c] + rob(c + 2, val, dp);       // pegou c: pula o vizinho
    return dp[c] = Math.max(skip, take);
}
// main: long[] dp = new long[n]; Arrays.fill(dp, Long.MIN_VALUE); rob(0, val, dp)
```

### M7 — Jogos de dois jogadores (ganhadora / perdedora)
**Quando usar:** dois jogadores alternam, "ambos jogam de forma ótima", "quem ganha?", "winning/losing position"; tirar pedras, comer biscoitos. A resposta é **quem vence**, não um número.  
**Ideia:** uma posição é **ganhadora** se existe **uma** jogada que leva a uma posição **perdedora**. Guarde cada posição numa `String key` dentro de um `HashMap<String, Boolean>`.  
**Base:** PC035 (Chomp).
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| tirar **1..k** pedras (quem não joga perde) | sem `HashMap` | estado é só `n`: um `boolean[] win`. Trecho abaixo |
| tirar quantidades de um **conjunto S** | o `for (y)` do trecho | `for (int y : S) if (y <= x && !win[x - y]) win[x] = true;` |
| quem tira a última **perde** | `win[0]` | `win[0] = true` (quem recebe 0 pedras ganha: o outro tirou a última) |
| estado complexo (tabuleiro, vetor) | PC035: o laço de jogadas | mantenha `isWinning` e a chave `Arrays.toString(state)`; troque só como o `next` é gerado |
| várias pilhas **independentes** | Grundy | `g[x] = mex{ g[x - y] }` (menor inteiro ≥ 0 que não aparece); quem começa ganha se o XOR dos `g` ≠ 0 |
| saída `Case #k:` | `println` | copie a linha do PC035 |

**Trecho pronto — pedras (dentro do laço de casos):**
```java
boolean[] win = new boolean[n + 1];             // win[0] = false: quem não joga perde
for (int x = 1; x <= n; x++){
    for (int y = 1; y <= Math.min(k, x); y++){  // conjunto S: for (int y : S) if (y <= x)
        if (!win[x - y]) win[x] = true;         // existe jogada que deixa o outro perdendo
    }
}
if (win[n]) out.println("first");
else out.println("second");
```

### M8 — DP de dígitos
**Quando usar:** "quantos inteiros entre **a** e **b**" têm uma propriedade dos **dígitos** (soma, divisível por K, mais uns que zeros em binário, sem vizinhos iguais), com a e b enormes (até 1e18): impossível testar um por um.  
**Ideia:** resposta = `f(b) - f(a - 1)`. `f(x)` monta o número dígito a dígito com `count(pos, estado, tight, started)`. `tight` = ainda igual a `x`; memo só quando `!tight`.  
**Base:** PC037 (This is the way).  
**Não confundir com M5:** M8 só existe quando há um **intervalo de números** `[a, b]` (o `tight` é o limite `b`). Sequências livres de A/B com regras → M5.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| **decimal** em vez de binário | PC037: `f` e `count` | em `f`: `Long.toBinaryString(x)` → `Long.toString(x)`; em `count`: `int limit = 9;` (o `if (tight) limit = bits[pos];` fica) |
| **soma dos dígitos = S** | `count`, `f`, `main` | (1) `diff` → `soma` e `S` vira parâmetro; (2) 1ª linha: `if (soma > S) return 0;`; (3) base `started && soma == S`; (4) chamada com `soma + d` (apague as linhas `newDiff`); (5) `nowStarted = started \|\| d != 0`; (6) memo **sem** `+ 70`: `[bits.length][S + 1][2]`; (7) `main` lê `a b S`. Trecho abaixo |
| soma **divisível por K** | o trecho acima | guarde `soma % K`: chamada com `(soma + d) % K`, base `soma == 0`, memo `[len][K][2]`, **sem** o corte `soma > S` |
| exatamente **k uns** em binário | o trecho acima | é a soma dos dígitos em binário: volte para `toBinaryString` e `limit = 1`, com `S = k` |
| **sem dígitos vizinhos iguais** | PC037: `diff` → `last` | `last` = último dígito (0..9; **10** = ainda não começou). No laço: `if (started && d == last) continue;`; chamada com `nowStarted ? d : 10`; base `return started ? 1 : 0;`; memo `[len][11][2]` |
| exatamente **k** dígitos iguais a `x` (ex.: k zeros) | PC037: `diff` → `cnt` | `cnt` = quantos `x` já apareceram; na chamada `cnt + 1` só se `nowStarted && d == x` (zero à esquerda não existe); base `started && cnt == k`; memo `[len][20][2]` sem `+ 70` |
| intervalo com `a = 0` | a `main` | `f` conta de 1 a x: se o 0 entra na resposta, some 1 à parte |

**Trecho pronto — soma dos dígitos = S (substitui `count` e `f` do PC037):**
```java
// quantos números ainda dá para montar a partir de pos com soma dos dígitos = S
static long count(int pos, int soma, boolean tight, boolean started,
        int[] bits, long[][][] dp, int S){
    if (soma > S) return 0;                         // passou de S: não tem volta
    if (pos == bits.length){
        if (started && soma == S) return 1;         // started: o número 0 não conta
        return 0;
    }
    int s = 0;
    if (started) s = 1;
    if (!tight && dp[pos][soma][s] != -1) return dp[pos][soma][s];
    int limit = 9;                                  // decimal
    if (tight) limit = bits[pos];                   // não pode passar de x
    long total = 0;
    for (int d = 0; d <= limit; d++){
        boolean nowStarted = started || d != 0;
        total += count(pos + 1, soma + d, tight && d == limit, nowStarted, bits, dp, S);
    }
    if (!tight) dp[pos][soma][s] = total;
    return total;
}

static long f(long x, int S){                       // quantos em [1, x]
    if (x <= 0) return 0;
    String digits = Long.toString(x);               // decimal (binário: toBinaryString)
    int[] bits = new int[digits.length()];
    for (int i = 0; i < bits.length; i++){
        bits[i] = digits.charAt(i) - '0';
    }
    long[][][] dp = new long[bits.length][S + 1][2];
    for (long[][] layer : dp){
        for (long[] row : layer) Arrays.fill(row, -1);
    }
    return count(0, 0, true, false, bits, dp, S);
}
// main: lê a b S e imprime f(b, S) - f(a - 1, S)
```

### M9 — BFS e flood fill em grid
**Quando usar:** um **mapa/grid** de caracteres e: menor número de **passos** (todo passo custa 1) de S até E; algo que **espalha** (fogo, nuvem) a partir de várias fontes; **contar regiões** (ilhas, lagos, países) ou o tamanho da maior; ciclos desenhados com `/` e `\`.  
**Ideia:** cada célula é um nó com 4 vizinhos (`dx/dy`). BFS dá a distância em passos; flood fill marca uma região inteira.  
**Base:** PC040 (passos, várias fontes) · PC038 (contar regiões) · PC042 (zoom 3×3, regiões fechadas).  
**Não confundir com M10:** pergunte **o nó é só uma célula `(i, j)`?** Sim → M9, mesmo com `S`, `E` e paredes. O nó precisa de algo a mais (litros, chave na mão) ou é o tabuleiro inteiro → M10.
| Variação | Base | Onde mexer | O que fazer (e por quê) |
|---|---|---|---|
| contar regiões de um tipo (ilhas `#`) | PC038 | laço da `main` | só comece a BFS em `#`: `if (visited[i][j] \|\| grid[i][j] != '#') continue;` e `regions++`. Trecho abaixo |
| tamanho da **maior** região | PC038 | `bfs` | `bfs` devolve `int`: `size++` a cada `poll`. Trecho abaixo |
| menor nº de passos de `S` até `E` | PC040 | leitura e laço | **uma** fonte (`S`) com distância 0; pule `#`; resposta `distances[E]` (`-1` = não chega). Trecho abaixo |
| várias fontes (fogo, nuvem) | PC040 | — | já é: todas as fontes entram na fila com 0 antes do `while` |
| **8 direções** | todas | `dx/dy` e `k < 4` | `dx = {1,1,1,0,0,-1,-1,-1}`, `dy = {1,0,-1,1,-1,1,0,-1}` e `k < 8` |
| **lagos** (água que não toca a borda) | PC042 | `blocked` | `blocked[i][j]` = `grid[i][j] == '#'` (sem zoom); conte as regiões de `.` com `border == false` |
| custo diferente por célula | PC044 | — | Dijkstra (M13), não BFS |
| chave/porta, "pode quebrar 1 parede" | PC040 | estado | já é estado inventado (M10), mas o código é o do PC040: `distances[i][j][e]` e a fila guarda `{i, j, e}` (como o `used` do PC045) |

**Trecho pronto — ilhas: `bfs` que devolve o tamanho (o resto do PC038 igual):**
```java
static int bfs(char[][] grid, boolean[][] visited, int i, int j){
    int h = grid.length;
    int w = grid[0].length;
    int size = 0;
    ArrayDeque<int[]> q = new ArrayDeque<>();
    q.add(new int[]{i, j});
    visited[i][j] = true;
    while (!q.isEmpty()){
        int[] current = q.poll();
        size++;                                     // conta cada célula ao tirar
        for (int k = 0; k < 4; k++){
            int ni = current[0] + dx[k];
            int nj = current[1] + dy[k];
            if (ni < 0 || ni >= h || nj < 0 || nj >= w) continue;
            if (visited[ni][nj] || grid[ni][nj] != grid[i][j]) continue;
            visited[ni][nj] = true;
            q.add(new int[]{ni, nj});
        }
    }
    return size;
}
// main: for (i) for (j) { if (visited[i][j] || grid[i][j] != '#') continue;
//                         regions++; biggest = Math.max(biggest, bfs(grid, visited, i, j)); }
```

**Trecho pronto — de S até E (a `main`; `dx/dy` da seção 1):**
```java
int r = Integer.parseInt(next());
int c = Integer.parseInt(next());
char[][] grid = new char[r][];
int[][] distances = new int[r][c];
ArrayDeque<int[]> q = new ArrayDeque<>();
int endI = 0;
int endJ = 0;
for (int i = 0; i < r; i++){
    grid[i] = next().toCharArray();
    for (int j = 0; j < c; j++){
        distances[i][j] = -1;                       // não alcançado
        if (grid[i][j] == 'S'){                     // UMA fonte só (no PC040 eram as nuvens)
            distances[i][j] = 0;
            q.add(new int[]{i, j});
        }
        if (grid[i][j] == 'E'){
            endI = i;
            endJ = j;
        }
    }
}
while (!q.isEmpty()){
    int[] current = q.poll();
    for (int k = 0; k < 4; k++){
        int ni = current[0] + dx[k];
        int nj = current[1] + dy[k];
        if (ni < 0 || ni >= r || nj < 0 || nj >= c) continue;
        if (distances[ni][nj] != -1 || grid[ni][nj] == '#') continue;   // parede
        distances[ni][nj] = distances[current[0]][current[1]] + 1;
        q.add(new int[]{ni, nj});
    }
}
out.println(distances[endI][endJ]);                 // -1 = não chega
```

### M10 — BFS em estados (puzzles)
**Quando usar:** "menor número de **movimentos/operações**" para ir de uma **configuração** a outra (puzzle, jarras, tabuleiro que se transforma), muitas vezes com "imprima a sequência de movimentos".  
**Ideia:** estado como `String`; cada operação gera um vizinho; `HashMap<String, String> visited` guarda o caminho. Testar as operações em ordem alfabética dá o caminho lexicograficamente menor.  
**Base:** PC041 (Magic Squares).  
**Não confundir com M9:** aqui o nó é uma **configuração inteira** (no PC041, a String `"12345678"`) ou uma célula com informação extra. Se o nó é só a célula `(i, j)` de um mapa fixo, é M9.
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| outras operações | PC041: `a`, `b`, `c` e os 3 `if` | uma `String` por operação e um `if` por operação, **na ordem alfabética** das letras (é o que dá a menor lexicográfica) |
| só o **número** de movimentos | o `HashMap` | `HashMap<String, Integer>`: `dist.put(next, dist.get(s) + 1)` |
| **jarras** / estado com números | o estado | estado `a + "," + b` e `split(",")` para ler. Trecho abaixo |
| configuração inicial diferente | as 2 linhas do `"12345678"` | troque nas duas (`q.add` e `visited.put`) |
| alvo **inalcançável** | depois do `while` | `if (!visited.containsKey(target)) out.println(-1);` |

**Trecho pronto — jarras A e B, alvo T (a `main`):**
```java
int A = Integer.parseInt(next());
int B = Integer.parseInt(next());
int T = Integer.parseInt(next());
HashMap<String, String> visited = new HashMap<>();  // estado "a,b" -> caminho
ArrayDeque<String> q = new ArrayDeque<>();
q.add("0,0");
visited.put("0,0", "");
String found = null;
while (!q.isEmpty()){
    String s = q.poll();
    String[] parts = s.split(",");
    int a = Integer.parseInt(parts[0]);
    int b = Integer.parseInt(parts[1]);
    if (a == T || b == T){
        found = s;
        break;
    }
    String path = visited.get(s);
    int toB = Math.min(a, B - b);                   // quanto cabe despejar A -> B
    int toA = Math.min(b, A - a);
    String[] next = {A + "," + b, a + "," + B, 0 + "," + b, a + "," + 0,
            (a - toB) + "," + (b + toB), (a + toA) + "," + (b - toA)};
    String names = "abcdef";                        // na ordem: menor lexicográfica
    for (int op = 0; op < 6; op++){
        if (!visited.containsKey(next[op])){
            visited.put(next[op], path + names.charAt(op));
            q.add(next[op]);
        }
    }
}
if (found == null) out.println(-1);
else {
    out.println(visited.get(found).length());
    out.println(visited.get(found));
}
```

### M11 — Ordenação topológica (Kahn)
**Quando usar:** relações "a antes de b" (pré-requisitos, dependências, dicionário de uma língua desconhecida) e a pergunta é **uma ordem** válida (ou a menor lexicográfica), ou se ela **existe** (ciclo = impossível).  
**Ideia:** conte as setas que chegam em cada nó (`count`). Repita: tire um nó com `count == 0` e diminua o `count` dos vizinhos. Com `PriorityQueue` sai a ordem lexicograficamente menor.  
**Base:** PC039 (Rare Order, nós = **letras**) · `topoSort` na seção 8 (nós = **números 1..n**).  
**Não confundir com M12:** Kahn só funciona **sem ciclos** (com ciclo ele para antes e sobra nó). Se o grafo tem ciclos e a pergunta é "quem alcança quem" ou "agrupar", é M12.
| Variação | O que mudar |
|---|---|
| nós são números `1..n`, pares `a b` | `map = buildNeighbors(n, readEdges(m, false), true, false)` e `topoSort(n, map)` (seção 8) |
| ordem **lexicográfica** menor | já usa `PriorityQueue` (qualquer ordem: `ArrayDeque`) |
| detectar ciclo / `IMPOSSIBLE` | `topoSort` devolve `null` (no PC039: `sb.length() <` nº de letras) |
| a ordem é **única**? | única só se a fila **nunca** tem 2 ou mais nós ao mesmo tempo |
| tarefas com duração (tempo total mínimo) | percorra `order`: `es[v] = max(es[v], es[u] + dur[u])`; resposta = `max(es[v] + dur[v])` |
| maior caminho no DAG (nº de nós) | percorra `order`: `best[v] = max(best[v], best[u] + 1)` |

### M12 — Componentes fortemente conexas (Kosaraju)
**Quando usar:** grafo **dirigido com ciclos** e a pergunta é "quem alcança quem": grupos onde todos se alcançam; coletar o máximo num caminho podendo repetir salas; quantas estradas acrescentar para todos se alcançarem.  
**Ideia:** Kosaraju: DFS empilhando ao terminar → DFS no grafo invertido na ordem da pilha → cada árvore é um SCC. Depois trate cada SCC como um nó (DP no DAG).  
**Base:** PC043 (Coin Collector).
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| quantos SCCs | PC043 | imprima `nComp` (antes da DP) |
| estradas a **acrescentar** para todos se alcançarem | depois do `dag` | conte componentes sem entrada e sem saída; resposta = o maior dos dois (0 se `nComp == 1`). Trecho abaixo |
| maior caminho em nº de salas | `coins` | `coins[i] = 1` (não leia moedas) |
| "x é alcançado por todos" | depois do `dag` | exatamente **um** componente sem `hasOut` e `comp[x]` é ele |
| salas **0..n-1** | os `for (u = 1 ...)` | viram `for (u = 0; u < nRooms; u++)`; o `comp` continua começando em 1 (`++nComp`), porque 0 = "sem componente" |

**Trecho pronto — estradas a acrescentar (depois do `dag` do PC043):**
```java
boolean[] hasIn = new boolean[nComp + 1];
boolean[] hasOut = new boolean[nComp + 1];
for (int c = 1; c <= nComp; c++){
    for (int d : dag.get(c)){
        hasOut[c] = true;
        hasIn[d] = true;
    }
}
int noIn = 0;                                       // componentes "fonte"
int noOut = 0;                                      // componentes "sumidouro"
for (int c = 1; c <= nComp; c++){
    if (!hasIn[c]) noIn++;
    if (!hasOut[c]) noOut++;
}
int toAdd = Math.max(noIn, noOut);
if (nComp == 1) toAdd = 0;                          // já é fortemente conexo
out.println(nComp + " " + toAdd);
```

### M13 — Dijkstra (menor caminho com pesos ≥ 0)
**Quando usar:** menor custo/tempo de A até B com **pesos diferentes e ≥ 0** (nas arestas ou nas células do grid). Variações: maximizar o menor peso do caminho (gargalo); até K "cupons/renovações/grátis" (estado (sala, usados)); contar caminhos mínimos.  
**Ideia:** a fila tira sempre o nó de menor distância **total** desde o início; entrada com distância maior que a guardada é velha → `continue`. Orçamento K: o estado vira `(sala, usados)`.  
**Base:** PC044 (grid) · PC045 (gargalo + K renovações) · `dijkstra` na seção 8 (grafo com `Node`).  
**Não confundir com M4:** M13 precisa de um **grafo** (salas/cidades + estradas). Itens com peso e valor e uma capacidade W, sem caminho → M4.
| Variação | Base | Onde mexer | O que fazer (e por quê) |
|---|---|---|---|
| grafo com `Node` (peso na **aresta**) | seção 8 | — | `long[] d = dijkstra(buildGraph(n, edges, false), 1, n);` e `d[n] == Long.MAX_VALUE` → `-1` |
| grid sem contar a célula inicial | PC044 | início | `distances[0][0] = 0` e `pq.add(new int[]{0, 0, 0})` |
| **gargalo** sem renovações | PC045 | `k` | não leia `k`: `int k = 0;` (o `if (used < k)` nunca roda); salas 1..n: linha abaixo |
| salas **1..n** | PC045 | `best`, início, resposta | `new int[nNodes + 1][k + 1]`, `best[1][0]`, fila `{..., 1, 0}`, resposta em `best[nNodes]` |
| **soma** com até K estradas **grátis** | PC045 | **todo** `MIN/MAX`, a fila, o laço | vira problema de **menor**: troque os 3 lugares com `MIN/MAX` (`fill`, `best[início]`, fila), a fila vira mínima, `min` → `+`, `>` → `<`. Trecho abaixo (meu m1322) |
| K **descontos** (paga metade) | trecho acima | 2ª transição | `int free = value + neighbor.weight / 2;` |
| **contar** caminhos mínimos | seção 8 | `dijkstra` | `cnt[start] = 1`; caminho melhor herda `cnt[node]`; empate **soma**. Trecho abaixo |

**Trecho pronto — SOMA com até k estradas grátis (troca o miolo da `main` do PC045):**
```java
// PC045 -> SOMA com até k estradas grátis. Salas 1..n (0..n-1: início 0, fim nNodes - 1)
int[][] best = new int[nNodes + 1][k + 1];
for (int[] row : best) Arrays.fill(row, Integer.MAX_VALUE);    // era MIN: quero o menor
best[1][0] = 0;                                     // era MAX: no início não paguei nada
PriorityQueue<int[]> queue =
        new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));   // MÍNIMA (era b, a)
queue.add(new int[]{0, 1, 0});                      // {custo, sala, grátis usados}; era MAX
while (!queue.isEmpty()){
    int[] current = queue.poll();
    int value = current[0];
    int node = current[1];
    int used = current[2];
    if (value > best[node][used]) continue;         // entrada velha (era <)
    for (Node neighbor : graph.get(node)){
        int keep = value + neighbor.weight;         // paga a estrada (era Math.min)
        if (keep < best[neighbor.to][used]){        // era >
            best[neighbor.to][used] = keep;
            queue.add(new int[]{keep, neighbor.to, used});
        }
        if (used < k){
            int free = value;                       // estrada grátis: não soma nada
            if (free < best[neighbor.to][used + 1]){
                best[neighbor.to][used + 1] = free;
                queue.add(new int[]{free, neighbor.to, used + 1});
            }
        }
    }
}
int answer = Integer.MAX_VALUE;
for (int u = 0; u <= k; u++){
    answer = Math.min(answer, best[nNodes][u]);    // até k: olha todas as camadas
}
if (answer == Integer.MAX_VALUE) answer = -1;       // não chega
out.println(answer);
```

**Trecho pronto — contar caminhos mínimos:**
```java
// cnt[v] = quantos caminhos mínimos chegam em v
long[] distances = new long[nRooms + 1];
long[] cnt = new long[nRooms + 1];
Arrays.fill(distances, Long.MAX_VALUE);
distances[start] = 0;
cnt[start] = 1;
PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
pq.add(new long[]{0, start});
while (!pq.isEmpty()){
    long[] current = pq.poll();
    int node = (int) current[1];
    if (current[0] > distances[node]) continue;
    for (Node edge : graph.get(node)){
        long newDist = current[0] + edge.weight;
        if (newDist < distances[edge.to]){          // caminho MELHOR: herda a contagem
            distances[edge.to] = newDist;
            cnt[edge.to] = cnt[node];
            pq.add(new long[]{newDist, edge.to});
        }
        else if (newDist == distances[edge.to]){    // EMPATE: soma a contagem
            cnt[edge.to] = (cnt[edge.to] + cnt[node]) % MOD;
        }
    }
}
```

### M14 — Bellman-Ford (pesos negativos e ciclos)
**Quando usar:** pesos podem ser **negativos** (pontuação que ganha e perde) e pede o maior/menor total de 1 até n, com "-1 se puder ser arbitrariamente grande/pequeno" (ciclo). Precisa de n·m ≤ ~1e7–1e8.  
**Ideia:** relaxe **todas** as arestas `n - 1` vezes. Na rodada extra, quem ainda melhora está num ciclo: faça uma BFS a partir desses nós e veja se chega ao destino.  
**Base:** PC046 (High Score).
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| **mínimo**, `-1` se arbitrariamente pequeno | PC046: 5 lugares | `MIN` → `MAX` (no `fill` e nos 2 `!=`), `Math.max` → `Math.min`, e o `<` da detecção vira `>` (agora quem ainda melhora está num ciclo **negativo**). Trecho abaixo |
| só "existe ciclo?" (alcançável de 1) | depois da rodada extra | `queue.isEmpty()` → não existe |
| salas **0..n-1** | início e resposta | `distances[0] = 0`; resposta `visited[n - 1]` / `distances[n - 1]` (o `buildNeighbors` já serve) |
| estradas **não dirigidas** | depois do `readEdges` | para cada `edge`, acrescente `new Node(edge.to, edge.from, edge.weight)`. Atenção: estrada negativa não dirigida já é ciclo negativo |

**Trecho pronto — Bellman-Ford do MÍNIMO (só o que muda no PC046):**
```java
long[] distances = new long[nRooms + 1];
Arrays.fill(distances, Long.MAX_VALUE);             // era MIN: MAX = não alcançado
distances[1] = 0;
for (int i = 0; i < nRooms - 1; i++){
    for (Node edge : edges){
        if (distances[edge.from] != Long.MAX_VALUE){                  // era MIN
            distances[edge.to] = Math.min(distances[edge.to],         // era max
                    distances[edge.from] + edge.weight);
        }
    }
}
HashMap<Integer, HashSet<Integer>> map = buildNeighbors(nRooms, edges, true, false);
ArrayDeque<Integer> queue = new ArrayDeque<>();
for (Node edge : edges){
    if (distances[edge.from] != Long.MAX_VALUE){                      // era MIN
        if (distances[edge.to] > distances[edge.from] + edge.weight){ // era <
            queue.add(edge.to);                     // ainda melhora: ciclo NEGATIVO
        }
    }
}
// ... a BFS com visited e o "if (visited[nRooms]) -1" ficam iguais ao PC046
```

### M15 — Fluxo máximo e emparelhamento
**Quando usar:** **emparelhar** dois grupos (pessoas × livros, alunos × projetos), cada um no máximo c vezes; "todos conseguem?"; máximo de caminhos de 1 a n sem repetir estrada; capacidades em arestas ou nós.  
**Ideia:** fonte → lado esquerdo (cap 1) → lado direito (cap 1 nos pares permitidos) → sumidouro (cap 1). Fluxo máximo = número de pares.  
**Base:** PC047 (Book Club).
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| **quantos pares** no máximo | PC047: o fim | imprima `mf.getMaxFlow()` no lugar do `YES/NO` |
| lados de tamanhos diferentes (`W` e `J`) | numeração dos nós | `0..W-1` de um lado, `W..W+J-1` do outro, fonte `W + J`, sumidouro `W + J + 1`; leitura 1-based → `- 1`. Trecho abaixo |
| cada um pode pegar **c** itens | `addEdge(source, ...)` | `mf.addEdge(source, i, c[i])` (e/ou `mf.addEdge(W + j, sink, cap[j])` para o outro lado) |
| capacidades nas **arestas** | `addEdge` dos pares | `mf.addEdge(u, v, cap)` com o valor lido |
| caminhos de 1 a n **sem repetir estrada** | o grafo inteiro | `source = 1`, `sink = n`, cap 1 em cada estrada; não dirigida: `addEdge(u, v, 1)` **e** `addEdge(v, u, 1)` |
| capacidade no **nó** | divida o nó | `v` (entrada) e `v + n` (saída) com `addEdge(v, v + n, cap)`; as arestas saem de `u + n` e chegam em `v` |

**Trecho pronto — W trabalhadores × J tarefas (a `main`; `MaxFlow` do PC047):**
```java
// W trabalhadores, J tarefas (lidos a partir de 1), m pares "w j"
int W = Integer.parseInt(next());
int J = Integer.parseInt(next());
int m = Integer.parseInt(next());
// trabalhadores 0..W-1 · tarefas W..W+J-1 · fonte W+J · sumidouro W+J+1
int source = W + J;
int sink = W + J + 1;
MaxFlow mf = new MaxFlow(W + J + 2, source, sink);
for (int i = 0; i < W; i++){
    int cap = 1;
    if (withCap) cap = Integer.parseInt(next());    // "cada um faz até cap": lê a capacidade
    mf.addEdge(source, i, cap);
}
for (int j = 0; j < J; j++){
    mf.addEdge(W + j, sink, 1);                     // cada tarefa feita uma vez
}
ArrayList<Node> edges = readEdges(m, false);
for (Node edge : edges){
    mf.addEdge(edge.from - 1, W + edge.to - 1, 1);  // 1-based -> 0-based
}
out.println(mf.getMaxFlow());                       // quantos pares
```

### M16 — Árvore geradora mínima (Kruskal)
**Quando usar:** ligar **todos** os pontos (casas, cidades) com o menor custo total, sem pedir um caminho entre dois pontos específicos; cabos que já existem; aresta em toda/alguma MST.  
**Ideia:** ordene as arestas por peso e aceite cada uma que liga dois grupos diferentes (`UnionFind`).  
**Base:** `UnionFind` + `kruskal` na seção 8 (não há PC desse tema na lista).
| Variação | Onde mexer | O que fazer (e por quê) |
|---|---|---|
| custo mínimo para ligar tudo | — | `long r = kruskal(n, edges);` e `r == -1` → `IMPOSSIBLE` |
| árvore **máxima** | `kruskal`: o `sort` | `Integer.compare(b.weight, a.weight)` |
| alguns cabos **já existem** | `kruskal`: antes do laço | `uf.union(a, b)` para cada cabo existente e `count++` se devolveu `true` (eles não somam custo) |
| quantos componentes | `kruskal` | `n - (número de union que devolveram true)` |
| aresta em toda / alguma / nenhuma MST (CF 160D) | — | processe por grupos de **peso igual**; aresta entre o mesmo componente → "none"; ponte no grafo dos componentes → "any"; resto → "at least one" |

### Nada parecido? Fluxograma (30 s)
1. Estados se repetem? → **DP**: escreva o estado em palavras, a transição e a base.
2. Jogo? → M7. Contar números em intervalo? → M8.
3. Grafo: sem peso → BFS (M9); pesos ≥ 0 → Dijkstra (M13); negativos → Bellman (M14);
   ordem → Kahn (M11); ciclos/alcançar → SCC (M12); emparelhar → fluxo (M15); conectar → MST (M16).
4. Ainda não sei → **força bruta** para os pontos parciais.

---

## 4. DP I — soluções completas

### PC026 The Perfect Harmony (máximo produto escalar de duas subsequências) — ex26
```java
/**
 * dp[i][j] é o melhor produto usando as i primeiras notas da Alice e as
 * j primeiras do Bob, com pelo menos um par. Em cada célula eu pego o par
 * (i-1, j-1) sozinho ou depois de dp[i-1][j-1], ou pulo uma nota de um
 * dos lados, e fico com o maior.
 * Tempo: O(n*m)   Espaço: O(n*m)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int n = Integer.parseInt(next());
    long[] alice = new long[n];
    for (int i = 0; i < n; i++){
        alice[i] = Long.parseLong(next());
    }
    int m = Integer.parseInt(next());
    long[] bob = new long[m];
    for (int i = 0; i < m; i++){
        bob[i] = Long.parseLong(next());
    }
    long[][] dp = new long[n + 1][m + 1];
    for (int i = 0; i <= n; i++){
        Arrays.fill(dp[i], Integer.MIN_VALUE);      // ainda sem par
    }
    for (int i = 1; i <= n; i++){
        for (int j = 1; j <= m; j++){
            long currentProduct = alice[i - 1] * bob[j - 1];
            long takeBoth = Math.max(currentProduct, dp[i - 1][j - 1] + currentProduct);
            long skipOne = Math.max(dp[i - 1][j], dp[i][j - 1]);
            dp[i][j] = Math.max(takeBoth, skipOne);
        }
    }
    out.println(dp[n][m]);
    out.close();
}
```

### PC027 Mixtures (DP em intervalo) — ex27
```java
// menor fumaça para misturar tudo em [i..j]
static long aux(int i, int j, int[] prefix, long[][] dp){
    if (i == j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    long minSmoke = Long.MAX_VALUE;
    for (int k = i; k < j; k++){                     // última mistura: [i..k] com [k+1..j]
        long leftColor = (prefix[k + 1] - prefix[i]) % 100;
        long rightColor = (prefix[j + 1] - prefix[k + 1]) % 100;
        long total = aux(i, k, prefix, dp)
                + aux(k + 1, j, prefix, dp)
                + leftColor * rightColor;
        if (total < minSmoke) minSmoke = total;
    }
    return dp[i][j] = minSmoke;
}

/**
 * A cor de um intervalo misturado não depende da ordem, é a soma mod 100,
 * então guardo um vetor de prefixos para obtê-la em O(1). Depois aux(i, j)
 * testa todo corte k como a última mistura do intervalo, recursivamente,
 * com memoização.
 * Tempo: O(n^3)   Espaço: O(n^2)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        int n = Integer.parseInt(next());
        int[] prefix = new int[n + 1];
        for (int i = 0; i < n; i++){
            prefix[i + 1] = prefix[i] + Integer.parseInt(next());
        }
        long[][] dp = new long[n][n];
        for (int i = 0; i < n; i++){
            Arrays.fill(dp[i], -1);
        }
        out.println(aux(0, n - 1, prefix, dp));
    }
    out.close();
}
```

### PC028 Wavio Sequence (LIS dos dois lados) — ex28
```java
// arr[i] = maior subseq. ESTRITAMENTE crescente que termina em i (reverse: da direita)
static int[] getMaxSeqAsc(int[] nums, boolean reverse){
    int m = nums.length;
    int[] arr = new int[m];
    ArrayList<Integer> tail = new ArrayList<>();     // tail[len-1] = menor final
    for (int j = 0; j < m; j++){
        int index = j;
        if (reverse) index = m - 1 - j;
        int curr = nums[index];
        int left = 0;
        int right = tail.size() - 1;
        while (left <= right){                       // primeira posição >= curr
            int mid = left + (right - left) / 2;
            int toCompare = tail.get(mid);
            if (toCompare < curr){
                left = mid + 1;
            }
            else if (toCompare > curr){
                right = mid - 1;
            }
            else {
                left = mid;
                break;
            }
        }
        if (left == tail.size()) tail.add(curr);
        else tail.set(left, curr);
        arr[index] = left + 1;
    }
    return arr;
}

/**
 * Para cada número eu sei a maior sequência crescente que termina nele,
 * vindo da esquerda e vindo da direita (LIS com tail e busca binária).
 * Com esse número como pico, a wavio tem o mesmo tamanho dos dois lados,
 * então ela vale 2 * min(esquerda, direita) - 1.
 * Tempo: O(n log n)   Espaço: O(n)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        int m = Integer.parseInt(next());
        int[] nums = new int[m];
        for (int j = 0; j < m; j++){
            nums[j] = Integer.parseInt(next());
        }
        int[] leftToRight = getMaxSeqAsc(nums, false);
        int[] rightToLeft = getMaxSeqAsc(nums, true);
        int maxWavio = 1;
        for (int k = 0; k < m; k++){
            int currentWavio = 2 * Math.min(leftToRight[k], rightToLeft[k]) - 1;
            maxWavio = Math.max(maxWavio, currentWavio);
        }
        out.println(maxWavio);
    }
    out.close();
}
```

### PC029 String to Palindrome (inserir/remover/trocar) — ex29
```java
// menor nº de operações para s[i..j] virar palíndromo
static int nMoves(int i, int j, int[][] dp, String s){
    if (i >= j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    if (s.charAt(i) == s.charAt(j)){
        return dp[i][j] = nMoves(i + 1, j - 1, dp, s);
    }
    int replace = nMoves(i + 1, j - 1, dp, s);
    int insert = nMoves(i + 1, j, dp, s);           // insere uma cópia de s[i] no fim
    int delete = nMoves(i, j - 1, dp, s);           // remove s[j]
    return dp[i][j] = 1 + Math.min(replace, Math.min(insert, delete));
}

/**
 * Comparo as duas pontas da substring: se são iguais, entro no meio; se
 * não, há três opções (trocar, inserir, remover) e fico com a mais
 * barata, recursivamente com memoização.
 * Tempo: O(n^2)   Espaço: O(n^2)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        String s = next();
        int[][] dp = new int[s.length()][s.length()];
        for (int[] row : dp) Arrays.fill(row, -1);
        out.println(nMoves(0, s.length() - 1, dp, s));
    }
    out.close();
}
```

### PC031 Book Shop II (mochila com cópias) — ex31
```java
/**
 * É uma mochila 0/1, mas cada livro tem várias cópias. Em vez de testar
 * cópia por cópia, divido as cópias em pacotes de 1, 2, 4, ..., resto
 * (binary splitting), que formam qualquer quantidade, e cada pacote vira
 * um item. dp[w] = máximo de páginas com preço total até w, percorrendo
 * w de cima para baixo para usar cada pacote uma vez só.
 * Tempo: O(x * soma(log k))   Espaço: O(x)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int n = Integer.parseInt(next());
    int budget = Integer.parseInt(next());
    int[] prices = new int[n];
    int[] sizes = new int[n];
    for (int i = 0; i < n; i++){
        prices[i] = Integer.parseInt(next());
    }
    for (int i = 0; i < n; i++){
        sizes[i] = Integer.parseInt(next());
    }
    int[] dp = new int[budget + 1];
    for (int i = 0; i < n; i++){
        int quant = Integer.parseInt(next());
        for (int b = 1; quant > 0; b <<= 1){
            int curr = Math.min(b, quant);
            int bundlePrice = curr * prices[i];
            int bundleSize = curr * sizes[i];
            quant -= curr;
            for (int w = budget; w >= bundlePrice; w--){   // DESCENDO: cada pacote uma vez
                dp[w] = Math.max(dp[w], dp[w - bundlePrice] + bundleSize);
            }
        }
    }
    out.println(dp[budget]);
    out.close();
}
```
**PC030 Making Change:** ver M4 e `minCoinsBounded`/`minCoinsUnbounded` (seção 8).

---

## 5. DP II — soluções completas

### PC033 Football Teams (contagem com turno) — ex33
```java
// formas de terminar tendo alice e bob escolhidos; turn 0 = vez da Alice
static long solve(int alice, int bob, int turn, int maxSeq, int half, long[][][] dp){
    if (alice == half && bob == half) return 1;
    if (dp[alice][bob][turn] != -1) return dp[alice][bob][turn];
    long acc = 0;
    if (turn == 0){
        int limit = Math.min(maxSeq, half - alice);
        for (int i = 1; i <= limit; i++){            // Alice escolhe i seguidos
            acc += solve(alice + i, bob, 1, maxSeq, half, dp);
        }
    }
    else {
        int limit = Math.min(maxSeq, alice - bob);  // Bob nunca passa a Alice
        for (int i = 1; i <= limit; i++){
            acc += solve(alice, bob + i, 0, maxSeq, half, dp);
        }
    }
    return dp[alice][bob][turn] = acc;
}

/**
 * Em vez de escolher letra por letra, cada vez é um bloco de 1..maxSeq
 * escolhas da mesma criança, e depois a vez troca. O estado é (escolhas
 * da Alice, escolhas do Bob, de quem é a vez), e conto as formas
 * recursivamente com memoização. A Alice sempre começa.
 * Tempo: O(n^2 * k)   Espaço: O(n^2)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        int nFriends = Integer.parseInt(next());
        int maxSeq = Integer.parseInt(next());
        int half = nFriends / 2;
        long[][][] dp = new long[half + 1][half + 1][2];
        for (int i = 0; i <= half; i++){
            for (long[] row : dp[i]) Arrays.fill(row, -1);
        }
        out.println(solve(0, 0, 0, maxSeq, half, dp));
    }
    out.close();
}
```

### PC034 Bridge Building (flood fill + pegar/pular) — ex34
```java
static int[] dx = {1, -1, 0, 0};
static int[] dy = {0, 0, 1, -1};

// flood fill da terra de (startRow, 0); guarda a linha mais funda (norte) / alta (sul) de cada coluna
static void flood(boolean[][] land, int startRow, int[] farthest, boolean north){
    int rows = land.length;
    int cols = land[0].length;
    ArrayDeque<int[]> q = new ArrayDeque<>();
    q.add(new int[]{startRow, 0});
    land[startRow][0] = false;                       // false = já visitado
    while (!q.isEmpty()){
        int[] curr = q.poll();
        int row = curr[0];
        int col = curr[1];
        if (north && row > farthest[col]) farthest[col] = row;
        if (!north && row < farthest[col]) farthest[col] = row;
        for (int k = 0; k < 4; k++){
            int newRow = row + dx[k];
            int newCol = col + dy[k];
            if (newRow < 0 || newRow >= rows || newCol < 0 || newCol >= cols) continue;
            if (!land[newRow][newCol]) continue;
            land[newRow][newCol] = false;
            q.add(new int[]{newRow, newCol});
        }
    }
}

// menor comprimento total faltando b pontes, a partir da coluna c
static int rec(int b, int c, int[][] dp, int[] distances, int gap, int cols){
    if (b == 0) return 0;
    if (c >= cols) return 10000000;                 // impossível
    if (dp[b][c] != -1) return dp[b][c];
    int skip = rec(b, c + 1, dp, distances, gap, cols);
    int take = distances[c] + rec(b - 1, c + gap, dp, distances, gap, cols);
    return dp[b][c] = Math.min(skip, take);
}

/**
 * Primeiro acho, com uma BFS a partir do canto superior esquerdo e outra
 * do inferior esquerdo, a terra mais distante de cada margem em cada
 * coluna (os lagos não são alcançados, então contam como água). A ponte
 * da coluna c tem tamanho south[c] - north[c] - 1. Depois uma dp com
 * memoização pega ou pula cada coluna, e pegar salta gap + 1 colunas.
 * Tempo: O(R*C + B*C)   Espaço: O(R*C + B*C)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int rows = Integer.parseInt(next());
    int cols = Integer.parseInt(next());
    int nBridges = Integer.parseInt(next());
    int minimumSpace = Integer.parseInt(next());
    boolean[][] land = new boolean[rows][cols];
    for (int i = 0; i < rows; i++){
        String currentRow = next();
        for (int j = 0; j < cols; j++){
            land[i][j] = currentRow.charAt(j) == '#';
        }
    }
    int[] northFarthest = new int[cols];
    int[] southFarthest = new int[cols];
    Arrays.fill(southFarthest, rows - 1);
    flood(land, 0, northFarthest, true);
    flood(land, rows - 1, southFarthest, false);
    int[] distances = new int[cols];
    for (int i = 0; i < cols; i++){
        distances[i] = southFarthest[i] - northFarthest[i] - 1;
    }
    int[][] dp = new int[nBridges + 1][cols];
    for (int[] row : dp) Arrays.fill(row, -1);
    out.println(rec(nBridges, 0, dp, distances, minimumSpace + 1, cols));
    out.close();
}
```

### PC035 Chomp (jogo com memo) — ex35
```java
// state[i] = biscoitos na linha i (linha 0 = a de baixo, com o veneno)
static boolean isWinning(int[] state, HashMap<String, Boolean> memo, int r){
    String key = Arrays.toString(state);
    if (memo.containsKey(key)) return memo.get(key);
    for (int i = 0; i < r; i++){
        if (state[i] == 0) break;
        int left = 0;
        if (i == 0) left = 1;                        // nunca come o veneno
        for (; left < state[i]; left++){             // come (i, left) e acima/direita
            int[] next = state.clone();
            for (int j = i; j < r; j++){
                next[j] = Math.min(left, next[j]);
            }
            if (!isWinning(next, memo, r)){
                memo.put(key, true);
                return true;
            }
        }
    }
    memo.put(key, false);
    return false;
}

/**
 * A mesa é sempre uma "escada", então ela é descrita por quantos
 * biscoitos sobram em cada linha. Uma posição é ganhadora se alguma
 * jogada leva a uma perdedora. Só o veneno sozinho é perdedora (o
 * jogador é obrigado a comê-lo), então coloco ela no memo antes.
 * Tempo: O(estados * jogadas)   Espaço: O(estados)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        int r = Integer.parseInt(next());
        int c = Integer.parseInt(next());
        int[] state = new int[r];
        for (int i = 0; i < r; i++){
            String currentRow = next();
            for (int j = 0; j < c; j++){
                if (currentRow.charAt(j) != '.') state[r - i - 1]++;
            }
        }
        HashMap<String, Boolean> memo = new HashMap<>();
        int[] loss = new int[r];
        loss[0] = 1;
        memo.put(Arrays.toString(loss), false);
        String result = "losing position";
        if (isWinning(state, memo, r)) result = "winning position";
        out.println("Case #" + (z + 1) + ": " + result);
    }
    out.close();
}
```

### PC037 This is the way (DP de dígitos em binário)
```java
// diff = uns - zeros; tight = prefixo igual ao de x; started = já pôs um 1
static long count(int pos, int diff, boolean tight, boolean started,
        int[] bits, long[][][] dp){
    if (pos == bits.length){
        if (started && diff > 0) return 1;
        return 0;
    }
    int s = 0;
    if (started) s = 1;
    if (!tight && dp[pos][diff + 70][s] != -1) return dp[pos][diff + 70][s];
    int limit = 1;
    if (tight) limit = bits[pos];                    // não pode passar de x
    long total = 0;
    for (int d = 0; d <= limit; d++){
        boolean nowStarted = started || d == 1;
        int newDiff = diff;
        if (nowStarted && d == 1) newDiff++;
        if (nowStarted && d == 0) newDiff--;
        total += count(pos + 1, newDiff, tight && d == limit, nowStarted, bits, dp);
    }
    if (!tight) dp[pos][diff + 70][s] = total;      // memo só dos estados livres
    return total;
}

// quantos números em [1, x] têm mais uns que zeros
static long f(long x){
    if (x <= 0) return 0;
    String binary = Long.toBinaryString(x);
    int[] bits = new int[binary.length()];
    for (int i = 0; i < bits.length; i++){
        bits[i] = binary.charAt(i) - '0';
    }
    long[][][] dp = new long[bits.length][141][2];
    for (long[][] layer : dp){
        for (long[] row : layer) Arrays.fill(row, -1);
    }
    return count(0, 0, true, false, bits, dp);
}

/**
 * DP de dígitos nos dígitos binários: f(x) conta os números em [1, x]
 * com mais uns que zeros, montando o número bit a bit da esquerda e
 * guardando (posição, uns - zeros, ainda igual a x?, já começou?).
 * A resposta de [a, b] é f(b) - f(a - 1).
 * Tempo: O(64 * 128 * 2) por f   Espaço: o mesmo
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 0; z < cases; z++){
        long a = Long.parseLong(next());
        long b = Long.parseLong(next());
        out.println(f(b) - f(a - 1));
    }
    out.close();
}
```

---

## 6. Grafos I — soluções completas

### PC038 Rank the Languages (contar componentes no grid)
```java
static int[] dx = {1, -1, 0, 0};
static int[] dy = {0, 0, 1, -1};

// marca toda célula da mesma letra ligada a (i, j)
static void bfs(char[][] grid, boolean[][] visited, int i, int j){
    int h = grid.length;
    int w = grid[0].length;
    ArrayDeque<int[]> q = new ArrayDeque<>();
    q.add(new int[]{i, j});
    visited[i][j] = true;
    while (!q.isEmpty()){
        int[] current = q.poll();
        for (int k = 0; k < 4; k++){
            int ni = current[0] + dx[k];
            int nj = current[1] + dy[k];
            if (ni < 0 || ni >= h || nj < 0 || nj >= w) continue;
            if (visited[ni][nj] || grid[ni][nj] != grid[i][j]) continue;
            visited[ni][nj] = true;
            q.add(new int[]{ni, nj});
        }
    }
}

/**
 * Cada "state" é uma componente conexa de letras iguais, então para
 * cada célula ainda não visitada conto um state da letra dela e faço o
 * flood fill. Depois ordeno as letras por contagem (decrescente) e por
 * ordem alfabética.
 * Tempo: O(H*W)   Espaço: O(H*W)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int cases = Integer.parseInt(next());
    for (int z = 1; z <= cases; z++){
        int h = Integer.parseInt(next());
        int w = Integer.parseInt(next());
        char[][] grid = new char[h][];
        for (int i = 0; i < h; i++){
            grid[i] = next().toCharArray();
        }
        boolean[][] visited = new boolean[h][w];
        int[] states = new int[26];
        for (int i = 0; i < h; i++){
            for (int j = 0; j < w; j++){
                if (visited[i][j]) continue;
                states[grid[i][j] - 'a']++;
                bfs(grid, visited, i, j);
            }
        }
        ArrayList<Integer> letters = new ArrayList<>();
        for (int c = 0; c < 26; c++){
            if (states[c] > 0) letters.add(c);
        }
        letters.sort((a, b) -> {
            if (states[a] != states[b]) return states[b] - states[a];
            return a - b;
        });
        out.println("World #" + z);
        for (int c : letters){
            out.println((char) ('a' + c) + ": " + states[c]);
        }
    }
    out.close();
}
```

### PC039 Rare Order (Kahn) — ex39
```java
/**
 * Enquanto leio as palavras, comparo a atual com a anterior até o
 * primeiro caractere diferente: ele dá uma aresta anterior -> atual no
 * DAG de letras (o HashSet evita contar a mesma aresta duas vezes).
 * Depois o algoritmo de Kahn: começo pelas letras sem aresta chegando e
 * vou removendo, diminuindo a contagem dos vizinhos.
 * Tempo: O(tamanho total + 26^2)   Espaço: O(26^2)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int n = Integer.parseInt(next());
    HashMap<Character, HashSet<Character>> graph = new HashMap<>();
    int[] count = new int[26];                       // arestas que chegam
    String last = "";
    for (int i = 0; i < n; i++){
        String current = next();
        for (char c : current.toCharArray()){
            graph.putIfAbsent(c, new HashSet<>());
        }
        int index = 0;
        while (index < last.length() && index < current.length()
                && last.charAt(index) == current.charAt(index)){
            index++;
        }
        if (index < last.length() && index < current.length()){
            char before = last.charAt(index);
            char after = current.charAt(index);
            if (graph.get(before).add(after)) count[after - 'A']++;
        }
        last = current;
    }
    PriorityQueue<Character> q = new PriorityQueue<>();   // a menor primeiro no empate
    for (char c : graph.keySet()){
        if (count[c - 'A'] == 0) q.add(c);
    }
    StringBuilder sb = new StringBuilder();
    while (!q.isEmpty()){
        char c = q.poll();
        sb.append(c);
        for (char neighbor : graph.get(c)){
            count[neighbor - 'A']--;
            if (count[neighbor - 'A'] == 0) q.add(neighbor);
        }
    }
    out.println(sb);
    out.close();
}
```

### PC040 Ash Cloud (BFS multi-source) — ex40
```java
static int[] dx = {1, -1, 0, 0};
static int[] dy = {0, 0, 1, -1};

/**
 * Faço uma BFS com a fila começando com todas as células com nuvem
 * (várias fontes, distância 0). A distância de uma célula é o dia em
 * que a nuvem chega nela, então nos aeroportos guardo a menor e a maior.
 * Tempo: O(R*C)   Espaço: O(R*C)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int r = Integer.parseInt(next());
    int c = Integer.parseInt(next());
    char[][] grid = new char[r][];
    int[][] distances = new int[r][c];
    ArrayDeque<int[]> q = new ArrayDeque<>();
    for (int i = 0; i < r; i++){
        grid[i] = next().toCharArray();
        for (int j = 0; j < c; j++){
            distances[i][j] = -1;                    // não alcançado
            if (grid[i][j] == '#'){
                distances[i][j] = 0;
                q.add(new int[]{i, j});
            }
        }
    }
    int firstAirport = Integer.MAX_VALUE;
    int lastAirport = Integer.MIN_VALUE;
    while (!q.isEmpty()){
        int[] current = q.poll();
        int i = current[0];
        int j = current[1];
        if (grid[i][j] == 'A'){
            firstAirport = Math.min(firstAirport, distances[i][j]);
            lastAirport = Math.max(lastAirport, distances[i][j]);
        }
        for (int k = 0; k < 4; k++){
            int ni = i + dx[k];
            int nj = j + dy[k];
            if (ni < 0 || ni >= r || nj < 0 || nj >= c) continue;
            if (distances[ni][nj] != -1) continue;
            distances[ni][nj] = distances[i][j] + 1;   // marca ao enfileirar
            q.add(new int[]{ni, nj});
        }
    }
    out.println(firstAirport + " " + lastAirport);
    out.close();
}
```

### PC041 Magic Squares (BFS em estados) — ex41
```java
/**
 * Cada configuração (uma String de 8 dígitos) é um nó, e os movimentos
 * A, B e C são as arestas. Uma BFS a partir de "12345678" dá o menor
 * número de movimentos e, como sempre testo A, depois B, depois C, o
 * primeiro caminho achado para cada estado também é o lexicograficamente
 * menor. O mapa visited guarda o caminho até cada estado.
 * Tempo: O(8! * 8)   Espaço: O(8!)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 8; i++){
        sb.append(next());
    }
    String target = sb.toString();
    HashMap<String, String> visited = new HashMap<>();
    ArrayDeque<String> q = new ArrayDeque<>();
    q.add("12345678");
    visited.put("12345678", "");
    while (!q.isEmpty()){
        String s = q.poll();
        if (s.equals(target)) break;
        String path = visited.get(s);
        String a = new StringBuilder(s).reverse().toString();
        String b = "" + s.charAt(3) + s.charAt(0) + s.charAt(1) + s.charAt(2)
                + s.charAt(5) + s.charAt(6) + s.charAt(7) + s.charAt(4);
        String c = "" + s.charAt(0) + s.charAt(6) + s.charAt(1) + s.charAt(3)
                + s.charAt(4) + s.charAt(2) + s.charAt(5) + s.charAt(7);
        if (!visited.containsKey(a)){
            visited.put(a, path + "A");
            q.add(a);
        }
        if (!visited.containsKey(b)){
            visited.put(b, path + "B");
            q.add(b);
        }
        if (!visited.containsKey(c)){
            visited.put(c, path + "C");
            q.add(c);
        }
    }
    String answer = visited.get(target);
    out.println(answer.length());
    out.println(answer);
    out.close();
}
```

### PC042 Slash Maze (zoom 3×3 + flood fill)
```java
static int[] dx = {1, -1, 0, 0};
static int[] dy = {0, 0, 1, -1};

/**
 * Amplio cada célula em 3x3 pixels e desenho a barra como 3 pixels
 * bloqueados ('/' = antidiagonal, '\' = diagonal). Agora os caminhos do
 * labirinto são as regiões livres com 4 vizinhos: um flood fill que
 * nunca toca a borda é um ciclo, e o tamanho dele é 3 pixels por quadrado.
 * Tempo: O(9*R*C)   Espaço: O(9*R*C)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int rows = Integer.parseInt(next());
    int cols = Integer.parseInt(next());
    int h = 3 * rows;
    int w = 3 * cols;
    boolean[][] blocked = new boolean[h][w];
    for (int i = 0; i < rows; i++){
        String line = next();
        for (int j = 0; j < cols; j++){
            for (int k = 0; k < 3; k++){
                if (line.charAt(j) == '\\') blocked[3 * i + k][3 * j + k] = true;
                else blocked[3 * i + k][3 * j + 2 - k] = true;
            }
        }
    }
    boolean[][] visited = new boolean[h][w];
    int cycles = 0;
    int longest = 0;
    for (int i = 0; i < h; i++){
        for (int j = 0; j < w; j++){
            if (blocked[i][j] || visited[i][j]) continue;
            int size = 0;
            boolean border = false;
            ArrayDeque<int[]> q = new ArrayDeque<>();
            q.add(new int[]{i, j});
            visited[i][j] = true;
            while (!q.isEmpty()){
                int[] current = q.poll();
                size++;
                for (int k = 0; k < 4; k++){
                    int ni = current[0] + dx[k];
                    int nj = current[1] + dy[k];
                    if (ni < 0 || ni >= h || nj < 0 || nj >= w){
                        border = true;                 // o caminho sai do labirinto
                        continue;
                    }
                    if (blocked[ni][nj] || visited[ni][nj]) continue;
                    visited[ni][nj] = true;
                    q.add(new int[]{ni, nj});
                }
            }
            if (!border){
                cycles++;
                longest = Math.max(longest, size / 3);
            }
        }
    }
    if (cycles == 0) out.println("no cycles");
    else out.println(cycles + " " + longest);
    out.close();
}
```

### PC043 Coin Collector (Kosaraju + DP no DAG) · `readEdges` / `buildNeighbors`
```java
// (1) DFS que empilha a sala quando TERMINA
static void dfs1(int u, HashMap<Integer, HashSet<Integer>> map,
        boolean[] visited, ArrayDeque<Integer> stack){
    visited[u] = true;
    for (int v : map.get(u)){
        if (!visited[v]) dfs1(v, map, visited, stack);
    }
    stack.push(u);
}

// (3) DFS no grafo invertido: tudo que alcança é do mesmo SCC
static void dfs2(int u, HashMap<Integer, HashSet<Integer>> reversed, int[] comp, int c){
    comp[u] = c;
    for (int v : reversed.get(u)){
        if (comp[v] == 0) dfs2(v, reversed, comp, c);
    }
}

/**
 * Dentro de uma componente fortemente conexa dá para pegar todas as
 * moedas e voltar, então acho os SCCs com Kosaraju e somo as moedas de
 * cada um. As componentes formam um DAG numerado em ordem topológica (o
 * Kosaraju dá 1 a uma fonte), então faço uma dp do último para o
 * primeiro: best[c] = moedas[c] + o maior best de onde ele vai.
 * Tempo: O(n + m)   Espaço: O(n + m)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    Thread t = new Thread(null, () -> {
        try {
            solve();
        } catch (IOException e) {}
    }, "s", 1 << 28);                              // pilha grande para a recursão
    t.start();
}

static void solve() throws IOException{
    int nRooms = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    long[] coins = new long[nRooms + 1];
    for (int i = 1; i <= nRooms; i++){
        coins[i] = Long.parseLong(next());
    }
    ArrayList<Node> edges = readEdges(nEdges, false);
    HashMap<Integer, HashSet<Integer>> map = buildNeighbors(nRooms, edges, true, false);
    HashMap<Integer, HashSet<Integer>> reversed = buildNeighbors(nRooms, edges, true, true);
    boolean[] visited = new boolean[nRooms + 1];
    ArrayDeque<Integer> stack = new ArrayDeque<>();
    for (int u = 1; u <= nRooms; u++){
        if (!visited[u]) dfs1(u, map, visited, stack);
    }
    int[] comp = new int[nRooms + 1];
    int nComp = 0;
    while (!stack.isEmpty()){
        int u = stack.pop();
        if (comp[u] == 0) dfs2(u, reversed, comp, ++nComp);
    }
    long[] sum = new long[nComp + 1];
    HashMap<Integer, HashSet<Integer>> dag = new HashMap<>();
    for (int c = 1; c <= nComp; c++){
        dag.put(c, new HashSet<>());
    }
    for (int u = 1; u <= nRooms; u++){
        sum[comp[u]] += coins[u];
        for (int v : map.get(u)){
            if (comp[u] != comp[v]) dag.get(comp[u]).add(comp[v]);
        }
    }
    long[] best = new long[nComp + 1];
    long answer = 0;
    for (int c = nComp; c >= 1; c--){               // sucessores têm id maior
        long bestNext = 0;
        for (int d : dag.get(c)) bestNext = Math.max(bestNext, best[d]);
        best[c] = sum[c] + bestNext;
        answer = Math.max(answer, best[c]);
    }
    out.println(answer);
    out.close();
}
```

---

## 7. Grafos II — soluções completas

### PC044 Number Maze (Dijkstra no grid) — ex44
```java
/**
 * Cada célula é um nó e entrar numa célula custa o número dela, então
 * faço um Dijkstra direto no grid (BFS não serve, os custos vão de 0 a
 * 9). A fila de prioridade guarda {distância, i, j} ordenada pela
 * distância TOTAL desde o início, e uma entrada maior que
 * distances[i][j] é velha, então eu pulo. O início já conta o próprio
 * número.
 * Tempo: O(R*C log(R*C))   Espaço: O(R*C)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int nCases = Integer.parseInt(next());
    for (int z = 0; z < nCases; z++) {
        int rows = Integer.parseInt(next());
        int cols = Integer.parseInt(next());
        int[][] grid = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = Integer.parseInt(next());
            }
        }
        int[][] distances = new int[rows][cols];
        for (int[] row : distances) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        distances[0][0] = grid[0][0];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        pq.add(new int[]{grid[0][0],0, 0});
        while(!pq.isEmpty()){
            int[] curr = pq.remove();
            int dist = curr[0];
            int i = curr[1];
            int j = curr[2];
            if (dist > distances[i][j]) continue;
            for (int[] next : new int[][]{{i-1,j},{i+1,j},{i,j-1},{i,j+1}}) {
                int nextI = next[0];
                int nextJ = next[1];
                if (nextI<0||nextI>=rows||nextJ<0||nextJ>=cols) continue;
                int newDist = dist + grid[nextI][nextJ];
                if (newDist < distances[nextI][nextJ]) {
                    distances[nextI][nextJ] = newDist;
                    pq.add(new int[]{newDist, nextI, nextJ});
                }
            }
        }
        out.println(distances[rows-1][cols-1]);
    }
    out.close();
}
```

### PC045 Complicated Traffic (gargalo com estado (sala, renovações)) — ex45 · `readEdges` / `buildGraph`
```java
/**
 * É um problema de caminho de maior gargalo, então faço um Dijkstra com
 * fila de prioridade máxima, em que o valor de um caminho é a menor
 * velocidade dele. O truque é que o estado não é só a sala, mas também
 * quantas renovações já usei, então guardo best[sala][usadas] com o
 * melhor valor de cada estado. De cada estado passo por cada estrada da
 * sala de dois jeitos: sem renovar (o novo valor é o mínimo entre o
 * valor atual e a velocidade) ou, se ainda há renovações, renovando (o
 * mínimo entre o valor atual e o dobro da velocidade, usando mais uma).
 * No fim a resposta é o melhor valor na última sala com qualquer número
 * de renovações.
 * Tempo: O((N*K + E*K) * log(N*K))   Espaço: O(N*K + E)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int nNodes = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    ArrayList<Node> edges = readEdges(nEdges, true);
    int k = Integer.parseInt(next());
    HashMap<Integer, ArrayList<Node>> graph = buildGraph(nNodes, edges, false);
    int[][] best = new int[nNodes][k + 1];
    for (int[] row : best) Arrays.fill(row, Integer.MIN_VALUE);
    best[0][0] = Integer.MAX_VALUE;
    PriorityQueue<int[]> queue =
            new PriorityQueue<>((a, b) -> Integer.compare(b[0], a[0]));
    queue.add(new int[]{Integer.MAX_VALUE, 0, 0});
    while (!queue.isEmpty()) {
        int[] current = queue.poll();
        int value = current[0];
        int node = current[1];
        int used = current[2];
        if (value < best[node][used]) continue;
        for (Node neighbor : graph.get(node)) {
            int keep = Math.min(value, neighbor.weight);
            if (keep > best[neighbor.to][used]) {
                best[neighbor.to][used] = keep;
                queue.add(new int[]{keep, neighbor.to, used});
            }
            if (used < k) {
                int doubled = Math.min(value, 2 * neighbor.weight);
                if (doubled > best[neighbor.to][used + 1]) {
                    best[neighbor.to][used + 1] = doubled;
                    queue.add(new int[]{doubled, neighbor.to, used + 1});
                }
            }
        }
    }
    int answer = Integer.MIN_VALUE;
    for (int u = 0; u <= k; u++) answer = Math.max(answer, best[nNodes - 1][u]);
    out.println(answer);
    out.close();
}
```

### PC046 High Score (Bellman-Ford máximo + ciclo que chega a n) — ex46 · `readEdges` / `buildNeighbors`
```java
/**
 * Bellman-Ford para o score MÁXIMO: nRooms - 1 rodadas relaxando todas
 * as arestas (nunca a partir de sala não alcançada, Long.MIN_VALUE).
 * Depois uma rodada extra: uma aresta que ainda melhora está num ciclo
 * positivo (ou depois dele), então coloco o destino numa fila e faço uma
 * BFS a partir de todos. Se a BFS chega na sala n, o score é infinito.
 * Tempo: O(n*m)   Espaço: O(n + m)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int nRooms = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    ArrayList<Node> edges = readEdges(nEdges, true);
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MIN_VALUE);          // MIN = não alcançado
    distances[1] = 0;
    for (int i = 0; i < nRooms - 1; i++){
        for (Node edge : edges){
            if (distances[edge.from] != Long.MIN_VALUE){
                distances[edge.to] = Math.max(distances[edge.to],
                        distances[edge.from] + edge.weight);
            }
        }
    }
    HashMap<Integer, HashSet<Integer>> map = buildNeighbors(nRooms, edges, true, false);
    ArrayDeque<Integer> queue = new ArrayDeque<>();
    for (Node edge : edges){                         // rodada extra, sem atualizar
        if (distances[edge.from] != Long.MIN_VALUE){
            if (distances[edge.to] < distances[edge.from] + edge.weight){
                queue.add(edge.to);
            }
        }
    }
    boolean[] visited = new boolean[nRooms + 1];
    while (!queue.isEmpty()){
        int current = queue.poll();
        if (visited[current]) continue;
        visited[current] = true;
        for (int neighbor : map.get(current)){
            if (!visited[neighbor]) queue.add(neighbor);
        }
    }
    if (visited[nRooms]) out.println(-1);
    else out.println(distances[nRooms]);
    out.close();
}
```

### PC047 Book Club (emparelhamento com Dinic) — ex47 / DAA exC6 · `readEdges`
```java
static class Edge {
    int to, rev;
    int capacity;
    public Edge(int to, int rev, int capacity) {
        this.to = to;
        this.rev = rev;
        this.capacity = capacity;
    }
}

static class MaxFlow {
    List<Edge>[] graph;
    int[] level, ptr;
    int source, sink;
    @SuppressWarnings("unchecked")
    public MaxFlow(int n, int source, int sink) {
        this.source = source;
        this.sink = sink;
        graph = new ArrayList[n];
        for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
    }

    public void addEdge(int from, int to, int cap) {
        graph[from].add(new Edge(to, graph[to].size(), cap));
        graph[to].add(new Edge(from, graph[from].size() - 1, 0)); // aresta reversa
    }

    boolean bfs() {
        level = new int[graph.length];
        Arrays.fill(level, -1);
        Queue<Integer> q = new LinkedList<>();
        q.add(source);
        level[source] = 0;
        while (!q.isEmpty()) {
            int v = q.poll();
            for (Edge e : graph[v]) {
                if (e.capacity > 0 && level[e.to] == -1) {
                    level[e.to] = level[v] + 1;
                    q.add(e.to);
                }
            }
        }
        return level[sink] != -1;
    }

    int dfs(int v, int pushed) {
        if (pushed == 0) return 0;
        if (v == sink) return pushed;
        for (; ptr[v] < graph[v].size(); ptr[v]++) {
            Edge e = graph[v].get(ptr[v]);
            if (level[e.to] == level[v] + 1 && e.capacity > 0) {
                int tr = dfs(e.to, Math.min(pushed, e.capacity));
                if (tr > 0) {
                    e.capacity -= tr;
                    graph[e.to].get(e.rev).capacity += tr;
                    return tr;
                }
            }
        }
        return 0;
    }

    public int getMaxFlow() {
        int flow = 0;
        while (bfs()) {
            ptr = new int[graph.length];
            int pushed;
            while ((pushed = dfs(source, Integer.MAX_VALUE)) != 0) {
                flow += pushed;
            }
        }
        return flow;
    }
}

/**
 * Cada pessoa dá um livro e recebe um, então todos ganham um livro novo
 * se e só se existe um emparelhamento perfeito entre as pessoas
 * (esquerda) e os livros (direita), em que A pode ficar com o livro de B
 * se A gosta dele. Resolvo com fluxo máximo: fonte -> cada pessoa (1),
 * pessoa A -> livro de B para cada declaração (1), livro -> sumidouro
 * (1). Se o fluxo máximo é igual ao número de pessoas: YES, senão NO.
 * (Ninguém gosta do próprio livro: o emparelhamento forma ciclos.)
 * Tempo: O(E * sqrt(V)) por caso com Dinic   Espaço: O(V + E)
 */
public static void main(String[] args) throws IOException{
    int nCases = Integer.parseInt(next());
    for (int z = 0; z < nCases; z++){
        int nPeople = Integer.parseInt(next());
        int nEdges = Integer.parseInt(next());
        // pessoas 0..n-1 · livros n..2n-1 · fonte 2n · sumidouro 2n+1
        int totalNodes = nPeople * 2 + 2;
        int source = totalNodes - 2;
        int sink = totalNodes - 1;

        MaxFlow mf = new MaxFlow(totalNodes, source, sink);
        for (int i = 0; i < nPeople; i++){
            mf.addEdge(source, i, 1);
        }
        for (int i = 0; i < nPeople; i++){
            mf.addEdge(i + nPeople, sink, 1);
        }
        // from = pessoa, to = dono do livro que ela quer
        ArrayList<Node> edges = readEdges(nEdges, false);
        for (Node edge : edges){
            mf.addEdge(edge.from, edge.to + nPeople, 1);
        }
        int flow = mf.getMaxFlow();
        if (flow == nPeople) out.println("YES");
        else out.println("NO");
    }
    out.close();
}
```

---

## 8. Templates extra (para as variações da seção 3)

### LCS e distância de edição (M1)
```java
// dp[a.length()][b.length()] cheio de -1.   Tempo O(n*m)
static int lcs(int i, int j, String a, String b, int[][] dp){
    if (i == a.length() || j == b.length()) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    if (a.charAt(i) == b.charAt(j)){
        return dp[i][j] = 1 + lcs(i + 1, j + 1, a, b, dp);
    }
    int skipA = lcs(i + 1, j, a, b, dp);
    int skipB = lcs(i, j + 1, a, b, dp);
    return dp[i][j] = Math.max(skipA, skipB);
}

// inserir / remover / trocar custam 1
static int edit(int i, int j, String a, String b, int[][] dp){
    if (i == a.length()) return b.length() - j;
    if (j == b.length()) return a.length() - i;
    if (dp[i][j] != -1) return dp[i][j];
    if (a.charAt(i) == b.charAt(j)){
        return dp[i][j] = edit(i + 1, j + 1, a, b, dp);
    }
    int replace = edit(i + 1, j + 1, a, b, dp);
    int delete = edit(i + 1, j, a, b, dp);
    int insert = edit(i, j + 1, a, b, dp);
    return dp[i][j] = 1 + Math.min(replace, Math.min(delete, insert));
}
```

### Exatamente K pares (M1, TREINO 1.1 — o meu m111)
```java
// dp[l][i][j] = melhor soma com os i primeiros da Alice, os j primeiros do Bob
// e EXATAMENTE l pares. Long.MIN_VALUE = impossível.
long[][][] dp = new long[k + 1][n + 1][m + 1];
for (long[][] grid : dp){
    for (long[] row : grid){
        Arrays.fill(row, Long.MIN_VALUE);
    }
}
for (long[] row : dp[0]){
    Arrays.fill(row, 0);                                // 0 pares: sempre possível, vale 0
}
for (int i = 1; i <= n; i++){
    for (int j = 1; j <= m; j++){
        for (int l = 1; l <= k; l++){
            long takeBoth = Long.MIN_VALUE;
            long skipOne = Math.max(dp[l][i - 1][j], dp[l][i][j - 1]);   // mesmos l pares
            if (dp[l - 1][i - 1][j - 1] != Long.MIN_VALUE){              // antes: l - 1 pares
                takeBoth = dp[l - 1][i - 1][j - 1] + alice[i - 1] * bob[j - 1];
            }
            dp[l][i][j] = Math.max(takeBoth, skipOne);
        }
    }
}
out.println(dp[k][n][m]);
// no máximo K: max de dp[l][n][m] para l = 0..k  (pelo menos 1: l = 1..k)
```

### Moedas: mínimo com limitadas / ilimitadas (M4, PC030)
```java
// dp[v] = menor nº de moedas para formar exatamente v (INF = impossível)
static int[] minCoinsBounded(int[] values, int[] counts, int maxV){
    int INF = 1000000000;
    int[] dp = new int[maxV + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int i = 0; i < values.length; i++){
        int quant = counts[i];
        for (int b = 1; quant > 0; b <<= 1){          // binary splitting, como no PC031
            int piece = Math.min(b, quant);
            quant -= piece;
            int pieceValue = piece * values[i];
            for (int v = maxV; v >= pieceValue; v--){
                if (dp[v - pieceValue] + piece < dp[v]) dp[v] = dp[v - pieceValue] + piece;
            }
        }
    }
    return dp;
}

static int[] minCoinsUnbounded(int[] values, int maxV){
    int INF = 1000000000;
    int[] dp = new int[maxV + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int v = 1; v <= maxV; v++){
        for (int coin : values){
            if (coin <= v && dp[v - coin] + 1 < dp[v]) dp[v] = dp[v - coin] + 1;
        }
    }
    return dp;
}
// PC030: valores em unidades de 5c ("0.95" -> tira o ponto -> 95 / 5 = 19)
//   for (t = price; t <= total; t++) if (pay[t] < INF && change[t - price] < INF)
//       best = Math.min(best, pay[t] + change[t - price]);
```

### Ordenação topológica com números (M11)
```java
// Kahn com nós 1..n. Devolve a ordem (a menor lexicográfica) ou null se há ciclo.
// map = buildNeighbors(n, readEdges(m, false), true, false); HashSet ignora aresta repetida
static ArrayList<Integer> topoSort(int nRooms, HashMap<Integer, HashSet<Integer>> map){
    int[] count = new int[nRooms + 1];                  // arestas que chegam
    for (int u = 1; u <= nRooms; u++){
        for (int v : map.get(u)) count[v]++;
    }
    PriorityQueue<Integer> q = new PriorityQueue<>();  // qualquer ordem: ArrayDeque
    for (int u = 1; u <= nRooms; u++){
        if (count[u] == 0) q.add(u);
    }
    ArrayList<Integer> order = new ArrayList<>();
    while (!q.isEmpty()){
        int u = q.poll();
        order.add(u);
        for (int v : map.get(u)){
            count[v]--;
            if (count[v] == 0) q.add(v);
        }
    }
    if (order.size() < nRooms) return null;             // sobrou nó: tem ciclo
    return order;
}
```

### Dijkstra em grafo com pesos (M13)
```java
// graph = buildGraph(n, edges, directed).   Tempo O((V+E) log V).
// não alcançado = Long.MAX_VALUE
static long[] dijkstra(HashMap<Integer, ArrayList<Node>> graph, int start, int nRooms){
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MAX_VALUE);
    distances[start] = 0;
    PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    pq.add(new long[]{0, start});                      // {distância, sala}
    while (!pq.isEmpty()){
        long[] current = pq.poll();
        int node = (int) current[1];
        if (current[0] > distances[node]) continue;
        for (Node edge : graph.get(node)){
            long newDist = current[0] + edge.weight;
            if (newDist < distances[edge.to]){
                distances[edge.to] = newDist;
                pq.add(new long[]{newDist, edge.to});
            }
        }
    }
    return distances;
}
// Contar caminhos mínimos: cnt[start] = 1;
//   menor -> cnt[v] = cnt[u]; igual -> cnt[v] += cnt[u].
```

### Floyd-Warshall (todos os pares, n ≤ ~400)
```java
// d[i][i] = 0, sem aresta = Long.MAX_VALUE / 4; depois, para cada Node edge : edges:
//   d[edge.from][edge.to] = Math.min(d[edge.from][edge.to], edge.weight);
//   (não dirigido: também d[edge.to][edge.from])
static void floyd(long[][] d, int n){
    for (int k = 0; k < n; k++){
        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
            }
        }
    }
}
```

### Kruskal + UnionFind (M16)
```java
static class UnionFind{
    int[] parent;
    int[] rank;
    UnionFind(int n){
        parent = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
    }
    int find(int x){
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }
    boolean union(int x, int y){
        int rootX = find(x);
        int rootY = find(y);
        if (rootX == rootY) return false;
        if (rank[rootX] < rank[rootY]){
            parent[rootX] = rootY;
        }
        else if (rank[rootY] < rank[rootX]){
            parent[rootY] = rootX;
        }
        else {
            parent[rootY] = rootX;
            rank[rootX]++;
        }
        return true;
    }
}

// Tempo O(E log E).   devolve -1 se desconexo
static long kruskal(int nRooms, ArrayList<Node> edges){
    ArrayList<Node> sorted = new ArrayList<>(edges);
    sorted.sort((a, b) -> Integer.compare(a.weight, b.weight));   // árvore máxima: (b, a)
    UnionFind uf = new UnionFind(nRooms + 1);
    long sum = 0;
    int count = 0;
    for (Node edge : sorted){
        if (uf.union(edge.from, edge.to)){
            sum += edge.weight;
            count++;
        }
    }
    if (count == nRooms - 1) return sum;
    return -1;
}
```

### Pontes e articulações (CF 160D, "remover desconecta")
```java
static int[] tin;
static int[] low;
static int timer;
static HashMap<Integer, ArrayList<int[]>> adj;          // buildWithIds: adj.get(u) = {v, id}
static boolean[] isBridge;                              // por id de aresta
static boolean[] isArt;                                 // por sala

static void dfsBridge(int u, int parentEdge){
    tin[u] = ++timer;
    low[u] = tin[u];
    int children = 0;
    for (int[] e : adj.get(u)){
        int v = e[0];
        if (e[1] == parentEdge) continue;               // id, não sala: arestas paralelas ok
        if (tin[v] != 0){
            low[u] = Math.min(low[u], tin[v]);
        }
        else {
            dfsBridge(v, e[1]);
            low[u] = Math.min(low[u], low[v]);
            children++;
            if (low[v] > tin[u]) isBridge[e[1]] = true;
            if (low[v] >= tin[u] && parentEdge != -1) isArt[u] = true;
        }
    }
    if (parentEdge == -1 && children > 1) isArt[u] = true;
}
// montar: adj = buildWithIds(n, edges); tin/low = new int[n + 1];
//         isBridge = new boolean[edges.size()]; isArt = new boolean[n + 1];
// rodar: para r = 1..n: if (tin[r] == 0) dfsBridge(r, -1);
```

---

## 9. Bugs clássicos + complexidades
- **Overflow:** somas, produtos, contagens → `long`. Nunca `Long.MIN_VALUE + x` sem testar "alcançado".
- **`map.get(sala)` nulo:** preencha o `map` para **todas** as salas antes (bug do ex46).
- **0..N-1 ou 1..N?** (PC045 0..N-1; PC043/PC046 1..N; PC047 0..N-1).
- **Vários casos:** `dp`, `visited`, grafo criados **dentro** do laço de casos.
- Sentinela `-1` do `dp` não pode ser uma resposta válida (se puder: use `Long.MIN_VALUE`).
- BFS: marque `visited` ao **enfileirar**. Fronteira do grid **antes** de indexar.
- Bellman-Ford: `nRooms - 1` rodadas (não `nEdges`). Dijkstra não aceita peso negativo.
- `visited[sala]` com estado extra está **errado**: (sala, k) é outro estado (PC045).
- Recursão funda → Thread com stack grande (PC043). `out.close()` no fim. Formato exato da saída.
- Variável chamada `next` (PC035, PC044) compila, mas esconde o método `next()` dentro do bloco: prefira `neighbor`.

| Algoritmo | Tempo | Cabe se |
|---|---|---|
| Mochila | O(n·W) | n·W ≤ ~1e8 |
| LIS | O(n log n) | n ≤ 1e6 |
| LCS / edit / tomar-pular | O(n·m) | ≤ ~5000² |
| Intervalo | O(n³) | n ≤ ~400 |
| BFS / DFS / Kahn / SCC / pontes | O(V+E) | ~1e6 |
| Dijkstra (com estado K) | O((V+E)·K·log) | V·K ~ 1e6 |
| Bellman-Ford | O(V·E) | ≤ ~1e7–1e8 |
| Floyd | O(V³) | V ≤ ~400 |
| Kruskal | O(E log E) | ~1e6 |
| Dinic (bipartido) | O(E·√V) | E ~ 1e5 |
