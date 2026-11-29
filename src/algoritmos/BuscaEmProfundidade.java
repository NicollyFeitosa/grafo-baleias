package algoritmos;

import grafo.GrafoOceanico;

/**
 * Busca em profundidade (DFS, Cormen Seção 20.3) com tempos de descoberta e
 * término, usada para detectar ciclos.
 *
 * DFS(G)
 * 1 for each vertex u ∈ G.V
 * 2     u.color = WHITE; u.π = NIL
 * 4 time = 0
 * 5 for each vertex u ∈ G.V
 * 6     if u.color == WHITE
 * 7         DFS-VISIT(G, u)
 *
 * DFS-VISIT(G, u)
 *  1 time = time + 1; u.d = time; u.color = GRAY
 *  4 for each vertex v in G.Adj[u]
 *  5     if v.color == WHITE
 *  6         v.π = u
 *  7         DFS-VISIT(G, v)
 *  8 time = time + 1; u.f = time; u.color = BLACK
 *
 * Com quase 2 milhões de vértices a recursão estouraria a pilha da JVM, então
 * DFS-VISIT é simulado com uma pilha explícita: para cada vértice guardamos a
 * posição da próxima aresta da lista de adjacências a examinar. A ordem de
 * descoberta e os tempos d/f são exatamente os da versão recursiva.
 *
 * Detecção de ciclos (Cormen, Teorema 20.10; ver também o Lema 20.11): num grafo não
 * orientado, toda aresta é de árvore ou de retorno, e o grafo tem ciclo se e
 * somente se a DFS encontra uma aresta de retorno, isto é, uma aresta (u, v)
 * com v cinza e v ≠ u.π. Contamos todas elas; para um grafo simples, o total
 * deve ser |E| − |V| + (nº de componentes), o número ciclomático.
 */
public final class BuscaEmProfundidade {

    private static final byte BRANCO = 0;
    private static final byte CINZA = 1;
    private static final byte PRETO = 2;

    public final int[] d;
    public final int[] f;
    public final int[] pi;
    /** Número de arestas de retorno encontradas. */
    public final long arestasDeRetorno;
    /** Uma aresta de retorno (u, v) de exemplo, que fecha um ciclo. */
    public final int exemploU;
    public final int exemploV;
    /** Profundidade máxima da árvore DFS (altura da pilha). */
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
        int[] proxima = new int[n]; // próxima aresta a examinar em Adj[u]
        int time = 0;
        long retorno = 0;
        int exU = -1;
        int exV = -1;
        int profMax = 0;

        for (int raiz = 0; raiz < n; raiz++) {
            if (cor[raiz] != BRANCO) {
                continue;
            }
            // DFS-VISIT(G, raiz) com pilha explícita
            int topo = 0;
            pilha[topo++] = raiz;
            time++;
            d[raiz] = time;
            cor[raiz] = CINZA;
            proxima[raiz] = g.inicio[raiz];
            while (topo > 0) {
                int u = pilha[topo - 1];
                if (proxima[u] < g.inicio[u + 1]) {
                    int v = g.adj[proxima[u]++];
                    if (cor[v] == BRANCO) {
                        pi[v] = u;
                        time++;
                        d[v] = time;
                        cor[v] = CINZA;
                        proxima[v] = g.inicio[v];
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
                    // todas as arestas de u examinadas: linhas 8–10
                    time++;
                    f[u] = time;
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

    /** Ciclo fechado pela aresta de retorno de exemplo: v ⇝ u (pela árvore) + (u, v). */
    public int[] cicloExemplo() {
        if (exemploU < 0) {
            return null;
        }
        int tam = 1;
        for (int x = exemploU; x != exemploV; x = pi[x]) {
            tam++;
        }
        int[] c = new int[tam];
        int i = tam - 1;
        for (int x = exemploU; ; x = pi[x]) {
            c[i--] = x;
            if (x == exemploV) {
                break;
            }
        }
        return c;
    }
}
