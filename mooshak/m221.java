import java.util.*;
import java.io.*;

class exm221 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    // menor fumaça para misturar tudo em [i..j]
    static long aux(int i, int j, int[] prefix, long[][] dp){
        if (i == j) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        long minSmoke = Long.MAX_VALUE;
        for (int k = i; k < j; k++){                     // última mistura: [i..k] com [k+1..j]
            long total = aux(i, k, prefix, dp)
                    + aux(k + 1, j, prefix, dp)
                    +  prefix[j + 1] - prefix[i];
            if (total < minSmoke) minSmoke = total;
        }
        return dp[i][j] = minSmoke;
    }

    /**
     * A cor de um intervalo misturado não depende da ordem, é a soma mod 100,
     * então guardo um vetor de prefixos para obtê-la em O(1). Depois aux(i, j)
     * testa todo corte k como a última mistura do intervalo, recursivamente,
     * com memoização.
     * Tempo: O(n^3)   Espaço: O(n^2)
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        int n = Integer.parseInt(next());
        int c = Integer.parseInt(next());
        int[] prefix = new int[n + 1];
        for (int i = 0; i < n; i++){
            prefix[i + 1] = prefix[i] + Integer.parseInt(next());
        }
        long[][] dp = new long[n][n];
        for (int i = 0; i < n; i++){
            Arrays.fill(dp[i], -1);
        }
        out.println(aux(0, n - 1, prefix, dp));
        out.close();
    }

}