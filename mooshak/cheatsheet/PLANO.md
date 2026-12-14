# PLANO — até o Contest #2 (15/12, 16:00)

**Princípio:** não aprender técnica nova. Treinar o ciclo da prova:
**reconhecer o modelo (CHEATSHEET seção 2/3) → copiar a solução → mudar as linhas → testar.**
Sempre com a folha aberta e sem olhar a internet. Cronometre cada exercício.

## Hoje à noite (~3 h)
| Tempo | O quê | Por quê |
|---|---|---|
| 20 min | Ler a **seção 3 (previsões)** inteira. Ao lado de cada M, escrever de cabeça o estado/ideia em 1 linha | é o que você vai consultar na prova |
| 20 min | **TREINO 1** (exatamente K pares), que já começou: `dp[c][i][j]` | fecha o M1 |
| 15 min | **TREINO 3** (cortar a vara) a partir do PC027 | M2 (PC027 era o mais inseguro) |
| 15 min | **TREINO 5** (bitônica) a partir do PC028 | M3: mudar 1 linha |
| 20 min | **D1** abaixo (DP de dígitos em decimal) a partir do PC037 | M8, o modelo mais "decorável" |
| 15 min | **D2** abaixo (ilhas) a partir do PC038 | M9 |
| 15 min | **D3** abaixo (Dijkstra em grafo) a partir do PC044 | M13 |
| 30 min | **PC030 Making Change** (o único da lista que você não fez) | M4, dicas no TREINO 0 |
| 10 min | Reler a **seção 9 (bugs)** e anotar à mão o seu bug mais comum na 1ª página | |

Se só tiver ~1h30: TREINO 3 → D1 → D3 → reler a seção 9.

## Amanhã de manhã (~2–3 h)
1. **Simulado de 1h30**, com a folha impressa e sem ajuda: TREINO 4, 7, 10 e D4 abaixo. Mesma regra
   da prova: travou 30 min, passa para o próximo.
2. 30 min: corrigir o simulado. Para cada erro, anotar à mão **na folha** a linha que faltou.
3. **Imprimir** a CHEATSHEET (1712 linhas: use fonte de código 8–9 pt para caber nas 25 páginas).
   Ordem de prioridade se precisar cortar: seções 2, 3, 9, 4–7 e, por último, a 8.

## Antes da prova
Nada novo depois do almoço. Só reler a seção 0 (estratégia) e a seção 3 em diagonal.

---

## Exercícios novos de "copiar e mudar" (exemplos conferidos com programa de referência)

### D1 — Soma dos dígitos (M8, base PC037)
Quantos inteiros em `[a, b]` têm a **soma dos dígitos decimais** igual a `S`?
Entrada: `T` e depois `T` linhas `a b S`. **Mude:** os dígitos de `Long.toString(x)`, `d` de 0 a 9,
estado = soma (em vez de `diff`), base `soma == S`.
```
3
1 100 5           → 6
10 1000 10        → 63
1 1000000 27      → 55252
```

### D2 — Ilhas (M9, base PC038)
Grid de `#` (terra) e `.` (água), 4 direções. Imprima **o número de ilhas e o tamanho da maior**.
Entrada: `h w` e as `h` linhas. **Mude:** só começar a BFS em `#`; o `bfs` devolve o tamanho.
```
5 5
##..#
#...#
..#..
....#
##.##        → 5 3
```
```
2 4
....
....         → 0 0
```

### D3 — Menor caminho em grafo (M13, base PC044 + `buildGraph`)
`n m`, depois `m` linhas `a b w` (estradas **não dirigidas**, salas 1..n). Menor custo de 1 até n, ou `-1`.
**Mude:** o laço dos 4 vizinhos vira `for (Node edge : graph.get(node))`, e `distances[1] = 0`.
```
5 6
1 2 2
2 5 5
1 3 1
3 4 1
4 5 2
2 3 1        → 4
```
```
4 2
1 2 3
3 4 1        → -1
```

### D4 — High Score do mínimo (M14, base PC046)
Igual ao PC046, mas queremos o **menor** score de 1 até n; imprima `-1` se ele puder ser
arbitrariamente **pequeno**. **Mude:** `MAX_VALUE`, `Math.min` e `>` na detecção (tabela do M14).
Teste: o exemplo do PC046 com os pesos de sinal trocado (`-3, 1, 2, -7, -4`) → `-5`.
