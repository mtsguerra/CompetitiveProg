import java.util.*;
import java.io.*;

class mf1m9 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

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
        char[][] grid = new char[r][c];
        int[][] fireGrid = new int[r][c];
        int[][] joaoGrid = new int[r][c];
        for (int[] row : fireGrid) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        for (int[] row : joaoGrid) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        ArrayDeque<int[]> qJoao = new ArrayDeque<>();
        ArrayDeque<int[]> qFire = new ArrayDeque<>();
        for (int i = 0; i < r; i++){
            grid[i] = next().toCharArray();
            for (int j = 0; j < c; j++){
                if (grid[i][j] == 'J'){
                    qJoao.add(new int[]{i, j});
                    joaoGrid[i][j] = 0;
                }
                if (grid[i][j] == 'F'){
                    qFire.add(new int[]{i, j});
                    fireGrid[i][j] = 0;
                }
            }
        }
        while (!qFire.isEmpty()){
            int[] current = qFire.poll();
            int i = current[0];
            int j = current[1];
            if (grid[i][j] == '#') continue;
            for (int k = 0; k < 4; k++){
                int ni = i + dx[k];
                int nj = j + dy[k];
                if (ni < 0 || ni >= r || nj < 0 || nj >= c) continue;
                if (fireGrid[ni][nj] != Integer.MAX_VALUE) continue;
                fireGrid[ni][nj] = fireGrid[i][j] + 1;
                qFire.add(new int[]{ni, nj});
            }
        }
        while (!qJoao.isEmpty()){
            int[] current = qJoao.poll();
            int i = current[0];
            int j = current[1];
            if (grid[i][j] == '#') continue;
            if (joaoGrid[i][j] >= fireGrid[i][j]) continue;
            for (int k = 0; k < 4; k++){
                int ni = i + dx[k];
                int nj = j + dy[k];
                if (ni < 0 || ni >= r || nj < 0 || nj >= c){
                    out.println(joaoGrid[i][j] + 1);
                    out.close();
                    return;
                }
                if (joaoGrid[ni][nj] != Integer.MAX_VALUE) continue;
                joaoGrid[ni][nj] = joaoGrid[i][j] + 1;
                qJoao.add(new int[]{ni, nj});
            }
        }
        out.println("IMPOSSIBLE");
        out.close();
    }


}
