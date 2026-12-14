# CHEATSHEET — Contest #2 (DP I/II + Grafos I/II) — Java, no MEU estilo

**Sumário:** `0` Estratégia · `1` Meu esqueleto + IO · `2` Pista → técnica · `3` DP I · `4` DP II · `5` Grafos I · `6` Grafos II · `7` Complexidades · `8` Bugs · `9` Meus vídeos/notas

**Meu estilo (tirado dos ex21–ex41 e do repositório DAA: lista5/lista6/preprova2):** `class exNN`, **só `BufferedReader` + `StringTokenizer`** (1 linha = 1 tokenizer; helper `ni()` se o input quebra linha),
`PrintWriter out` + `out.close()`, DP **top-down** (`aux/rec/solve` estático recebendo `dp` por parâmetro, `dp` cheio de `-1`),
BFS com `ArrayDeque<int[]>`, e um Javadoc `/** ideia ... Time O(..) Space O(..) */` em cima do `main`.
Os arquivos `exNN` entre parênteses = onde já resolvi algo igual (olhe lá primeiro).

---

## 0. Estratégia (3h30, 5 problemas x 100 pts, pontuação PARCIAL)
1. 15 min: ler os 5 enunciados e subtarefas; ordenar por facilidade.
2. Em cada problema: primeiro a subtarefa pequena (força bruta / limites baixos) = pontos baratos.
3. Depois a solução completa. Máx ~40 min travado num problema só.
4. Teste: exemplo, n=1, e um caso máximo (TLE? overflow de `int`?).
5. 0–100 pts valem 0,30%/pt; 300–400 valem 0,20%/pt. Pontos cedo são os mais baratos.

---

## 1. Meu esqueleto + IO (só BufferedReader)
```text
import java.io.*;
import java.util.*;

class exNN {
    /**
     * Ideia: ...
     * Time: O(...)  Space: O(...)
     */
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        StringTokenizer st = new StringTokenizer(br.readLine());     // 1 linha = 1 tokenizer (ex34, ex35, ex40)
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        for (int i = 0; i < m; i++) {
            st = new StringTokenizer(br.readLine());
            int a = Integer.parseInt(st.nextToken());
            int b = Integer.parseInt(st.nextToken());
        }
        String line = br.readLine();                                 // grid / string: charAt(j)  (ex34, ex40)
        out.println(ans);
        out.close();
    }
}
```
**Se o input pode quebrar linha no meio / ter linha em branco** (readLine devolve `""` ou `null` -> NPE), use o leitor por tokens:
```java
static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
static StringTokenizer st;
static String next() throws IOException { while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(br.readLine()); return st.nextToken(); }
static int ni() throws IOException { return Integer.parseInt(next()); }
static long nl() throws IOException { return Long.parseLong(next()); }
// Ler até EOF: String s; while ((s = br.readLine()) != null) { ... }.  Muitos casos: int cases = ni(); for (...)
// Recursão muito funda (>~1e4 níveis, DFS em 1e5 nós): rodar tudo dentro de new Thread(null, () -> {...}, "s", 1 << 28).
```
```java
static final long MOD = 1_000_000_007L;
static long pw(long b, long e, long m) { long r = 1; b %= m; while (e > 0) { if ((e & 1) == 1) r = r * b % m; b = b * b % m; e >>= 1; } return r; }
static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
static int[] dx = {1, -1, 0, 0}, dy = {0, 0, 1, -1};     // 4 direções (em vez do switch gigante do ex34)
```
**Constantes:** `long INF = Long.MAX_VALUE / 4` (soma sem estourar). `Integer.MAX_VALUE` só se nunca somar nele (no DAA você usa `Integer.MAX_VALUE` nas distâncias: ok em `int` se testar antes de somar).

---

## 2. Pista no enunciado → técnica
| Pista | Técnica | Seção / já fiz |
|---|---|---|
| capacidade, "pacotes", k cópias | Knapsack (+ binary splitting) | 3 / ex31 |
| subsequência crescente, "V", Wavio | LIS dos dois lados | 3 / ex28 |
| juntar adjacentes, ordem das operações | DP intervalo `aux(i,j)` | 3 / ex27 |
| palíndromo, transformar strings | LCS / edit top-down | 3 / ex29 |
| matriz de produtos, subsequências em 2 arrays | `dp[i][j]` tomar/pular | 3 / ex26 |
| "quantas sequências", alternar turnos | DP contagem `solve(a,b,turn)` | 4 / ex33 |
| escolher k colunas/itens com espaçamento | `rec(b, c)` skip/take | 4 / ex34 |
| jogo, "winning/losing position" | memo `HashMap<String,Boolean>` | 4 / ex35 |
| n ≤ 20, subconjuntos | bitmask | 4 |
| grid, menor nº passos | BFS (multi-source se várias fontes) | 5 / ex40, ex34 |
| estados (permutação/puzzle) | BFS com `HashMap<String,String>` | 5 / ex41 |
| ordem por dependências / lexicográfica | Kahn | 5 / ex39 |
| ciclos mútuos, "se alcançam" | SCC (Tarjan) → DAG | 5 |
| remover nó/aresta desconecta | articulações / pontes | 5 |
| passar por todas as arestas | Euler | 5 |
| menor caminho, pesos ≥ 0 | Dijkstra | 6 |
| negativos / "pontuação infinita" | Bellman-Ford | 6 |
| todos os pares, n ≤ 400 | Floyd | 6 |
| conectar tudo barato | Kruskal / Prim | 6 |
| emparelhar, capacidades | Dinic | 6 |

---

## 3. DP I (meu jeito: top-down com memo, `dp` preenchido com -1)
**Receita:** estado em palavras → transição (tomar/pular, ou quebrar em k) → caso base → resposta = `aux(0, n-1)`.

### Knapsack 0/1 com k cópias — ex31 (1D iterativo, binary splitting)
```java
// W = orçamento. Para cada item i com quant cópias, divide quant em 1,2,4,..,resto e trata cada pedaço como item 0/1.
// Time O(sum(log quant_i) * W)  Space O(W)
static int knapBundles(int W, int[] prices, int[] sizes, int[] quants) {
    int[] dp = new int[W + 1];
    for (int i = 0; i < prices.length; i++) {
        int quant = quants[i];
        for (int b = 1; quant > 0; b <<= 1) {
            int curr = Math.min(b, quant);
            int bundlePrice = curr * prices[i];
            int bundleSize = curr * sizes[i];
            quant -= curr;
            for (int w = W; w >= bundlePrice; w--) dp[w] = Math.max(dp[w], dp[w - bundlePrice] + bundleSize);
        }
    }
    return dp[W];                       // itens ILIMITADOS: w de bundlePrice até W (crescente)
}
// Contar formas de somar (moedas): dp[0]=1; for moeda: for w crescente: dp[w] += dp[w-moeda]
```

### LIS O(n log n) com `tail` — ex28 (Wavio = LIS esq→dir e dir→esq)
```java
// arr[i] = tamanho da maior subsequência crescente TERMINANDO em i (reverse=true: lendo da direita).
// Wavio: max_i 2*min(L[i], R[i]) - 1.   Time O(n log n)  Space O(n)
static int[] maxSeqAsc(int[] nums, boolean reverse) {
    int m = nums.length; int[] arr = new int[m]; ArrayList<Integer> tail = new ArrayList<>();
    for (int j = 0; j < m; j++) {
        int index = reverse ? (m - 1 - j) : j; int curr = nums[index];
        int left = 0, right = tail.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2; int toCompare = tail.get(mid);
            if (toCompare < curr) left = mid + 1;            // estrita: troque por <= para não-decrescente
            else if (toCompare > curr) right = mid - 1;
            else { left = mid; break; }
        }
        if (left == tail.size()) tail.add(curr); else tail.set(left, curr);
        arr[index] = left + 1;
    }
    return arr;
}
```

### LCS e Edit distance (top-down) — ex29 é a variante "palíndromo com replace/insert/delete"
```java
// chame com dp[a.length()+1][b.length()+1] cheio de -1.  Time O(nm) Space O(nm)
static int lcs(int i, int j, String a, String b, int[][] dp) {
    if (i == a.length() || j == b.length()) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    if (a.charAt(i) == b.charAt(j)) return dp[i][j] = 1 + lcs(i + 1, j + 1, a, b, dp);
    return dp[i][j] = Math.max(lcs(i + 1, j, a, b, dp), lcs(i, j + 1, a, b, dp));
}
static int edit(int i, int j, String a, String b, int[][] dp) {      // inserir/remover/trocar = 1
    if (i == a.length()) return b.length() - j;
    if (j == b.length()) return a.length() - i;
    if (dp[i][j] != -1) return dp[i][j];
    if (a.charAt(i) == b.charAt(j)) return dp[i][j] = edit(i + 1, j + 1, a, b, dp);
    return dp[i][j] = 1 + Math.min(edit(i + 1, j + 1, a, b, dp), Math.min(edit(i + 1, j, a, b, dp), edit(i, j + 1, a, b, dp)));
}
// Só INSERÇÕES para palíndromo: n - lcs(0,0,s,reverse(s)).  Palíndromo com 3 operações (ex29): nMoves(i,j) olhando as pontas:
//   iguais -> nMoves(i+1,j-1); senão 1+min(replace(i+1,j-1), insert(i+1,j), delete(i,j-1)); base i>=j -> 0.
```

### DP em intervalo — ex27 (Mixtures)
```java
// aux(i,j) = menor "fumaça" para misturar arr[i..j]. prefix[] dá a cor de cada lado em O(1). Time O(n^3) Space O(n^2)
static long aux(int i, int j, int[] prefix, long[][] dp) {
    if (i == j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    long best = Long.MAX_VALUE;
    for (int k = i; k < j; k++) {
        long left = (prefix[k + 1] - prefix[i]) % 100;
        long right = (prefix[j + 1] - prefix[k + 1]) % 100;
        best = Math.min(best, aux(i, k, prefix, dp) + aux(k + 1, j, prefix, dp) + left * right);
    }
    return dp[i][j] = best;
}
// Padrão geral: "último passo = juntar [i..k] com [k+1..j]". Variantes: remover balões, parentizar, cortar vara (k = ponto de corte).
```

### Tomar / pular em duas sequências — ex26 (dp[i][j])
```java
// dp[i][j] = melhor usando os i primeiros de A e os j primeiros de B. Opções: casar (i-1,j-1), pular A, pular B.
// Atenção ao valor base: pares só aceitos se ajudam; inicialize com -INF (não 0) se obrigatório casar. Fill com Integer.MIN_VALUE e long!
```
**Dicas DP I:** se o estado tem 2 índices (i,j) → `int[n+1][m+1]`; se pode virar "máscara" → seção 4. Resposta pedida em mod → `% MOD` em cada soma. Valor sentinela `-1` em `dp` só se resposta ≥ 0 (senão use outro, tipo `Long.MIN_VALUE`).

---

## 4. DP II (partições, jogos, DAG, contagem, busca)

### Contagem com estado "turno" — ex33
```java
// solve(alice, bob, turn): turn 0 = Alice joga 1..maxSeq (≤ metade), turn 1 = Bob joga 1..min(maxSeq, alice-bob). Base: ambos = half -> 1.
static long solve(int alice, int bob, int turn, int maxSeq, int half, long[][][] dp) {
    if (alice == half && bob == half) return 1;
    if (dp[alice][bob][turn] != -1) return dp[alice][bob][turn];
    long acc = 0;
    if (turn == 0) { int limit = Math.min(maxSeq, half - alice); for (int i = 1; i <= limit; i++) acc += solve(alice + i, bob, 1, maxSeq, half, dp); }
    else           { int limit = Math.min(maxSeq, alice - bob);  for (int i = 1; i <= limit; i++) acc += solve(alice, bob + i, 0, maxSeq, half, dp); }
    return dp[alice][bob][turn] = acc;
}
// Se o resultado pedir % MOD, faça acc = (acc + ...) % MOD. Fill de dp 3D: for i for row[] : dp[i] Arrays.fill(row,-1) (ex33).
```

### Skip / take com k restantes — ex34 (escolher b colunas com salto `gap`)
```java
static int rec(int b, int c, int[][] dp, int[] cost, int gap, int cols) {
    if (b == 0) return 0;
    if (c >= cols) return 10000000;            // inviável: "infinito" grande mas que não estoura
    if (dp[b][c] != -1) return dp[b][c];
    int skip = rec(b, c + 1, dp, cost, gap, cols);
    int take = cost[c] + rec(b - 1, c + gap, dp, cost, gap, cols);
    return dp[b][c] = Math.min(skip, take);
}
```

### Bitmask: TSP top-down (n ≤ 20). Time O(2^n n^2) Space O(2^n n)
```java
static long tsp(int mask, int cur, int n, long[][] w, long[][] dp) {      // chame tsp(1, 0, n, w, dp), dp[1<<n][n] = -1
    if (mask == (1 << n) - 1) return w[cur][0];
    if (dp[mask][cur] != -1) return dp[mask][cur];
    long best = Long.MAX_VALUE / 4;
    for (int nx = 0; nx < n; nx++) if ((mask >> nx & 1) == 0) best = Math.min(best, w[cur][nx] + tsp(mask | 1 << nx, nx, n, w, dp));
    return dp[mask][cur] = best;
}
// Atribuição: i = Integer.bitCount(mask). Submáscaras: for (int s = m; s > 0; s = (s - 1) & m).
```

### Jogos — ex35 (Chomp: estado = nº de biscoitos por linha; memo HashMap<String,Boolean>)
```java
// Estado é GANHADOR se existe jogada para estado PERDEDOR. Caso base: ponha o estado final perdedor no memo ANTES (ex35: o veneno).
// key = Arrays.toString(state)  (simples; se TLE, codifique em long).  Chomp: jogada em (linha i, coluna left) => next[j] = min(left, next[j]) para j >= i.
static boolean isWinning(int[] state, HashMap<String, Boolean> memo) {
    String key = Arrays.toString(state);
    if (memo.containsKey(key)) return memo.get(key);
    boolean win = false;
    // for (cada jogada -> int[] next = state.clone(); ...) if (!isWinning(next, memo)) { win = true; break; }
    memo.put(key, win); return win;
}
// Soma de jogos independentes: Sprague-Grundy (xor dos mex). Confira quem perde quando não pode jogar (normal vs misère).
```

### DP em DAG / busca com memo
```java
// maior caminho (ou contar com soma % MOD). dag[u] = lista de vizinhos. memoD preenchido com -1.
static int longest(int u, ArrayList<Integer>[] dag, int[] memoD) {
    if (memoD[u] != -1) return memoD[u];
    int best = 0;
    for (int v : dag[u]) best = Math.max(best, 1 + longest(v, dag, memoD));
    return memoD[u] = best;
}
// Partições (nº de formas de somar n com partes 1..n, ordem não importa), iterativo O(n^2):
//   dp[0]=1; for (p=1..n) for (s=p..n) dp[s]=(dp[s]+dp[s-p])%MOD;     <- partes no loop de fora = SEM contar permutações
// Contagem: defina ordem canônica para não contar duas vezes. Bridge Building ~ LIS/LCS sobre pares (ordenar por um lado, LIS no outro).
```

### Caminho crítico em DAG (meu LINKS.md: ES/EF forward, LS/LF backward) — duração nas ARESTAS
```java
// es[v] = max(es[u] + w) em ordem topológica (Kahn). lf[u] = min(lf[v] - w) em ordem reversa. Folga(u) = lf[u] - es[u]; folga 0 => caminho crítico.
// Duração do projeto = max es. Retorna {es, lf}. graph = List<Node>[] (5.0B), nós 1..n.
static int[][] criticalPath(List<Node>[] graph, int n) {
    int[] in = new int[n + 1], es = new int[n + 1], ord = new int[n]; int k = 0;
    for (int u = 1; u <= n; u++) for (Node e : graph[u]) in[e.to]++;
    Queue<Integer> q = new LinkedList<>(); for (int i = 1; i <= n; i++) if (in[i] == 0) q.add(i);
    while (!q.isEmpty()) { int u = q.poll(); ord[k++] = u;
        for (Node e : graph[u]) { es[e.to] = Math.max(es[e.to], es[u] + e.weight); if (--in[e.to] == 0) q.add(e.to); } }
    int end = 0; for (int i = 1; i <= n; i++) end = Math.max(end, es[i]);
    int[] lf = new int[n + 1]; Arrays.fill(lf, end);
    for (int i = k - 1; i >= 0; i--) { int u = ord[i]; for (Node e : graph[u]) lf[u] = Math.min(lf[u], lf[e.to] - e.weight); }
    return new int[][]{es, lf};
}
```

---

## 5. Grafos I

### 5.0 CONSTRUÇÃO DE GRAFOS (como faço no DAA: classe `Node(from,to,weight)` + `List<Node>[] graph` + `addEdge`)
Padrão do DAA (preA5, preD4, preC2, preB6): **nós 1..n**, `graph = new ArrayList[n+1]`, laço `for i=1..n graph[i] = new ArrayList<>()`,
uma classe pequena para a aresta, e **não-dirigido = adicionar nos dois sentidos**. (Se o enunciado é 0-based, subtraia 1 ao ler, como no exB5.)
As classes podem ficar fora da classe principal tirando o `static`; renomeie se o nome colidir.

```java
// ---- classes: Node serve p/ tudo (adjacência, lista de arestas, PQ); FEdge só p/ fluxo ----
static class Node { int from, to, weight; Node(int from, int to, int weight) { this.from = from; this.to = to; this.weight = weight; } }   // UMA classe p/ tudo: adjacência, lista de arestas, PQ
static class FEdge { int to, rev, cap; FEdge(int to, int rev, int cap) { this.to = to; this.rev = rev; this.cap = cap; } }   // fluxo (exC6, preC6)

// ---- (A) SEM peso: dirigido ou não (preC2, ex39) ----
@SuppressWarnings("unchecked")
static List<Integer>[] readGraph(BufferedReader br, int n, int m, boolean directed) throws IOException {
    List<Integer>[] graph = new ArrayList[n + 1];
    for (int i = 1; i <= n; i++) graph[i] = new ArrayList<>();
    for (int i = 0; i < m; i++) {
        StringTokenizer st = new StringTokenizer(br.readLine());
        int from = Integer.parseInt(st.nextToken()), to = Integer.parseInt(st.nextToken());
        graph[from].add(to);
        if (!directed) graph[to].add(from);
    }
    return graph;
}

// ---- (B) COM peso (preD4, preA5, preA4) ----
@SuppressWarnings("unchecked")
static List<Node>[] readWeighted(BufferedReader br, int n, int m, boolean directed) throws IOException {
    List<Node>[] graph = new ArrayList[n + 1];
    for (int i = 1; i <= n; i++) graph[i] = new ArrayList<>();
    for (int i = 0; i < m; i++) {
        StringTokenizer st = new StringTokenizer(br.readLine());
        int from = Integer.parseInt(st.nextToken()), to = Integer.parseInt(st.nextToken()), w = Integer.parseInt(st.nextToken());
        graph[from].add(new Node(from, to, w));
        if (!directed) graph[to].add(new Node(to, from, w));
    }
    return graph;
}

// ---- (C) lista de arestas (Kruskal / Bellman-Ford / Floyd) — exB5 ----
static Node[] readEdges(BufferedReader br, int m) throws IOException {
    Node[] edges = new Node[m];
    for (int i = 0; i < m; i++) {
        StringTokenizer st = new StringTokenizer(br.readLine());
        edges[i] = new Node(Integer.parseInt(st.nextToken()), Integer.parseInt(st.nextToken()), Integer.parseInt(st.nextToken()));   // exB5 fazia -1 em u e v (0-based)
    }
    return edges;
}

// ---- (D) FLUXO: aresta + reversa com índice 'rev' (exC6, preC6, preB6) ----
@SuppressWarnings("unchecked")
static List<FEdge>[] newFlowGraph(int nNodes) { List<FEdge>[] graph = new ArrayList[nNodes]; for (int i = 0; i < nNodes; i++) graph[i] = new ArrayList<>(); return graph; }
static void addEdge(List<FEdge>[] graph, int from, int to, int cap) {
    graph[from].add(new FEdge(to, graph[to].size(), cap));
    graph[to].add(new FEdge(from, graph[from].size() - 1, 0));      // reversa com cap 0 (dirigido). Não-dirigido (preB6): cap também = cap
}
// Bipartido (exC6 / Book Club): pessoas 0..p-1, livros p..2p-1, source = 2p, sink = 2p+1  (nNodes = 2p+2)
//   addEdge(g, source, i, 1); addEdge(g, p+j, sink, 1); para cada par (pessoa, livro): addEdge(g, pessoa, livro+p, 1);  flow == p ? "YES" : "NO"
```
**Outros jeitos de "construir" (sem lista de adjacência):**
- **Grid = o próprio grafo** (ex34, ex40): vizinhos por `dx/dy`, sem construir nada.
- **Estado = nó** (ex41): `HashMap<String,String> visited`; vizinhos são as operações aplicadas ao estado.
- **Letras = nós** (ex39): `HashMap<Character,HashSet<Character>>` ou `List<Integer>[26]` com `c - 'A'`; `HashSet` evita aresta duplicada (conta in-degree 1x).
- **Nó dividido** (capacidade no nó / estado extra): nó `u` vira `u` e `u+n` (in/out) com aresta `in->out`.
- **Pesos a partir de restrições** (exC5): `Map<Integer,Map<Integer,Aresta>>` deixa sobrescrever aresta (u,v) com `put`. Com `List`, guarde só a melhor.
- **Aresta com id** (pontes): `graph[a].add(new int[]{b, i}); graph[b].add(new int[]{a, i});`

### BFS em grid (multi-source) — ex40 (Ash Cloud) e ex34
```java
// Fontes todas na fila com dist 0 (ex40: células de fumaça). visited marcado AO ENFILEIRAR. Time O(R*C) Space O(R*C)
static int[][] bfsGrid(char[][] g, ArrayDeque<int[]> q /* já com as fontes */) {
    int r = g.length, c = g[0].length; int[][] d = new int[r][c];
    for (int[] row : d) Arrays.fill(row, -1);
    for (int[] s : q) d[s[0]][s[1]] = 0;
    while (!q.isEmpty()) {
        int[] cur = q.poll();
        for (int k = 0; k < 4; k++) {
            int ni = cur[0] + dx[k], nj = cur[1] + dy[k];
            if (ni >= 0 && ni < r && nj >= 0 && nj < c && d[ni][nj] == -1 && g[ni][nj] != '#') { d[ni][nj] = d[cur[0]][cur[1]] + 1; q.add(new int[]{ni, nj}); }
        }
    }
    return d;
}
// 0-1 BFS: deque; peso 0 -> addFirst, peso 1 -> addLast.   Slash Maze: cada célula vira 2 triângulos / expanda em 3x3.
```

### BFS em grafo com limite de profundidade — preC2 (nº de nós a distância ≤ maxDistance)
```java
static int bfsDepth(List<Integer>[] graph, int origin, int maxDistance) {
    int count = 0; boolean[] visited = new boolean[graph.length];
    Queue<Integer> q = new LinkedList<>(), depth = new LinkedList<>();     // 2 filas paralelas, como no preC2
    q.add(origin); depth.add(0); visited[origin] = true;
    while (!q.isEmpty()) {
        int node = q.poll(), dep = depth.poll();
        if (dep == maxDistance) continue;
        for (int next : graph[node]) if (!visited[next]) { visited[next] = true; q.add(next); depth.add(dep + 1); count++; }
    }
    return count;
}
```

### BFS em estados — ex41 (Magic Squares: string do estado, `HashMap<String,String>` guarda o caminho)
```java
// visited.put(s, path). Gera vizinhos aplicando operações; if (!visited.containsKey(nxt)) {visited.put(nxt, path+"A"); q.add(nxt);}
// BFS por ordem das operações A,B,C dá o caminho lexicograficamente menor entre os mais curtos.
// Estados 8!=40320: ok. Se n grande, codifique em long/int em vez de String.
```

### Ordenação topológica (Kahn) — ex39 (Rare Order)
```java
// ex39: compara palavras consecutivas; 1º char diferente -> aresta. Time O(V+E). graph nós 1..n (como no 5.0A). PQ => lexicográfico.
static int[] topo(List<Integer>[] graph, int n) {          // devolve null se tem ciclo
    int[] in = new int[n + 1]; for (int u = 1; u <= n; u++) for (int v : graph[u]) in[v]++;
    PriorityQueue<Integer> pq = new PriorityQueue<>();      // troque por ArrayDeque se qualquer ordem serve
    for (int i = 1; i <= n; i++) if (in[i] == 0) pq.add(i);
    int[] ord = new int[n]; int k = 0;
    while (!pq.isEmpty()) { int u = pq.poll(); ord[k++] = u; for (int v : graph[u]) if (--in[v] == 0) pq.add(v); }
    return k == n ? ord : null;
}
// Rare Order: só letras presentes; se B é prefixo de A (A antes de B) -> inválido. HashSet evita aresta dupla.
```

### SCC (Tarjan, alternativa ao Kosaraju abaixo) — Coin Collector
```java
static int[] idx, low, comp; static boolean[] on; static int timer, nc; static ArrayDeque<Integer> stk = new ArrayDeque<>(); static List<Integer>[] graphS;
static void tarjan(int u) {
    idx[u] = low[u] = ++timer; stk.push(u); on[u] = true;
    for (int v : graphS[u]) { if (idx[v] == 0) { tarjan(v); low[u] = Math.min(low[u], low[v]); } else if (on[v]) low[u] = Math.min(low[u], idx[v]); }
    if (low[u] == idx[u]) { int v; do { v = stk.pop(); on[v] = false; comp[v] = nc; } while (v != u); nc++; }
}
// init: graphS = readGraph(br,n,m,true); idx=new int[n+1]; low=new int[n+1]; comp=new int[n+1]; on=new boolean[n+1]; for u=1..n: if (idx[u]==0) tarjan(u);
// comp sai em ORDEM TOPOLÓGICA REVERSA (comp 0 = sumidouro): aresta u->v entre comps => comp[u] > comp[v].
// Coin Collector: leia o enunciado; padrão = condensar e contar comps com in-degree 0 (+ valor mínimo de cada).
```

### SCC (Kosaraju) — o do meu caderno (myNotes/KosarajuAlgorithim): DFS com pilha em pós-ordem → inverte arestas → esvazia a pilha
```java
// 1) DFS no grafo, empilhando o nó ao TERMINAR (pós-ordem)  2) inverte as arestas  3) desempilha; cada DFS não visitada no invertido = 1 SCC.
// Time O(V+E). Nós 1..n. comp[u] = id do SCC (1..nc), os ids saem em ORDEM TOPOLÓGICA (comp 1 = fonte, ao contrário do Tarjan).
static void dfs1(int u, List<Integer>[] g, boolean[] vis, ArrayDeque<Integer> stack) { vis[u] = true; for (int v : g[u]) if (!vis[v]) dfs1(v, g, vis, stack); stack.push(u); }
static void dfs2(int u, List<Integer>[] rg, int[] comp, int c) { comp[u] = c; for (int v : rg[u]) if (comp[v] == 0) dfs2(v, rg, comp, c); }
@SuppressWarnings("unchecked")
static int kosaraju(List<Integer>[] g, int n, int[] comp) {
    List<Integer>[] rg = new ArrayList[n + 1]; for (int i = 1; i <= n; i++) rg[i] = new ArrayList<>();
    for (int u = 1; u <= n; u++) for (int v : g[u]) rg[v].add(u);                  // grafo invertido
    boolean[] vis = new boolean[n + 1]; ArrayDeque<Integer> stack = new ArrayDeque<>();
    for (int u = 1; u <= n; u++) if (!vis[u]) dfs1(u, g, vis, stack);
    int nc = 0;
    while (!stack.isEmpty()) { int u = stack.pop(); if (comp[u] == 0) dfs2(u, rg, comp, ++nc); }
    return nc;                                                                      // nº de SCCs
}
// Condensação: para cada aresta u->v com comp[u]!=comp[v] -> aresta comp[u]->comp[v] (DAG). Exemplo do caderno: [2,5,3] e [4].
// Fonte/sumidouro na condensação: SCC com in-degree 0 = "ninguém chega nele" (Coin Collector: conte/escolha 1 por SCC de in-degree 0).
```

### Pontes e articulações (com id da aresta p/ multi-arestas)
```java
static int[] tin, lowb; static int tm; static List<int[]>[] gb;           // gb[u] = {v, idAresta}
static boolean[] bridge, art;                                             // bridge[id], art[u]
static void dfsB(int u, int pe) {
    tin[u] = lowb[u] = ++tm; int ch = 0;
    for (int[] e : gb[u]) {
        int v = e[0]; if (e[1] == pe) continue;
        if (tin[v] != 0) lowb[u] = Math.min(lowb[u], tin[v]);
        else { dfsB(v, e[1]); lowb[u] = Math.min(lowb[u], lowb[v]); ch++;
               if (lowb[v] > tin[u]) bridge[e[1]] = true;
               if (lowb[v] >= tin[u] && pe != -1) art[u] = true; }
    }
    if (pe == -1 && ch > 1) art[u] = true;
}
// chame dfsB(r, -1) para cada r com tin[r]==0.
```

### Euler (Hierholzer iterativo, DIRIGIDO)
```java
// Ciclo: in==out em todos e conexo. Caminho: 1 nó out-in=1 (início), 1 nó in-out=1 (fim). Não-dirigido: graus pares / exatamente 2 ímpares + marcar aresta por id.
static ArrayList<Integer> euler(int s, List<Integer>[] a) {
    int[] ptr = new int[a.length]; ArrayList<Integer> path = new ArrayList<>(); ArrayDeque<Integer> stack = new ArrayDeque<>();
    stack.push(s);
    while (!stack.isEmpty()) { int u = stack.peek(); if (ptr[u] < a[u].size()) stack.push(a[u].get(ptr[u]++)); else { path.add(u); stack.pop(); } }
    Collections.reverse(path); return path;          // válido se path.size() == m + 1
}
```
**Dicas:** componentes: `for u: if (!visited[u]) dfs(u)`. Teste `graph[i] != null` se algum nó 0 não foi inicializado (laço começa em 1).

---

## 6. Grafos II

### Dijkstra — meu padrão do preD4 (nós 1..n, `List<Node>[]`). Time O((V+E) log V) Space O(V+E)
```java
static int[] dijkstra(List<Node>[] graph, int start, int n) {
    int[] dist = new int[n + 1]; Arrays.fill(dist, Integer.MAX_VALUE); dist[start] = 0;
    PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));   // Node(from, to, distânciaAcumulada)
    pq.offer(new Node(-1, start, 0));   // `to` = nó, `weight` = distância acumulada, `from` sem uso
    while (!pq.isEmpty()) {
        Node current = pq.poll(); int node = current.to; int distance = current.weight;
        if (distance > dist[node]) continue;
        for (Node nb : graph[node]) {
            int newDist = distance + nb.weight;
            if (newDist < dist[nb.to]) { dist[nb.to] = newDist; pq.offer(new Node(node, nb.to, newDist)); }
        }
    }
    return dist;
}
// Pesos/distâncias grandes -> troque int por long (inclusive Node.weight). Nunca com pesos negativos.
// Dist "até t" a partir de todos: grafo INVERTIDO (addEdge(to,from)).
```

### Variante "caminho de maior gargalo" — exA5 / preA5 / exC5 (maximizar o mínimo da aresta)
```java
// PQ máxima. best[v] = maior capacidade mínima do caminho até v. Só segue se >= minElements (ex: lugares mínimos).
static int[] widest(List<Node>[] graph, int start, int n, int startCap, int minElements) {
    int[] best = new int[n + 1]; Arrays.fill(best, Integer.MIN_VALUE); best[start] = startCap;
    PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> Integer.compare(b.weight, a.weight)); pq.offer(new Node(-1, start, startCap));
    while (!pq.isEmpty()) {
        Node cur = pq.poll(); if (cur.weight < best[cur.to]) continue;
        for (Node nb : graph[cur.to]) {
            int nw = Math.min(cur.weight, nb.weight); if (nw < minElements) continue;
            if (nw > best[nb.to]) { best[nb.to] = nw; pq.offer(new Node(cur.to, nb.to, nw)); }
        }
    }
    return best;
}
// Estado extra (Complicated Traffic): nó = u*K + estado, ou "esperar até abrir" ao relaxar.
// Contar caminhos mínimos: cnt[s]=1; ao achar d[u]+w == d[v]: cnt[v]+=cnt[u] (mod); ao achar menor: cnt[v]=cnt[u].
// President and Roads (CF 567E): d1 de s, d2 de t no grafo invertido, D=d1[t]. Aresta (u,v,w) em TODO caminho mínimo se
//   d1[u]+w+d2[v]==D e cnt1[u]*cnt2[v]==cnt1[t] (confira com 2 mods). Senão custo p/ consertar: d1[u]+w+d2[v]-D+1 (só se < w).
```

### Bellman-Ford com ciclo negativo alcançável (High Score: maximizar => negue os pesos). Time O(V·E)
```java
// Usa a lista de ARESTAS (5.0C), nós 0..n-1 (ou aloque n+1 e use 1..n). d[v]=NEG => ilimitado. INF => inalcançável.
static long[] bellman(int n, Node[] edges, int s) {
    long INF = Long.MAX_VALUE / 4, NEG = -INF; long[] d = new long[n]; Arrays.fill(d, INF); d[s] = 0;
    for (int it = 0; it < 2 * n; it++) for (Node e : edges) {
        int u = e.from, v = e.to; if (d[u] == INF) continue;
        if (d[u] == NEG) d[v] = NEG;
        else if (d[u] + e.weight < d[v]) d[v] = it >= n - 1 ? NEG : d[u] + e.weight;
    }
    return d;
}
// High Score: max caminho 1->n com pesos NEGADOS; d[n]==NEG => "infinito". Ciclo negativo QUALQUER: d[]=0 em todos no início.
```

### Floyd-Warshall. Time O(V^3)
```java
static void floyd(long[][] d, int n) {      // d[i][i]=0; sem aresta = INF (Long.MAX_VALUE/4)
    for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
        if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
}
// Fecho transitivo: r[i][j] |= r[i][k] && r[k][j].  Minimax: d[i][j] = min(d[i][j], max(d[i][k], d[k][j])).
```

### Union-Find + Kruskal — meu exB5 (classe UnionFind com rank; ordena `Node` por weight)
```java
static class UnionFind {
    int[] parent, rank;
    UnionFind(int n) { parent = new int[n]; rank = new int[n]; for (int i = 0; i < n; i++) parent[i] = i; }
    int find(int x) { if (parent[x] != x) parent[x] = find(parent[x]); return parent[x]; }
    boolean union(int x, int y) {
        int rx = find(x), ry = find(y); if (rx == ry) return false;
        if (rank[rx] < rank[ry]) parent[rx] = ry; else if (rank[ry] < rank[rx]) parent[ry] = rx; else { parent[ry] = rx; rank[rx]++; }
        return true;
    }
}
// Kruskal: ordena por weight crescente = MST mínima (exB5 usava decrescente = máxima: comparator (a, b) -> b.weight - a.weight). n nós 0..n-1. Time O(E log E)
static long kruskal(int n, Node[] edges) {
    Arrays.sort(edges, Comparator.comparingInt(e -> e.weight)); UnionFind uf = new UnionFind(n); long sum = 0; int count = 0;
    for (Node e : edges) if (uf.union(e.from, e.to)) { sum += e.weight; if (++count == n - 1) break; }
    return count == n - 1 ? sum : -1;                // -1 = grafo desconexo ("impossivel" no exB5)
}
// Prim (graph = readWeighted, conexo, nós 1..n): PQ<Node> por weight; ao tirar e não visitado: visited, soma += weight, e empurra os vizinhos.
static long prim(List<Node>[] graph, int n) {
    boolean[] vis = new boolean[n + 1]; long sum = 0;
    PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight)); pq.offer(new Node(0, 1, 0));
    while (!pq.isEmpty()) { Node c = pq.poll(); if (vis[c.to]) continue; vis[c.to] = true; sum += c.weight; for (Node e : graph[c.to]) if (!vis[e.to]) pq.offer(e); }
    return sum;
}
// Edges in MST (CF 160D): agrupe arestas por MESMO peso. Em cada grupo: find(u)==find(v) => "none". Senão, multigrafo entre componentes (find) só com as do grupo:
//   PONTE nesse multigrafo => "any"; as demais => "at least one". Depois do grupo faça union de todas. (Pontes: seção 5, com id.)
```

### Max flow — meu exC6 (classe MaxFlow com Dinic: bfs de níveis + dfs com ptr). Book Club ≈ exC6
```java
static class MaxFlow {
    List<FEdge>[] graph; int[] level, ptr; int source, sink;
    @SuppressWarnings("unchecked")
    MaxFlow(int n, int source, int sink) { this.source = source; this.sink = sink; graph = new ArrayList[n]; for (int i = 0; i < n; i++) graph[i] = new ArrayList<>(); }
    void addEdge(int from, int to, int cap) {
        graph[from].add(new FEdge(to, graph[to].size(), cap));
        graph[to].add(new FEdge(from, graph[from].size() - 1, 0));
    }
    boolean bfs() {
        level = new int[graph.length]; Arrays.fill(level, -1);
        Queue<Integer> q = new LinkedList<>(); q.add(source); level[source] = 0;
        while (!q.isEmpty()) { int v = q.poll(); for (FEdge e : graph[v]) if (e.cap > 0 && level[e.to] == -1) { level[e.to] = level[v] + 1; q.add(e.to); } }
        return level[sink] != -1;
    }
    int dfs(int v, int pushed) {
        if (pushed == 0) return 0;
        if (v == sink) return pushed;
        for (; ptr[v] < graph[v].size(); ptr[v]++) {
            FEdge e = graph[v].get(ptr[v]);
            if (level[e.to] == level[v] + 1 && e.cap > 0) {
                int tr = dfs(e.to, Math.min(pushed, e.cap));
                if (tr > 0) { e.cap -= tr; graph[e.to].get(e.rev).cap += tr; return tr; }
            }
        }
        return 0;
    }
    int getMaxFlow() { int flow = 0; while (bfs()) { ptr = new int[graph.length]; int pushed; while ((pushed = dfs(source, Integer.MAX_VALUE)) != 0) flow += pushed; } return flow; }
}
// Uso (exC6): MaxFlow mf = new MaxFlow(2*p+2, 2*p, 2*p+1); mf.addEdge(...); mf.getMaxFlow() == p ? "YES" : "NO".
// Mais simples (preC6/preB6): Ford-Fulkerson só com dfs(visited) e flow acumulado: O(F·E), ok para capacidades 1 e fluxo pequeno.
// preB6 (nº de caminhos disjuntos em arestas, não-dirigido): addEdge nos dois sentidos com cap 1 e reversa também cap 1.
// Capacidade em NÓS: nó u -> u (in) e u+n (out) com aresta in->out de cap = capacidade. Corte mínimo = maxflow.
```
### Edmonds-Karp (Ford-Fulkerson com BFS, caminho mais curto) — mesmas `FEdge`. Time O(V·E²)
```java
static int edmondsKarp(List<FEdge>[] graph, int s, int t) {
    int flow = 0, n = graph.length;
    while (true) {
        int[] pv = new int[n], pe = new int[n]; Arrays.fill(pv, -1); pv[s] = s;
        Queue<Integer> q = new LinkedList<>(); q.add(s);
        while (!q.isEmpty() && pv[t] == -1) { int u = q.poll();
            for (int i = 0; i < graph[u].size(); i++) { FEdge e = graph[u].get(i); if (e.cap > 0 && pv[e.to] == -1) { pv[e.to] = u; pe[e.to] = i; q.add(e.to); } } }
        if (pv[t] == -1) break;                                                     // sem caminho aumentante
        int b = Integer.MAX_VALUE; for (int v = t; v != s; v = pv[v]) b = Math.min(b, graph[pv[v]].get(pe[v]).cap);   // gargalo
        for (int v = t; v != s; v = pv[v]) { FEdge e = graph[pv[v]].get(pe[v]); e.cap -= b; graph[v].get(e.rev).cap += b; }
        flow += b;
    }
    return flow;
}
// Ford-Fulkerson = qualquer caminho (dfs com visited, preC6): O(E·f). Edmonds-Karp = BFS. Dinic (exC6) = o mais rápido. Use graph = newFlowGraph(n) + addEdge (5.0D).
```

**Dicas:** arestas paralelas/laços permitidos? Distâncias estouram `int` → `long`. Não-dirigido = 2 arestas.

---

## 7. Complexidades (≈1e8 operações simples/s)
| Algoritmo | Tempo | Limite típico |
|---|---|---|
| Knapsack | O(n·W) | n·W ≤ ~1e7–1e8 |
| LIS | O(n log n) | n ≤ 1e5–1e6 |
| LCS/Edit | O(n·m) | ≤ ~5000² |
| DP intervalo | O(n³) | n ≤ ~400 |
| Bitmask | O(2ⁿ·n²) | n ≤ ~20 |
| BFS/DFS/Topo/SCC/Pontes | O(V+E) | até 1e6 |
| Dijkstra | O((V+E) log V) | E ~ 1e5–1e6 |
| Bellman-Ford | O(V·E) | V·E ≤ ~1e7 |
| Floyd | O(V³) | V ≤ ~400 |
| Kruskal | O(E log E) | |
| Dinic | O(V²E) / bip. O(E√V) | |

---

## 8. Bugs clássicos (2 min antes de submeter)
- `int` estoura (soma de distâncias, produtos, contagens) → `long`. `ex26` usa `Integer.MIN_VALUE` em `long`: cuidado ao somar nele.
- `INF` + peso estoura: `Long.MAX_VALUE/4` e teste `d[u]==INF` antes de relaxar.
- 0-based vs 1-based (aloque `n+1`). Teste limites do grid ANTES de indexar (`ni>=0 && ni<r ...`).
- Marcar `visited` ao ENFILEIRAR (não ao tirar) senão a BFS explode / repete.
- `dp` não resetado entre casos de teste (`Arrays.fill(row,-1)` dentro do loop de casos, como no ex27/ex29/ex33).
- Sentinela `-1` do memo que coincide com resposta válida.
- `br.readLine()` devolve `null` no EOF e `""` em linha vazia → NPE / token faltando: use o helper `ni()` da seção 1 se não tiver certeza do formato.
- Recursão funda → StackOverflow → Thread com stack grande.
- Esquecer `out.close()` (saída some!). Imprima exatamente o formato (ex35: `"Case #k: ..."`).
- Contagem mod: `% MOD` em toda soma/produto; subtração: `(x - y + MOD) % MOD`.

---

## 9. Meus vídeos / notas (myNotes/LINKS.md e KosarajuAlgorithim) — para rever rápido
| Tema | Onde na folha | Vídeo(s) |
|---|---|---|
| Dijkstra O(E + V log V) | 6 | youtube.com/watch?v=_lHSawdgXpI · v=bZkzH5x0SKU |
| Bellman-Ford O(V·E) (relaxa V-1 vezes; negativos, sem ciclo negativo) | 6 | v=9PHkk0UavIM · v=obWXjtg0L64 |
| Floyd-Warshall O(V³) (k fora, i, j dentro; `d[i][j] > d[i][k]+d[k][j]`) | 6 | v=4OQeCuLYj-4 |
| Kruskal O(E log E) (ordena + Union-Find) | 6 | v=71UQH7Pr9kU |
| Prim (PQ, arestas ligadas aos visitados) | 6 | v=Uj47dxYPow8 · v=cplfcGZmX7I |
| Ford-Fulkerson O(E·f) (grafo residual + aresta reversa) | 6 | v=LdOnanfc5TM · v=Xu8jjJnwvxE (código) · v=sT9dpVRKrQY (Java) · v=Tl90tNtKvxs · v=GOwt6cISaG4 |
| Edmonds-Karp O(V·E²) (BFS) | 6 | v=RppuJYwlcI8 · v=GiN3jRdgxU4 |
| Kosaraju (SCC) O(V+E) | 5 | v=QlGuaHT1lzA (+ caderno myNotes/KosarajuAlgorithim) |
| Caminho crítico (ES/EF, LS/LF, folga) | 4/5 | v=qEhBgNn6pYk · v=SLYW4nVejXM |
| Stable Marriage (Gale-Shapley) | fora do escopo provável | v=fudb8DuzQlM |
| Kadane (subarray máximo, ex21) | 3 | v=NUWAXbSlsws |
| Fenwick tree (ex22–ex25) | — | v=CWDQJGaN1gY |
| Heaps / Trie / Monotonic stack | — | ver myNotes/LINKS.md |
(prefixo de todos: `https://www.youtube.com/watch`)
