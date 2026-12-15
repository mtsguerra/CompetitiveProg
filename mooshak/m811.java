import java.util.*;
import java.io.*;

class exm811 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    // quantos números ainda dá para montar a partir da posição pos, com
// diff = uns - zeros até agora; tight = o prefixo é igual ao de x;
// started = já colocou um 1 (zeros à esquerda não contam)
    static long count(int pos, int soma, int target, boolean tight,
                      boolean started, long[][][] dp){
        //if (pos == bits.length){
            if (started && soma == target) return 1;
            return 0;
       // }
      //  if (soma > target) return 0;
       // int s = 0;
    //    if (started) s = 1;
     //   if (!tight && dp[pos][soma][s] != -1) return dp[pos][soma][s];
  //      int limit = 1;
        //if (tight) limit = bits[pos];                    // não pode passar
        // de x
   //     long total = 0;
     //   for (int d = 0; d <= limit; d++){
     //       boolean nowStarted = started || d == 1;
     //       int newDiff = soma;
     //       if (nowStarted && d == 1) newDiff++;
    //        if (nowStarted && d == 0) newDiff--;
      //  //    total += count(pos + 1, newDiff, target, tight && d == limit,
             //       nowStarted
           //         , bits, dp);
  //      }
   //     if (!tight) dp[pos][soma][s] = total;      // memo só dos estados
        // livres
   //     return total;
    }

    // quantos números em [1, x] têm mais uns que zeros
   // static long f(long x){
    //    if (x <= 0) return 0;
        //long[][][] dp = new long[bits.length][141][2];
     //   for (long[][] layer : dp){
    //        for (long[] row : layer) Arrays.fill(row, -1);
       // }
       // return count(0, 0, true, false, bits, dp);
  //  }

    /**
     * DP de dígitos nos dígitos binários: f(x) conta os números em [1, x]
     * com mais uns que zeros, montando o número bit a bit da esquerda e
     * guardando (posição, uns - zeros, ainda igual a x?, já começou?).
     * A resposta de [a, b] é f(b) - f(a - 1).
     * Tempo: O(64 * 128 * 2) por f   Espaço: o mesmo
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        int cases = Integer.parseInt(next());
        for (int z = 0; z < cases; z++){
            long a = Long.parseLong(next());
            long b = Long.parseLong(next());
       //     out.println(f(b) - f(a - 1));
        }
        out.close();
    }

}
