import java.util.*;
import java.io.*;

class exm111 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    public static void main(String[] args) throws IOException {
        int n = Integer.parseInt(next());
        long[] alice = new long[n];
        for (int i = 0; i < n; i++){
            alice[i] = Long.parseLong(next());
        }
        int m = Integer.parseInt(next());
        long[] bob = new long[m];
        for (int i = 0; i < m; i++){
            bob[i] = Long.parseLong(next());
        }
        int k = Integer.parseInt(next());
        long[][][] dp = new long[k+1][n + 1][m + 1];
        for (long[][] grid : dp){
            for (long[] row : grid){
                Arrays.fill(row, Long.MIN_VALUE);
            }
        }
        for (long[] row : dp[0]){
            Arrays.fill(row, 0);
        }
        for (int i = 1; i <= n; i++){
            for (int j = 1; j <= m; j++){
                for (int l = 1; l <= k; l++){
                    long takeBoth = Long.MIN_VALUE;
                    long skipOne = Math.max(dp[l][i - 1][j], dp[l][i][j - 1]);
                    if (dp[l-1][i - 1][j - 1] != Long.MIN_VALUE){
                        takeBoth = dp[l-1][i - 1][j - 1] + alice[i - 1] * bob[j - 1];
                    }
                    dp[l][i][j] = Math.max(takeBoth, skipOne);
                }
            }
        }
        out.println(dp[k][n][m]);
        out.close();
    }
}