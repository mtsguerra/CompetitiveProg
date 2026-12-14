import java.io.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.StringTokenizer;

class ex41{
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        StringTokenizer st = new StringTokenizer(br.readLine());
        StringBuilder sb = new StringBuilder();
        for (int i=0; i<8; i++){
            sb.append(st.nextToken());
        }
        String target = sb.toString();
        HashMap<String, String> visited = new HashMap<String, String>();
        Deque<String> q = new ArrayDeque<String>();
        q.add("12345678");
        visited.put("12345678", "");
        while(!q.isEmpty()){
            String s = q.poll();
            if (s.equals(target)) break;
            String path = visited.get(s);
            String a = new StringBuilder(s).reverse().toString();
            String b = "" + s.charAt(3) + s.charAt(0) + s.charAt(1) + s.charAt(2)
                    + s.charAt(5) + s.charAt(6) + s.charAt(7) + s.charAt(4);
            String c = "" + s.charAt(0) + s.charAt(6) + s.charAt(1) + s.charAt(3)
                    + s.charAt(4) + s.charAt(2) + s.charAt(5) + s.charAt(7);
            if (!visited.containsKey(a)){
                visited.put(a, path + "A");
                q.add(a);
            }
            if (!visited.containsKey(b)){
                visited.put(b, path + "B");
                q.add(b);
            }
            if (!visited.containsKey(c)){
                visited.put(c, path + "C");
                q.add(c);
            }
        }
        String ans = visited.get(target);
        out.println(ans.length());
        out.println(ans);
        out.close();
    }
}
