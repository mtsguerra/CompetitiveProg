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
}
