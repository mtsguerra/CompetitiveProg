import java.util.*;
import java.io.*;

class exm1322 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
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

    static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms,
                                                        ArrayList<Node> edges, boolean directed){
        HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
        for (int i = 1; i <= nRooms; i++){
            graph.put(i, new ArrayList<>());
        }
        for (Node edge : edges){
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

        int[][] best = new int[nNodes+1][k + 1];
        for (int[] row : best) Arrays.fill(row, Integer.MAX_VALUE);
        best[1][0] = 0;
        PriorityQueue<int[]> queue =
                new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        queue.add(new int[]{0, 1, 0});
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int value = current[0];
            int node = current[1];
            int used = current[2];
            if (value > best[node][used]) continue;
            for (Node neighbor : graph.get(node)) {
                int w = neighbor.weight;
                int keep = value + w;
                if (keep < best[neighbor.to][used]) {
                    best[neighbor.to][used] = keep;
                    queue.add(new int[]{keep, neighbor.to, used});
                }
                if (used < k) {
                    int free = value + 0;
                    if (free < best[neighbor.to][used + 1]) {
                        best[neighbor.to][used + 1] = free;
                        queue.add(new int[]{free, neighbor.to, used + 1});
                    }
                }
            }
        }
        int answer = Integer.MAX_VALUE;
        for (int u = 0; u <= k; u++) answer = Math.min(answer, best[nNodes][u]);
        out.println(answer);
        out.close();
    }

}
