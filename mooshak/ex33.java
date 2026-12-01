import java.io.*;
import java.util.Arrays;

class ex33 {

    /*private static int possibleSequences (int nFriends, int maxSeq,
                                          int currentSeq, int currentFriends,
                                          int currentAlice, int currentBob){
        if (currentFriends == nFriends){
            if (currentAlice == currentBob && Math.abs(currentSeq) <= maxSeq){
                return 1;
            }
            return 0;
        }
        int acc = 0;
        if (Math.abs(currentSeq) > maxSeq) return 0;

        if (currentAlice == currentBob){
            acc += possibleSequences(nFriends, maxSeq,
                    currentSeq > 0 ? currentSeq + 1 : 1,
                    currentFriends + 1, currentAlice + 1, currentBob);
        }
        else {
            acc += possibleSequences(nFriends, maxSeq,
                    currentSeq > 0 ? currentSeq + 1 : 1,
                    currentFriends + 1, currentAlice + 1, currentBob);
            acc += possibleSequences(nFriends, maxSeq,
                    currentSeq < 0 ? currentSeq - 1 : -1,
                    currentFriends + 1, currentAlice, currentBob + 1);
        }
        return acc;
    }

     */

    private static long solve(int alice, int bob, int turn, int maxSeq,
                              int half, long dp[][][]){
        if (alice == half && bob == half) return 1;
        if (dp[alice][bob][turn] != -1) return dp[alice][bob][turn];
        long acc = 0;
        if (turn == 0) {
            int limit = Math.min(maxSeq, half - alice);
            for (int i = 1; i<=limit;i++){
                acc += solve(alice + i, bob, 1, maxSeq, half, dp);
            }
        }
        else{
            int limit = Math.min(maxSeq, alice - bob);
            for (int i=1; i<=limit;i++){
                acc += solve(alice, bob + i, 0, maxSeq, half, dp);
            }
        }
        return dp[alice][bob][turn] = acc;
    }

    public static void main(String[] args) throws IOException{
        StreamTokenizer in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        PrintWriter out = new PrintWriter(System.out);
        in.nextToken(); int n = (int) in.nval;
        for (int l = 0; l < n; l++){
            in.nextToken(); int nFriends = (int) in.nval;
            in.nextToken(); int maxSeq = (int) in.nval;
            int half = nFriends / 2;
            long[][][] dp = new long[half+1][half+1][2];
            for (int i = 0; i < half + 1; i++){
                for (long row[] : dp[i]){
                    Arrays.fill(row, -1);
                }
            }
            out.println(solve(0, 0, 0, maxSeq, half, dp));
        }
        out.close();
    }
}