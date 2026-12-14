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

**Grafos — sempre leio as arestas numa `ArrayList<Node> edges` e construo o que precisar:**
```java
// vizinhos SEM peso (BFS / DFS / Kahn / SCC). Salas 1..n (0..n-1: i = 0; i < n)
HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
for (int i = 1; i <= nRooms; i++){
    map.put(i, new HashSet<>());          // TODAS as salas, senão get() dá null
}
for (Node edge : edges){
    map.get(edge.from).add(edge.to);
    // não dirigido: map.get(edge.to).add(edge.from);
    // grafo invertido: reversed.get(edge.to).add(edge.from);
}

// vizinhos COM peso (Dijkstra); o do ex45 (PC045) só vai até nRooms - 1
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms,
        ArrayList<Node> edges, boolean directed){
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    // de 0 até nRooms: serve para salas 0..n-1 e 1..n
    for (int i = 0; i <= nRooms; i++) graph.put(i, new ArrayList<>());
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

**Pares que confundem (decida com a pergunta, nunca por "esse modelo já apareceu"):**

| Par | Pergunta que decide |
|---|---|
| M1 × M2 | **quantas sequências?** duas → M1 · uma fila que junta/corta → M2 |
| M9 × M10 | **o que é um nó?** célula de um mapa fixo → M9 · tabuleiro inteiro que muda → M10 |
| M4 × M13 | **tem grafo?** salas + estradas → M13 · só itens + capacidade → M4 |
| M3 × M5 | **tamanho ou contagem?** a maior → M3 · quantas → M5 |
| M5 × M8 | **tem intervalo `[a, b]` de números?** sim → M8 · sequências livres → M5 |

---

## 3. PREVISÕES — o que deve cair e o que mudar no modelo
> O contest usa os **mesmos temas** dos conjuntos #6–#9: o mais provável são problemas **iguais ou
> variações** destes. Cada modelo tem: **Tema** (a técnica), **Quando aparece** (como o enunciado
> costuma soar), **Ideia** (o estado/transição em uma frase), **Base** (a solução completa nas seções
> 4–8) e a tabela **variação → o que mudar**. Nada parecido: fluxograma no fim desta seção.

### M1 — DP em duas sequências (LCS, produto escalar, edição)
**Tema:** programação dinâmica sobre **duas** listas ou strings ao mesmo tempo.  
**Quando aparece:** "subsequência" de A e de B na ordem original; parear elementos; maior parte comum; transformar uma string na outra; palíndromo.  
**Ideia:** `dp[i][j]` = melhor resposta usando os `i` primeiros de A e os `j` primeiros de B. Em cada célula: **parear** `a[i-1]` com `b[j-1]`, ou **pular** um de A, ou pular um de B.  
**Base:** PC026 (números) · PC029 (uma string só, olhando as duas pontas) · `lcs` / `edit` na seção 8.  
**Não confundir com M2:** pergunte **quantas sequências?** **Duas** (transformar A em B, comparar A com B) → M1, e `i` e `j` andam em sequências **diferentes**. **Uma** fila que você junta ou corta → M2.
| Variação | O que mudar |
|---|---|
| maior subsequência comum (números ou chars) | `takeBoth = dp[i-1][j-1] + 1` só se `a[i-1]==b[j-1]`; `dp` começa em 0 |
| soma dos produtos podendo ter **zero** pares | `dp` começa em **0** (não `MIN_VALUE`); tire o `Math.max(currentProduct, ...)` |
| **mínimo** em vez de máximo | troque `max`→`min` e `MIN_VALUE`→`MAX_VALUE` (cuidado ao somar) |
| **exatamente K** pares | camadas `dp[l][i][j]` (`l` = pares): **pular** lê de `l`, **parear** lê de `l - 1`; camada 0 = 0; `MIN` = impossível; resposta `dp[K][n][m]` (código: seção 8) |
| **no máximo K** pares | o mesmo; resposta = maior `dp[l][n][m]` para `l` de **0** a `K` |
| **pelo menos 1 e no máximo K** | o mesmo; resposta = maior `dp[l][n][m]` para `l` de **1** a `K` |
| transformar A em B (inserir/remover/trocar) | `edit` (seção 8) |
| palíndromo com inserir/remover/trocar | PC029 sem mudar nada; **só inserções** → `n - lcs(s, reverso)` |
| palíndromo só com remoções | igual a "só inserções" (mesmo número) |

### M2 — DP em intervalo
**Tema:** programação dinâmica sobre um **pedaço contínuo** `[i..j]` de uma fila.  
**Quando aparece:** juntar vizinhos até sobrar um; ordem de operações; colocar parênteses; cortar em posições dadas. O custo depende da **ordem**.  
**Ideia:** `aux(i, j)` = melhor custo do intervalo `[i..j]`. Teste todo `k` como a **última** operação: `aux(i, k) + aux(k+1, j) + custo de juntar os dois lados`.  
**Base:** PC027 (Mixtures).  
**Não confundir com M1:** aqui `i` e `j` são as duas pontas da **mesma** fila (`aux(i, j)` = o pedaço `[i..j]`). Se o enunciado tem **duas** palavras/listas, é M1.
| Variação | O que mudar |
|---|---|
| multiplicação de matrizes (`p0..pn`) | sem prefixo; custo `p[i] * p[k+1] * p[j+1]` |
| cortar vara em posições dadas | junte `0` e `L` às posições; `j - i < 2 → 0`; `k` de `i+1` a `j-1`: `aux(i,k) + aux(k,j) + pos[j] - pos[i]` |
| maximizar | `Long.MIN_VALUE` e `>` no `if` |
| custo de juntar = soma dos dois lados (não mod) | tire o `% 100`; `left + right` em vez de `left * right` |
| partir string em palíndromos (mínimo de cortes) | `aux(i,j) = 0` se `s[i..j]` palíndromo, senão `1 + min(aux(i,k) + aux(k+1,j))` |
| `n ≤ 100` com vários casos | `dp` **novo** dentro do laço de casos (já está) |

### M3 — Maior subsequência crescente (LIS)
**Tema:** subsequência crescente mais longa, com busca binária (O(n log n)).  
**Quando aparece:** "crescente", "sobe e depois desce", "maior sequência ordenada", caixas ou envelopes um dentro do outro.  
**Ideia:** `getMaxSeqAsc(nums, reverse)` devolve, para cada `i`, o tamanho da maior subsequência **estritamente** crescente que **termina** em `i` (vindo da esquerda ou da direita).  
**Base:** PC028 (Wavio).  
**Não confundir com M5:** o enunciado pede o **tamanho** (a maior/melhor) → M3. Se pede **quantas** sequências existem → M5.
| Variação | O que mudar |
|---|---|
| só a maior crescente | resposta = máximo de `getMaxSeqAsc(nums, false)` |
| bitônica (lados de tamanho diferente) | `max(left[k] + right[k] - 1)` em vez de `2*min - 1` |
| **não-estrita** (`≤`) | dentro do `while`: `if (toCompare <= curr) left = mid + 1; else right = mid - 1;` |
| decrescente | rode em `-nums[i]` |
| soma máxima (n ≤ ~5000) | O(n²): `best[i] = a[i] + max(best[j] : j < i, a[j] < a[i])` |
| pares (a, b): "caixas/envelopes" | ordene por `a` crescente e, com `a` igual, `b` **decrescente**; LIS em `b` |

### M4 — Mochila (knapsack) e moedas
**Tema:** escolher itens com **custo** e **valor** dentro de um **orçamento**.  
**Quando aparece:** "preço máximo", "capacidade", cópias de cada item, moedas, troco, "de quantas formas pagar".  
**Ideia:** `dp[w]` = melhor valor usando orçamento `w`. `w` **descendo** = cada item uma vez; `w` **subindo** = ilimitado. Cópias: pacotes 1, 2, 4, … (binary splitting).  
**Base:** PC031 (Book Shop II) · `minCoinsBounded` / `minCoinsUnbounded` na seção 8.  
**Não confundir com M13:** aqui "peso" é o **custo de um item**, não de uma aresta. Sem cidades/salas ligadas por estradas, só itens + capacidade → M4.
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

### M5 — Contar sequências com regras (DP de contagem)
**Tema:** contar **quantas** sequências válidas existem, com memoização.  
**Quando aparece:** "de quantas maneiras", "quantas sequências", regras como "no máximo k seguidos", "B nunca passa A", turnos alternados.  
**Ideia:** estado = o mínimo que preciso saber para continuar (quanto cada um já usou, de quem é a vez). Base: terminou certo → `1`. Resposta = **soma** sobre as jogadas válidas.  
**Base:** PC033 (Football Teams).  
**Não confundir com M3:** M5 responde **quantas**; se pede a **maior** sequência, é M3.  
**Não confundir com M8:** M5 monta sequências **livres** de tamanho `n`. Se pede "quantos **números** entre `a` e `b`", é M8.
| Variação | O que mudar |
|---|---|
| módulo `1e9+7` | `acc = (acc + solve(...)) % MOD` |
| sem limite de seguidos | `maxSeq = half` |
| contar strings/sequências com restrição local | estado = `(posição, último símbolo, quantos iguais seguidos)` |
| contar caminhos num grid com obstáculos | `dp[i][j] = dp[i-1][j] + dp[i][j-1]` (0 no obstáculo) |

### M6 — Escolher k posições com distância mínima (pegar/pular)
**Tema:** DP de **pegar ou pular** numa linha de posições.  
**Quando aparece:** colocar `k` pontes, postes ou lojas com **pelo menos `g`** de distância entre elas; "não podem ser vizinhos".  
**Ideia:** `rec(b, c)` = custo mínimo para colocar `b` itens a partir da coluna `c`: **pular** (`c + 1`) ou **pegar** (`custo[c] + rec(b - 1, c + gap)`).  
**Base:** função `rec` do PC034 (Bridge Building). A BFS do PC034 só serve para calcular o custo de cada coluna.
| Variação | O que mudar |
|---|---|
| custo já dado na entrada | apague as BFS; `distances[c]` = o valor lido |
| maximizar | `return -INF` no impossível e `Math.max` |
| "não podem ser vizinhos" | `gap = 2` |
| sem número fixo de itens (house robber) | estado só `c`: `max(rec(c+1), val[c] + rec(c+gap))` |

### M7 — Jogos de dois jogadores (ganhadora / perdedora)
**Tema:** memoização sobre as posições de um jogo em que os dois jogam bem.  
**Quando aparece:** "winning/losing position", "quem ganha se os dois jogarem perfeitamente", tirar pedras, comer biscoitos.  
**Ideia:** uma posição é **ganhadora** se existe **uma** jogada que leva a uma posição **perdedora**. Guarde cada posição numa `String key` dentro de um `HashMap<String, Boolean>`.  
**Base:** PC035 (Chomp).
| Variação | O que mudar |
|---|---|
| tirar 1..k pedras (quem não joga perde) | estado = `n` (int): `win[n] = existe x ≤ k com !win[n - x]`; `win[0] = false` |
| quem tira a última **perde** | `win[0] = true` (ou base invertida) |
| vários jogos independentes juntos | Grundy: `g = mex{g(próximos)}`; ganha se XOR ≠ 0 |
| saída "Case #k:" | copie o `println` do PC035 |

### M8 — DP de dígitos
**Tema:** contar números de um **intervalo** olhando os **dígitos** (decimais ou binários).  
**Quando aparece:** "quantos números entre a e b têm …" (soma dos dígitos, mais uns que zeros, sem dígitos iguais vizinhos). O intervalo é grande demais para testar um por um.  
**Ideia:** resposta = `f(b) - f(a - 1)`. `f(x)` monta o número dígito a dígito com `count(pos, estado, tight, started)`. `tight` = ainda igual a `x`; memo só quando `!tight`.  
**Base:** PC037 (This is the way).  
**Não confundir com M5:** M8 só existe quando há um **intervalo de números** `[a, b]` (o `tight` é o limite `b`). Sequências livres de A/B com regras → M5.
| Variação | O que mudar |
|---|---|
| **decimal** | `bits` = dígitos de `Long.toString(x)`; `limit = 9` (ou `bits[pos]`); `d` de 0 a 9 |
| soma dos dígitos = S / divisível por K | estado = soma (ou `soma % K`) no lugar de `diff` |
| sem dois 1 seguidos / sem dígitos vizinhos iguais | estado = último dígito |
| "quantos zeros" com zeros à esquerda | só conte o `0` se `started` (já faz) |

### M9 — BFS e flood fill em grid
**Tema:** busca em largura num **mapa de caracteres**, sem pesos.  
**Quando aparece:** menor número de passos; algo que **espalha** a partir de várias fontes; **contar regiões**, ilhas ou lagos; ciclos desenhados com `/` e `\`.  
**Ideia:** cada célula é um nó com 4 vizinhos (`dx/dy`). BFS dá a distância em passos; flood fill marca uma região inteira.  
**Base:** PC040 (passos, várias fontes) · PC038 (contar regiões) · PC042 (zoom 3×3, regiões fechadas).  
**Não confundir com M10:** pergunte **o que é um nó?** Uma **célula** `(i, j)` do mapa → M9 (você anda de célula em célula: `S`, `E`, paredes). O **tabuleiro inteiro** muda a cada jogada → M10.
| Variação | Base | O que mudar |
|---|---|---|
| contar regiões / maior região / ilhas | PC038 | `bfs` devolve o tamanho; conte por letra ou só `#` |
| menor nº de passos de S até E | PC040 | uma fonte só; resposta `distances[E]`; `#` = parede |
| várias fontes / espalhar (fogo, nuvem) | PC040 | já é multi-source |
| 8 direções | todas | `dx = {1,1,1,0,0,-1,-1,-1}`, `dy = {1,0,-1,1,-1,1,0,-1}` |
| custos 0..9 nas células | PC044 | Dijkstra (M13), não BFS |
| lagos (água que não toca a borda) | PC042 | flood fill em `.`; região com `border == false` é lago |
| diagonais `/` `\` | PC042 | zoom 3×3 e flood fill |

### M10 — BFS em estados (puzzles)
**Tema:** BFS em que cada **nó é uma configuração** inteira, não uma célula.  
**Quando aparece:** puzzle, tabuleiro, jarras, "menor número de movimentos para chegar à configuração X" e "imprima a sequência de movimentos".  
**Ideia:** estado como `String`; cada operação gera um vizinho; `HashMap<String, String> visited` guarda o caminho. Testar as operações em ordem alfabética dá o caminho lexicograficamente menor.  
**Base:** PC041 (Magic Squares).  
**Não confundir com M9:** aqui cada nó é a **configuração inteira** (no PC041, a String `"12345678"` toda). Se você só anda por células de um mapa fixo, é M9.
| Variação | O que mudar |
|---|---|
| outras operações | troque só as linhas que montam `a`, `b`, `c` |
| só o número de movimentos | `HashMap<String, Integer>` com a distância |
| jarras de água / estados numéricos | estado = `a + "," + b`; operações = encher/esvaziar/despejar |
| estado inalcançável | `if (!visited.containsKey(target)) out.println(-1);` |

### M11 — Ordenação topológica (Kahn)
**Tema:** ordenar os nós de um grafo **dirigido sem ciclos** respeitando as setas.  
**Quando aparece:** "a vem antes de b", pré-requisitos, dependências, descobrir uma ordem a partir de comparações (dicionário).  
**Ideia:** conte as setas que chegam em cada nó (`count`). Repita: tire um nó com `count == 0` e diminua o `count` dos vizinhos. Com `PriorityQueue` sai a ordem lexicograficamente menor.  
**Base:** PC039 (Rare Order, nós = **letras**) · `topoSort` na seção 8 (nós = **números 1..n**).  
**Não confundir com M12:** Kahn só funciona **sem ciclos** (com ciclo ele para antes e sobra nó). Se o grafo tem ciclos e a pergunta é "quem alcança quem" ou "agrupar", é M12.
| Variação | O que mudar |
|---|---|
| nós são números `1..n`, pares `a b` | `topoSort` (seção 8); leitura `map.get(a).add(b)` |
| ordem **lexicográfica** menor | já usa `PriorityQueue` (qualquer ordem: `ArrayDeque`) |
| detectar ciclo / `IMPOSSIBLE` | `topoSort` devolve `null` (no PC039: `sb.length() <` nº de letras) |
| a ordem é **única**? | única só se a fila **nunca** tem 2 ou mais nós ao mesmo tempo |
| tarefas com duração (tempo total mínimo) | percorra `order`: `es[v] = max(es[v], es[u] + dur[u])`; resposta = `max(es[v] + dur[v])` |
| maior caminho no DAG (nº de nós) | percorra `order`: `best[v] = max(best[v], best[u] + 1)` |

### M12 — Componentes fortemente conexas (Kosaraju)
**Tema:** agrupar os nós em que **todos alcançam todos** e transformar o grafo num DAG.  
**Quando aparece:** grafo **dirigido com ciclos**; "pode passar várias vezes"; coletar valores num caminho; "quantas estradas faltam para todos se alcançarem".  
**Ideia:** Kosaraju: DFS empilhando ao terminar → DFS no grafo invertido na ordem da pilha → cada árvore é um SCC. Depois trate cada SCC como um nó (DP no DAG).  
**Base:** PC043 (Coin Collector).
| Variação | O que mudar |
|---|---|
| quantos SCCs | `nComp` |
| quantas arestas adicionar para ficar fortemente conexo | `max(#comp sem entrada, #comp sem saída)` (0 se `nComp == 1`) |
| maior caminho em nós (não moedas) | `coins[i] = 1` |
| "todos alcançam o nó x" | só existe **um** componente sem saída no DAG e `x` está nele |

### M13 — Dijkstra (menor caminho com pesos ≥ 0)
**Tema:** menor caminho com **pesos não negativos**, usando fila de prioridade.  
**Quando aparece:** "menor custo/tempo/distância" com pesos diferentes; grid com custo por célula; "maximizar o menor valor do caminho" (gargalo); "pode usar K vezes um desconto".  
**Ideia:** a fila tira sempre o nó de menor distância **total** desde o início; entrada com distância maior que a guardada é velha → `continue`. Orçamento K: o estado vira `(sala, usados)`.  
**Base:** PC044 (grid) · PC045 (gargalo + K renovações) · `dijkstra` na seção 8 (grafo com `Node`).  
**Não confundir com M4:** M13 precisa de um **grafo** (salas/cidades + estradas). Itens com peso e valor e uma capacidade W, sem caminho → M4.
| Variação | Base | O que mudar |
|---|---|---|
| grafo com pesos | PC044 | troque o laço dos 4 vizinhos por `for (Node edge : graph.get(node))` |
| custo na **aresta** (não na célula) | PC044 | `newDist = d + edge.weight`; `distances[start] = 0` |
| maximizar o menor (gargalo) | PC045 | `k = 0` (só a 1ª transição); salas 1..n → `nNodes + 1` |
| orçamento K (descontos, pulos grátis) | PC045 | estado `[sala][usados]`; 2ª transição com o custo alterado |
| **soma** com K grátis | PC045 | PQ **mínima**, `+` em vez de `min`, `best` cheio de `MAX_VALUE`, `best[0][0] = 0` |
| contar caminhos mínimos | seção 8 | `cnt[v] = cnt[u]` se menor; `cnt[v] += cnt[u]` se igual |

### M14 — Bellman-Ford (pesos negativos e ciclos)
**Tema:** menor/maior caminho quando há pesos **negativos**, detectando ciclos que deixam o valor infinito.  
**Quando aparece:** pontuação que pode ser negativa; "arbitrariamente grande/pequeno", imprima `-1`; "pode passar várias vezes".  
**Ideia:** relaxe **todas** as arestas `n - 1` vezes. Na rodada extra, quem ainda melhora está num ciclo: faça uma BFS a partir desses nós e veja se chega ao destino.  
**Base:** PC046 (High Score).
| Variação | O que mudar |
|---|---|
| **mínimo** com ciclo negativo | `MAX_VALUE`, `Math.min`, e `>` na detecção |
| só "existe ciclo negativo?" | basta uma aresta que ainda melhore na rodada extra |
| salas 0..n-1 | `distances[0] = 0`; laços de `0` a `n-1` |

### M15 — Fluxo máximo e emparelhamento
**Tema:** fluxo máximo (Dinic) numa rede com **fonte** e **sumidouro**.  
**Quando aparece:** emparelhar pessoas com coisas; "todos recebem um"; capacidades; caminhos que não repetem arestas.  
**Ideia:** fonte → lado esquerdo (cap 1) → lado direito (cap 1 nos pares permitidos) → sumidouro (cap 1). Fluxo máximo = número de pares.  
**Base:** PC047 (Book Club).
| Variação | O que mudar |
|---|---|
| quantos pares no máximo | imprima `flow` |
| pessoa pode ficar com k itens | `addEdge(source, i, k)` |
| capacidade nas arestas | `addEdge(from, to, cap)` com o valor lido |
| caminhos disjuntos em arestas | cap 1 em cada aresta (não dirigido: nos dois sentidos) |
| capacidade no **nó** | divida `v` em `v` (entrada) e `v + n` (saída) com `addEdge(v, v + n, cap)` |

### M16 — Árvore geradora mínima (Kruskal)
**Tema:** ligar **todos** os nós com o menor custo total, sem ciclos.  
**Quando aparece:** "conectar todas as cidades/casas com custo mínimo", cabos, estradas; "aresta em toda/alguma MST".  
**Ideia:** ordene as arestas por peso e aceite cada uma que liga dois grupos diferentes (`UnionFind`).  
**Base:** `UnionFind` + `kruskal` na seção 8 (não há PC desse tema na lista).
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
// arr[i] = tamanho da maior subseq. ESTRITAMENTE crescente que termina em i
// (reverse = true: vindo da direita)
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

// flood fill da terra ligada a (startRow, 0); guarda a linha mais funda
// de cada coluna (norte) ou a mais alta de cada coluna (sul)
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
// quantos números ainda dá para montar a partir da posição pos, com
// diff = uns - zeros até agora; tight = o prefixo é igual ao de x;
// started = já colocou um 1 (zeros à esquerda não contam)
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

### PC043 Coin Collector (Kosaraju + DP no DAG)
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

### PC045 Complicated Traffic (gargalo com estado (sala, renovações)) — ex45
```java
static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms,
        ArrayList<Node> edges, boolean directed) {
    HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
    for (int i = 0; i < nRooms; i++) graph.put(i, new ArrayList<>());
    for (Node edge : edges) {
        graph.get(edge.from).add(edge);
        if (!directed) graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
    }
    return graph;
}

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
    ArrayList<Node> edges = new ArrayList<>();
    for (int i = 0; i < nEdges; i++){
        int from = Integer.parseInt(next());
        int to = Integer.parseInt(next());
        int weight = Integer.parseInt(next());
        edges.add(new Node(from, to, weight));
    }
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
    HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
    for (int i = 1; i <= nRooms; i++){
        map.put(i, new HashSet<>());
    }
    for (Node edge : edges){
        map.get(edge.from).add(edge.to);
    }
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
        // 0 ... nPeople-1 : pessoas
        // nPeople ... 2*nPeople-1 : livros
        // 2*nPeople ... 2*nPeople+1 : fonte e sumidouro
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
// map = vizinhos SEM peso (seção 1); HashSet ignora a mesma aresta repetida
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
        // ordem única? só se aqui q.size() == 1 sempre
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
// Tempo O((V+E) log V).   não alcançado = Long.MAX_VALUE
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
// CF 567E: d1 a partir de s, d2 a partir de t no grafo INVERTIDO, D = d1[t].
//   A aresta (u,v,w) está em um caminho mínimo se d1[u] + w + d2[v] == D,
//   e em TODOS eles se também cnt1[u] * cnt2[v] == cnt1[t].
```

### Floyd-Warshall (todos os pares, n ≤ ~400)
```java
// d[i][i] = 0, sem aresta = Long.MAX_VALUE / 4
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
static HashMap<Integer, ArrayList<int[]>> adj;          // adj.get(u) = {v, idAresta}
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
// montar: para cada id: adj.get(from).add(new int[]{to, id});
//                       adj.get(to).add(new int[]{from, id});
// rodar: para r = 1..n: if (tin[r] == 0) dfsBridge(r, -1);
```

### Bitmask (n ≤ 20): TSP
```java
// chame tsp(1, 0, ...) com dp[1 << n][n] cheio de -1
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
- Variável chamada `next` (PC035, PC044) compila, mas esconde o método `next()` dentro do bloco: prefira `neighbor`.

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
