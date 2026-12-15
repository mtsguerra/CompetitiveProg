import java.util.*;
import java.io.*;

class exm322 {

    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static PrintWriter out = new PrintWriter(System.out);

    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens())
            st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    // best[i] = maior SOMA de uma subseq. ESTRITAMENTE crescente que termina em i
    static long[] getMaxSumAsc(int[] nums){
        int m = nums.length;
        long[] best = new long[m];
        for (int i = 0; i < m; i++){
            best[i] = nums[i];                          // só ele mesmo
            for (int j = 0; j < i; j++){
                if (nums[j] < nums[i]){                 // nums[i] pode vir depois de nums[j]
                    best[i] = Math.max(best[i], best[j] + nums[i]);
                }
            }
        }
        return best;
    }

    /**
     * O tail com busca binária da LIS guarda o menor final de cada tamanho,
     * o que serve para o TAMANHO mas não para a SOMA (às vezes vale manter
     * um número grande, como o 100). Então, para cada i, olho todos os j
     * antes dele com nums[j] < nums[i] e continuo a melhor soma que termina
     * em j. A resposta é o maior best[i].
     * Tempo: O(n^2)   Espaço: O(n)
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        int m = Integer.parseInt(next());
        int[] nums = new int[m];
        for (int j = 0; j < m; j++){
            nums[j] = Integer.parseInt(next());
        }
        long[] best = getMaxSumAsc(nums);
        long answer = 0;
        for (int i = 0; i < m; i++){
            answer = Math.max(answer, best[i]);
        }
        out.println(answer);
        out.close();
    }
}
