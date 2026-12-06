import java.io.*;
import java.util.*;

class ex40{
    /**
     * I can find out all that I need by doing a BFS with the queue starting
     * with all the starting cells that contains smoke, and from that I work
     * around finding the airport and calculating the distances.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(in.readLine());
        PrintWriter out = new PrintWriter(System.out);
        int r = Integer.parseInt(st.nextToken());
        int c = Integer.parseInt(st.nextToken());
        int[][] a = new int[r][c];
        boolean[][] visited = new boolean[r][c];
        int firstAirport = Integer.MAX_VALUE;
        int lastAirport = Integer.MIN_VALUE;
        Deque<int[]> q = new ArrayDeque<>();
        for(int i=0;i<r;i++){
            st = new StringTokenizer(in.readLine());
            String line = st.nextToken();
            for(int j=0;j<c;j++){
                char ch = line.charAt(j);
                int value;
                if (ch == '#'){
                    value = 0;
                    q.add(new int[]{i, j});
                    visited[i][j] = true;
                }
                else if (ch == 'A'){
                    value = -1;
                }
                else {
                    value = Integer.MAX_VALUE;
                }
                a[i][j] = value;
            }
        }
        while(!q.isEmpty()){
            int[] current = q.poll();
            int i = current[0];
            int j = current[1];
            int newDistance = a[i][j]+1;
            if (i+1<r && !visited[i+1][j]){
                if(a[i+1][j] == -1){
                    firstAirport = Math.min(firstAirport, newDistance);
                    lastAirport = Math.max(lastAirport, newDistance);
                }
                a[i+1][j] = newDistance;
                q.add(new int[]{i+1, j});
                visited[i+1][j] = true;
            }
            if (i-1>=0 && !visited[i-1][j]){
                if(a[i-1][j] == -1){
                    firstAirport = Math.min(firstAirport, newDistance);
                    lastAirport = Math.max(lastAirport, newDistance);
                }
                a[i-1][j] = newDistance;
                q.add(new int[]{i-1, j});
                visited[i-1][j] = true;
            }
            if (j+1<c && !visited[i][j+1]){
                if (a[i][j+1] == -1){
                    firstAirport = Math.min(firstAirport, newDistance);
                    lastAirport = Math.max(lastAirport, newDistance);
                }
                a[i][j+1] = newDistance;
                q.add(new int[]{i, j+1});
                visited[i][j+1] = true;
            }
            if (j-1>=0 && !visited[i][j-1]){
                if (a[i][j-1] == -1){
                    firstAirport = Math.min(firstAirport, newDistance);
                    lastAirport = Math.max(lastAirport, newDistance);
                }
                a[i][j-1] = newDistance;
                q.add(new int[]{i, j-1});
                visited[i][j-1] = true;
            }
        }
        out.println(firstAirport + " " + lastAirport);
        out.close();
    }
}