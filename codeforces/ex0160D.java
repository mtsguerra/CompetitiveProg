import java.io.*;
import java.util.*;

class ex0160D{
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

    static class UnionFind{
        int[] parent;
        int[] rank;
        UnionFind(int n){
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }
        int find(int x){
            while (parent[x] != x){
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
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

    /**
     * I process the edges in groups of equal weight (like Kruskal, but all
     * the edges of the same weight at once). Before the group, an edge whose
     * ends are already in the same component can not be in any MST ("none").
     * The other edges of the group connect different components, so I build
     * a small multigraph between the components (using the roots of the DSU)
     * with only these edges: an edge that is a bridge there is in every MST
     * ("any"), otherwise it is in some but not in all ("at least one"). The
     * bridges are found with an iterative DFS (low link) and the id of the
     * edge, to handle parallel edges. After the group I union all its edges.
     * Only the nodes touched by the group are reset, so the total is
     * Time: O(m log m)   Space: O(n + m)
     */
    public static void main(String[] args) throws IOException{
        int nNodes = Integer.parseInt(next());
        int nEdges = Integer.parseInt(next());
        Node[] edges = new Node[nEdges];
        for (int i = 0; i < nEdges; i++){
            int from = Integer.parseInt(next());
            int to = Integer.parseInt(next());
            int weight = Integer.parseInt(next());
            edges[i] = new Node(from, to, weight);
        }
        Integer[] order = new Integer[nEdges];
        for (int i = 0; i < nEdges; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(edges[a].weight, edges[b].weight));

        String[] answer = new String[nEdges];
        UnionFind uf = new UnionFind(nNodes + 1);

        int[] head = new int[nNodes + 1];                  // adjacency of the group graph
        int[] tin = new int[nNodes + 1];
        int[] low = new int[nNodes + 1];
        int[] iterator = new int[nNodes + 1];
        int[] parentEdge = new int[nNodes + 1];
        int[] parentNode = new int[nNodes + 1];
        Arrays.fill(head, -1);
        int[] edgeTo = new int[2 * nEdges];
        int[] edgeNext = new int[2 * nEdges];
        int[] edgeId = new int[nEdges];                    // original index of candidate k
        boolean[] isBridge = new boolean[nEdges];

        int start = 0;
        while (start < nEdges){
            int end = start;
            while (end < nEdges && edges[order[end]].weight == edges[order[start]].weight){
                end++;
            }
            int candidates = 0;
            ArrayList<Integer> touched = new ArrayList<>();
            for (int i = start; i < end; i++){
                int id = order[i];
                int a = uf.find(edges[id].from);
                int b = uf.find(edges[id].to);
                if (a == b){
                    answer[id] = "none";
                    continue;
                }
                edgeId[candidates] = id;
                edgeTo[2 * candidates] = b;
                edgeNext[2 * candidates] = head[a];
                head[a] = 2 * candidates;
                edgeTo[2 * candidates + 1] = a;
                edgeNext[2 * candidates + 1] = head[b];
                head[b] = 2 * candidates + 1;
                touched.add(a);
                touched.add(b);
                candidates++;
            }

            int timer = 0;
            ArrayDeque<Integer> stack = new ArrayDeque<>();
            for (int root : touched){
                if (tin[root] != 0) continue;
                tin[root] = ++timer;
                low[root] = tin[root];
                iterator[root] = head[root];
                parentEdge[root] = -1;
                stack.push(root);
                while (!stack.isEmpty()){
                    int u = stack.peek();
                    if (iterator[u] != -1){
                        int slot = iterator[u];
                        iterator[u] = edgeNext[slot];
                        int k = slot / 2;
                        if (k == parentEdge[u]) continue;
                        int v = edgeTo[slot];
                        if (tin[v] != 0){
                            low[u] = Math.min(low[u], tin[v]);
                        }
                        else {
                            tin[v] = ++timer;
                            low[v] = tin[v];
                            iterator[v] = head[v];
                            parentEdge[v] = k;
                            parentNode[v] = u;
                            stack.push(v);
                        }
                    }
                    else {
                        stack.pop();
                        if (parentEdge[u] != -1){
                            int p = parentNode[u];
                            low[p] = Math.min(low[p], low[u]);
                            if (low[u] > tin[p]) isBridge[parentEdge[u]] = true;
                        }
                    }
                }
            }

            for (int k = 0; k < candidates; k++){
                if (isBridge[k]) answer[edgeId[k]] = "any";
                else answer[edgeId[k]] = "at least one";
                isBridge[k] = false;
            }
            for (int node : touched){
                head[node] = -1;
                tin[node] = 0;
            }
            for (int i = start; i < end; i++){
                int id = order[i];
                uf.union(edges[id].from, edges[id].to);
            }
            start = end;
        }

        for (int i = 0; i < nEdges; i++){
            out.println(answer[i]);
        }
        out.close();
    }
}
