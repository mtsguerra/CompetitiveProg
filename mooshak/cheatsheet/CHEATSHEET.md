# CHEATSHEET — Contest #2 (DP I/II + Grafos I/II) — Java, no MEU estilo

**Sumário:** `0` Estratégia · `1` Meu esqueleto + IO · `2` Pista → técnica · `3` DP I · `4` DP II · `5` Grafos I · `6` Grafos II · `7` Complexidades · `8` Bugs

**Meu estilo (tirado dos ex21–ex41):** `class exNN`, `StreamTokenizer` (números) ou `BufferedReader`+`StringTokenizer` (linhas/grid/strings),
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

## 1. Meu esqueleto + IO
```text
import java.io.*;
import java.util.*;

class exNN {
    /**
     * Ideia: ...
     * Time: O(...)  Space: O(...)
     */
    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        PrintWriter out = new PrintWriter(System.out);
        in.nextToken(); int cases = (int) in.nval;
        for (int z = 0; z < cases; z++) {
            in.nextToken(); int n = (int) in.nval;
            // ...
            out.println(ans);
        }
        out.close();
    }
}
// Linhas/grid/strings com espaço: BufferedReader br + StringTokenizer st = new StringTokenizer(br.readLine()); st.nextToken()  (ex34, ex35, ex40)
// StreamTokenizer: números viram double (ok até ~9e15). Palavras: in.nextToken(); String s = in.sval;  (ex29, ex24).
//   NÃO use para linhas de grid com '#' '.' (ele trata '#' como token estranho) -> BufferedReader.
// Recursão muito funda (>~1e4 níveis, DFS em 1e5 nós): rodar solve() dentro de new Thread(null, runnable, "s", 1<<28).
```
```java
static final long MOD = 1_000_000_007L;
static long pw(long b, long e, long m) { long r = 1; b %= m; while (e > 0) { if ((e & 1) == 1) r = r * b % m; b = b * b % m; e >>= 1; } return r; }
static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
static int[] dx = {1, -1, 0, 0}, dy = {0, 0, 1, -1};     // 4 direções (em vez do switch gigante do ex34)
```
**Constantes:** `long INF = Long.MAX_VALUE / 4` (soma sem estourar). `Integer.MAX_VALUE` só se nunca somar nele.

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

---

## 5. Grafos I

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
// ex34: BFS que só anda em '#' (terra) pintando visited=false e guardando a linha mais longe por coluna.
// 0-1 BFS: deque; aresta peso 0 -> addFirst, peso 1 -> addLast.   Slash Maze: cada célula vira 2 triângulos / expanda em 3x3.
```

### BFS em estados — ex41 (Magic Squares: string do estado, `HashMap<String,String>` guarda o caminho)
```java
// visited.put(s, path). Gera vizinhos aplicando operações; if (!visited.containsKey(nxt)) {visited.put(nxt, path+"A"); q.add(nxt);}
// BFS por ordem das operações A,B,C dá o caminho lexicograficamente menor entre os mais curtos.
// Estados 8!=40320: ok. Se n grande, codifique em long/int em vez de String.
```

### Ordenação topológica (Kahn) — ex39 (Rare Order)
```java
// ex39: compara palavras consecutivas; 1º char diferente -> aresta. Time O(V+E). ABAIXO: versão em arrays, com PQ p/ lexicográfico.
static int[] topo(ArrayList<Integer>[] g, int n) {          // devolve null se tem ciclo
    int[] in = new int[n]; for (int u = 0; u < n; u++) for (int v : g[u]) in[v]++;
    PriorityQueue<Integer> pq = new PriorityQueue<>();      // troque por ArrayDeque se qualquer ordem serve
    for (int i = 0; i < n; i++) if (in[i] == 0) pq.add(i);
    int[] ord = new int[n]; int k = 0;
    while (!pq.isEmpty()) { int u = pq.poll(); ord[k++] = u; for (int v : g[u]) if (--in[v] == 0) pq.add(v); }
    return k == n ? ord : null;
}
// Rare Order: só letras presentes; se palavra A é prefixo de B (A antes) ok; se B é prefixo de A -> inválido. HashSet<Character> evita aresta dupla (conta in-degree 1x).
```

### SCC (Tarjan) — Coin Collector
```java
static int[] idx, low, comp; static boolean[] on; static int timer, nc; static ArrayDeque<Integer> stk = new ArrayDeque<>(); static ArrayList<Integer>[] adj;
static void tarjan(int u) {
    idx[u] = low[u] = ++timer; stk.push(u); on[u] = true;
    for (int v : adj[u]) { if (idx[v] == 0) { tarjan(v); low[u] = Math.min(low[u], low[v]); } else if (on[v]) low[u] = Math.min(low[u], idx[v]); }
    if (low[u] == idx[u]) { int v; do { v = stk.pop(); on[v] = false; comp[v] = nc; } while (v != u); nc++; }
}
// init: idx=new int[n+1]; low=new int[n+1]; comp=new int[n+1]; on=new boolean[n+1]; for u: if (idx[u]==0) tarjan(u);
// comp sai em ORDEM TOPOLÓGICA REVERSA (comp 0 = sumidouro): aresta u->v entre comps => comp[u] > comp[v].
// Coin Collector (pegar moedas de menor "qualidade"?): leia o enunciado; padrão = condensar e contar comps com in-degree 0 (+ valor mínimo de cada).
```

### Pontes e articulações (com id da aresta p/ multi-arestas)
```java
static int[] tin, lowb; static int tm; static ArrayList<int[]>[] ga;      // ga[u] = {v, idAresta}
static boolean[] bridge, art;                                             // bridge[id], art[u]
static void dfsB(int u, int pe) {
    tin[u] = lowb[u] = ++tm; int ch = 0;
    for (int[] e : ga[u]) {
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
static ArrayList<Integer> euler(int s, ArrayList<Integer>[] a) {
    int[] ptr = new int[a.length]; ArrayList<Integer> path = new ArrayList<>(); ArrayDeque<Integer> st = new ArrayDeque<>();
    st.push(s);
    while (!st.isEmpty()) { int u = st.peek(); if (ptr[u] < a[u].size()) st.push(a[u].get(ptr[u]++)); else { path.add(u); st.pop(); } }
    Collections.reverse(path); return path;          // válido se path.size() == m + 1
}
```
**Dicas:** grafo `ArrayList<Integer>[] g = new ArrayList[n+1]; for i: g[i] = new ArrayList<>();` (precisa `@SuppressWarnings("unchecked")`, só warning). Componentes: `for u: if (!vis[u]) dfs(u)`.

---

## 6. Grafos II

### Dijkstra (pesos ≥ 0). Time O((V+E) log V) Space O(V+E)
```java
static ArrayList<int[]>[] g;      // g[u] = {v, w}
static long[] dijkstra(int s, int n) {
    long INF = Long.MAX_VALUE / 4; long[] d = new long[n + 1]; Arrays.fill(d, INF); d[s] = 0;
    PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0])); pq.add(new long[]{0, s});
    while (!pq.isEmpty()) {
        long[] c = pq.poll(); int u = (int) c[1]; if (c[0] > d[u]) continue;
        for (int[] e : g[u]) if (d[u] + e[1] < d[e[0]]) { d[e[0]] = d[u] + e[1]; pq.add(new long[]{d[e[0]], e[0]}); }
    }
    return d;
}
// Nunca com pesos negativos. Dist "até t": grafo invertido. Estado extra (Complicated Traffic): nó = u*K + estado, ou "esperar até abrir" ao relaxar.
// Contar caminhos mínimos: cnt[s]=1; ao achar d[u]+w == d[v] faz cnt[v]+=cnt[u] (mod), ao achar menor: cnt[v]=cnt[u].
// President and Roads (CF 567E): d1 de s, d2 de t no grafo invertido, D=d1[t]. Aresta (u,v,w) em TODO caminho mínimo se
//   d1[u]+w+d2[v]==D e cnt1[u]*cnt2[v]==cnt1[t] (confira com 2 mods). Senão custo p/ consertar: d1[u]+w+d2[v]-D+1 (só se < w).
```

### Bellman-Ford com ciclo negativo alcançável (High Score: maximizar => negue os pesos)
```java
// d[v]=NEG => ilimitado (alcança ciclo negativo). INF => inalcançável. Nós 0..n-1. Time O(V*E)
static long[] bellman(int n, int m, int[] eu, int[] ev, long[] ew, int s) {
    long INF = Long.MAX_VALUE / 4, NEG = -INF; long[] d = new long[n]; Arrays.fill(d, INF); d[s] = 0;
    for (int it = 0; it < 2 * n; it++) for (int i = 0; i < m; i++) {
        int u = eu[i], v = ev[i]; if (d[u] == INF) continue;
        if (d[u] == NEG) d[v] = NEG;
        else if (d[u] + ew[i] < d[v]) d[v] = it >= n - 1 ? NEG : d[u] + ew[i];
    }
    return d;
}
// High Score: max caminho 1->n; se d[n]==NEG (com pesos negados) => "infinito" (-1). Só conta ciclo que está num caminho s->...->n: o loop propaga NEG a partir de nós alcançáveis; confira d[n].
// Ciclo negativo QUALQUER: d[]=0 em todos no início.
```

### Floyd-Warshall. Time O(V^3)
```java
static void floyd(long[][] d, int n) {      // d[i][i]=0; sem aresta = INF (Long.MAX_VALUE/4)
    for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
        if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
}
// Fecho transitivo: r[i][j] |= r[i][k] && r[k][j].  Minimax: d[i][j] = min(d[i][j], max(d[i][k], d[k][j])).
```

### DSU + Kruskal + Prim
```java
static int[] p;
static int find(int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }
static boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; p[a] = b; return true; }
static long kruskal(int n, int[][] edges) {          // edges[i] = {w, u, v}. Time O(E log E)
    p = new int[n + 1]; for (int i = 0; i <= n; i++) p[i] = i;
    Arrays.sort(edges, (a, b) -> Integer.compare(a[0], b[0])); long sum = 0;
    for (int[] e : edges) if (union(e[1], e[2])) sum += e[0];
    return sum;
}
static long prim(ArrayList<int[]>[] gp, int n) {      // gp[u] = {v, w}, conexo, nós 1..n
    boolean[] vis = new boolean[n + 1]; long sum = 0;
    PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1])); pq.add(new int[]{1, 0});
    while (!pq.isEmpty()) { int[] c = pq.poll(); if (vis[c[0]]) continue; vis[c[0]] = true; sum += c[1]; for (int[] e : gp[c[0]]) if (!vis[e[0]]) pq.add(e); }
    return sum;
}
// Edges in MST (CF 160D): agrupe arestas por MESMO peso. Em cada grupo: find(u)==find(v) => "none". Senão, multigrafo entre componentes (find) só com as do grupo:
//   PONTE nesse multigrafo => "any"; as demais => "at least one". Depois do grupo faça union de todas. (Pontes: seção 5, com id.)
```

### Max flow — Dinic (Book Club). Time O(V^2 E); bipartido ~ O(E sqrt V)
```java
static int[] head, nxt, to, lvl, itr; static long[] cap; static int ec;
static void initFlow(int n, int maxE) { head = new int[n]; Arrays.fill(head, -1); nxt = new int[maxE * 2]; to = new int[maxE * 2]; cap = new long[maxE * 2]; lvl = new int[n]; itr = new int[n]; ec = 0; }
static void addE(int u, int v, long c) { to[ec] = v; cap[ec] = c; nxt[ec] = head[u]; head[u] = ec++; to[ec] = u; cap[ec] = 0; nxt[ec] = head[v]; head[v] = ec++; }
static boolean bfsF(int s, int t) {
    Arrays.fill(lvl, -1); lvl[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s);
    while (!q.isEmpty()) { int u = q.poll(); for (int e = head[u]; e >= 0; e = nxt[e]) if (cap[e] > 0 && lvl[to[e]] < 0) { lvl[to[e]] = lvl[u] + 1; q.add(to[e]); } }
    return lvl[t] >= 0;
}
static long dfsF(int u, int t, long f) {
    if (u == t) return f;
    for (; itr[u] >= 0; itr[u] = nxt[itr[u]]) { int e = itr[u];
        if (cap[e] > 0 && lvl[to[e]] == lvl[u] + 1) { long r = dfsF(to[e], t, Math.min(f, cap[e])); if (r > 0) { cap[e] -= r; cap[e ^ 1] += r; return r; } } }
    return 0;
}
static long maxflow(int s, int t) {
    long fl = 0; while (bfsF(s, t)) { System.arraycopy(head, 0, itr, 0, head.length); long f; while ((f = dfsF(s, t, Long.MAX_VALUE)) > 0) fl += f; } return fl;
}
// Uso: initFlow(N, M); addE(u,v,c); maxflow(S,T). Aresta e e e^1 = reversa.
// BIPARTIDO: source->esquerda (1), esquerda->direita (1) por par válido, direita->sink (1). maxflow = emparelhamento máximo.
// Capacidade em NÓS: divida u em in/out com aresta in->out de cap = capacidade. Corte mínimo = maxflow.
// Book Club (leia!): se cada pessoa dá e recebe 1 livro => emparelhamento perfeito em grafo bipartido (out_i -> in_j); fluxo = n?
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
- StreamTokenizer: `in.nval` é `double`; strings com `#`/`.` usar `BufferedReader` (ex34/ex40/ex35).
- Recursão funda → StackOverflow → Thread com stack grande.
- Esquecer `out.close()` (saída some!). Imprima exatamente o formato (ex35: `"Case #k: ..."`).
- Contagem mod: `% MOD` em toda soma/produto; subtração: `(x - y + MOD) % MOD`.
