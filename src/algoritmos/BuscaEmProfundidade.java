package algoritmos;

import grafo.GrafoOceanico;

public final class BuscaEmProfundidade {
    private static final byte BRANCO = 0;
    private static final byte CINZA = 1;
    private static final byte PRETO = 2;

    public final int[] d;
    public final int[] f;
    public final int[] pi;
    public final long arestasDeRetorno;
    public final int exemploU;
    public final int exemploV;
    public final int profundidadeMaxima;

    public BuscaEmProfundidade(GrafoOceanico g) {
        int n = g.n;
        byte[] cor = new byte[n];
        d = new int[n];
        f = new int[n];
        pi = new int[n];
        for (int u = 0; u < n; u++) {
            cor[u] = BRANCO;
            pi[u] = -1;
        }
        int[] pilha = new int[n];
        int[] proximaAresta = new int[n];
        int tempo = 0;
        long retorno = 0;
        int exU = -1;
        int exV = -1;
        int profMax = 0;

        for (int raiz = 0; raiz < n; raiz++) {
            if (cor[raiz] != BRANCO) {
                continue;
            }
            int topo = 0;
            pilha[topo++] = raiz;
            d[raiz] = ++tempo;
            cor[raiz] = CINZA;
            proximaAresta[raiz] = g.inicio[raiz];

            while (topo > 0) {
                int u = pilha[topo - 1];
                if (proximaAresta[u] < g.inicio[u + 1]) {
                    int v = g.adj[proximaAresta[u]++];
                    if (cor[v] == BRANCO) {
                        pi[v] = u;
                        d[v] = ++tempo;
                        cor[v] = CINZA;
                        proximaAresta[v] = g.inicio[v];
                        pilha[topo++] = v;
                        profMax = Math.max(profMax, topo);
                    } else if (cor[v] == CINZA && v != pi[u]) {
                        retorno++;
                        if (exU < 0) {
                            exU = u;
                            exV = v;
                        }
                    }
                } else {
                    f[u] = ++tempo;
                    cor[u] = PRETO;
                    topo--;
                }
            }
        }
        arestasDeRetorno = retorno;
        exemploU = exU;
        exemploV = exV;
        profundidadeMaxima = profMax;
    }

    public int[] cicloExemplo() {
        if (exemploU < 0) {
            return null;
        }
        int tam = 1;
        for (int x = exemploU; x != exemploV; x = pi[x]) {
            tam++;
        }
        int[] ciclo = new int[tam];
        int i = tam - 1;
        for (int x = exemploU; ; x = pi[x]) {
            ciclo[i--] = x;
            if (x == exemploV) {
                break;
            }
        }
        return ciclo;
    }
}
