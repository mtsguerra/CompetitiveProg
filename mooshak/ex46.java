import java.io.*;
import java.util.*;

class ex46{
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

    public static void main(String[] args) throws IOException{
        int nRooms = Integer.parseInt(next());
        int nTunnels = Integer.parseInt(next());
        ArrayList<Node> tunnels = new ArrayList<>();
        for (int i=0; i<nTunnels; i++){
            int from = Integer.parseInt(next());
            int to = Integer.parseInt(next());
            int weight = Integer.parseInt(next());
            tunnels.add(new Node(from, to, weight));
        }
        long score = 0;
        long[] distances = new long[nRooms+1];
        Arrays.fill(distances, Long.MIN_VALUE);
        distances[1] = 0;
        for (int i=0; i<nRooms-1; i++){
            for (Node tunnel : tunnels){
                if (distances[tunnel.from] != Long.MIN_VALUE ) distances[tunnel.to] = Math.max(distances[tunnel.to],
                            distances[tunnel.from] + tunnel.weight);
            }
        }
        HashMap<Integer, HashSet<Integer>> map = new HashMap<>();
        for (int i = 1; i <= nRooms; i++){
            map.put(i, new HashSet<>());
        }
        for (Node tunnel : tunnels) {
            map.computeIfAbsent(tunnel.from, k -> new HashSet<>()).add(tunnel.to);
        }
        Deque<Integer> queue = new ArrayDeque<>();
        for (Node tunnel : tunnels){
            if (distances[tunnel.from] != Long.MIN_VALUE ){
                if (distances[tunnel.to] < distances[tunnel.from] + tunnel.weight){
                    queue.add(tunnel.to);
                }
            }
        }
        boolean[] visited = new boolean[nRooms+1];
        while(!queue.isEmpty()){
            int current = queue.poll();
            if (visited[current]) continue;
            visited[current] = true;
            for (int next : map.get(current)){
                if (!visited[next]){
                    queue.add(next);
                }
            }
        }
        if (visited[nRooms]) out.println(-1);
        else out.println(distances[nRooms]);
        out.close();
    }
}