import java.io.*;
import java.util.*;

class ex39{
    /**
     * While the words are read, I test the current one with the last,
     * iterating through both until I get a different character. From
     * there I can get a new edge in the DAG, also always keeping track of how
     * many edges points to each node and which will be the starting node to
     * use in the Khan's algorithm.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        HashMap<Character, HashSet<Character>> graph = new HashMap<Character,
                        HashSet<Character>>();
        int[] count = new int[26];
        HashSet<Character> startingPoint = new HashSet<Character>();
        String last = br.readLine();
        for (char c : last.toCharArray()){
            graph.put(c, new HashSet<Character>());
            startingPoint.add(c);
        }
        for (int i=1; i<n; i++){
            String current = br.readLine();
            for (char c : current.toCharArray()){
                graph.putIfAbsent(c, new HashSet<Character>());
                if (count[c-'A']==0) startingPoint.add(c);
            }
            int index = 0;
            boolean noMore = false;
            while(current.charAt(index)== last.charAt(index)){
                if (++index>=last.length() || index>=current.length()){
                    noMore = true;
                    break;
                }
            }
            if (!noMore){
                if (graph.get(last.charAt(index)).add(current.charAt(index))){
                    count[current.charAt(index)-'A']++;
                    startingPoint.remove(current.charAt(index));
                }
            }
            last = current;
        }
        Deque<Character> q = new ArrayDeque<Character>();
        q.add(startingPoint.iterator().next());
        while(!q.isEmpty()){
            char c = q.poll();
            out.print(c);
            for (char next : graph.get(c)){
                count[next-'A']--;
                if (count[next-'A']==0){
                    q.add(next);
                }
            }
        }
        out.println();
        out.close();
    }
}