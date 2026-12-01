import java.io.*;
import java.util.*;

class ex34 {

    private static int rec(int b, int c, int[][] dp, int[] distances, int gap,
                           int cols){
        if (b==0) return 0;
        if (c>=cols) return 10000000;
        if (dp[b][c]!=-1) return dp[b][c];
        int skip = rec(b, c+1, dp, distances, gap, cols);
        int take = distances[c] + rec(b-1, c+gap, dp, distances, gap, cols);
        return dp[b][c] = Math.min(skip, take);
    }

    /**
     * First, I start creating the grid with all the lands on both sides;
     * after that I'll find out the farthest piece of land of each side by
     * doing a BFS, starting from each left edge of the grid and searching
     * only the four cardinal directions from each cell. Now with this I can
     * have the distances of each column, and with that I solve it by doing a
     * dp with memoization, recursively, using the option of taking and
     * skipping that given column.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        StringTokenizer st = new StringTokenizer(in.readLine());

        int rows = Integer.parseInt(st.nextToken());
        int cols = Integer.parseInt(st.nextToken());
        st = new StringTokenizer(in.readLine());
        int nBridges = Integer.parseInt(st.nextToken());
        int minimumSpace = Integer.parseInt(st.nextToken());

        boolean[][] grid = new boolean[rows][cols];
        int[] northFarthest = new int[cols];
        int[] southFarthest = new int[cols];
        Arrays.fill(southFarthest, rows-1);
        int [] distances = new int[cols];

        for (int i = 0; i < rows; i++) {
            String currentRow = in.readLine();
            for (int j = 0; j < cols; j++) {
                grid[i][j] = currentRow.charAt(j) == '#';
            }
        }

        ArrayDeque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, 0});
        grid[0][0] = false;
        while(!q.isEmpty()) {
            int[] curr = q.poll();
            int row = curr[0];
            int col = curr[1];
            if (row>northFarthest[col]) northFarthest[col] = row;
            int newRow;
            int newCol;
            for (int i=0; i<4; i++){
                switch (i){
                    case 0:
                        newRow = row-1;
                        if (newRow>=0 && grid[newRow][col]) {
                            q.add(new int[]{newRow, col});
                            grid[newRow][col] = false;
                        }
                        break;
                    case 1:
                        newRow = row+1;
                        if (newRow<rows && grid[newRow][col]) {
                            q.add(new int[]{newRow, col});
                            grid[newRow][col] = false;
                        }
                        break;
                    case 2:
                        newCol = col-1;
                        if (newCol >= 0 && grid[row][newCol]){
                            q.add(new int[]{row, newCol});
                            grid[row][newCol] = false;
                        }
                        break;
                    case 3:
                        newCol = col+1;
                        if (newCol < cols && grid[row][newCol]){
                            q.add(new int[]{row, newCol});
                            grid[row][newCol] = false;
                        }
                        break;
                }
            }
        }
        q.add(new int[]{rows-1,0});
        grid[rows-1][0] = false;
        while(!q.isEmpty()){
            int[] curr = q.poll();
            int row = curr[0];
            int col = curr[1];
            if (row<southFarthest[col]) southFarthest[col] = row;
            int newRow;
            int newCol;
            for (int i=0;i<4;i++){
                switch (i){
                    case 0:
                        newRow = row-1;
                        if (newRow >= 0 && grid[newRow][col]){
                            q.add(new int[]{newRow, col});
                            grid[newRow][col] = false;
                        }
                        break;
                    case 1:
                        newRow = row+1;
                        if (newRow < rows && grid[newRow][col]){
                            q.add(new int[]{newRow, col});
                            grid[newRow][col] = false;
                        }
                        break;
                    case 2:
                        newCol = col-1;
                        if (newCol >= 0 && grid[row][newCol]){
                            q.add(new int[]{row, newCol});
                            grid[row][newCol] = false;
                        }
                        break;
                    case 3:
                        newCol = col+1;
                        if (newCol < cols && grid[row][newCol]){
                            q.add(new int[]{row, newCol});
                            grid[row][newCol] = false;
                        }
                        break;
                }
            }
        }
        for (int i=0; i<cols;i++){
            distances[i] = southFarthest[i] - northFarthest[i]-1;
        }
        int[][] dp = new int[nBridges+1][cols];
        for (int[] row : dp) Arrays.fill(row, -1);
        out.println(rec(nBridges, 0, dp, distances, minimumSpace+1, cols));
        out.close();
    }
}