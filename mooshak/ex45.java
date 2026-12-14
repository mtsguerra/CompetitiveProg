import java.io.*;
import java.util.*;

class ex45{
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
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }
    static HashMap<Integer, ArrayList<Node>> buildGraph(int nRooms, ArrayList<Node> edges, boolean directed) {
        HashMap<Integer, ArrayList<Node>> graph = new HashMap<>();
        for (int i = 0; i < nRooms; i++) graph.put(i, new ArrayList<>());            // salas 0..N-1
        for (Node edge : edges) {
            graph.get(edge.from).add(edge);
            if (!directed) graph.get(edge.to).add(new Node(edge.to, edge.from, edge.weight));
        }
        return graph;
    }

    /**
     * It is a widest path problem (maximize the smallest velocity of the
     * path), so I use a Dijkstra with a max priority queue, but the state is
     * not only the room: it is (room, renovations used). For each road there
     * are two options: pass without renovating (value = min(value, w)) or
     * renovate it, if there are renovations left (value = min(value, 2w) and
     * one more renovation used). best[room][used] keeps the best value known
     * for that state, and the answer is the best value at the last room with
     * any number of renovations used (at most K).
     * Time: O((N*K + E*K) * log(N*K))   Space: O(N*K + E)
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
        for (int[] row : best) Arrays.fill(row, Integer.MIN_VALUE);          // MIN = state not reached
        best[0][0] = Integer.MAX_VALUE;                                      // no road used yet: min(MAX, w) = w
        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(b[0], a[0]));   // {value, room, used}
        queue.add(new int[]{Integer.MAX_VALUE, 0, 0});
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int value = current[0];
            int node = current[1];
            int used = current[2];
            if (value < best[node][used]) continue;                          // old entry
            for (Node neighbor : graph.get(node)) {
                int keep = Math.min(value, neighbor.weight);                 // without renovating
                if (keep > best[neighbor.to][used]) {
                    best[neighbor.to][used] = keep;
                    queue.add(new int[]{keep, neighbor.to, used});
                }
                if (used < k) {                                              // renovating this road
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
}
