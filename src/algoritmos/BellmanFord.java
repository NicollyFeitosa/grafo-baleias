package algoritmos;

/**
 * Bellman-Ford (Cormen, Seção 22.1) sobre matriz de adjacências.
 * Usado para conferir as distâncias do Floyd-Warshall. Tempo O(V·E).
 */
public final class BellmanFord {

    public static final int NIL = -1;

    public final double[] d;
    public final int[] pi;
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
                    if (existeAresta(w, u, v) && d[v] > d[u] + w[u][v]) {
                        d[v] = d[u] + w[u][v];
                        pi[v] = u;
                    }
                }
            }
        }

        boolean ok = true;
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (existeAresta(w, u, v) && d[v] > d[u] + w[u][v]) {
                    ok = false;
                }
            }
        }
        semCicloNegativo = ok;
    }

    private static boolean existeAresta(double[][] w, int u, int v) {
        return u != v && w[u][v] != Double.POSITIVE_INFINITY;
    }
}
