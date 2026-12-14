# TREINO — problemas novos para praticar com a CHEATSHEET (DP I)

**Objetivo:** não é decorar teoria nova; é praticar **reconhecer → achar o template na folha → adaptar**.
Resolva **com a CHEATSHEET aberta**, no seu estilo (`BufferedReader` + `next()`, `dp` top-down, Javadoc).
Todos os exemplos abaixo foram **calculados e conferidos** por mim com um programa de referência.
Teste a sua solução com eles e depois invente 1–2 casos pequenos seus.

**Como usar:** para cada problema: (1) 2 min: ache a **pista** e o **template** (coluna "Folha"); (2) escreva o
**estado em palavras**; (3) codifique; (4) rode os exemplos; (5) se passou, tente descrever **o que mudou** em relação ao template.
**Limite de tempo por problema:** o "alvo". Se estourar, olhe a seção da folha de novo e recomece.

| # | Problema | Parecido com | Folha | Alvo |
|---|---|---|---|---|
| 0 | **PC030 Making Change** (o que você ainda não fez) | ex31 | 4 (Moedas) | 40 min |
| 1 | Harmonia com exatamente K pares | PC026 | 4 (`maxDot`) | 20 min |
| 2 | Melodia comum (LCS de números) | PC026 | 4 (`lcs`) | 10 min |
| 3 | Cortar a vara | PC027 | 4 (`aux`) | 20 min |
| 4 | Multiplicação de matrizes | PC027 | 4 (`aux`) | 20 min |
| 5 | Maior subsequência bitônica | PC028 | 4 (`maxSeqAsc`) | 15 min |
| 6 | Subsequência crescente de soma máxima | PC028 | 4 (LIS) | 15 min |
| 7 | Palíndromo só com inserções | PC029 | 4 (`lcs`/`nMoves`) | 10 min |
| 8 | Distância de edição | PC029 | 4 (`edit`) | 10 min |
| 9 | Quantas formas de pagar | PC031 | 4 (knapsack/moedas) | 10 min |
| 10 | Moedas limitadas (mínimo) | PC031/PC030 | 4 (`minCoinsBounded`) | 15 min |
| 11 | Moedas ilimitadas (mínimo) | PC030 | 4 (`minCoinsUnbounded`) | 10 min |
| 12 | Pagar com troco (variante do PC030) | PC030 | 4 (as duas) | 25 min |

**Ordem sugerida para hoje:** `3 → 4` (você disse que o PC027 está inseguro) → `0` (PC030, novo) → `1 → 5 → 7 → 9`;
o resto se sobrar tempo. Se só tiver ~2 h: `3, 4, 0, 1, 5`.

---

## 0. PC030 Making Change — dicas (sem código; é o único que você ainda não fez)
O enunciado você já tem. Não resolvi para você; só um roteiro de perguntas:
1. **Unidade:** todos os valores são múltiplos de 5c. Em que unidade você trabalha para só usar `int`?
2. **Leitura do valor:** `"0.95"`. Como transformar em inteiro **sem** `double`? (texto, tirar o ponto.) A entrada termina em `0 0 0 0 0 0`.
3. **Quem paga o quê:** você paga uma nota `t >= preço` com as **suas** moedas (quantidades limitadas). O lojista dá o troco com moedas **ilimitadas**.
   Que dois vetores `dp` isso pede? Qual deles é o do ex31?
4. **Combinação:** o custo total para a nota `t` é `pay[t] + change[t - preço]`. Qual `t` você testa? Até onde?
5. **Casos:** `pay[t]` impossível; troco impossível. Como tratar os dois com `INF`?
Exemplos do enunciado: `2 4 2 2 1 0 0.95` → `2`; `2 4 2 0 1 0 0.55` → `3`.

---

## 1. Harmonia com exatamente K pares (parecido com PC026)
**Enunciado.** Igual ao PC026, mas agora são escolhidos **exatamente K** pares (subsequências de Alice e Bob, ambas de tamanho K, na ordem
original). Maximize a soma dos produtos. Garante-se `K ≤ min(n, m)`.
**Entrada:** `n`, a sequência de Alice; `m`, a sequência de Bob; `K`. **Saída:** o máximo.
```
4          4
2 1 -2 5   2 1 -2 5
3          3
3 0 -6     3 0 -6
2          1
→ 18       → 15
```
```
5
1 -1 2 -2 3
4
-1 2 -3 1
3
→ 13
```
**Folha:** `maxDot` (ex26). **O que muda:** o estado ganha uma dimensão `c` (quantos pares já formei); a base é `c == 0 → 0`; agora **tomar o par** consome 1 de `c`.
**Armadilha:** o "−infinito" para estados impossíveis (não some nele sem testar).

## 2. Melodia comum (LCS de números)
**Enunciado.** Duas sequências de inteiros. Qual o tamanho da maior subsequência **comum**? **Entrada:** `n`, A; `m`, B. **Saída:** o tamanho.
```
7                       3
1 3 4 1 2 1 3           5 6 7
7                       3
3 4 1 2 1 3 5           1 2 3
→ 6                     → 0
```
**Folha:** `lcs`. **O que muda:** compara `int` em vez de `char`. Exercício de aquecimento.

## 3. Cortar a vara (parecido com PC027)
**Enunciado.** Uma vara de comprimento `L` precisa ser cortada em `c` posições dadas (crescentes). Cortar um pedaço de comprimento `x` custa `x`
(independente de onde). Em que ordem cortar para o custo total ser **mínimo**? **Entrada:** `L`, `c`, as `c` posições. **Saída:** o mínimo.
```
10 3       100 3        7 4
2 4 7      25 50 75     1 3 4 5
→ 20       → 200        → 16
```
**Folha:** `aux` (Mixtures). **O que muda:** os "extremos" do intervalo são as posições de corte (acrescente `0` e `L` ao vetor); `aux(i,j)` = custo mínimo de cortar entre as posições `i` e `j`;
o custo do último corte é `pos[j] - pos[i]`. **Armadilha:** caso base é `j - i < 2` (não há corte entre eles).

## 4. Multiplicação de matrizes (parecido com PC027)
**Enunciado.** Há `n` matrizes em fila; a matriz `i` tem dimensões `p[i-1] × p[i]`. Multiplicar `A (p×q)` por `B (q×r)` custa `p·q·r` multiplicações escalares.
Qual a ordem (parênteses) de **menor custo** total? **Entrada:** `n`, depois `n+1` inteiros `p0..pn`. **Saída:** o mínimo.
```
3             4                  1
10 30 5 60    40 20 30 10 30     10 20
→ 4500        → 26000            → 0
```
**Folha:** `aux`. **O que muda:** o custo de juntar `[i..k]` com `[k+1..j]` é `p[i]·p[k+1]·p[j+1]` (em vez de `cor·cor`). Sem `% 100` e **sem prefixo**.

## 5. Maior subsequência bitônica (parecido com PC028)
**Enunciado.** Dada uma sequência, ache o tamanho da maior subsequência que é **estritamente crescente e depois estritamente decrescente** (os dois lados **podem ter tamanhos diferentes**;
um lado pode ter só o pico). **Entrada:** `n`, a sequência. **Saída:** o tamanho.
```
8                 6                  6                  3
1 11 2 10 4 5 2 1  12 11 40 5 3 1    80 60 30 40 20 10  1 2 3
→ 6               → 5               → 5               → 3
```
**Folha:** `maxSeqAsc` (duas chamadas, `reverse=false` e `true`). **O que muda:** a resposta é `max(L[i] + R[i] - 1)`, não `2·min - 1`.

## 6. Subsequência crescente de soma máxima
**Enunciado.** Ache a subsequência **estritamente crescente** cuja **soma** é máxima. **Entrada:** `n`, a sequência (positivos). **Saída:** a soma. `n ≤ 2000`.
```
7                    4          4
1 101 2 3 100 4 5    3 4 5 10   10 5 4 3
→ 106                → 22       → 10
```
**Folha:** LIS. **O que muda e a pegadinha:** o truque do `tail` com busca binária serve para **tamanho**, não para soma. Com `n ≤ 2000` faça `O(n²)`:
`best[i] = a[i] + max(best[j] : j < i, a[j] < a[i])`.

## 7. Palíndromo só com inserções
**Enunciado.** Dada uma string, qual o **menor número de inserções** de caracteres para virar palíndromo? **Entrada:** `T`, depois `T` strings. **Saída:** uma linha por caso.
```
4
abcd
aab
racecar
abcda
→ 3
→ 1
→ 0
→ 2
```
**Folha:** `n - lcs(s, reverse(s))` ou a recursão do ex29 sem `replace`/`delete`. **Dica:** escolha um e depois confira com o outro.

## 8. Distância de edição
**Enunciado.** Duas strings; quantas operações (inserir, remover ou trocar um caractere) para transformar a primeira na segunda? **Entrada:** `T`, depois `T` pares de strings. **Saída:** uma linha por caso.
```
3
kitten sitting
sunday saturday
abc abc
→ 3
→ 3
→ 0
```
**Folha:** `edit`. Aquecimento direto.

## 9. Quantas formas de pagar
**Enunciado.** Há `n` tipos de moeda (quantidades **ilimitadas**). De quantas maneiras (combinações, **ordem não importa**) dá para pagar exatamente `X`? Responda módulo `1 000 000 007`.
**Entrada:** `n X`, depois as `n` moedas. **Saída:** o número.
```
3 9      2 4     1 3
2 3 5    1 2     2
→ 3      → 3     → 0
```
**Folha:** knapsack, comentário "contar formas". **Armadilha:** moeda por **fora** = combinações; `v` por fora = sequências (conta a ordem).

## 10. Moedas limitadas (mínimo)
**Enunciado.** Há `n` tipos de moeda com **quantidades limitadas**. Qual o menor número de moedas para pagar exatamente `X`? Se impossível, `-1`.
**Entrada:** `n X`; os `n` valores; as `n` quantidades. **Saída:** o mínimo ou `-1`.
```
3 18      2 9      2 3      3 6
1 5 10    2 5      2 5      1 3 4
3 2 1     2 1      2 1      5 5 5
→ 5       → 3      → -1     → 2
```
**Folha:** `minCoinsBounded`. **O que muda:** nada no código; é treinar a **leitura** e o **`-1`** (`INF`).

## 11. Moedas ilimitadas (mínimo)
**Enunciado.** Igual ao 10, mas as moedas são **ilimitadas**. **Entrada:** `n X`, as `n` moedas. **Saída:** o mínimo ou `-1`.
```
3 6      1 3     4 63
1 3 4    2       1 5 10 25
→ 2      → -1    → 6
```
**Folha:** `minCoinsUnbounded`. Note que o guloso (pegar a maior moeda) falharia no primeiro exemplo (`4+1+1`).

## 12. Pagar com troco (variante do PC030)
**Enunciado.** Você tem moedas de valores `1, 3, 4` em quantidades limitadas. O lojista tem **infinitas** moedas dos mesmos valores `1, 3, 4`.
Você paga o **preço** entregando algumas moedas (o total pago pode ser **maior** que o preço); o lojista devolve o troco com o **menor** número de moedas dele.
Minimize o número total de moedas que **trocam de mãos** (as suas mais as do troco).
**Entrada:** `c1 c3 c4` (quantidades que você tem) e o `preço`. **Saída:** o mínimo.
```
2 1 1 5      2 1 1 6      0 0 2 5
→ 2          → 3          → 3
```
(Terceiro: só duas moedas de 4: paga 8, o troco é 3 = uma moeda de 3 → 3 moedas no total.)
**Folha:** `minCoinsBounded` (você paga) + `minCoinsUnbounded` (troco) + o laço sobre `t`. **É a mesma estrutura do PC030**: faça só depois dele, para fixar.

---

## Depois de resolver
- **Conferiu todos os exemplos?** Então invente um caso de **borda** (n=1, tudo negativo, impossível) e veja se passa.
- **Descreva em uma frase:** "o template era X; mudei Y". Se não conseguir, releia a seção da folha.
- Me mande o código se quiser que eu comente (sem resolver por você).
