# CHEATSHEET — Contest #2 (DP I/II + Grafos I/II) — Java no MEU estilo

**Sumário (procure o número):**
`0` Estratégia · `1` Esqueleto + IO · `2` Pista → técnica · `3` **Construção de grafos** ·
`4` DP I · `5` DP II · `6` Grafos I · `7` Grafos II · `8` Complexidades · `9` Bugs ·
`10` Vídeos · `11` **Questões prováveis → para onde ir**

**Convenções (do ex45, ex46, ex21–ex41 e DAA):**
`Node(from, to, weight)` · `ArrayList<Node> edges` (lista de arestas) ·
`HashMap<Integer, HashSet<Integer>> map` (vizinhos) · `long[] distances` ·
DP **top-down** (`aux/rec/solve` + `dp` cheio de `-1`) · só `BufferedReader` + `next()` ·
`out.close()` no fim · **uma instrução por linha**, comentários curtos em inglês.
`exNN` = onde já resolvi algo igual (olhe lá primeiro). **Treino:** `TREINO.md` (problemas novos).
Cada algoritmo tem: **Para quê / Ideia / Armadilha** e depois o código.

---

## 0. Estratégia (3h30 · 5 problemas · 100 pts cada · pontuação PARCIAL)
1. **15 min:** leia os 5 enunciados e as subtarefas. Ordene do mais fácil ao mais difícil.
2. Em cada problema faça **primeiro a subtarefa pequena** (força bruta / limites baixos).
3. Depois a solução completa. **Máximo ~40 min** travado num problema só.
4. Teste: exemplo → n=1 → caso máximo (TLE? overflow de `int`?).
5. 0–100 pts valem 0,30%/pt; 300–400 valem 0,20%/pt: pontos cedo são os mais baratos.
6. Se travar: volte ao `11` (questões prováveis) e ao `2` (pista → técnica).

---

## 1. Esqueleto + IO (só BufferedReader — como no ex45/ex46)
```text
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

    /**
     * Idea: ...
     * Time: O(...)   Space: O(...)
     */
    public static void main(String[] args) throws IOException{
        int n = Integer.parseInt(next());
        int m = Integer.parseInt(next());
        // ...
        out.println(answer);
        out.close();                      // without this the output is lost!
    }
}
// Whole line (grid, string with spaces): String line = in.readLine();
// Until EOF: while ((line = in.readLine()) != null)
// Several cases: int cases = Integer.parseInt(next()); for (z < cases) { ... }
// Deep recursion (>~1e4): new Thread(null, () -> {...}, "s", 1 << 28).start()
```
```java
static final long MOD = 1_000_000_007L;

static long pw(long b, long e, long m) {
    long r = 1;
    b %= m;
    while (e > 0) {
        if ((e & 1) == 1) r = r * b % m;
        b = b * b % m;
        e >>= 1;
    }
    return r;
}

static long gcd(long a, long b) {
    if (b == 0) return a;
    return gcd(b, a % b);
}

// 4 directions (instead of the big switch of ex34)
static int[] dx = {1, -1, 0, 0};
static int[] dy = {0, 0, 1, -1};
```
**Constantes:** `Long.MIN_VALUE`/`MAX_VALUE` = "não alcançado"
(NUNCA some nelas sem testar antes). Distâncias/somas → `long`.

---

## 2. Pista no enunciado → técnica
| Pista | Técnica | Seção | Já fiz |
|---|---|---|---|
| capacidade, "pacotes", k cópias | Knapsack | 4 | ex31 |
| subsequência crescente / "V" | LIS dos dois lados | 4 | ex28 |
| juntar adjacentes, ordem das operações | DP intervalo | 4 | ex27 |
| duas strings, palíndromo, transformar | LCS / edit | 4 | ex29 |
| tomar/pular em 2 sequências | `dp[i][j]` | 4 | ex26 |
| troco / moedas limitadas ou ilimitadas | min moedas + binary splitting | 4 | ex31 (PC030) |
| "quantas maneiras", turnos | DP contagem | 5 | ex33 |
| escolher k itens com espaçamento | `rec(b, c)` skip/take | 5 | ex34 |
| jogo, "winning/losing position" | memo `HashMap<String,Boolean>` | 5 | ex35 |
| n ≤ 20, subconjuntos | bitmask | 5 | — |
| grafo sem ciclo, caminho longo | DP em DAG | 5 | — |
| passos mínimos em grid / várias fontes | BFS (multi-source) | 6 | ex40 |
| puzzle / estado como nó | BFS em estados | 6 | ex41 |
| dependências, "ordem lexicográfica" | Kahn (topológica) | 6 | ex39 |
| "se alcançam mutuamente" | SCC (Kosaraju) → DAG | 6 | — |
| remover nó/aresta desconecta | articulações / pontes | 6 | — |
| passar por toda aresta 1x | Euler | 6 | — |
| menor caminho, pesos ≥ 0 | Dijkstra | 7 | — |
| caminho com gargalo / orçamento K | Dijkstra com estado extra | 7 | ex45 |
| pesos negativos / "score infinito" | Bellman-Ford | 7 | ex46 |
| todos os pares, n ≤ 400 | Floyd | 7 | — |
| conectar tudo com custo mínimo | Kruskal / Prim | 7 | — |
| emparelhar, caminhos disjuntos, capacidades | Max flow | 7 | DAA exC6 |

---

## 3. CONSTRUÇÃO DE GRAFOS (como eu faço — ex45 / ex46 / DAA)
> **Regra:** leio as arestas numa `ArrayList<Node> edges` e dali construo o que o
> algoritmo pedir. **Confira se as salas são 0..N-1 ou 1..N** (ex45: 0..N-1; ex46: 1..N).
> **Sempre preencher o `map`/`graph` para todas as salas** antes (senão
> `map.get(sala_sem_saída)` dá `NullPointerException` — foi o bug do ex46).
> Não-dirigido = adicionar também a volta. Invertido = trocar `from` e `to`.

```java
// ONE class for everything: edge of the list, element of the adjacency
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

// (1) list of EDGES: the base of everything (Bellman-Ford, Kruskal)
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

// (2) NEIGHBORS without weight (BFS/DFS/Kahn/SCC). The HashSet drops repeated edges
static HashMap<Integer, HashSet<Integer>> buildNeighbors(int nRooms,
        ArrayList<Node> edges, boolean directed, boolean reversed){
    HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        map.put(i, new HashSet<>());                 // ALL the rooms (0..n-1: i = 0)
    }
    for (Node edge : edges){
        int a = edge.from;
        int b = edge.to;
        if (reversed){
            a = edge.to;
            b = edge.from;
        }
        map.get(a).add(b);
        if (!directed) map.get(b).add(a);
    }
    return map;
}

// (3) NEIGHBORS with weight (Dijkstra / Prim / critical path): the ex45 draft
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms,
        ArrayList<Node> edges, boolean directed){
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        graph.put(i, new ArrayList<>());
    }
    for (Node edge : edges){
        graph.get(edge.from).add(edge);
        if (!directed){
            graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
        }
    }
    return graph;
}

// (4) list that ALLOWS repeated edges and has index (Euler, multi-edges)
static HashMap<Integer, ArrayList<Integer>> buildLists(int nRooms,
        ArrayList<Node> edges, boolean directed){
    HashMap<Integer, ArrayList<Integer>> lists = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        lists.put(i, new ArrayList<>());
    }
    for (Node edge : edges){
        lists.get(edge.from).add(edge.to);
        if (!directed) lists.get(edge.to).add(edge.from);
    }
    return lists;
}
// Typical use in main:
//   ArrayList<Node> edges = readEdges(nEdges, true);
//   HashMap<Integer, HashSet<Integer>> map = buildNeighbors(n, edges, true, false);
//   HashMap<Integer, ArrayList<Node>> graph = buildGraph(n, edges, true);
// 0-based statement: fill i = 0..n-1 (as ex45) or add 1 when reading.
```
**"Grafos escondidos" (nada de lista de adjacência):**
| Caso | Como | Exemplo |
|---|---|---|
| Grid | vizinhos por `dx/dy`; fronteira `ni>=0 && ni<r ...` | ex34, ex40 |
| Estado = nó | `HashMap<String,String> visited`; vizinhos = operações | ex41 |
| Letras = nós | `HashMap<Character,HashSet<Character>>` ou `c-'A'` | ex39 |
| Capacidade/estado no nó | divida `u` em `u` (in) e `u+n` (out) | fluxo |
| Estado extra (k usados) | nó = (sala, usadas): `best[sala][usadas]` | ex45 |
| Fluxo | classe `FEdge(to, rev, cap)` (seção 7) | DAA exC6 |

---

## 4. DP I (clássica) — meu jeito: top-down, `dp` cheio de `-1`
> **Receita (5 passos):** (1) estado em palavras → (2) transição (tomar/pular ou quebrar
> em k) → (3) caso base → (4) ordem/recursão → (5) onde está a resposta (`aux(0, n-1)`).
> **Antes de rodar:** resposta cabe em `long`? A sentinela do `dp` não pode ser resposta válida.

### Knapsack 0/1 com k cópias — ex31 (Book Shop II)
> **Para quê:** escolher itens com custo e valor dentro de um orçamento W.
> **Ideia:** `dp[w]` = melhor valor com orçamento w; percorra `w` **decrescente** (cada
> item 1 vez). k cópias: parta k em 1,2,4,…,resto (binary splitting) e trate cada pedaço
> como item. **Armadilha:** itens ilimitados → `w` crescente.
```java
// Time O(sum(log quant_i) * W)   Space O(W)
static int knapBundles(int W, int[] prices, int[] sizes, int[] quants){
    int[] dp = new int[W + 1];
    for (int i = 0; i < prices.length; i++){
        int quant = quants[i];
        for (int b = 1; quant > 0; b <<= 1){
            int curr = Math.min(b, quant);
            int bundlePrice = curr * prices[i];
            int bundleSize = curr * sizes[i];
            quant -= curr;
            for (int w = W; w >= bundlePrice; w--){
                dp[w] = Math.max(dp[w], dp[w - bundlePrice] + bundleSize);
            }
        }
    }
    return dp[W];
}
// Count ways to sum (coins): dp[0]=1; for coin: for w increasing: dp[w] += dp[w-coin]
```

### LIS O(n log n) — ex28 (Wavio Sequence)
> **Para quê:** maior subsequência crescente; "V" (sobe e desce).
> **Ideia:** `tail[len-1]` = menor final possível de uma subseq. de tamanho `len`; busca
> binária onde o novo número entra. Wavio: LIS da esquerda e da direita; resposta
> `max 2*min(L,R)-1`. **Armadilha:** estrita vs não-estrita muda `<` / `<=`.
```java
// arr[i] = longest increasing subsequence ENDING at i (reverse = from the right)
// Time O(n log n)   Space O(n)
static int[] maxSeqAsc(int[] nums, boolean reverse){
    int m = nums.length;
    int[] arr = new int[m];
    ArrayList<Integer> tail = new ArrayList<>();
    for (int j = 0; j < m; j++){
        int index = j;
        if (reverse) index = m - 1 - j;
        int curr = nums[index];
        int left = 0;
        int right = tail.size() - 1;
        while (left <= right){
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
```

### LCS e Edit distance — ex29 (String to Palindrome)
> **Para quê:** alinhar/transformar duas strings; palíndromo.
> **Ideia:** `dp[i][j]` sobre os sufixos; caracteres iguais → avança os dois; senão
> tenta pular/trocar. **Atalho:** só **inserções** para palíndromo = `n - lcs(s, reverse(s))`;
> com replace/insert/delete (ex29) olhe as pontas `i, j`.
```java
// call with dp[a.length()+1][b.length()+1] filled with -1.   Time O(nm)  Space O(nm)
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

// insert / remove / replace = 1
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
**ex29 (palíndromo com add / remove / replace) — olhar as pontas `i` e `j`:**
```java
// dp[n][n] filled with -1.   Time O(n^2)   Space O(n^2)
static int nMoves(int i, int j, int[][] dp, String s){
    if (i >= j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    if (s.charAt(i) == s.charAt(j)){
        return dp[i][j] = nMoves(i + 1, j - 1, dp, s);
    }
    int replace = nMoves(i + 1, j - 1, dp, s);
    int insert = nMoves(i + 1, j, dp, s);
    int delete = nMoves(i, j - 1, dp, s);
    return dp[i][j] = 1 + Math.min(replace, Math.min(insert, delete));
}
// Only insertions: n - lcs(0, 0, s, reverse(s)).   Only edit between two strings: edit().
```

### DP em intervalo — ex27 (Mixtures)
> **Para quê:** o último passo junta `[i..k]` com `[k+1..j]` (parentizar, misturar, cortar).
> **Ideia:** `aux(i,j)` = melhor custo do intervalo; tente todos os cortes `k`; `prefix[]`
> dá a "cor" de cada lado em O(1). **Armadilha:** base `i==j`; `% 100` na cor, não no total.
```java
// Time O(n^3)   Space O(n^2)
static long aux(int i, int j, int[] prefix, long[][] dp){
    if (i == j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    long best = Long.MAX_VALUE;
    for (int k = i; k < j; k++){
        long left = (prefix[k + 1] - prefix[i]) % 100;
        long right = (prefix[j + 1] - prefix[k + 1]) % 100;
        long total = aux(i, k, prefix, dp) + aux(k + 1, j, prefix, dp)
                + left * right;
        if (total < best) best = total;
    }
    return dp[i][j] = best;
}
```

### Tomar / pular em duas sequências — ex26 (Perfect Harmony)
> **Ideia:** `dp[i][j]` = melhor usando os `i` primeiros de A e os `j` primeiros de B.
> Opções: casar `(i-1,j-1)` somando o produto, pular um de A, pular um de B.
> **Armadilha:** inicialize com um "−infinito" e use `long` (produto de dois `int` estoura).
> O ex26 obriga **pelo menos um par**. Com "exatamente K pares": acrescente uma dimensão `c`.
```java
// Time O(n*m)   Space O(n*m).   maximum dot product of two subsequences
static long maxDot(long[] a, long[] b){
    int n = a.length;
    int m = b.length;
    long[][] dp = new long[n + 1][m + 1];
    for (int i = 0; i <= n; i++){
        Arrays.fill(dp[i], Integer.MIN_VALUE);
    }
    for (int i = 1; i <= n; i++){
        for (int j = 1; j <= m; j++){
            long currentProduct = a[i - 1] * b[j - 1];
            long takeBoth = Math.max(currentProduct, dp[i - 1][j - 1] + currentProduct);
            long skipOne = Math.max(dp[i - 1][j], dp[i][j - 1]);
            dp[i][j] = Math.max(takeBoth, skipOne);
        }
    }
    return dp[n][m];
}
```

### Kadane (subarray de soma máxima) — ex21
```java
static long kadane(int[] a){
    long best = a[0];
    long current = 0;
    for (int x : a){
        current = Math.max(x, current + x);
        best = Math.max(best, current);
    }
    return best;
}
```
> **Armadilha:** todos negativos → `best` começa em `a[0]`, não em 0.

### Moedas: mínimo de moedas, limitadas ou ilimitadas — PC030 (Making Change) e ex31
> **Para quê:** "menor nº de moedas para pagar X". **Ideia:** `dp[v]` = menor nº de moedas
> para formar exatamente `v`. **Ilimitadas:** `v` crescente, tenta cada moeda.
> **Limitadas (`counts`):** é um knapsack 0/1 com **binary splitting** (o mesmo do ex31);
> um pedaço de `piece` moedas vale `piece * value` e custa `piece` moedas.
> **Troco (PC030):** pague uma nota `t >= preço` com as **suas** moedas (limitadas) e
> receba `t - preço` em moedas **ilimitadas** do lojista; o total é
> `pay[t] + change[t - preço]`, e a resposta é o **menor** sobre todo `t`.
> **Armadilhas:** trabalhe em **unidades de 5c** (ou centavos inteiros): leia `"0.95"` como
> texto, tire o ponto e converta para `int`; o troco só vale se `change[...]` for alcançável;
> a entrada termina com seis zeros.
```java
// Time O(sum(log count_i) * maxV)   Space O(maxV).   INF = impossible
static int[] minCoinsBounded(int[] values, int[] counts, int maxV){
    int INF = 1000000000;
    int[] dp = new int[maxV + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int i = 0; i < values.length; i++){
        int quant = counts[i];
        for (int b = 1; quant > 0; b <<= 1){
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

// Time O(maxV * coins)   Space O(maxV)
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
// PC030: pay = minCoinsBounded(myValues, myCounts, total); change = minCoinsUnbounded(shop, total);
//   for (t = price; t <= total; t++) if (pay[t] < INF && change[t - price] < INF)
//       best = Math.min(best, pay[t] + change[t - price]);
// Count ways to pay (combinations): dp[0]=1; for coin: for v = coin..X: dp[v] += dp[v-coin] (mod).
```

---

## 5. DP II (contagem, partições, jogos, DAG, bitmask, busca)

### Contagem com estado "turno" — ex33 (Football Teams)
> **Para quê:** "quantas sequências" com regras alternadas. **Ideia:** estado = (quanto
> cada lado já usou, de quem é a vez); some sobre as jogadas válidas; base = todos
> completos → 1. **Armadilha:** limites das jogadas e `% MOD` se pedirem módulo.
```java
static long solve(int alice, int bob, int turn, int maxSeq, int half, long[][][] dp){
    if (alice == half && bob == half) return 1;
    if (dp[alice][bob][turn] != -1) return dp[alice][bob][turn];
    long acc = 0;
    if (turn == 0){
        int limit = Math.min(maxSeq, half - alice);
        for (int i = 1; i <= limit; i++){
            acc += solve(alice + i, bob, 1, maxSeq, half, dp);
        }
    }
    else {
        int limit = Math.min(maxSeq, alice - bob);
        for (int i = 1; i <= limit; i++){
            acc += solve(alice, bob + i, 0, maxSeq, half, dp);
        }
    }
    return dp[alice][bob][turn] = acc;
}
// Fill the 3D dp: for (i) for (long[] row : dp[i]) Arrays.fill(row, -1);   (ex33)
```

### Skip / take com k restantes — ex34 (Bridge Building)
> **Para quê:** escolher `b` itens com espaçamento mínimo `gap`, minimizando custo.
> **Ideia:** em cada coluna, **pular** ou **pegar** (e saltar `gap`). Os custos por coluna
> vêm de uma BFS no grid. **Armadilha:** "infinito" grande mas que não estoura.
```java
static int rec(int b, int c, int[][] dp, int[] cost, int gap, int cols){
    if (b == 0) return 0;
    if (c >= cols) return 10000000;
    if (dp[b][c] != -1) return dp[b][c];
    int skip = rec(b, c + 1, dp, cost, gap, cols);
    int take = cost[c] + rec(b - 1, c + gap, dp, cost, gap, cols);
    return dp[b][c] = Math.min(skip, take);
}
```

### Jogos — ex35 (Chomp)
> **Ideia:** estado é **ganhador** se existe jogada para um estado **perdedor**. Chomp:
> estado = nº de biscoitos por linha; jogada em (linha `i`, coluna `left`) →
> `next[j] = min(left, next[j])` para `j ≥ i`. Ponha o estado final **perdedor** no memo
> antes. **Armadilha:** confira quem perde ao não poder jogar.
```java
static boolean isWinning(int[] state, HashMap<String, Boolean> memo){
    String key = Arrays.toString(state);
    if (memo.containsKey(key)) return memo.get(key);
    boolean win = false;
    // for (each move -> int[] next = state.clone(); ...)
    //     if (!isWinning(next, memo)){
    //         win = true;
    //         break;
    //     }
    memo.put(key, win);
    return win;
}
// Sum of independent games: Sprague-Grundy (xor of the mex).
```

### Bitmask: TSP / atribuição (n ≤ 20)
> **Ideia:** `dp[mask][i]` = melhor custo tendo visitado `mask`, estando em `i`.
> **Armadilha:** `1 << n` estados × `n`: cabe em memória? Atribuição: `i = Integer.bitCount(mask)`.
```java
// Time O(2^n n^2)   Space O(2^n n).   call tsp(1, 0, n, w, dp) with dp[1<<n][n] = -1
static long tsp(int mask, int cur, int n, long[][] w, long[][] dp){
    if (mask == (1 << n) - 1) return w[cur][0];
    if (dp[mask][cur] != -1) return dp[mask][cur];
    long best = Long.MAX_VALUE / 4;
    for (int next = 0; next < n; next++){
        if ((mask >> next & 1) == 0){
            long total = w[cur][next] + tsp(mask | 1 << next, next, n, w, dp);
            if (total < best) best = total;
        }
    }
    return dp[mask][cur] = best;
}
// Submasks of m: for (int s = m; s > 0; s = (s - 1) & m)
```

### DP em DAG / busca com memo
> **Ideia:** em grafo sem ciclos, `longest(u)` = melhor entre os sucessores + 1 (ou soma de
> caminhos `% MOD`). Grid: `dp[i][j]` vem de cima/esquerda. **Armadilha:** com ciclos o
> memo não termina → condense em SCC antes (seção 6).
```java
// memoD filled with -1
static int longest(int u, HashMap<Integer, HashSet<Integer>> map, int[] memoD){
    if (memoD[u] != -1) return memoD[u];
    int best = 0;
    for (int v : map.get(u)){
        best = Math.max(best, 1 + longest(v, map, memoD));
    }
    return memoD[u] = best;
}
// Partitions (ways to sum n with parts 1..n, order does not matter):
//   dp[0] = 1; for (p = 1..n) for (s = p..n) dp[s] = (dp[s] + dp[s-p]) % MOD;
// Counting: define a CANONICAL order (e.g. increasing parts) to not count twice.
// Bridge Building ~ non-crossing bridges = LIS/LCS on pairs (sort one side, LIS the other).
```

### Caminho crítico em DAG (meu LINKS.md: ES/EF para frente, LS/LF para trás)
> **Ideia:** `es[v] = max(es[u] + w)` em ordem topológica; `lf[u] = min(lf[v] - w)` em
> ordem reversa; folga = `lf - es`; folga 0 → caminho crítico. Duração nas **arestas**.
```java
// graph = buildGraph(n, edges, true), rooms 1..n
static int[][] criticalPath(int n, HashMap<Integer, ArrayList<Node>> graph){
    int[] indeg = new int[n + 1];
    int[] es = new int[n + 1];
    int[] order = new int[n];
    int k = 0;
    for (int u = 1; u <= n; u++){
        for (Node edge : graph.get(u)) indeg[edge.to]++;
    }
    Queue<Integer> queue = new LinkedList<>();
    for (int i = 1; i <= n; i++){
        if (indeg[i] == 0) queue.add(i);
    }
    while (!queue.isEmpty()){
        int u = queue.poll();
        order[k++] = u;
        for (Node edge : graph.get(u)){
            es[edge.to] = Math.max(es[edge.to], es[u] + edge.weight);
            if (--indeg[edge.to] == 0) queue.add(edge.to);
        }
    }
    int end = 0;
    for (int i = 1; i <= n; i++) end = Math.max(end, es[i]);
    int[] lf = new int[n + 1];
    Arrays.fill(lf, end);
    for (int i = k - 1; i >= 0; i--){
        int u = order[i];
        for (Node edge : graph.get(u)){
            lf[u] = Math.min(lf[u], lf[edge.to] - edge.weight);
        }
    }
    return new int[][]{es, lf};
}
```

---

## 6. Grafos I (travessias, ordem, componentes)

### BFS em grid, várias fontes — ex40 (Ash Cloud) / ex34
> **Para quê:** menor nº de passos em grid sem pesos. **Ideia:** todas as fontes entram na
> fila com distância 0; **marque `visited` ao enfileirar**, não ao tirar.
> **Armadilha:** fronteira antes de indexar; `0-1 BFS`: peso 0 → `addFirst`, peso 1 → `addLast`.
```java
// Time O(R*C)   Space O(R*C).   q already has the sources (int[]{i, j})
static int[][] bfsGrid(char[][] g, ArrayDeque<int[]> q){
    int r = g.length;
    int c = g[0].length;
    int[][] distances = new int[r][c];
    for (int[] row : distances) Arrays.fill(row, -1);
    for (int[] source : q) distances[source[0]][source[1]] = 0;
    while (!q.isEmpty()){
        int[] current = q.poll();
        for (int k = 0; k < 4; k++){
            int ni = current[0] + dx[k];
            int nj = current[1] + dy[k];
            if (ni < 0 || ni >= r || nj < 0 || nj >= c) continue;
            if (distances[ni][nj] != -1 || g[ni][nj] == '#') continue;
            distances[ni][nj] = distances[current[0]][current[1]] + 1;
            q.add(new int[]{ni, nj});
        }
    }
    return distances;
}
```

### BFS com limite de profundidade — DAA preC2
```java
static int bfsDepth(HashMap<Integer, HashSet<Integer>> map, int nRooms,
        int origin, int maxDistance){
    int count = 0;
    boolean[] visited = new boolean[nRooms + 1];
    Queue<Integer> queue = new LinkedList<>();
    Queue<Integer> depth = new LinkedList<>();            // two parallel queues (preC2)
    queue.add(origin);
    depth.add(0);
    visited[origin] = true;
    while (!queue.isEmpty()){
        int node = queue.poll();
        int dep = depth.poll();
        if (dep == maxDistance) continue;
        for (int neighbor : map.get(node)){
            if (!visited[neighbor]){
                visited[neighbor] = true;
                queue.add(neighbor);
                depth.add(dep + 1);
                count++;
            }
        }
    }
    return count;
}
```

### BFS em estados — ex41 (Magic Squares)
> **Ideia:** o estado (string) é o nó, as operações são as arestas. `HashMap<String,String>
> visited` guarda o caminho até cada estado. BFS na ordem das operações A, B, C dá o
> caminho **lexicograficamente menor** entre os mais curtos.
```text
visited.put(initial, "");
q.add(initial);
while (!q.isEmpty()){
    String s = q.poll();
    if (s.equals(target)) break;
    String path = visited.get(s);
    // for each operation -> next:
    if (!visited.containsKey(next)){
        visited.put(next, path + "A");
        q.add(next);
    }
}
```

### Ordenação topológica (Kahn) — ex39 (Rare Order)
> **Para quê:** ordem que respeita dependências; detecta ciclo. **Ideia:** repita: tire um
> nó de grau de entrada 0 e diminua o grau dos vizinhos. Com `PriorityQueue` sai a ordem
> **lexicograficamente menor**. **Armadilha:** em Rare Order, compare palavras
> consecutivas e crie aresta no **primeiro** caractere diferente; `HashSet` evita a mesma
> aresta 2×.
```java
// Time O(V+E)   Space O(V+E).   returns null if there is a cycle
static int[] topoSort(int n, HashMap<Integer, HashSet<Integer>> map){
    int[] indeg = new int[n + 1];
    for (int u = 1; u <= n; u++){
        for (int v : map.get(u)) indeg[v]++;
    }
    PriorityQueue<Integer> pq = new PriorityQueue<>();    // ArrayDeque if any order is ok
    for (int i = 1; i <= n; i++){
        if (indeg[i] == 0) pq.add(i);
    }
    int[] order = new int[n];
    int k = 0;
    while (!pq.isEmpty()){
        int u = pq.poll();
        order[k++] = u;
        for (int v : map.get(u)){
            if (--indeg[v] == 0) pq.add(v);
        }
    }
    if (k == n) return order;
    return null;
}
```

### SCC — Kosaraju (o do meu caderno) → condensação em DAG
> **Para quê:** componentes onde todos alcançam todos. **Ideia (3 passos do caderno):**
> (1) DFS empilhando o nó ao **terminar**; (2) inverta as arestas; (3) desempilhe e faça
> DFS no invertido — cada árvore é um SCC. **Detalhe:** os ids saem em ordem topológica
> (comp 1 = fonte; aresta entre comps vai de id menor para maior). **Armadilha:** DFS
> recursiva funda → Thread com stack grande.
```java
// Time O(V+E)   Space O(V+E).   comp[u] = id (1..nc);  returns nc
static void dfs1(int u, HashMap<Integer, HashSet<Integer>> map,
        boolean[] visited, ArrayDeque<Integer> stack){
    visited[u] = true;
    for (int v : map.get(u)){
        if (!visited[v]) dfs1(v, map, visited, stack);
    }
    stack.push(u);
}

static void dfs2(int u, HashMap<Integer, HashSet<Integer>> reversed,
        int[] comp, int c){
    comp[u] = c;
    for (int v : reversed.get(u)){
        if (comp[v] == 0) dfs2(v, reversed, comp, c);
    }
}

static int kosaraju(int n, HashMap<Integer, HashSet<Integer>> map, int[] comp){
    HashMap<Integer, HashSet<Integer>> reversed = new HashMap<>();
    for (int i = 1; i <= n; i++){
        reversed.put(i, new HashSet<>());
    }
    for (int u = 1; u <= n; u++){
        for (int v : map.get(u)) reversed.get(v).add(u);     // reversed edges
    }
    boolean[] visited = new boolean[n + 1];
    ArrayDeque<Integer> stack = new ArrayDeque<>();
    for (int u = 1; u <= n; u++){
        if (!visited[u]) dfs1(u, map, visited, stack);
    }
    int nc = 0;
    while (!stack.isEmpty()){
        int u = stack.pop();
        if (comp[u] == 0) dfs2(u, reversed, comp, ++nc);
    }
    return nc;
}
// Notebook example: 1->2->3->(4,5), 5->2, 4->4  =>  SCCs [1], [2,3,5], [4].
```
**Padrão "Coin Collector": maior soma de valores num caminho dirigido** → condense e
faça DP no DAG:
```java
static long maxPathSum(int n, long[] val, HashMap<Integer, HashSet<Integer>> map){
    int[] comp = new int[n + 1];
    int nc = kosaraju(n, map, comp);
    long[] w = new long[nc + 1];
    for (int u = 1; u <= n; u++) w[comp[u]] += val[u];       // sum per SCC
    HashMap<Integer, HashSet<Integer>> succ = new HashMap<>();
    for (int c = 1; c <= nc; c++){
        succ.put(c, new HashSet<>());
    }
    for (int u = 1; u <= n; u++){
        for (int v : map.get(u)){
            if (comp[u] != comp[v]) succ.get(comp[u]).add(comp[v]);
        }
    }
    long[] best = new long[nc + 1];
    long answer = 0;
    for (int c = nc; c >= 1; c--){                           // bigger id = closer to the end
        long m = 0;
        for (int d : succ.get(c)) m = Math.max(m, best[d]);
        best[c] = w[c] + m;
        answer = Math.max(answer, best[c]);
    }
    return answer;
}
```

### SCC — Tarjan (alternativa, uma DFS só)
> **Ideia:** `low[u]` = menor índice alcançável; se `low[u]==idx[u]`, `u` é a raiz de um
> SCC: desempilhe até ele. Ids saem em ordem topológica **reversa** (comp 0 = sumidouro).
```java
static HashMap<Integer, HashSet<Integer>> tMap;
static int[] tIdx;
static int[] tLow;
static int[] tComp;
static boolean[] tOn;
static int tTimer;
static int tCount;
static ArrayDeque<Integer> tStack = new ArrayDeque<>();

static void tarjan(int u){
    tIdx[u] = ++tTimer;
    tLow[u] = tIdx[u];
    tStack.push(u);
    tOn[u] = true;
    for (int v : tMap.get(u)){
        if (tIdx[v] == 0){
            tarjan(v);
            tLow[u] = Math.min(tLow[u], tLow[v]);
        }
        else if (tOn[v]){
            tLow[u] = Math.min(tLow[u], tIdx[v]);
        }
    }
    if (tLow[u] == tIdx[u]){
        int v;
        do {
            v = tStack.pop();
            tOn[v] = false;
            tComp[v] = tCount;
        } while (v != u);
        tCount++;
    }
}
// init: tMap = map; tIdx = new int[n+1]; tLow = ...; tComp = ...; tOn = new boolean[n+1];
//       for u = 1..n: if (tIdx[u] == 0) tarjan(u);
```

### Pontes e articulações
> **Para quê:** aresta/nó cuja remoção desconecta. **Ideia:** `low[v]` = menor `tin`
> alcançável por `v` e sua subárvore; aresta `u-v` é **ponte** se `low[v] > tin[u]`; `u` é
> **articulação** se `low[v] >= tin[u]` (e não é raiz) ou se a raiz tem >1 filho DFS.
> **Armadilha:** multi-arestas → guarde o **id** da aresta e não volte pelo mesmo id.
```java
static int[] bTin;
static int[] bLow;
static int bTimer;
static HashMap<Integer, ArrayList<int[]>> bAdj;      // bAdj.get(u) = {v, edgeId}
static boolean[] bIsBridge;                          // bIsBridge[edgeId]
static boolean[] bIsArt;                             // bIsArt[room]

static HashMap<Integer, ArrayList<int[]>> buildWithIds(int n, ArrayList<Node> edges){
    HashMap<Integer, ArrayList<int[]>> adj = new HashMap<>();
    for (int i = 1; i <= n; i++){
        adj.put(i, new ArrayList<>());
    }
    for (int id = 0; id < edges.size(); id++){
        Node edge = edges.get(id);
        adj.get(edge.from).add(new int[]{edge.to, id});
        adj.get(edge.to).add(new int[]{edge.from, id});
    }
    return adj;
}

static void dfsBridge(int u, int parentEdge){
    bTin[u] = ++bTimer;
    bLow[u] = bTin[u];
    int children = 0;
    for (int[] e : bAdj.get(u)){
        int v = e[0];
        if (e[1] == parentEdge) continue;
        if (bTin[v] != 0){
            bLow[u] = Math.min(bLow[u], bTin[v]);
        }
        else {
            dfsBridge(v, e[1]);
            bLow[u] = Math.min(bLow[u], bLow[v]);
            children++;
            if (bLow[v] > bTin[u]) bIsBridge[e[1]] = true;
            if (bLow[v] >= bTin[u] && parentEdge != -1) bIsArt[u] = true;
        }
    }
    if (parentEdge == -1 && children > 1) bIsArt[u] = true;
}
// init: bAdj = buildWithIds(n, edges); bTin/bLow = new int[n+1];
//       bIsBridge = new boolean[m]; bIsArt = new boolean[n+1];
//       for r: if (bTin[r] == 0) dfsBridge(r, -1);
```

### Euler (Hierholzer, dirigido)
> **Existência:** ciclo → `in==out` em todos e conexo; caminho → 1 nó com `out-in=1`
> (início) e 1 com `in-out=1` (fim). Não-dirigido: graus pares (ciclo) ou exatamente 2
> ímpares (caminho) + marcar aresta por id. **Ideia:** siga arestas não usadas empilhando;
> ao ficar preso, tire da pilha para o caminho; no fim inverta.
```java
static ArrayList<Integer> euler(int start, HashMap<Integer, ArrayList<Integer>> a,
        int nRooms){
    int[] pointer = new int[nRooms + 1];
    ArrayList<Integer> path = new ArrayList<>();
    ArrayDeque<Integer> stack = new ArrayDeque<>();
    stack.push(start);
    while (!stack.isEmpty()){
        int u = stack.peek();
        if (pointer[u] < a.get(u).size()){
            stack.push(a.get(u).get(pointer[u]++));
        }
        else {
            path.add(u);
            stack.pop();
        }
    }
    Collections.reverse(path);
    return path;                                     // valid if path.size() == m + 1
}
```
**Dicas Grafos I:** componentes → `for u: if (!visited[u]) dfs(u)`. Ciclo em dirigido:
Kahn (`k < n`) ou cores 0/1/2.

---

## 7. Grafos II (caminhos mínimos, MST, fluxo)

### Dijkstra — pesos ≥ 0 (DAA preD4)
> **Para quê:** menor caminho a partir de uma origem, sem pesos negativos. **Ideia:**
> guloso; a PQ sempre expande a sala de menor distância conhecida; entrada velha
> (`d > distances[node]`) é ignorada. **Armadilha:** negativos quebram; grafo **invertido**
> dá "distância até t". Estado extra (Complicated Traffic): ver mais abaixo.
```java
// Time O((V+E) log V)   Space O(V+E).   not reached = Long.MAX_VALUE
static long[] dijkstra(HashMap<Integer, ArrayList<Node>> graph, int start, int nRooms){
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MAX_VALUE);
    distances[start] = 0;
    PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    pq.add(new long[]{0, start});                        // {distance, room}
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
// Count shortest paths: cnt[s]=1; equal -> cnt[v]+=cnt[u] (mod); smaller -> cnt[v]=cnt[u].
// President and Roads (CF 567E): d1 from s, d2 from t in the reversed graph, D=d1[t].
//   Edge (u,v,w) is in EVERY shortest path if d1[u]+w+d2[v]==D and
//   cnt1[u]*cnt2[v]==cnt1[t] (check with 2 mods).
//   Otherwise cost to fix: d1[u]+w+d2[v]-D+1 (only if < w).
```
**Variante "maior gargalo"** (DAA exA5/preA5/exC5): maximizar o menor valor do caminho.
```java
static int[] widest(HashMap<Integer, ArrayList<Node>> graph, int start, int nRooms,
        int startCap, int minNeeded){
    int[] best = new int[nRooms + 1];
    Arrays.fill(best, Integer.MIN_VALUE);
    best[start] = startCap;
    PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(b[1], a[1]));
    pq.add(new int[]{start, startCap});                  // MAX priority queue
    while (!pq.isEmpty()){
        int[] current = pq.poll();
        if (current[1] < best[current[0]]) continue;
        for (Node edge : graph.get(current[0])){
            int cap = Math.min(current[1], edge.weight);
            if (cap < minNeeded) continue;
            if (cap > best[edge.to]){
                best[edge.to] = cap;
                pq.add(new int[]{edge.to, cap});
            }
        }
    }
    return best;
}
```

### Dijkstra / maior gargalo com ESTADO EXTRA — meu ex45 (K renovações)
> **Quando:** o enunciado dá um **orçamento** (K renovações, K trocas, K saltos...) que
> muda o custo de uma aresta. **Ideia:** o estado vira **(sala, usadas)**;
> `best[sala][usadas]` guarda o melhor valor; cada aresta tem **duas** transições (sem
> usar / usando, se `usadas < K`); resposta = melhor `best[destino][u]` para todo `u <= K`.
> **Armadilhas:** `visited[sala]` não serve; valor inicial `Integer.MAX_VALUE` (para `min`
> com a 1ª aresta); salas **0..N-1**; **não** use "melhor caminho e renove as menores"
> (guloso falha: o melhor caminho muda depois de renovar).
```java
// Time O((N*K + E*K) log(N*K))   Space O(N*K + E).   MAX priority queue of {value, room, used}
// For smallest cost: MIN priority queue and sum instead of min.
static int widestWithRenovations(int nRooms,
        HashMap<Integer, ArrayList<Node>> graph, int k){
    int[][] best = new int[nRooms][k + 1];
    for (int[] row : best) Arrays.fill(row, Integer.MIN_VALUE);   // MIN = not reached
    best[0][0] = Integer.MAX_VALUE;
    PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(b[0], a[0]));
    queue.add(new int[]{Integer.MAX_VALUE, 0, 0});
    while (!queue.isEmpty()){
        int[] current = queue.poll();
        int value = current[0];
        int node = current[1];
        int used = current[2];
        if (value < best[node][used]) continue;                   // old entry
        for (Node neighbor : graph.get(node)){
            int keep = Math.min(value, neighbor.weight);          // without renovating
            if (keep > best[neighbor.to][used]){
                best[neighbor.to][used] = keep;
                queue.add(new int[]{keep, neighbor.to, used});
            }
            if (used < k){                                        // renovating this road
                int doubled = Math.min(value, 2 * neighbor.weight);
                if (doubled > best[neighbor.to][used + 1]){
                    best[neighbor.to][used + 1] = doubled;
                    queue.add(new int[]{doubled, neighbor.to, used + 1});
                }
            }
        }
    }
    int answer = Integer.MIN_VALUE;
    for (int u = 0; u <= k; u++) answer = Math.max(answer, best[nRooms - 1][u]);
    return answer;
}
// Alternative (small values, e.g. <= 200): BINARY SEARCH on the answer X + 0-1 BFS:
//   edge costs 0 if w >= X, costs 1 if 2w >= X; X is possible if min renovations <= K.
```
**Dicas para "estado extra" na prova (checklist):**
1. **Reconheça o orçamento** pequeno (K ≤ ~20–50): estados `N·(K+1)` cabem em memória.
2. **Escreva o estado em palavras** antes de codar: "(sala, renovações usadas)".
3. **Valor = mínimo ao longo do caminho** (gargalo) → PQ **máxima** + `min`.
   **Valor = soma** → PQ mínima + `+`.
4. **Duas transições por aresta** (sem usar / usando). Teste `used < K` antes da segunda.
5. **Resposta = melhor entre todos os `u <= K`** do destino ("no máximo K").
6. **Inicial:** `MAX_VALUE` para gargalo (`min`), `0` para soma. Nunca some em `MIN_VALUE`.
7. Se a PQ não couber na cabeça: BFS/0-1 BFS por camada de `used`, ou busca binária.
8. Não é fluxo: **um** caminho, não vários somados.

### Bellman-Ford — **meu ex46 (High Score: caminho máximo e `-1` se score infinito)**
> **Para quê:** caminhos com pesos negativos e **ciclos**. **Ideia:** relaxar **todas** as
> arestas `n-1` vezes (um caminho simples tem ≤ n-1 arestas). Se na rodada extra algo
> ainda melhora, há ciclo (negativo; para máximo, **positivo**) alcançável.
> **Armadilha 1:** só interessa se o ciclo chega a `n`: rode uma busca **multi-source** a
> partir dos nós ainda melhoráveis. **Armadilha 2:** não olhe só `d[n]` mudar na rodada
> extra (o efeito pode demorar). **Armadilha 3:** `n-1` rodadas (nós), não `nEdges-1`.
> **Armadilha 4:** nunca some em `Long.MIN_VALUE` (sala não alcançada).
```java
// Time O(V*E)   Space O(V+E).   MAXIMUM. For MINIMUM swap:
//   MIN_VALUE -> MAX_VALUE, Math.max -> Math.min, '<' -> '>' in the detection.
static long[] bellmanFordMax(int nRooms, ArrayList<Node> edges, int start){
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MIN_VALUE);              // MIN = room not reached yet
    distances[start] = 0;
    for (int i = 0; i < nRooms - 1; i++){                // rounds = nRooms - 1
        for (Node edge : edges){
            if (distances[edge.from] != Long.MIN_VALUE){
                distances[edge.to] = Math.max(distances[edge.to],
                        distances[edge.from] + edge.weight);
            }
        }
    }
    return distances;
}

// Extra round WITHOUT changing distances: who still improves is "infected" by the
// cycle; a multi-source BFS spreads it.
static boolean[] cycleReach(int nRooms, ArrayList<Node> edges, long[] distances,
        HashMap<Integer, HashSet<Integer>> map){
    Deque<Integer> queue = new ArrayDeque<>();
    for (Node edge : edges){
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
    return visited;                                      // visited[n] == true => infinite score
}
// main (ex46):
//   long[] distances = bellmanFordMax(nRooms, edges, 1);
//   map = buildNeighbors(nRooms, edges, true, false);
//   if (cycleReach(nRooms, edges, distances, map)[nRooms]) out.println(-1);
//   else out.println(distances[nRooms]);
```

### Floyd-Warshall (todos os pares, n ≤ ~400)
> **Ideia:** `k` por **fora**; `d[i][j] = min(d[i][j], d[i][k] + d[k][j])` — "e se eu
> passar por `k`?". **Armadilha:** `d[i][i]=0`, sem aresta = `INF/4`; negativos ok.
> Fecho transitivo: `r[i][j] |= r[i][k] && r[k][j]`.
```java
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

### Kruskal + Union-Find (MST) — meu exB5
> **Ideia:** ordene as arestas por peso e junte as menores que **não** formam ciclo
> (Union-Find). Sobrou mais de uma componente → grafo desconexo. Árvore **máxima**: ordene
> decrescente. **Armadilha:** exB5 usava 0-based (`-1` ao ler).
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

// Time O(E log E)   Space O(V+E).   rooms 1..n => UnionFind(n + 1). returns -1 if disconnected
static long kruskal(int nRooms, ArrayList<Node> edges){
    ArrayList<Node> sorted = new ArrayList<>(edges);
    // decreasing (maximum tree): (a, b) -> b.weight - a.weight
    sorted.sort(Comparator.comparingInt(e -> e.weight));
    UnionFind uf = new UnionFind(nRooms + 1);
    long sum = 0;
    int count = 0;
    for (Node edge : sorted){
        if (uf.union(edge.from, edge.to)){
            sum += edge.weight;
            if (++count == nRooms - 1) break;
        }
    }
    if (count == nRooms - 1) return sum;
    return -1;
}
// Edges in MST (CF 160D): group by EQUAL weight. In each group: find(u)==find(v) => "none".
//   Else multigraph between components (find) with only the group's edges:
//   BRIDGE in it => "any"; the rest => "at least one". After the group union all of them.
```

### Prim (MST)
> **Ideia:** cresça a árvore a partir de uma sala; a PQ escolhe a menor aresta saindo da
> parte já visitada. Bom com grafo denso.
```java
// connected, undirected (buildGraph with directed = false)
static long prim(int nRooms, HashMap<Integer, ArrayList<Node>> graph){
    boolean[] visited = new boolean[nRooms + 1];
    long sum = 0;
    PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));
    pq.add(new Node(0, 1, 0));
    while (!pq.isEmpty()){
        Node current = pq.poll();
        if (visited[current.to]) continue;
        visited[current.to] = true;
        sum += current.weight;
        for (Node edge : graph.get(current.to)){
            if (!visited[edge.to]) pq.add(edge);
        }
    }
    return sum;
}
```

### Max flow — Dinic (meu DAA exC6) e Edmonds-Karp
> **Para quê:** fluxo máximo / emparelhamento / caminhos disjuntos / corte mínimo.
> **Ideia:** grafo residual (cada aresta tem uma reversa de capacidade 0 que "desfaz"
> fluxo); repita: ache um caminho aumentante e empurre o gargalo. **Ford-Fulkerson** =
> qualquer caminho, O(E·f); **Edmonds-Karp** = BFS, O(V·E²); **Dinic** = BFS de níveis +
> DFS com ponteiro, o mais rápido. **Modelagens:** bipartido (fonte→esq cap 1, esq→dir
> cap 1, dir→sorvedouro cap 1); capacidade no nó (`in→out`); não-dirigido: cap nos dois
> sentidos.
```java
static class FEdge{
    int to;
    int rev;
    int cap;
    FEdge(int to, int rev, int cap){
        this.to = to;
        this.rev = rev;
        this.cap = cap;
    }
}

static class MaxFlow{
    List<FEdge>[] graph;
    int[] level;
    int[] ptr;
    int source;
    int sink;

    @SuppressWarnings("unchecked")
    MaxFlow(int n, int source, int sink){
        this.source = source;
        this.sink = sink;
        graph = new ArrayList[n];
        for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
    }

    void addEdge(int from, int to, int cap){
        graph[from].add(new FEdge(to, graph[to].size(), cap));
        graph[to].add(new FEdge(from, graph[from].size() - 1, 0));   // reverse, cap 0
    }

    boolean bfs(){
        level = new int[graph.length];
        Arrays.fill(level, -1);
        Queue<Integer> q = new LinkedList<>();
        q.add(source);
        level[source] = 0;
        while (!q.isEmpty()){
            int v = q.poll();
            for (FEdge e : graph[v]){
                if (e.cap > 0 && level[e.to] == -1){
                    level[e.to] = level[v] + 1;
                    q.add(e.to);
                }
            }
        }
        return level[sink] != -1;
    }

    int dfs(int v, int pushed){
        if (pushed == 0) return 0;
        if (v == sink) return pushed;
        for (; ptr[v] < graph[v].size(); ptr[v]++){
            FEdge e = graph[v].get(ptr[v]);
            if (level[e.to] == level[v] + 1 && e.cap > 0){
                int tr = dfs(e.to, Math.min(pushed, e.cap));
                if (tr > 0){
                    e.cap -= tr;
                    graph[e.to].get(e.rev).cap += tr;
                    return tr;
                }
            }
        }
        return 0;
    }

    int getMaxFlow(){
        int flow = 0;
        while (bfs()){
            ptr = new int[graph.length];
            int pushed;
            while ((pushed = dfs(source, Integer.MAX_VALUE)) != 0){
                flow += pushed;
            }
        }
        return flow;
    }
}
// Bipartite (exC6 / Book Club): people 0..p-1, books p..2p-1, source = 2p, sink = 2p+1
//   mf.addEdge(source, i, 1);  mf.addEdge(p + j, sink, 1);
//   for each pair (person, book): mf.addEdge(person, book + p, 1);
//   mf.getMaxFlow() == p ? "YES" : "NO"
// Simple Ford-Fulkerson (preC6/preB6): dfs with visited[] and accumulated flow.
```
```java
// Edmonds-Karp (Ford-Fulkerson with BFS)   Time O(V*E^2)
// same FEdge/list of MaxFlow: graph = mf.graph
static int edmondsKarp(List<FEdge>[] graph, int s, int t){
    int flow = 0;
    int n = graph.length;
    while (true){
        int[] parentNode = new int[n];
        int[] parentEdge = new int[n];
        Arrays.fill(parentNode, -1);
        parentNode[s] = s;
        Queue<Integer> q = new LinkedList<>();
        q.add(s);
        while (!q.isEmpty() && parentNode[t] == -1){
            int u = q.poll();
            for (int i = 0; i < graph[u].size(); i++){
                FEdge e = graph[u].get(i);
                if (e.cap > 0 && parentNode[e.to] == -1){
                    parentNode[e.to] = u;
                    parentEdge[e.to] = i;
                    q.add(e.to);
                }
            }
        }
        if (parentNode[t] == -1) break;                  // no augmenting path
        int bottleneck = Integer.MAX_VALUE;
        for (int v = t; v != s; v = parentNode[v]){
            bottleneck = Math.min(bottleneck, graph[parentNode[v]].get(parentEdge[v]).cap);
        }
        for (int v = t; v != s; v = parentNode[v]){
            FEdge e = graph[parentNode[v]].get(parentEdge[v]);
            e.cap -= bottleneck;
            graph[v].get(e.rev).cap += bottleneck;
        }
        flow += bottleneck;
    }
    return flow;
}
```

---

## 8. Complexidades (≈ 1e8 operações simples por segundo)
| Algoritmo | Tempo | Limite típico |
|---|---|---|
| Knapsack | O(n·W) | n·W ≤ ~1e7–1e8 |
| LIS | O(n log n) | n ≤ 1e5–1e6 |
| LCS / Edit | O(n·m) | ≤ ~5000² |
| DP intervalo | O(n³) | n ≤ ~400 |
| Bitmask | O(2ⁿ·n²) | n ≤ ~20 |
| BFS / DFS / Kahn / SCC / pontes | O(V+E) | até ~1e6 |
| Dijkstra | O((V+E) log V) | E ~ 1e5–1e6 |
| Dijkstra com estado extra (K) | O((V+E)·K log) | N·K ~ 1e5–1e6 |
| Bellman-Ford | O(V·E) | V·E ≤ ~1e7 (ex46: 2500·5000) |
| Floyd | O(V³) | V ≤ ~400 |
| Kruskal | O(E log E) | |
| Prim (PQ) | O(E log V) | |
| Ford-Fulkerson / Edmonds-Karp / Dinic | O(E·f) / O(V·E²) / bip. O(E√V) | |

---

## 9. Bugs clássicos (releia 2 min antes de submeter)
- **Overflow:** somas, produtos, contagens → `long`. **Nunca** `Long.MIN_VALUE + x` /
  `MAX_VALUE + x` sem testar "alcançado" antes.
- **`map.get(sala)` nulo** → preencha o `map` para todas as salas antes (bug do ex46).
- **Salas 0..N-1 ou 1..N?** Confira o enunciado (ex45: 0..N-1; ex46: 1..N).
- **Rodadas do Bellman-Ford:** `nRooms - 1`, não `nEdges - 1`.
- **`visited[sala]` com estado extra:** a mesma sala com `k` diferente é outro estado.
- Fronteira do grid **antes** de indexar. `visited` marcado ao **enfileirar** na BFS.
- `dp` não resetado entre casos de teste (`Arrays.fill(row, -1)` dentro do loop de casos
  — ex27/ex29/ex33). Sentinela `-1` que coincide com resposta válida.
- Dijkstra com peso negativo; BFS com pesos.
- `readLine()` nulo/vazio → use `next()`. Recursão funda → Thread com stack grande.
- **`out.close()`** no fim. Imprima exatamente o formato (ex35: `"Case #k: ..."`).
- Contagem mod: `% MOD` em toda soma/produto; subtração `(x - y + MOD) % MOD`.
- Não escreva `int next` num `for` se já existe o método `next()`: use `neighbor`.
- Vários casos de teste (ex47): leia `N` e `M` **dentro** do laço de casos e zere o grafo.

---

## 10. Meus vídeos / notas (myNotes/LINKS.md e KosarajuAlgorithim)
| Tema | Seção | Vídeo(s) |
|---|---|---|
| Dijkstra O(E + V log V) | 7 | `v=_lHSawdgXpI` · `v=bZkzH5x0SKU` |
| Bellman-Ford O(V·E) | 7 | `v=9PHkk0UavIM` · `v=obWXjtg0L64` |
| Floyd-Warshall O(V³) | 7 | `v=4OQeCuLYj-4` |
| Kruskal O(E log E) | 7 | `v=71UQH7Pr9kU` |
| Prim | 7 | `v=Uj47dxYPow8` · `v=cplfcGZmX7I` |
| Ford-Fulkerson O(E·f) | 7 | `v=LdOnanfc5TM` · `v=Xu8jjJnwvxE` (código) · `v=sT9dpVRKrQY` (Java) · `v=Tl90tNtKvxs` · `v=GOwt6cISaG4` |
| Edmonds-Karp O(V·E²) | 7 | `v=RppuJYwlcI8` · `v=GiN3jRdgxU4` |
| Kosaraju (SCC) O(V+E) | 6 | `v=QlGuaHT1lzA` (+ caderno `myNotes/KosarajuAlgorithim`) |
| Caminho crítico | 5 | `v=qEhBgNn6pYk` · `v=SLYW4nVejXM` |
| Stable Marriage (Gale-Shapley) | fora do escopo provável | `v=fudb8DuzQlM` |
| Kadane (ex21) | 4 | `v=NUWAXbSlsws` |
| Fenwick tree (ex22–ex25) | — | `v=CWDQJGaN1gY` |

(prefixo de todos: `https://www.youtube.com/watch?`)

---

## 11. QUESTÕES PROVÁVEIS → para onde ir
> **Legenda:** ✅ resolvi (abra o `exNN` primeiro) · ⬜ não resolvi (a técnica é um
> **palpite pelo nome** — confirme no enunciado).

### Dos meus 4 conjuntos (#6 DP I · #7 DP II · #8 Grafos I · #9 Grafos II)
| Problema | Tema | Técnica / ideia | Seção | Meu código |
|---|---|---|---|---|
| PC026 Perfect Harmony | DP I | tomar/pular em duas sequências, produtos | 4 | ✅ ex26 |
| PC027 Mixtures | DP I | DP em intervalo + prefixo mod 100 | 4 | ✅ ex27 |
| PC028 Wavio Sequence | DP I | LIS esq + LIS dir, `2·min−1` | 4 | ✅ ex28 |
| PC029 String to Palindrome | DP I | palíndromo: olhar as pontas / `n−LCS` | 4 | ✅ ex29 |
| PC030 Making Change | DP I | pagar com moedas limitadas + troco ilimitado: `min pay[t]+change[t-preço]` | 4 | ⬜ |
| PC031 Book Shop II | DP I | knapsack 0/1 + binary splitting | 4 | ✅ ex31 |
| PC033 Football Teams | DP II | contagem com estado + turno | 5 | ✅ ex33 |
| PC034 Bridge Building | DP II | BFS p/ custo por coluna + skip/take | 5 | ✅ ex34 |
| PC035 Chomp | DP II | jogo: memo `HashMap<String,Boolean>` | 5 | ✅ ex35 |
| PC036 Rock-Me-Not | DP II | busca/contagem com memo (tema "search") | 5 | ⬜ |
| PC037 This is the way | DP II | grid/DAG com memo (palpite) | 5 | ⬜ |
| PC039 Rare Order | Grafos I | aresta no 1º char diferente + Kahn (PQ) | 6 | ✅ ex39 |
| PC040 Ash Cloud | Grafos I | BFS multi-source no grid | 6 | ✅ ex40 |
| PC041 Magic Squares | Grafos I | BFS em estados (`HashMap<String,String>`) | 6 | ✅ ex41 |
| PC042 Slash Maze | Grafos I | grid com `/` `\`: expandir célula (3×3) + flood fill | 6 | ⬜ |
| PC043 Coin Collector | Grafos I | SCC (Kosaraju) → DAG → DP de maior soma (`maxPathSum`) | 6 | ⬜ |
| PC045 Complicated Traffic | Grafos II | gargalo (Dijkstra) com estado `(sala, usadas)` | 7 | ✅ ex45 |
| PC046 High Score | Grafos II | Bellman-Ford (máx) + ciclo positivo que chega a n | 7 | ✅ ex46 |
| PC047 Book Club | Grafos II | fluxo bipartido: source→pessoa, pessoa→espelho, espelho→sink | 7 | em andamento (ex47) |
| CF 160D Edges in MST | Grafos II | Kruskal por grupos de peso + pontes | 7 + 6 | ⬜ |
| CF 567E President and Roads | Grafos II | Dijkstra 2× + contagem de caminhos mínimos | 7 | ⬜ |

### Padrões do DAA (preprova2 / listas) que podem reaparecer
| Padrão | Onde está | Seção |
|---|---|---|
| Caminho de maior gargalo (lugares mínimos / dimensões) | DAA exA5, preA5, exC5 | 7 (`widest`) |
| Ordenar salas por distância (Dijkstra + sort) | DAA preD4 | 7 |
| Nós a distância ≤ k (BFS com profundidade) | DAA preC2 | 6 (`bfsDepth`) |
| Caminho com restrição de custo/temperatura | DAA preC4 | 7 / BFS com filtro |
| MST com receita − custo (árvore máxima) | DAA exB5 | 7 (Kruskal decrescente) |
| Caminhos disjuntos em arestas | DAA preB6 | 7 (fluxo não-dirigido) |
| Emparelhamento pessoas ↔ livros (`YES`/`NO`) | DAA exC6, preC6 | 7 (bipartido) |

### Se aparecer algo novo (fluxograma de decisão, 30 segundos)
1. **Tem estados que se repetem?** → DP (seção 4/5). Defina estado, transição, base.
2. **É um jogo?** → memo ganhador/perdedor (ex35).
3. **É grafo?**
   - Sem peso, passos mínimos → **BFS** (várias fontes? multi-source).
   - Pesos ≥ 0 → **Dijkstra**. Orçamento K → **Dijkstra com estado extra** (ex45).
   - Pesos negativos / "score infinito" → **Bellman-Ford** (ex46).
   - Dependências / ordem → **Kahn**. "Se alcançam" → **SCC**. Desconecta se remover →
     **pontes**.
   - Conectar tudo barato → **Kruskal**. Emparelhar / capacidades → **fluxo**.
4. **Não sei:** faça a subtarefa pequena (força bruta) e pegue os pontos parciais.
