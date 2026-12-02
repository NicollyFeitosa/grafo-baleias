package algoritmos;

import grafo.GrafoOceanico;

public final class Dijkstra {
    public static final int NIL = -1;

    public final double[] d;
    public final int[] pi;
    public int extraidos;

    private final GrafoOceanico g;
    private final float[] fator;

    public Dijkstra(GrafoOceanico g, int s) {
        this(g, s, null);
    }

    public Dijkstra(GrafoOceanico g, int s, float[] fator) {
        this.g = g;
        this.fator = fator;
        this.d = new double[g.n];
        this.pi = new int[g.n];
        executar(s);
    }

    private void inicializaFonteUnica(int s) {
        for (int v = 0; v < g.n; v++) {
            d[v] = Double.POSITIVE_INFINITY;
            pi[v] = NIL;
        }
        d[s] = 0;
    }

    private boolean relaxa(int u, int v, double w) {
        if (d[v] > d[u] + w) {
            d[v] = d[u] + w;
            pi[v] = u;
            return true;
        }
        return false;
    }

    private void executar(int s) {
        inicializaFonteUnica(s);
        boolean[] finalizado = new boolean[g.n];
        FilaPrioridadeMinima fila = new FilaPrioridadeMinima(g.n, d);
        for (int u = 0; u < g.n; u++) {
            fila.inserir(u);
        }
        extraidos = 0;
        while (!fila.vazia()) {
            int u = fila.extrairMinimo();
            if (d[u] == Double.POSITIVE_INFINITY) {
                break;
            }
            finalizado[u] = true;
            extraidos++;
            for (int e = g.inicio[u]; e < g.inicio[u + 1]; e++) {
                int v = g.adj[e];
                double w = fator == null ? g.peso[e] : g.peso[e] * fator[v];
                if (!finalizado[v] && relaxa(u, v, w)) {
                    fila.diminuirChave(v);
                }
            }
        }
    }

    public int[] caminho(int s, int v) {
        if (v != s && pi[v] == NIL) {
            return null;
        }
        int tam = 1;
        for (int x = v; x != s; x = pi[x]) {
            tam++;
        }
        int[] caminho = new int[tam];
        int i = tam - 1;
        for (int x = v; ; x = pi[x]) {
            caminho[i--] = x;
            if (x == s) {
                break;
            }
        }
        return caminho;
    }
}
