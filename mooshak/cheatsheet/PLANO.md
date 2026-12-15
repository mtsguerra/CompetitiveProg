# PLANO — até o Contest #2 (15/12, 16:00)

**Princípio:** não aprender técnica nova. Treinar o ciclo da prova:
**reconhecer o modelo (CHEATSHEET seção 2/3) → copiar a solução → mudar as linhas → testar.**
O método completo está no `TREINO.md`, seção B. Os números abaixo são exercícios do `TREINO.md`.

## Hoje à noite (~3 h)
| Tempo | O quê | Por quê |
|---|---|---|
| 15 min | `TREINO` **A** (previsões) + **C** (reconhecimento rápido, 16 itens; corrija com a **F**) | treina o passo mais importante: achar o modelo |
| 20 min | **1.1** (exatamente K pares), que já começou | fecha o M1 |
| 15 min | **2.1** (cortar a vara) | M2: PC027 era o mais inseguro |
| 10 min | **3.1** (bitônica) | M3: mudar uma linha |
| 20 min | **8.1** (soma dos dígitos) | M8, o modelo mais "decorável" |
| 15 min | **9.1** (ilhas) | M9, o tema com mais chance |
| 15 min | **13.1** (Dijkstra em grafo) | M13, a partir do seu ex44 |
| 40 min | **4.0 PC030 Making Change** | o único da lista que falta |
| 10 min | Reler a **seção 9** da CHEATSHEET; anotar à mão o seu bug mais comum | |

Se só tiver ~1h30: C → 2.1 → 13.1 → 9.1 → reler a seção 9.

## Dia da prova (15/12): 13:15 → 16:00
| Hora | O quê | Regra |
|---|---|---|
| 13:15–13:35 | **Imprimir o `CHEATSHEET.pdf`** (25 págs, escala 100%). Conferir se nenhuma página saiu cortada e grampear | primeiro, porque impressora falha |
| 13:35–13:50 | `TREINO` **C** sem olhar a **F** (ontem: 9/16). Errou → escreva à mão, no topo da pág. da seção 2, a pista que faltou | o passo que mais pontua |
| 13:50–14:10 | **9.2** (M9 grid), **só com o papel** | o tema mais provável |
| 14:10–14:30 | **14.1** (Bellman-Ford): copiar o PC046 e trocar as linhas do trecho "era MIN/era max" | o único modelo de Grafos II que você ainda não fez |
| 14:30–14:40 | `m221`: arrumar só a leitura (`L c`, c posições). O resto já está certo | M2 fechado em 10 min |
| 14:40–15:20 | **Almoço e pausa, sem tela** | cabeça descansada vale mais que um exercício |
| 15:20–15:40 | Reler a seção **0** (estratégia) e a **9** (bugs). Passar a seção 3 em diagonal, só os "Não confundir" | nada novo |
| 15:40–16:00 | Abrir o IDE com o esqueleto (seção 1) num arquivo vazio. Folha, caneta, água | entrar já pronto |

**Se travar em um exercício do treino:** 20 min e passa. Hoje não é dia de resolver tudo, é de
chegar com o ciclo automático.

### Na prova (16:00–19:30)
1. **15 min:** ler os 5 e escrever `M?` ao lado de cada um (seção 2). Ordenar do mais fácil ao mais difícil.
2. Pontuação parcial: se a solução certa não sai, mande **força bruta** para os casos pequenos e depois melhore.
3. **30 min travado → próximo problema.** Volte com o tempo que sobrar.
4. Antes de cada envio, testar o exemplo **e** um caso de borda (n = 1, sem caminho → -1, resposta que estoura `int` → `long`).
