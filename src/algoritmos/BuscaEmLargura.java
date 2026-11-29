package algoritmos;

import grafo.GrafoOceanico;

import java.util.Arrays;

/**
 * Busca em largura (Cormen, Seção 20.2) usada para encontrar as componentes
 * conexas: uma BFS é iniciada em cada vértice ainda branco, e cada uma
 * descobre exatamente uma componente. Tempo O(V + E).
 */
public final class BuscaEmLargura {

    private static final byte BRANCO = 0;
    private static final byte CINZA = 1;
    private static final byte PRETO = 2;

    /** Distância em arestas desde a raiz da componente. */
    public final int[] d;
    public final int[] pi;
    public final int[] componente;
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

        int[] fila = new int[n];
        int[] tamanhos = new int[16];
        int c = 0;
        for (int s = 0; s < n; s++) {
            if (cor[s] != BRANCO) {
                continue;
            }
            cor[s] = CINZA;
            d[s] = 0;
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
                tamanhos = Arrays.copyOf(tamanhos, 2 * c);
            }
            tamanhos[c] = cauda;
            c++;
        }
        numComponentes = c;
        tamanhoComponente = Arrays.copyOf(tamanhos, c);
    }
}
