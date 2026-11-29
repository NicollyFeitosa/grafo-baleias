package algoritmos;

import grafo.GrafoOceanico;

/**
 * Algoritmo de Dijkstra (Cormen, Seção 22.3) para caminhos mínimos de fonte
 * única em grafos com pesos não negativos.
 *
 * DIJKSTRA(G, w, s)
 *  1 INITIALIZE-SINGLE-SOURCE(G, s)
 *  2 S = ∅
 *  3 Q = ∅
 *  4 for each vertex u ∈ G.V
 *  5     INSERT(Q, u)
 *  6 while Q ≠ ∅
 *  7     u = EXTRACT-MIN(Q)
 *  8     S = S ∪ {u}
 *  9     for each vertex v in G.Adj[u]
 * 10         RELAX(u, v, w)
 * 11         if the call of RELAX decreased v.d
 * 12             DECREASE-KEY(Q, v, v.d)
 *
 * Com a fila de prioridade em heap binário o tempo é O((V + E) lg V).
 */
public final class Dijkstra {

    public static final int NIL = -1;

    /** v.d: estimativa (ao final, peso) do caminho mínimo de s até v, em km. */
    public final double[] d;
    /** v.π: predecessor de v no caminho mínimo. */
    public final int[] pi;
    /** Número de vértices extraídos da fila (|S| ao final). */
    public int extraidos;

    private final GrafoOceanico g;
    /** Fator multiplicativo do peso ao entrar em cada vértice (null = 1). */
    private final float[] fator;

    public Dijkstra(GrafoOceanico g, int s) {
        this(g, s, null);
    }

    /**
     * Dijkstra com função peso w'(u, v) = w(u, v) * fator[v]. Com fator >= 1
     * nas zonas de risco, o caminho mínimo segundo w' é a rota que equilibra
     * distância e exposição ao risco. Os pesos continuam não negativos, então
     * o algoritmo continua correto.
     */
    public Dijkstra(GrafoOceanico g, int s, float[] fator) {
        this.g = g;
        this.fator = fator;
        this.d = new double[g.n];
        this.pi = new int[g.n];
        executar(s);
    }

    /** INITIALIZE-SINGLE-SOURCE(G, s). */
    private void inicializaFonteUnica(int s) {
        for (int v = 0; v < g.n; v++) {
            d[v] = Double.POSITIVE_INFINITY;
            pi[v] = NIL;
        }
        d[s] = 0;
    }

    /** RELAX(u, v, w): devolve true se v.d diminuiu. */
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
        boolean[] emS = new boolean[g.n];
        FilaPrioridadeMinima q = new FilaPrioridadeMinima(g.n, d);
        for (int u = 0; u < g.n; u++) {
            q.inserir(u);
        }
        extraidos = 0;
        while (!q.vazia()) {
            int u = q.extrairMinimo();
            if (d[u] == Double.POSITIVE_INFINITY) {
                // Os demais vértices da fila são inalcançáveis a partir de s
                // (estão em outra componente): nenhum RELAX mudaria nada.
                break;
            }
            emS[u] = true;
            extraidos++;
            for (int e = g.inicio[u]; e < g.inicio[u + 1]; e++) {
                int v = g.adj[e];
                // Com pesos não negativos, RELAX nunca diminui v.d de um v já
                // em S; o teste !emS[v] só evita DECREASE-KEY em quem saiu da fila.
                double w = fator == null ? g.peso[e] : g.peso[e] * fator[v];
                if (!emS[v] && relaxa(u, v, w)) {
                    q.diminuirChave(v);
                }
            }
        }
    }

    /**
     * Caminho de s até v reconstruído pelos predecessores, como em
     * PRINT-PATH(G, s, v) (Cormen, Seção 20.2), mas guardado num vetor.
     * Devolve null se não há caminho.
     */
    public int[] caminho(int s, int v) {
        if (v != s && pi[v] == NIL) {
            return null;
        }
        int tam = 1;
        for (int x = v; x != s; x = pi[x]) {
            tam++;
        }
        int[] c = new int[tam];
        int i = tam - 1;
        for (int x = v; ; x = pi[x]) {
            c[i--] = x;
            if (x == s) {
                break;
            }
        }
        return c;
    }
}
