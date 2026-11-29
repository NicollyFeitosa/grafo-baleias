package algoritmos;

import grafo.GrafoOceanico;

/**
 * Busca em largura (BFS, Cormen Seção 20.2) usada para encontrar as
 * componentes conexas do grafo não orientado.
 *
 * BFS(G, s)
 *  1 for each vertex u ∈ G.V − {s}
 *  2     u.color = WHITE; u.d = ∞; u.π = NIL
 *  5 s.color = GRAY; s.d = 0; s.π = NIL
 *  8 Q = ∅
 *  9 ENQUEUE(Q, s)
 * 10 while Q ≠ ∅
 * 11     u = DEQUEUE(Q)
 * 12     for each vertex v in G.Adj[u]
 * 13         if v.color == WHITE
 * 14             v.color = GRAY; v.d = u.d + 1; v.π = u
 * 17             ENQUEUE(Q, v)
 * 18     u.color = BLACK
 *
 * Para as componentes, a inicialização (linhas 1–4) é feita uma única vez
 * para todos os vértices; em seguida a BFS é chamada a partir de cada vértice
 * ainda branco, e cada chamada descobre exatamente uma componente.
 * Tempo total O(V + E).
 */
public final class BuscaEmLargura {

    private static final byte BRANCO = 0;
    private static final byte CINZA = 1;
    private static final byte PRETO = 2;

    /** v.d: número de arestas do caminho mínimo (em saltos) desde a raiz da componente. */
    public final int[] d;
    public final int[] pi;
    /** componente[v] = índice da componente de v (0, 1, 2, ...). */
    public final int[] componente;
    /** tamanhoComponente[c] = número de vértices da componente c. */
    public final int[] tamanhoComponente;
    public final int numComponentes;

    public BuscaEmLargura(GrafoOceanico g) {
        int n = g.n;
        byte[] cor = new byte[n];
        d = new int[n];
        pi = new int[n];
        componente = new int[n];
        for (int u = 0; u < n; u++) {
            cor[u] = BRANCO;
            d[u] = Integer.MAX_VALUE;
            pi[u] = -1;
        }
        int[] fila = new int[n]; // fila FIFO em vetor (cada vértice entra uma vez)
        int[] tamanhos = new int[16];
        int c = 0;
        for (int s = 0; s < n; s++) {
            if (cor[s] != BRANCO) {
                continue;
            }
            // BFS(G, s)
            cor[s] = CINZA;
            d[s] = 0;
            pi[s] = -1;
            int cabeca = 0;
            int cauda = 0;
            fila[cauda++] = s;
            while (cabeca < cauda) {
                int u = fila[cabeca++];
                componente[u] = c;
                for (int e = g.inicio[u]; e < g.inicio[u + 1]; e++) {
                    int v = g.adj[e];
                    if (cor[v] == BRANCO) {
                        cor[v] = CINZA;
                        d[v] = d[u] + 1;
                        pi[v] = u;
                        fila[cauda++] = v;
                    }
                }
                cor[u] = PRETO;
            }
            if (c == tamanhos.length) {
                tamanhos = java.util.Arrays.copyOf(tamanhos, 2 * c);
            }
            tamanhos[c] = cauda;
            c++;
        }
        numComponentes = c;
        tamanhoComponente = java.util.Arrays.copyOf(tamanhos, c);
    }
}
