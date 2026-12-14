# CHEATSHEET — Contest #2 (DP I/II + Grafos I/II) — Java

**Sumário (procure pelo número):**
`0` Estratégia da prova · `1` Esqueleto Java + IO · `2` Reconhecer o problema (palavra-chave → técnica) ·
`3` DP I · `4` DP II · `5` Grafos I · `6` Grafos II · `7` Complexidades · `8` Bugs clássicos

---

## 0. Estratégia (3h30, 5 problemas x 100 pts, pontuação PARCIAL)
1. Primeiros 15 min: leia os 5 enunciados e as subtarefas. Ordene por facilidade.
2. Em cada problema, faça PRIMEIRO a subtarefa pequena (força bruta, limites baixos). Pontos rápidos.
3. Só depois a solução completa. Não passe mais de ~40 min travado num só problema.
4. Teste com o exemplo; depois com um caso mínimo (n=1) e um máximo (estoura tempo? estoura `int`?).
5. Faixas: 0–100 pts valem 0,30%/pt; 300–400 valem 0,20%/pt. Cada ponto cedo é o mais barato.

---

## 1. Esqueleto Java + IO rápido
```text
import java.io.*; import java.util.*;
public class Main {
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }
    static int ni() throws IOException { return Integer.parseInt(next()); }
    static long nl() throws IOException { return Long.parseLong(next()); }
    public static void main(String[] a) throws Exception {
        // recursão profunda (DFS em 1e5+ nós): rodar dentro de uma Thread com stack grande
        Thread t = new Thread(null, () -> { try { solve(); } catch (Exception e) { throw new RuntimeException(e); } }, "s", 1 << 28);
        t.start(); t.join();
    }
    static void solve() throws IOException {
        PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)));
        // ... código ...
        out.flush();
    }
}
```
**Dicas:** use `long` se valores > 2e9 (soma de pesos, contagens). `INF = Long.MAX_VALUE/4` (evita overflow ao somar).
Leitura até EOF: `String s; while((s=in.readLine())!=null)`. Múltiplos casos: ler `t` e fazer loop.
Direções grid: `static int[] dx={1,-1,0,0}, dy={0,0,1,-1};`

```java
static final long MOD = 1_000_000_007L;
static long pw(long b, long e, long m) { long r = 1; b %= m; while (e > 0) { if ((e & 1) == 1) r = r * b % m; b = b * b % m; e >>= 1; } return r; }
static long inv(long a) { return pw(a, MOD - 2, MOD); }          // inverso modular (MOD primo)
static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
```

---

## 2. Reconhecer o problema
| Pista no enunciado | Técnica | Seção |
|---|---|---|
| "menor/maior custo", escolhas com capacidade | Knapsack | 3 |
| subsequência crescente, "sequência em V/Wavio" | LIS (esq + dir) | 3 |
| duas strings, alinhar, transformar | LCS / Edit distance | 3 |
| juntar elementos adjacentes, ordem de operações | DP em intervalo `dp[i][j]` | 3 |
| "mínimo de inserções para palíndromo" | `n - LCS(s, reverse(s))` | 3 |
| n ≤ 20, subconjuntos, visitar todos | Bitmask | 4 |
| "quantas maneiras", módulo | DP de contagem | 4 |
| jogo 2 jogadores, jogam otimamente | DP de jogo (estado ganha/perde) | 4 |
| grafo sem ciclos, caminho longo/contagem | DP em DAG (ordem topológica / memo) | 4 |
| menor nº de passos, grid, sem pesos | BFS (multi-source se várias origens) | 5 |
| dependências, ordem, "lexicograficamente menor" | Ordenação topológica (Kahn + PQ) | 5 |
| ciclos mútuos, componentes "se alcançam" | SCC → condensação (DAG) | 5 |
| ponto/aresta cuja remoção desconecta | Articulações / pontes | 5 |
| percorrer todas as arestas uma vez | Euler | 5 |
| menor caminho, pesos ≥ 0 | Dijkstra | 6 |
| pesos negativos / ciclo positivo-negativo | Bellman-Ford | 6 |
| todos os pares, n ≤ 400 | Floyd-Warshall | 6 |
| conectar tudo com custo mínimo | Kruskal / Prim | 6 |
| emparelhar, atribuir, capacidades | Max flow (Dinic) | 6 |

---

## 3. DP I (clássica)
**Receita:** (1) defina o estado em palavras, (2) transição, (3) caso base, (4) ordem de preenchimento, (5) onde está a resposta.

### Knapsack 0/1 (e Book Shop). `dp[c]` = melhor valor com capacidade c
```java
// custo[i], val[i]; W capacidade. Itera c DECRESCENTE (cada item 1 vez). O(n*W)
static long knap01(int n, int W, int[] custo, long[] val) {
    long[] dp = new long[W + 1];
    for (int i = 0; i < n; i++) for (int c = W; c >= custo[i]; c--) dp[c] = Math.max(dp[c], dp[c - custo[i]] + val[i]);
    return dp[W];
}
// Ilimitado: c CRESCENTE. Com k cópias: divida k em potências de 2 (1,2,4,..,resto) -> vira itens 0/1.
// "Quantas maneiras de somar X": dp[0]=1; dp[c]+=dp[c-v] (moedas: loop externo nas moedas = combinações; loop externo em c = sequências).
```

### LIS O(n log n) e Wavio Sequence
```java
// tails[len-1] = menor final de uma subseq. crescente de tamanho len. Estrita: lower_bound; não-estrita: upper_bound
static int lis(int[] a) {
    int[] t = new int[a.length]; int len = 0;
    for (int x : a) { int p = Arrays.binarySearch(t, 0, len, x); if (p < 0) p = -p - 1; t[p] = x; if (p == len) len++; }
    return len;
}
// Wavio (sobe e desce, mesmo tamanho dos lados): L[i]=LIS terminando em i, R[i]=LDS começando em i (LIS do array invertido).
// resposta = max_i 2*min(L[i],R[i]) - 1.   L[i] pode ser O(n^2) simples: L[i]=1+max(L[j]: j<i, a[j]<a[i]).
```

### LCS e Edit distance (O(nm))
```java
static int lcs(String s, String t) {
    int[][] d = new int[s.length() + 1][t.length() + 1];
    for (int i = 1; i <= s.length(); i++) for (int j = 1; j <= t.length(); j++)
        d[i][j] = s.charAt(i - 1) == t.charAt(j - 1) ? d[i - 1][j - 1] + 1 : Math.max(d[i - 1][j], d[i][j - 1]);
    return d[s.length()][t.length()];
}
static int edit(String s, String t) {   // inserir/remover/trocar custo 1
    int n = s.length(), m = t.length(); int[][] d = new int[n + 1][m + 1];
    for (int i = 0; i <= n; i++) d[i][0] = i; for (int j = 0; j <= m; j++) d[0][j] = j;
    for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++)
        d[i][j] = Math.min(Math.min(d[i - 1][j], d[i][j - 1]) + 1, d[i - 1][j - 1] + (s.charAt(i - 1) == t.charAt(j - 1) ? 0 : 1));
    return d[n][m];
}
// String to Palindrome (mín. inserções): n - lcs(s, new StringBuilder(s).reverse().toString())
```

### DP em intervalo (Mixtures)
```java
// Mixtures: misturar adjacentes a,b -> cor (a+b)%100, fumaça a*b. Mín. fumaça total.
// dp[i][j] = min_k dp[i][k] + dp[k+1][j] + cor(i,k)*cor(k+1,j), cor(i,j) = soma(i..j)%100. O(n^3)
static long mixtures(int[] a) {
    int n = a.length; long[][] dp = new long[n][n]; int[] pre = new int[n + 1];
    for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
    for (int len = 2; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) {
        int j = i + len - 1; dp[i][j] = Long.MAX_VALUE;
        for (int k = i; k < j; k++)
            dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k + 1][j] + (long) ((pre[k + 1] - pre[i]) % 100) * ((pre[j + 1] - pre[k + 1]) % 100));
    }
    return dp[0][n - 1];
}
```
**Perfect Harmony / outros:** se o estado precisa de "último escolhido" ou "quantos usados", adicione uma dimensão. Se n é pequeno por dimensão, a tabela cabe em memória.

---

## 4. DP II (partições, jogos, DAG, contagem, busca)

### Bitmask: TSP / atribuição (n ≤ 20). `dp[mask][i]` = melhor custo tendo visitado `mask`, estando em i. O(2^n n^2)
```java
static long tsp(int n, long[][] w) {
    long INF = Long.MAX_VALUE / 4; long[][] dp = new long[1 << n][n];
    for (long[] r : dp) Arrays.fill(r, INF);
    dp[1][0] = 0;
    for (int m = 1; m < (1 << n); m++) for (int i = 0; i < n; i++) {
        if (dp[m][i] >= INF || (m >> i & 1) == 0) continue;
        for (int j = 0; j < n; j++) if ((m >> j & 1) == 0) dp[m | 1 << j][j] = Math.min(dp[m | 1 << j][j], dp[m][i] + w[i][j]);
    }
    long best = INF; for (int i = 0; i < n; i++) best = Math.min(best, dp[(1 << n) - 1][i] + w[i][0]);
    return best;
}
// Atribuição (i-ésima pessoa -> tarefa): dp[mask] com i = popcount(mask).  Subconjuntos de máscara: for(s=m;s>0;s=(s-1)&m)
```

### Partições / contagem (mod)
```java
// nº de formas de escrever n como soma de partes (ordem não importa): partes 1..n. O(n^2)
static long[] partitions(int n) {
    long[] dp = new long[n + 1]; dp[0] = 1;
    for (int p = 1; p <= n; p++) for (int s = p; s <= n; s++) dp[s] = (dp[s] + dp[s - p]) % MOD;
    return dp;
}
// Partir em k grupos: dp[i][j] = j*dp[i-1][j] + dp[i-1][j-1] (Stirling 2ª espécie). Football Teams: pense em quantos jogadores/times, "grupo atual", e qual ordem de escolha evita contar duas vezes.
// Contar sempre: defina uma ORDEM canônica (p.ex. partes crescentes) para não contar a mesma coisa duas vezes.
```

### Jogos (Chomp, Rock-Me-Not...)
```java
// Estado é GANHADOR se existe jogada para um estado PERDEDOR. Sem jogadas = perdedor (ou o inverso, leia a regra!).
// Chomp: estado = alturas das colunas (não-crescentes). Memo em HashMap<Long,Boolean> codificando o estado.
static HashMap<Long, Boolean> memo = new HashMap<>();
static boolean win(long state /* codifique o estado */) {
    Boolean c = memo.get(state); if (c != null) return c;
    boolean w = false;
    // for (cada jogada -> novo estado ns) if (!win(ns)) { w = true; break; }
    memo.put(state, w); return w;
}
// Misère/normal: confira quem perde ao não conseguir jogar. Para somas de jogos independentes: Sprague-Grundy (xor dos mex).
```

### DP em DAG / memo (busca com memoização)
```java
// Longest path num DAG (ou nº de caminhos): processe em ordem topológica reversa, ou memo DFS.
static int[] memoD; static ArrayList<Integer>[] dag;
static int longest(int u) {
    if (memoD[u] != -1) return memoD[u];
    int best = 0; for (int v : dag[u]) best = Math.max(best, 1 + longest(v));
    return memoD[u] = best;                 // para contar caminhos: soma em vez de max (mod)
}
// "This is the way" / grids: dp[i][j] vindo de (i-1,j),(i,j-1); Bridge Building: pontes não-cruzadas = LIS/LCS sobre pares.
```
**Dica geral de busca:** se DFS/backtracking repete estados, memoize `(posição, máscara/restante)`. Cuidado: `Boolean` null != false.

---

## 5. Grafos I

### Lista de adjacência + BFS (grid e multi-source)
```java
static ArrayList<Integer>[] mk(int n) { ArrayList<Integer>[] g = new ArrayList[n + 1]; for (int i = 0; i <= n; i++) g[i] = new ArrayList<>(); return g; }
static int[] bfs(ArrayList<Integer>[] g, int[] sources, int n) {      // multi-source: Ash Cloud (comece da fumaça)
    int[] d = new int[n + 1]; Arrays.fill(d, -1); ArrayDeque<Integer> q = new ArrayDeque<>();
    for (int s : sources) { d[s] = 0; q.add(s); }
    while (!q.isEmpty()) { int u = q.poll(); for (int v : g[u]) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
    return d;
}
// Grid: codifique (x,y) como x*C+y OU use int[]{x,y}. Teste limites ANTES de indexar: 0<=nx<R && 0<=ny<C.
// 0-1 BFS: deque; peso 0 -> addFirst, peso 1 -> addLast.   Slash Maze: cada célula vira 2 nós, ou expanda a célula em 2x2.
// Magic Squares (estados): BFS sobre estados (string/long codificado) com HashMap/HashSet de visitados.
```

### Ordenação topológica (Kahn) — Rare Order: lexicográfico mínimo com PQ
```java
// Retorna a ordem, ou null se há ciclo. Com PriorityQueue pega o menor rótulo disponível.
static int[] topo(ArrayList<Integer>[] g, int n) {          // nós 0..n-1
    int[] in = new int[n]; for (int u = 0; u < n; u++) for (int v : g[u]) in[v]++;
    PriorityQueue<Integer> pq = new PriorityQueue<>();
    for (int i = 0; i < n; i++) if (in[i] == 0) pq.add(i);
    int[] ord = new int[n]; int k = 0;
    while (!pq.isEmpty()) { int u = pq.poll(); ord[k++] = u; for (int v : g[u]) if (--in[v] == 0) pq.add(v); }
    return k == n ? ord : null;
}
// Rare Order: compare palavras consecutivas, no 1º caractere diferente crie aresta c1 -> c2. Só letras que aparecem. Se nenhuma aresta... qualquer ordem lex.
```

### SCC (Tarjan) — Coin Collector: condense e faça DP no DAG
```java
static int[] idx, low, comp; static boolean[] on; static int timer, nc; static ArrayDeque<Integer> stk = new ArrayDeque<>(); static ArrayList<Integer>[] adj;
static void tarjan(int u) {
    idx[u] = low[u] = ++timer; stk.push(u); on[u] = true;
    for (int v : adj[u]) { if (idx[v] == 0) { tarjan(v); low[u] = Math.min(low[u], low[v]); } else if (on[v]) low[u] = Math.min(low[u], idx[v]); }
    if (low[u] == idx[u]) { int v; do { v = stk.pop(); on[v] = false; comp[v] = nc; } while (v != u); nc++; }
}
// init: idx=new int[n+1]; low=..; comp=..; on=new boolean[n+1]; chame tarjan(u) para todo u com idx[u]==0.
// IMPORTANTE: os comp saem em ORDEM TOPOLÓGICA REVERSA (comp 0 é "sumidouro"). Aresta u->v com comp[u]!=comp[v] => comp[u] > comp[v].
// Coin Collector: valor do comp = mín. das moedas (se o enunciado pede "mínimo de moedas para pegar tudo"= nº de comps com in-degree 0 na condensação, e some o mínimo de cada um).
```

### Pontes e articulações (lowlink), com multi-arestas via id
```java
static int[] tin, lowb; static int tm; static ArrayList<int[]>[] ga;      // ga[u] = {v, idDaAresta}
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
    if (pe == -1 && ch > 1) art[u] = true;            // raiz: articulação se tem >1 filho DFS
}
// chame dfsB(r,-1) para cada r com tin[r]==0.
```

### Euler (Hierholzer iterativo, grafo DIRIGIDO)
```java
// Existe ciclo Euleriano: in==out em todo nó e arestas conectadas. Caminho: exatamente 1 nó com out-in=1 (início) e 1 com in-out=1 (fim).
// Não-dirigido: todos graus pares (ciclo) ou exatamente 2 ímpares (caminho); precisa marcar aresta usada por id.
static ArrayList<Integer> euler(int s, ArrayList<Integer>[] a) {
    int[] ptr = new int[a.length]; ArrayList<Integer> path = new ArrayList<>(); ArrayDeque<Integer> st = new ArrayDeque<>();
    st.push(s);
    while (!st.isEmpty()) { int u = st.peek(); if (ptr[u] < a[u].size()) st.push(a[u].get(ptr[u]++)); else { path.add(u); st.pop(); } }
    Collections.reverse(path); return path;          // confira path.size() == m+1
}
```
**Dicas Grafos I:** DFS recursiva em n grande → Thread com stack (seção 1). Componentes conexos: loop `for u: if !vis[u] dfs(u)`. Ciclo em dirigido: cores 0/1/2 ou Kahn (k<n).

---

## 6. Grafos II

### Dijkstra (pesos ≥ 0). O((n+m) log n)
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
// NUNCA use com pesos negativos. Grafo invertido (arestas viradas) + Dijkstra = distâncias "até t" a partir de todos.
// Estado extra (Complicated Traffic): nó = (cidade, estado) -> d[u*K+estado]; ou custo depende do tempo: espere até abrir.
// Contar caminhos mínimos: cnt[s]=1; ao relaxar igual (d[u]+w==d[v]) faça cnt[v]+=cnt[u] (mod).
// President and Roads (CF 567E): d1 de s, d2 de t no grafo invertido. D=d1[t]. Aresta (u,v,w) está em TODO caminho mínimo se
//   d1[u]+w+d2[v]==D e cnt1[u]*cnt2[v]==cnt1[t] (compare com 2 mods). Senão, o custo para "consertar" é d1[u]+w+d2[v]-D+1 (reduzir w); só vale se w-isso >= 1.
```

### Bellman-Ford com ciclo negativo alcançável (High Score: maximize => use pesos NEGADOS)
```java
// d[v]=NEG => v alcançável a partir de um ciclo negativo (valor ilimitado). INF => inalcançável. nós 0..n-1
static long[] bellman(int n, int m, int[] eu, int[] ev, long[] ew, int s) {
    long INF = Long.MAX_VALUE / 4, NEG = -INF; long[] d = new long[n]; Arrays.fill(d, INF); d[s] = 0;
    for (int it = 0; it < 2 * n; it++) for (int i = 0; i < m; i++) {
        int u = eu[i], v = ev[i]; if (d[u] == INF) continue;
        if (d[u] == NEG) d[v] = NEG;
        else if (d[u] + ew[i] < d[v]) d[v] = it >= n - 1 ? NEG : d[u] + ew[i];
    }
    return d;
}
// High Score: max caminho 1->n com ciclo positivo alcançável E que alcança n => resposta infinita (-1). Negar pesos e checar d[n]==NEG.
// O ciclo só importa se está NO CAMINHO 1->n: o loop acima já propaga NEG só a partir de nós alcançáveis de s, mas confirme que n é alcançável a partir do ciclo (propagação 2n iterações faz isso).
// Detectar ciclo negativo QUALQUER: d inicial 0 para todos.
```

### Floyd-Warshall O(n^3)
```java
static void floyd(long[][] d, int n) {      // d[i][i]=0, d[i][j]=INF sem aresta (use INF/4)
    for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
        if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
}
// Fecho transitivo: boolean r[i][j] |= r[i][k] && r[k][j]. Minimax (menor "maior aresta"): d[i][j]=min(d[i][j], max(d[i][k],d[k][j])).
```

### DSU + Kruskal + Prim
```java
static int[] p;
static int find(int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }
static boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; p[a] = b; return true; }
// Kruskal: ordene arestas {w,u,v} por w; para cada: if union(u,v) -> soma += w. O(m log m)
static long kruskal(int n, int[][] edges) {
    p = new int[n + 1]; for (int i = 0; i <= n; i++) p[i] = i;
    Arrays.sort(edges, (a, b) -> Integer.compare(a[0], b[0])); long sum = 0;
    for (int[] e : edges) if (union(e[1], e[2])) sum += e[0];
    return sum;
}
// Prim: Dijkstra-like com PQ de {peso, nó}, marcando visitados; soma o peso ao tirar da PQ.
// Edges in MST (CF 160D): processe arestas por GRUPO de mesmo peso. Para cada grupo: aresta com find(u)==find(v) => "none".
//   Senão, monte um multigrafo entre componentes (find) só com as do grupo; as que são PONTE nesse multigrafo => "any"; as outras => "at least one".
//   Depois do grupo, faça union de todas. (Pontes: seção 5, com id para multi-arestas.)
```

### Max flow — Dinic O(V²E), e emparelhamento bipartido (Book Club)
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
// Uso: initFlow(N, M); addE(u,v,c); maxflow(S,T).  Arestas em pares: e e e^1 (reversa).
// BIPARTIDO (Book Club): source->esquerda (cap 1), esquerda->direita (cap 1 por par válido), direita->sink (cap 1). maxflow = emparelhamento máximo.
// Ciclos/cobertura (cada nó em exatamente 1 ciclo): divida nó em in/out e faça emparelhamento perfeito (pode ser o caso do Book Club — LEIA o enunciado).
// Capacidade em NÓS: nó vira in->out com cap = capacidade do nó. Corte mínimo = maxflow.
```
**Dicas Grafos II:** arestas paralelas e laços são permitidos? leia. Distâncias podem estourar `int`: use `long`. Grafo não-dirigido = duas arestas.

---

## 7. Complexidades (limite ~1e8 operações simples / segundo)
| Algoritmo | Tempo |
|---|---|
| Knapsack | O(n·W) |
| LIS | O(n log n) |
| LCS/Edit | O(n·m) |
| DP intervalo | O(n³) (n≤~400) |
| Bitmask | O(2ⁿ·n²) (n≤~20) |
| BFS/DFS/Topo/SCC/Pontes | O(V+E) |
| Dijkstra | O((V+E) log V) |
| Bellman-Ford | O(V·E) |
| Floyd | O(V³) (V≤~400) |
| Kruskal | O(E log E) |
| Dinic (bipartido) | ~O(E√V) |

---

## 8. Bugs clássicos (releia 2 min antes de submeter)
- `int` estoura: somas de distâncias, produtos, contagens → `long`.
- `INF` somado a peso positivo estoura: use `Long.MAX_VALUE/4` e teste `d[u]==INF` antes de relaxar.
- Índices 0-based vs 1-based (aloque `n+1`).
- Dijkstra não aceita negativos; BFS só vale sem pesos.
- Esqueceu de resetar arrays/`memo` entre casos de teste.
- `readLine()` null no fim / linhas em branco: use `next()` com tokenizer.
- Recursão profunda → StackOverflow → rode em Thread com stack.
- Saída: use `PrintWriter` e dê `flush()`; imprima exatamente o formato (espaços, "-1", "NO", etc.).
- Memo `Boolean`/`int` com valor sentinela que coincide com resposta válida (use -1 só se resposta ≥ 0).
- DP de contagem: `% MOD` em TODA soma e produto; subtração → `(x - y + MOD) % MOD`.
