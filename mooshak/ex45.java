import org.w3c.dom.Node;

import java.io.*;
import java.util.*;

class ex45{
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;
    static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) st = new StringTokenizer(in.readLine());
        return st.nextToken();
    }

    static class Node{
        int from;
        int to;
        int weight;
        Node(int from, int to, int weight){
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    public static void main(String[] args) throws IOException{
        int nRooms = Integer.parseInt(next());
        int nTunnels = Integer.parseInt(next());
        for (int i=0;i<nTunnels;i++){

        }
    }
}