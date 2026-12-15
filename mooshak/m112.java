import java.util.*;
import java.io.*;

class exm112 {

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
        long[][] dp = new long[n + 1][m + 1];
        for (int i = 0; i <= n; i++){
            Arrays.fill(dp[i], 0);
        }
        for (int i = 1; i <= n; i++){
            for (int j = 1; j <= m; j++){
                long currentProduct = alice[i - 1] * bob[j - 1];
                long takeBoth = Math.max(currentProduct, dp[i - 1][j - 1] + currentProduct);
                long skipOne = Math.max(dp[i - 1][j], dp[i][j - 1]);
                dp[i][j] = Math.max(takeBoth, skipOne);
            }
        }
        out.println(dp[n][m]);
        out.close();
    }
}