import java.util.*;

public class CombinedExpenseSettlement {

    // ---------------------------------------------------------
    //                  DINIC ALGORITHM (Max Flow)
    // ---------------------------------------------------------

    static class Dinic {
        static class Edge {
            int to, rev;
            long cap, flow;

            Edge(int to, long cap, int rev) {
                this.to = to;
                this.cap = cap;
                this.flow = 0;
                this.rev = rev;
            }
        }

        int N;
        List<Edge>[] graph;
        int[] level, ptr;
        Queue<Integer> q;

        @SuppressWarnings("unchecked")
        public Dinic(int n) {
            this.N = n;
            graph = new ArrayList[n];
            for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
            level = new int[n];
            ptr = new int[n];
            q = new ArrayDeque<>();
        }

        public void addEdge(int u, int v, long cap) {
            Edge a = new Edge(v, cap, graph[v].size());
            Edge b = new Edge(u, 0, graph[u].size());
            graph[u].add(a);
            graph[v].add(b);
        }

        private boolean bfs(int s, int t) {
            Arrays.fill(level, -1);
            level[s] = 0;
            q.clear();
            q.add(s);

            while (!q.isEmpty()) {
                int u = q.poll();
                for (Edge e : graph[u]) {
                    if (level[e.to] == -1 && e.flow < e.cap) {
                        level[e.to] = level[u] + 1;
                        q.add(e.to);
                    }
                }
            }
            return level[t] != -1;
        }

        private long dfs(int u, int t, long pushed) {
            if (pushed == 0) return 0;
            if (u == t) return pushed;

            for (; ptr[u] < graph[u].size(); ptr[u]++) {
                Edge e = graph[u].get(ptr[u]);
                if (level[e.to] == level[u] + 1 && e.flow < e.cap) {
                    long tr = dfs(e.to, t, Math.min(pushed, e.cap - e.flow));
                    if (tr == 0) continue;

                    e.flow += tr;
                    graph[e.to].get(e.rev).flow -= tr;
                    return tr;
                }
            }
            return 0;
        }

        public long maxFlow(int s, int t) {
            long flow = 0;
            while (bfs(s, t)) {
                Arrays.fill(ptr, 0);
                long pushed;
                while ((pushed = dfs(s, t, Long.MAX_VALUE)) != 0) {
                    flow += pushed;
                }
            }
            return flow;
        }

        public List<Edge>[] getGraph() { return graph; }
    }

    // ---------------------------------------------------------
    //   PART 1: SETTLEMENT USING DINIC (reduces redundant chains)
    // ---------------------------------------------------------

    static final long INF = (long)1e15;

    public static List<String> settleUsingDinic(int N, long[][] debts) {

        long[] net = new long[N + 1];

        // compute net balance of each user
        for (long[] d : debts) {
            int from = (int) d[0];
            int to   = (int) d[1];
            long amt = d[2];
            net[from] -= amt;
            net[to]   += amt;
        }

        int S = 0;
        int T = N + 1;
        Dinic dinic = new Dinic(N + 2);

        List<Integer> debtors   = new ArrayList<>();
        List<Integer> creditors = new ArrayList<>();

        for (int i = 1; i <= N; i++) {
            if (net[i] < 0) {
                debtors.add(i);
                dinic.addEdge(S, i, -net[i]);
            }
            if (net[i] > 0) {
                creditors.add(i);
                dinic.addEdge(i, T, net[i]);
            }
        }

        // Debtor -> Creditor edges
        for (int d : debtors) {
            for (int c : creditors) {
                dinic.addEdge(d, c, INF);
            }
        }

        // Run max flow
        dinic.maxFlow(S, T);

        // Extract settlement (debtor -> creditor flows)
        List<String> result = new ArrayList<>();
        List<Dinic.Edge>[] g = dinic.getGraph();

        for (int d : debtors) {
            for (Dinic.Edge e : g[d]) {
                if (e.flow > 0 && e.to >= 1 && e.to <= N) {
                    result.add("User " + d + " pays User " + e.to + " : " + e.flow);
                }
            }
        }

        return result;
    }

    // ---------------------------------------------------------
    //   PART 2: MINIMUM NUMBER OF TRANSACTIONS (GREEDY)
    // ---------------------------------------------------------

    public static int minimumTransactions(int N, long[][] debts) {

        long[] net = new long[N + 1];

        // compute net balance of each user
        for (long[] d : debts) {
            int from = (int) d[0];
            int to   = (int) d[1];
            long amt = d[2];
            net[from] -= amt;
            net[to]   += amt;
        }

        // Separate into two lists
        List<Long> debtors = new ArrayList<>();
        List<Long> creditors = new ArrayList<>();

        for (int i = 1; i <= N; i++) {
            if (net[i] < 0) debtors.add(-net[i]);
            if (net[i] > 0) creditors.add(net[i]);
        }

        Collections.sort(debtors);
        Collections.sort(creditors);

        int i = 0, j = 0;
        int count = 0;

        while (i < debtors.size() && j < creditors.size()) {
            long d = debtors.get(i);
            long c = creditors.get(j);

            long x = Math.min(d, c);

            d -= x;
            c -= x;

            debtors.set(i, d);
            creditors.set(j, c);

            if (d == 0) i++;
            if (c == 0) j++;

            count++; // one transaction used
        }

        return count;
    }

    // ---------------------------------------------------------
    // Demo Main
    // ---------------------------------------------------------

    public static void main(String[] args) {

        int N = 4;

        long[][] debts = {
                {2, 1, 30},  // B -> A : 30
                {3, 1, 20},  // C -> A : 20
                {3, 2, 10},  // C -> B : 10
                {4, 2, 20},  // D -> B : 20
                {4, 3, 10}   // D -> C : 10
        };

        System.out.println("=== USING DINIC (Reduced Redundant Transactions) ===");
        List<String> flowAns = settleUsingDinic(N, debts);
        for (String s : flowAns) System.out.println(s);

        System.out.println("\n=== MINIMUM NUMBER OF TRANSACTIONS (Greedy Optimal) ===");
        int minTx = minimumTransactions(N, debts);
        System.out.println("Minimum total transactions = " + minTx);
    }
}