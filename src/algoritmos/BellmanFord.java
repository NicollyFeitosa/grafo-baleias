package algoritmos;

/**
 * Algoritmo de Bellman-Ford (Cormen, Seção 22.1), usado aqui como verificação
 * independente do Floyd-Warshall na rede de corredores migratórios.
 *
 * BELLMAN-FORD(G, w, s)
 * 1 INITIALIZE-SINGLE-SOURCE(G, s)
 * 2 for i = 1 to |G.V| − 1
 * 3     for each edge (u, v) ∈ G.E
 * 4         RELAX(u, v, w)
 * 5 for each edge (u, v) ∈ G.E
 * 6     if v.d > u.d + w(u, v)
 * 7         return FALSE
 * 8 return TRUE
 *
 * Tempo O(VE). O grafo é dado por matriz de adjacências (w_ij = ∞ quando a
 * aresta não existe), então "cada aresta" é cada par (u, v) com w_uv finito.
 */
public final class BellmanFord {

    public static final int NIL = -1;

    public final double[] d;
    public final int[] pi;
    /** false se existe ciclo de peso negativo alcançável a partir de s. */
    public final boolean semCicloNegativo;

    public BellmanFord(double[][] w, int s) {
        int n = w.length;
        d = new double[n];
        pi = new int[n];
        for (int v = 0; v < n; v++) {
            d[v] = Double.POSITIVE_INFINITY;
            pi[v] = NIL;
        }
        d[s] = 0;
        for (int i = 1; i <= n - 1; i++) {
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    if (u != v && w[u][v] != Double.POSITIVE_INFINITY && d[v] > d[u] + w[u][v]) {
                        d[v] = d[u] + w[u][v];
                        pi[v] = u;
                    }
                }
            }
        }
        boolean ok = true;
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (u != v && w[u][v] != Double.POSITIVE_INFINITY && d[v] > d[u] + w[u][v]) {
                    ok = false;
                }
            }
        }
        semCicloNegativo = ok;
    }
}
