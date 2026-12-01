import java.io.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.StringTokenizer;

class ex35 {

    private static boolean isWinning(int[] state,
                                     HashMap<String, Boolean> memoization,
                                     int c, int r){
        String key = Arrays.toString(state);
        if (memoization.containsKey(key)) {
            return memoization.get(key);
        }
        for (int i=0; i<r;i++){
            if (state[i] == 0) break;
            int left = i==0 ? 1 : 0;
            for (; left < state[i]; left++){
                int[] next = state.clone();
                for (int j=i; j<r;j++){
                    next[j] = Math.min(left, next[j]);
                }
                if (!isWinning(next, memoization, c, r)) {
                    memoization.put(key, true);
                    return true;
                }
            }
        }
        memoization.put(key, false);
        return false;
    }

    /**
     * First, I start by populating the state array with how many
     * cookies are left in each row. After populating it, I go for a
     * recursive method that works around choosing from eating 1~all the
     * cookies in that row, except for the row of the poison one, that it
     * cannot be eaten of all the cookies. Having the memoization to keep
     * track of the states avoiding TLE.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        for (int z = 0; z < n; z++) {
            st = new StringTokenizer(br.readLine());
            int r = Integer.parseInt(st.nextToken());
            int c = Integer.parseInt(st.nextToken());
            int[] state = new int[r];
            for (int i = 0; i < r; i++) {
                String currentRow = br.readLine();
                for (int j = 0; j < c; j++) {
                    state[r-i-1] += currentRow.charAt(j) == '.' ? 0 : 1;
                }
            }
            HashMap<String, Boolean> memoization = new HashMap<>();
            int[] loss = new int[r];
            loss[0] = 1;
            String losingState = Arrays.toString(loss);
            memoization.put(losingState, false);
            String result = isWinning(state, memoization, c, r) ? "winning " +
                    "position" :
                    "losing position";
            out.println("Case #" + (z + 1) + ": " + result);
        }
        out.close();
    }
}