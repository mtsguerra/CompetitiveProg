# CHEATSHEET — Contest #2 (DP I · DP II · Grafos I · Grafos II) — no MEU estilo

**Sumário:** `0` Como usar na prova · `1` Esqueleto, IO, `Node` e grafos ·
`2` Pista → modelo · **`3` PREVISÕES: 16 modelos + o que mudar** ·
`4` DP I (PC026–031) · `5` DP II (PC033–037) · `6` Grafos I (PC038–043) ·
`7` Grafos II (PC044–047) · `8` Templates extra · `9` Bugs + complexidades

**Como esta folha funciona:** todo problema da lista tem a **solução completa** (seções 4–7),
compilada e testada com os exemplos do enunciado, no meu estilo (`BufferedReader` + `next()`,
`dp` top-down cheio de `-1`, `Node(from, to, weight)`, Javadoc com ideia + complexidade).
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

    static int[] dx = {1, -1, 0, 0};                    // 4 directions of a grid
    static int[] dy = {0, 0, 1, -1};

    /**
     * Idea: ...
     * Time: O(...)   Space: O(...)
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        int n = Integer.parseInt(next());
        // ...
        out.close();                                    // without this nothing is printed!
    }
}
```
**Leitura:** palavra/linha de grid sem espaços → `next()` (ou `next().toCharArray()`).
Linha com espaços → `in.readLine()`. Até EOF: `while ((line = in.readLine()) != null)`.
Vários casos: `int cases = Integer.parseInt(next()); for (int z = 0; z < cases; z++){ ... }`.
**Recursão funda** (≥ 1e4 níveis: DFS em grafo grande): rode tudo numa Thread (ver PC043).

**Grafos — sempre leio as arestas numa `ArrayList<Node> edges` e construo o que precisar:**
```java
// neighbors WITHOUT weight (BFS / DFS / Kahn / SCC). Rooms 1..n (0..n-1: i = 0; i < n)
HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
for (int i = 1; i <= nRooms; i++){
    map.put(i, new HashSet<>());                        // ALL rooms, or get() gives null
}
for (Node edge : edges){
    map.get(edge.from).add(edge.to);
    // undirected: map.get(edge.to).add(edge.from);
    // reversed graph: reversed.get(edge.to).add(edge.from);
}

// neighbors WITH weight (Dijkstra) — as in ex45
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms, ArrayList<Node> edges, boolean directed){
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    for (int i = 0; i <= nRooms; i++) graph.put(i, new ArrayList<>());   // works for 0..n and 1..n
    for (Node edge : edges){
        graph.get(edge.from).add(edge);
        if (!directed) graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
    }
    return graph;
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
| grid: contar regiões, "estados", lagos, ilhas, ciclos | M9 | PC038 / PC042 |
| grid: menor nº de passos, espalhar, várias fontes | M9 | PC040 |
| puzzle, configurações, "menor nº de movimentos" + sequência | M10 | PC041 |
| ordem a partir de comparações, dependências, pré-requisitos | M11 | PC039 |
| ciclos dirigidos, "pode voltar", coletar valores no caminho | M12 | PC043 |
| menor custo, pesos ≥ 0 (grid ou grafo) | M13 | PC044 |
| gargalo (maximizar o mínimo) / orçamento K de "melhorias" | M13 | PC045 |
| pesos negativos, "arbitrariamente grande", ciclo | M14 | PC046 |
| emparelhar, todos recebem, capacidades, caminhos disjuntos | M15 | PC047 |
| conectar tudo com custo mínimo, "aresta em alguma/toda MST" | M16 | seção 8 |

---

## 3. PREVISÕES — o que deve cair e o que mudar no modelo
> O contest usa os **mesmos temas** dos conjuntos #6–#9. O mais provável: problemas **iguais ou
> variações** destes. Cada modelo diz a **base** (solução completa nas seções 4–7) e, para cada
> variação provável, **as linhas que mudam**. Se não estiver aqui: fluxograma no fim desta seção.

### M1 — Duas sequências: tomar/pular (base PC026; strings: PC029, `lcs`/`edit` na seção 8)
| Variação | O que mudar |
|---|---|
| maior subsequência comum (números ou chars) | `takeBoth = dp[i-1][j-1] + 1` só se `a[i-1]==b[j-1]`; `dp` começa em 0 |
| soma dos produtos podendo ter **zero** pares | `dp` começa em **0** (não `MIN_VALUE`); tire o `Math.max(currentProduct, ...)` |
| **mínimo** em vez de máximo | troque `max`→`min` e `MIN_VALUE`→`MAX_VALUE` (cuidado ao somar) |
| **exatamente K** pares | estado ganha `c`: `dp[c][i][j]` (é o **TREINO 1**: faça sem olhar) |
| transformar A em B (inserir/remover/trocar) | `edit` (seção 8) |
| palíndromo com inserir/remover/trocar | PC029 sem mudar nada; **só inserções** → `n - lcs(s, reverso)` |
| palíndromo só com remoções | igual a "só inserções" (mesmo número) |

### M2 — DP em intervalo (base PC027)
`aux(i, j)` = melhor custo para resolver `[i..j]`; tente todo `k` como **última** operação.
| Variação | O que mudar |
|---|---|
| multiplicação de matrizes (`p0..pn`) | sem prefixo; custo `p[i] * p[k+1] * p[j+1]` |
| cortar vara em posições dadas | junte `0` e `L` às posições; `j - i < 2 → 0`; `k` de `i+1` a `j-1`: `aux(i,k) + aux(k,j) + pos[j] - pos[i]` |
| maximizar | `Long.MIN_VALUE` e `>` no `if` |
| custo de juntar = soma dos dois lados (não mod) | tire o `% 100`; `left + right` em vez de `left * right` |
| partir string em palíndromos (mínimo de cortes) | `aux(i,j) = 0` se `s[i..j]` palíndromo, senão `1 + min(aux(i,k) + aux(k+1,j))` |
| `n ≤ 100` com vários casos | `dp` **novo** dentro do laço de casos (já está) |

### M3 — LIS (base PC028)
`getMaxSeqAsc(nums, reverse)` dá, para cada `i`, o tamanho da maior subsequência estritamente crescente que **termina** em `i`.
| Variação | O que mudar |
|---|---|
| só a maior crescente | resposta = máximo de `getMaxSeqAsc(nums, false)` |
| bitônica (lados de tamanho diferente) | `max(left[k] + right[k] - 1)` em vez de `2*min - 1` |
| **não-estrita** (`≤`) | na busca: `if (toCompare <= curr) left = mid + 1;` e apague o `else`/`break` |
| decrescente | rode em `-nums[i]` |
| soma máxima (n ≤ ~5000) | O(n²): `best[i] = a[i] + max(best[j] : j < i, a[j] < a[i])` |
| pares (a, b): "caixas/envelopes" | ordene por `a` crescente e, com `a` igual, `b` **decrescente**; LIS em `b` |

### M4 — Mochila e moedas (base PC031; moedas na seção 8)
| Variação | O que mudar |
|---|---|
| 0/1 (1 cópia de cada) | sem o laço de bundles: só `for (w = budget; w >= price; w--)` |
| ilimitado | `for (w = price; w <= budget; w++)` (**crescente**) |
| exatamente W (não "no máximo") | `dp` cheio de `-INF`, `dp[0] = 0`; resposta `dp[W]` |
| mínimo de moedas (limitadas / ilimitadas) | `minCoinsBounded` / `minCoinsUnbounded` (seção 8) |
| **PC030** (pagar + troco) | `pay = minCoinsBounded`, `change = minCoinsUnbounded`, `min(pay[t] + change[t - preço])` |
| quantas formas (ordem não importa) | `dp[0] = 1`; moeda por **fora**, `w` crescente, `dp[w] += dp[w - c]` (mod) |
| quantas formas (ordem importa) | `w` por **fora**, moeda por dentro |
| `n` e `W` grandes, valores pequenos | troque os papéis: `dp[valor]` = menor preço |

### M5 — Contagem com estado (base PC033)
Estado = o que preciso saber para continuar (contadores + de quem é a vez). Base = `1` se terminou certo.
| Variação | O que mudar |
|---|---|
| módulo `1e9+7` | `acc = (acc + solve(...)) % MOD` |
| A pode ter **no máximo d** a mais que B | `limit = Math.min(maxSeq, half - alice)` e checar `alice + i - bob <= d` |
| sem limite de seguidos | `maxSeq = half` |
| contar strings/sequências com restrição local | estado = `(posição, último símbolo, quantos iguais seguidos)` |
| contar caminhos num grid com obstáculos | `dp[i][j] = dp[i-1][j] + dp[i][j-1]` (0 no obstáculo) |

### M6 — Escolher k itens com espaçamento (base PC034, função `rec`)
`rec(b, c)` = custo mínimo para colocar `b` itens a partir da coluna `c`: **pular** (`c+1`) ou **pegar** (`c + gap`).
| Variação | O que mudar |
|---|---|
| custo já dado na entrada | apague as BFS; `distances[c]` = o valor lido |
| maximizar | `return -INF` no impossível e `Math.max` |
| "não podem ser vizinhos" | `gap = 2` |
| sem número fixo de itens (house robber) | estado só `c`: `max(rec(c+1), val[c] + rec(c+gap))` |

### M7 — Jogos (base PC035)
**Ganhadora** se existe jogada para uma **perdedora**. Estado → `String key` → `HashMap<String, Boolean>`.
| Variação | O que mudar |
|---|---|
| tirar 1..k pedras (quem não joga perde) | estado = `n` (int): `win[n] = existe x ≤ k com !win[n - x]`; `win[0] = false` |
| quem tira a última **perde** | `win[0] = true` (ou base invertida) |
| vários jogos independentes juntos | Grundy: `g = mex{g(próximos)}`; ganha se XOR ≠ 0 |
| saída "Case #k:" | copie o `println` do PC035 |

### M8 — Contar números com dígitos especiais em [a, b] (base PC037)
`f(b) - f(a - 1)`; `count(pos, estado, tight, started)` e memo só quando `!tight`.
| Variação | O que mudar |
|---|---|
| **decimal** | `bits` = dígitos de `Long.toString(x)`; `limit = 9` (ou `bits[pos]`); `d` de 0 a 9 |
| soma dos dígitos = S / divisível por K | estado = soma (ou `soma % K`) no lugar de `diff` |
| sem dois 1 seguidos / sem dígito repetido | estado = último dígito |
| "quantos zeros" com zeros à esquerda | só conte o `0` se `started` (já faz) |

### M9 — Grid: BFS / flood fill (bases PC038, PC040, PC042)
| Variação | Base | O que mudar |
|---|---|---|
| contar regiões / maior região / ilhas | PC038 | `bfs` devolve o tamanho; conte por letra ou só `#` |
| menor nº de passos de S até E | PC040 | uma fonte só; resposta `distances[E]`; `#` = parede |
| várias fontes / espalhar (fogo, nuvem) | PC040 | já é multi-source |
| 8 direções | todas | `dx = {1,1,1,0,0,-1,-1,-1}`, `dy = {1,0,-1,1,-1,1,0,-1}` |
| custos 0..9 nas células | PC044 | Dijkstra (M13), não BFS |
| lagos dentro da terra (não ligados à borda) | PC034/PC042 | flood fill a partir da borda; o que sobrar é interno |
| diagonais `/` `\` | PC042 | zoom 3×3 e flood fill |

### M10 — BFS em estados (base PC041)
Estado como `String`; `HashMap<String, String> visited` guarda o caminho. Ordem das operações = desempate lexicográfico.
| Variação | O que mudar |
|---|---|
| outras operações | troque só as linhas que montam `a`, `b`, `c` |
| só o número de movimentos | `HashMap<String, Integer>` com a distância |
| jarras de água / estados numéricos | estado = `a + "," + b`; operações = encher/esvaziar/despejar |
| estado inalcançável | `if (!visited.containsKey(target)) out.println(-1);` |

### M11 — Ordem topológica (base PC039)
| Variação | O que mudar |
|---|---|
| ordem **lexicográfica** menor | já usa `PriorityQueue` |
| detectar ciclo / impossível | se `sb.length() < número de nós` → impossível |
| tarefas com duração (tempo mínimo total) | `es[v] = max(es[v], es[u] + dur[u])` dentro do Kahn |
| nós são números `1..n` | troque `Character` por `Integer` e `count[c - 'A']` por `count[c]` |

### M12 — SCC → DAG (base PC043)
| Variação | O que mudar |
|---|---|
| quantos SCCs | `nComp` |
| quantas arestas adicionar para ficar fortemente conexo | `max(#comp sem entrada, #comp sem saída)` (0 se `nComp == 1`) |
| maior caminho em nós (não moedas) | `coins[i] = 1` |
| "todos alcançam o nó x" | DAG: só um componente sem saída |

### M13 — Dijkstra (bases PC044 grid, PC045 gargalo com estado)
| Variação | Base | O que mudar |
|---|---|---|
| grafo com pesos | PC044 | troque o laço dos 4 vizinhos por `for (Node edge : graph.get(node))` |
| custo na **aresta** (não na célula) | PC044 | `newDist = d + edge.weight`; `distances[start] = 0` |
| maximizar o menor (gargalo) | PC045 | `k = 0` ou tire a 2ª transição |
| orçamento K (descontos, pulos grátis) | PC045 | estado `[sala][usados]`; 2ª transição com o custo alterado |
| **soma** com K grátis | PC045 | PQ **mínima**, `+` em vez de `min`, `best` cheio de `MAX_VALUE`, `best[0][0] = 0` |
| contar caminhos mínimos | seção 8 | `cnt[v] = cnt[u]` se menor; `cnt[v] += cnt[u]` se igual |

### M14 — Bellman-Ford (base PC046)
| Variação | O que mudar |
|---|---|
| **mínimo** com ciclo negativo | `MAX_VALUE`, `Math.min`, e `>` na detecção |
| só "existe ciclo negativo?" | basta uma aresta que ainda melhore na rodada extra |
| salas 0..n-1 | `distances[0] = 0`; laços de `0` a `n-1` |

### M15 — Fluxo / emparelhamento (base PC047)
| Variação | O que mudar |
|---|---|
| quantos pares no máximo | imprima `flow` |
| pessoa pode ficar com k itens | `addEdge(source, i, k)` |
| capacidade nas arestas | `addEdge(from, to, cap)` com o valor lido |
| caminhos disjuntos em arestas | cap 1 em cada aresta (não dirigido: nos dois sentidos) |
| capacidade no **nó** | divida `v` em `v` (entrada) e `v + n` (saída) com `addEdge(v, v + n, cap)` |

### M16 — MST (Kruskal + UnionFind, seção 8)
| Variação | O que mudar |
|---|---|
| árvore máxima | ordene decrescente |
| desconexo | `count < n - 1` → impossível |
| quantos componentes | `n - (nº de unions bem-sucedidas)` |
| aresta em toda / alguma / nenhuma MST (CF 160D) | grupos de **peso igual**; ponte no grafo dos componentes → "any" |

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
 * dp[i][j] is the best dot product using the first i notes of Alice and
 * the first j notes of Bob, with at least one pair. For each cell I take
 * the pair (i-1, j-1) alone or after dp[i-1][j-1], or I skip one note of
 * one of the two sides, and keep the biggest.
 * Time: O(n*m)   Space: O(n*m)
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
        Arrays.fill(dp[i], Integer.MIN_VALUE);      // no pair yet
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
// minimum smoke to mix everything in [i..j]
static long aux(int i, int j, int[] prefix, long[][] dp){
    if (i == j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    long minSmoke = Long.MAX_VALUE;
    for (int k = i; k < j; k++){                     // last mix: [i..k] with [k+1..j]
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
 * The color of a mixed interval does not depend on the order, it is the
 * sum mod 100, so I keep a prefix array to get it in O(1). Then aux(i, j)
 * tries every split k as the last mix of the interval, recursively, with
 * memoization.
 * Time: O(n^3)   Space: O(n^2)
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
// arr[i] = size of the longest STRICTLY increasing subsequence ending at i
// (reverse = true: coming from the right)
static int[] getMaxSeqAsc(int[] nums, boolean reverse){
    int m = nums.length;
    int[] arr = new int[m];
    ArrayList<Integer> tail = new ArrayList<>();     // tail[len-1] = smallest end
    for (int j = 0; j < m; j++){
        int index = j;
        if (reverse) index = m - 1 - j;
        int curr = nums[index];
        int left = 0;
        int right = tail.size() - 1;
        while (left <= right){                       // first position >= curr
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
 * For every number I know the longest increasing sequence ending on it
 * from the left and from the right (LIS with a tail and binary search).
 * Having this number as the peak, the wavio has the same size on both
 * sides, so it is 2 * min(left, right) - 1.
 * Time: O(n log n)   Space: O(n)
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
// minimum moves to make s[i..j] a palindrome
static int nMoves(int i, int j, int[][] dp, String s){
    if (i >= j) return 0;
    if (dp[i][j] != -1) return dp[i][j];
    if (s.charAt(i) == s.charAt(j)){
        return dp[i][j] = nMoves(i + 1, j - 1, dp, s);
    }
    int replace = nMoves(i + 1, j - 1, dp, s);
    int insert = nMoves(i + 1, j, dp, s);           // insert a copy of s[i] at the end
    int delete = nMoves(i, j - 1, dp, s);           // delete s[j]
    return dp[i][j] = 1 + Math.min(replace, Math.min(insert, delete));
}

/**
 * I compare the two edges of the substring: if they are equal I go
 * inside, if not there are three options (replace, insert, delete), and I
 * keep the cheapest one, recursively with memoization.
 * Time: O(n^2)   Space: O(n^2)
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
 * It is a 0/1 knapsack, but each book has some copies. Instead of trying
 * every copy, I split the copies in bundles of 1, 2, 4, ..., rest (binary
 * splitting), so any amount can be made, and each bundle is one item.
 * dp[w] = max pages with total price at most w, going down on w so each
 * bundle is used once.
 * Time: O(x * sum(log k))   Space: O(x)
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
            for (int w = budget; w >= bundlePrice; w--){   // DOWN: each bundle once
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
// number of ways to finish with alice and bob players chosen, turn 0 = Alice
static long solve(int alice, int bob, int turn, int maxSeq, int half, long[][][] dp){
    if (alice == half && bob == half) return 1;
    if (dp[alice][bob][turn] != -1) return dp[alice][bob][turn];
    long acc = 0;
    if (turn == 0){
        int limit = Math.min(maxSeq, half - alice);
        for (int i = 1; i <= limit; i++){            // Alice picks i in a row
            acc += solve(alice + i, bob, 1, maxSeq, half, dp);
        }
    }
    else {
        int limit = Math.min(maxSeq, alice - bob);  // Bob never passes Alice
        for (int i = 1; i <= limit; i++){
            acc += solve(alice, bob + i, 0, maxSeq, half, dp);
        }
    }
    return dp[alice][bob][turn] = acc;
}

/**
 * Instead of choosing letter by letter, each turn is a whole block of
 * 1..maxSeq picks of the same kid, and then the turn changes. The state is
 * (picks of Alice, picks of Bob, whose turn), and I count the ways
 * recursively with memoization. Alice always starts.
 * Time: O(n^2 * k)   Space: O(n^2)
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

// flood fill of the land connected to (startRow, 0); keeps the deepest row
// of each column (north) or the highest row of each column (south)
static void flood(boolean[][] land, int startRow, int[] farthest, boolean north){
    int rows = land.length;
    int cols = land[0].length;
    ArrayDeque<int[]> q = new ArrayDeque<>();
    q.add(new int[]{startRow, 0});
    land[startRow][0] = false;                       // false = already visited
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

// minimum total length with b bridges left, starting at column c
static int rec(int b, int c, int[][] dp, int[] distances, int gap, int cols){
    if (b == 0) return 0;
    if (c >= cols) return 10000000;                 // impossible
    if (dp[b][c] != -1) return dp[b][c];
    int skip = rec(b, c + 1, dp, distances, gap, cols);
    int take = distances[c] + rec(b - 1, c + gap, dp, distances, gap, cols);
    return dp[b][c] = Math.min(skip, take);
}

/**
 * First I find, with a BFS from the top-left and from the bottom-left,
 * the farthest piece of land of each bank in each column (lakes are not
 * reached, so they count as water). The bridge of column c has length
 * south[c] - north[c] - 1. Then a dp with memoization takes or skips each
 * column, and taking jumps gap + 1 columns.
 * Time: O(R*C + B*C)   Space: O(R*C + B*C)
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
// state[i] = cookies left in row i (row 0 = bottom, the poison one)
static boolean isWinning(int[] state, HashMap<String, Boolean> memo, int r){
    String key = Arrays.toString(state);
    if (memo.containsKey(key)) return memo.get(key);
    for (int i = 0; i < r; i++){
        if (state[i] == 0) break;
        int left = 0;
        if (i == 0) left = 1;                        // never eat the poison
        for (; left < state[i]; left++){             // eat (i, left) and up-right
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
 * The table is always a "staircase", so it is described by how many
 * cookies are left in each row. A position is winning if some move leads
 * to a losing one. Only the poison left is losing (the player must eat
 * it), so I put it in the memo before starting.
 * Time: O(states * moves)   Space: O(states)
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
// numbers that can still be built from position pos of bits, with
// diff = ones - zeros so far; tight = the prefix is equal to x;
// started = a 1 was already placed (leading zeros do not count)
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
    if (tight) limit = bits[pos];                    // can not pass x
    long total = 0;
    for (int d = 0; d <= limit; d++){
        boolean nowStarted = started || d == 1;
        int newDiff = diff;
        if (nowStarted && d == 1) newDiff++;
        if (nowStarted && d == 0) newDiff--;
        total += count(pos + 1, newDiff, tight && d == limit, nowStarted, bits, dp);
    }
    if (!tight) dp[pos][diff + 70][s] = total;      // only memo the free states
    return total;
}

// how many numbers in [1, x] have more ones than zeros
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
 * Digit DP on the binary digits: f(x) counts the numbers in [1, x] with
 * more ones than zeros, building the number bit by bit from the left and
 * keeping (position, ones - zeros, still equal to x?, already started?).
 * The answer of [a, b] is f(b) - f(a - 1).
 * Time: O(64 * 128 * 2) per f   Space: the same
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

// marks every cell of the same letter connected to (i, j)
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
 * Each state is a connected component of equal letters, so for each cell
 * not visited yet I count one state of its letter and flood fill it.
 * Then I sort the letters by count (decreasing) and alphabetically.
 * Time: O(H*W)   Space: O(H*W)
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
 * While the words are read, I compare the current one with the last,
 * until the first different character: it gives an edge last -> current
 * in the DAG of letters (the HashSet avoids counting the same edge twice).
 * Then Kahn's algorithm: start with the letters with no incoming edge and
 * remove them, decreasing the count of the neighbors.
 * Time: O(total length + 26^2)   Space: O(26^2)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int n = Integer.parseInt(next());
    HashMap<Character, HashSet<Character>> graph = new HashMap<>();
    int[] count = new int[26];                       // incoming edges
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
    PriorityQueue<Character> q = new PriorityQueue<>();   // smallest first if ties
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
 * I do a BFS with the queue starting with all the cells that have cloud
 * (multi-source, distance 0). The distance of a cell is the day the cloud
 * gets there, so for the airports I keep the smallest and the biggest.
 * Time: O(R*C)   Space: O(R*C)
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
            distances[i][j] = -1;                    // not reached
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
            distances[ni][nj] = distances[i][j] + 1;   // mark when adding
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
 * Each configuration (a String of 8 digits) is a node, and the moves A, B
 * and C are the edges. A BFS from "12345678" gives the smallest number of
 * moves, and since I always try A, then B, then C, the first path found
 * to each state is also the lexicographically smallest. The visited map
 * keeps the path to each state.
 * Time: O(8! * 8)   Space: O(8!)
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
 * I zoom each cell into 3x3 pixels and draw the slash as 3 blocked
 * pixels ('/' = the anti-diagonal, '\' = the diagonal). Now the paths of
 * the maze are the free regions with 4 neighbors: a flood fill that never
 * touches the border is a cycle, and its size is 3 pixels per square.
 * Time: O(9*R*C)   Space: O(9*R*C)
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
                        border = true;                 // the path leaves the maze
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

### PC043 Coin Collector (Kosaraju + DP no DAG)
```java
// (1) DFS that pushes the room when it FINISHES
static void dfs1(int u, HashMap<Integer, HashSet<Integer>> map,
        boolean[] visited, ArrayDeque<Integer> stack){
    visited[u] = true;
    for (int v : map.get(u)){
        if (!visited[v]) dfs1(v, map, visited, stack);
    }
    stack.push(u);
}

// (3) DFS on the reversed graph: everything reached is the same SCC
static void dfs2(int u, HashMap<Integer, HashSet<Integer>> reversed, int[] comp, int c){
    comp[u] = c;
    for (int v : reversed.get(u)){
        if (comp[v] == 0) dfs2(v, reversed, comp, c);
    }
}

/**
 * Inside a strongly connected component I can take all the coins and come
 * back, so I find the SCCs with Kosaraju and add the coins of each one.
 * The components form a DAG, numbered in topological order (Kosaraju
 * gives 1 to a source), so I do a dp from the last to the first:
 * best[c] = coins[c] + max best of the components it goes to.
 * Time: O(n + m)   Space: O(n + m)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    Thread t = new Thread(null, () -> {
        try {
            solve();
        } catch (IOException e) {}
    }, "s", 1 << 28);                              // big stack for the recursion
    t.start();
}

static void solve() throws IOException{
    int nRooms = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    long[] coins = new long[nRooms + 1];
    for (int i = 1; i <= nRooms; i++){
        coins[i] = Long.parseLong(next());
    }
    HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
    HashMap<Integer, HashSet<Integer>> reversed = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        map.put(i, new HashSet<>());
        reversed.put(i, new HashSet<>());
    }
    for (int i = 0; i < nEdges; i++){
        int from = Integer.parseInt(next());
        int to = Integer.parseInt(next());
        map.get(from).add(to);
        reversed.get(to).add(from);
    }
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
    for (int c = nComp; c >= 1; c--){               // successors have bigger ids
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
 * Each cell is a node and entering a cell costs its number, so I do a
 * Dijkstra directly on the grid (BFS does not work, the costs are 0..9).
 * The priority queue keeps {distance, i, j} ordered by the TOTAL distance
 * from the start, and an entry bigger than distances[i][j] is old, so I
 * skip it. The start already counts its own number.
 * Time: O(R*C log(R*C))   Space: O(R*C)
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

### PC045 Complicated Traffic (gargalo com estado (sala, renovações)) — ex45
```java
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms, ArrayList<Node> edges, boolean directed) {
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    for (int i = 0; i < nRooms; i++) graph.put(i, new ArrayList<>());
    for (Node edge : edges) {
        graph.get(edge.from).add(edge);
        if (!directed) graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
    }
    return graph;
}

/**
 * This is a widest path problem, so I do a Dijkstra with a max priority
 * queue, where the value of a path is the smallest velocity on it. The
 * trick is that the state is not only the room, but also how many
 * renovations I already used, so I keep best[room][used] with the best
 * value found for each state. From each state I go through every road
 * of the room in two ways, without renovating it (the new value is the
 * min between the current value and the velocity) or, if there are still
 * renovations left, renovating it (the new value is the min between the
 * current value and the double of the velocity, using one more
 * renovation). In the end the answer is the best value in the last room
 * with any number of renovations used. It runs in
 * O((N*K + E*K) * log(N*K)) time and uses O(N*K + E) space.
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int nNodes = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    ArrayList<Node> edges = new ArrayList<>();
    for(int i = 0; i < nEdges; i++){
        int from = Integer.parseInt(next());
        int to = Integer.parseInt(next());
        int weight = Integer.parseInt(next());
        edges.add(new Node(from, to, weight));
    }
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

### PC046 High Score (Bellman-Ford máximo + ciclo que chega a n) — ex46
```java
/**
 * Bellman-Ford for the MAXIMUM score: nRooms - 1 rounds relaxing all the
 * edges (never from a room not reached yet, Long.MIN_VALUE). Then one
 * extra round: an edge that still improves is on (or after) a positive
 * cycle, so I put its end in a queue and do a BFS from all of them. If
 * the BFS reaches room n the score is infinite (-1).
 * Time: O(n*m)   Space: O(n + m)
 * @param args
 * @throws IOException
 */
public static void main(String[] args) throws IOException{
    int nRooms = Integer.parseInt(next());
    int nEdges = Integer.parseInt(next());
    ArrayList<Node> edges = new ArrayList<>();
    for (int i = 0; i < nEdges; i++){
        int from = Integer.parseInt(next());
        int to = Integer.parseInt(next());
        int weight = Integer.parseInt(next());
        edges.add(new Node(from, to, weight));
    }
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MIN_VALUE);          // MIN = not reached
    distances[1] = 0;
    for (int i = 0; i < nRooms - 1; i++){
        for (Node edge : edges){
            if (distances[edge.from] != Long.MIN_VALUE){
                distances[edge.to] = Math.max(distances[edge.to],
                        distances[edge.from] + edge.weight);
            }
        }
    }
    HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        map.put(i, new HashSet<>());
    }
    for (Node edge : edges){
        map.get(edge.from).add(edge.to);
    }
    ArrayDeque<Integer> queue = new ArrayDeque<>();
    for (Node edge : edges){                         // extra round, no update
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

### PC047 Book Club (emparelhamento com Dinic) — ex47 / DAA exC6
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
        graph[to].add(new Edge(from, graph[from].size() - 1, 0)); // reverse edge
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
 * Each person gives one book and receives one, so everyone gets a new book
 * if and only if there is a perfect matching between the people (left)
 * and the books (right), where person A can be matched to the book of B
 * when A likes it. I solve it with max flow: source -> every person (1),
 * person A -> book of B for each declaration (1), book -> sink (1). If the
 * max flow is equal to the number of people the answer is YES, else NO.
 * (A never likes his own book, so a perfect matching is a set of cycles.)
 * Time: O(E * sqrt(V)) per case with Dinic   Space: O(V + E)
 */
public static void main(String[] args) throws IOException{
    int nCases = Integer.parseInt(next());
    for (int z = 0; z < nCases; z++){
        int nPeople = Integer.parseInt(next());
        int nEdges = Integer.parseInt(next());
        // 0 ... nPeople-1 : people
        // nPeople ... 2*nPeople-1 : books
        // 2*nPeople ... 2*nPeople+1 : source and sink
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
        for (int i = 0; i < nEdges; i++){
            int person = Integer.parseInt(next());
            int book = Integer.parseInt(next());
            mf.addEdge(person, book + nPeople, 1);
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
// dp[a.length()][b.length()] filled with -1.   Time O(n*m)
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

// insert / remove / replace cost 1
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

### Moedas: mínimo com limitadas / ilimitadas (M4, PC030)
```java
// dp[v] = minimum coins to make exactly v (INF = impossible)
static int[] minCoinsBounded(int[] values, int[] counts, int maxV){
    int INF = 1000000000;
    int[] dp = new int[maxV + 1];
    Arrays.fill(dp, INF);
    dp[0] = 0;
    for (int i = 0; i < values.length; i++){
        int quant = counts[i];
        for (int b = 1; quant > 0; b <<= 1){          // binary splitting, as PC031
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
// PC030: values in units of 5c ("0.95" -> remove the dot -> 95 / 5 = 19)
//   for (t = price; t <= total; t++) if (pay[t] < INF && change[t - price] < INF)
//       best = Math.min(best, pay[t] + change[t - price]);
```

### Dijkstra em grafo com pesos (M13)
```java
// Time O((V+E) log V).   not reached = Long.MAX_VALUE
static long[] dijkstra(HashMap<Integer, ArrayList<Node>> graph, int start, int nRooms){
    long[] distances = new long[nRooms + 1];
    Arrays.fill(distances, Long.MAX_VALUE);
    distances[start] = 0;
    PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    pq.add(new long[]{0, start});                      // {distance, room}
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
// Count shortest paths: cnt[start] = 1; smaller -> cnt[v] = cnt[u]; equal -> cnt[v] += cnt[u].
// CF 567E: d1 from s, d2 from t on the REVERSED graph, D = d1[t]; edge (u,v,w) is on a
//   shortest path if d1[u] + w + d2[v] == D, on ALL of them if also cnt1[u]*cnt2[v] == cnt1[t].
```

### Floyd-Warshall (todos os pares, n ≤ ~400)
```java
// d[i][i] = 0, no edge = Long.MAX_VALUE / 4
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

// Time O(E log E).   returns -1 if disconnected
static long kruskal(int nRooms, ArrayList<Node> edges){
    ArrayList<Node> sorted = new ArrayList<>(edges);
    sorted.sort((a, b) -> Integer.compare(a.weight, b.weight));   // maximum: b, a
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
static HashMap<Integer, ArrayList<int[]>> adj;          // adj.get(u) = {v, edgeId}
static boolean[] isBridge;                              // by edge id
static boolean[] isArt;                                 // by room

static void dfsBridge(int u, int parentEdge){
    tin[u] = ++timer;
    low[u] = tin[u];
    int children = 0;
    for (int[] e : adj.get(u)){
        int v = e[0];
        if (e[1] == parentEdge) continue;               // id, not room: parallel edges ok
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
// build: for id: adj.get(from).add(new int[]{to, id}); adj.get(to).add(new int[]{from, id});
// run:   for r = 1..n: if (tin[r] == 0) dfsBridge(r, -1);
```

### Bitmask (n ≤ 20): TSP
```java
// call tsp(1, 0, ...) with dp[1 << n][n] filled with -1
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
- Não chame variável de `next` (já existe o método `next()`): use `neighbor`.

| Algoritmo | Tempo | Cabe se |
|---|---|---|
| Mochila | O(n·W) | n·W ≤ ~1e8 |
| LIS | O(n log n) | n ≤ 1e6 |
| LCS / edit / tomar-pular | O(n·m) | ≤ ~5000² |
| Intervalo | O(n³) | n ≤ ~400 |
| Bitmask | O(2ⁿ·n²) | n ≤ ~20 |
| BFS / DFS / Kahn / SCC / pontes | O(V+E) | ~1e6 |
| Dijkstra (com estado K) | O((V+E)·K·log) | V·K ~ 1e6 |
| Bellman-Ford | O(V·E) | ≤ ~1e7–1e8 |
| Floyd | O(V³) | V ≤ ~400 |
| Kruskal | O(E log E) | ~1e6 |
| Dinic (bipartido) | O(E·√V) | E ~ 1e5 |
