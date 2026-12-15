import java.util.*;
import java.io.*;

class exm114 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    // menor nº de operações para s[i..j] virar palíndromo
    static int edit(int i, int j, String a, String b, int[][] dp){
        if (i == a.length()) return b.length() - j;
        if (j == b.length()) return a.length() - i;
        if (dp[i][j] != -1) return dp[i][j];
        if (a.charAt(i) == b.charAt(j)){
            return dp[i][j] = edit(i + 1, j + 1, a, b, dp);
        }
        int replace = edit(i + 1, j + 1, a, b, dp);
        int delete = edit(i + 1, j, a, b, dp);
        int insert = edit(i, j + 1, a, b, dp);
        return dp[i][j] = 1 + Math.min(replace, Math.min(delete, insert));
    }

    public static void main(String[] args) throws IOException{
        int cases = Integer.parseInt(next());
        for (int z = 0; z < cases; z++){
            String s1 = next();
            String s2 = next();

            int[][] dp = new int[s1.length()][s2.length()];
            for (int[] row : dp) Arrays.fill(row, -1);
            out.println(edit(0, 0, s1, s2, dp));
        }
        out.close();
    }
}
