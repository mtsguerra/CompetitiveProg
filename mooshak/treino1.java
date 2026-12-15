import java.util.*;
import java.io.*;

class treino1 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    public static void main(String[] args) throws IOException{
        int aSize = Integer.parseInt(next());
        long[] a = new long[aSize];
        for (int i = 0; i < aSize; i++){
            a[i] = Long.parseLong(next());
        }
        int bSize = Integer.parseInt(next());
        long[] b = new long[bSize];
        for (int i = 0; i < bSize; i++){
            b[i] = Long.parseLong(next());
        }
        int k = Integer.parseInt(next());
        int[][] manyLeft = new int[aSize + 1][bSize + 1];
        long[][] dp = new long[aSize + 1][bSize + 1];
        for (int i = 0; i <= aSize; i++){
            Arrays.fill(dp[i], Integer.MIN_VALUE);
            Arrays.fill(manyLeft[i], k);
        }
        for (int i = 1; i <= aSize; i++){
            for (int j = 1; j <= bSize; j++){
                if (manyLeft[i][j] == 0){
                    continue;
                }
                long currentProduct = a[i - 1] * b[j - 1];
                long takeBoth = Math.max(currentProduct, dp[i - 1][j - 1] + currentProduct);
                long skipOne = Math.max(dp[i - 1][j], dp[i][j - 1]);
                if (takeBoth > skipOne){
                    manyLeft[i][j] = manyLeft[i - 1][j - 1] - 1;
                }
                dp[i][j] = Math.max(takeBoth, skipOne);
            }
        }
        out.println(dp[aSize][bSize]);
        out.close();
    }
}