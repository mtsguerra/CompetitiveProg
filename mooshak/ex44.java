import java.util.*;
import java.io.*;

class ex44 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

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
}