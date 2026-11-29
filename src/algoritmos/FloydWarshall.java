package algoritmos;

import java.util.function.IntFunction;

/**
 * Caminhos mínimos entre todos os pares (Cormen, Capítulo 23), sobre um grafo
 * pequeno representado por matriz de adjacências W = (w_ij), com
 * w_ij = 0 se i = j, o peso da aresta (i, j) se ela existe e ∞ caso contrário
 * (equação 23.1).
 *
 * FLOYD-WARSHALL(W, n)                       (Seção 23.2)
 * 1 D(0) = W
 * 2 for k = 1 to n
 * 3     let D(k) = (d(k)_ij) be a new n × n matrix
 * 4     for i = 1 to n
 * 5         for j = 1 to n
 * 6             d(k)_ij = min(d(k−1)_ij, d(k−1)_ik + d(k−1)_kj)
 * 7 return D(n)
 *
 * A matriz de predecessores Π é calculada junto (Seção 23.2):
 *   π(0)_ij = NIL se i = j ou w_ij = ∞; senão i
 *   π(k)_ij = π(k−1)_ij se d(k−1)_ij ≤ d(k−1)_ik + d(k−1)_kj; senão π(k−1)_kj
 *
 * Tempo Θ(n³). Aqui as matrizes D(k) são alocadas como no livro; com n
 * pequeno (sítios migratórios) o custo de memória é irrelevante.
 */
public final class FloydWarshall {

    public static final int NIL = -1;
    public static final double INF = Double.POSITIVE_INFINITY;

    public final int n;
    public final double[][] dist;
    public final int[][] pi;

    public FloydWarshall(double[][] w) {
        n = w.length;
        double[][] dAnt = new double[n][n];
        int[][] piAnt = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dAnt[i][j] = w[i][j];
                piAnt[i][j] = (i == j || w[i][j] == INF) ? NIL : i;
            }
        }
        for (int k = 0; k < n; k++) {
            double[][] dk = new double[n][n];
            int[][] pik = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    double viaK = dAnt[i][k] + dAnt[k][j];
                    if (dAnt[i][j] <= viaK) {
                        dk[i][j] = dAnt[i][j];
                        pik[i][j] = piAnt[i][j];
                    } else {
                        dk[i][j] = viaK;
                        pik[i][j] = piAnt[k][j];
                    }
                }
            }
            dAnt = dk;
            piAnt = pik;
        }
        dist = dAnt;
        pi = piAnt;
    }

    /**
     * IMPRIME-TODOS-PARES-CAMINHO-MIN(Π, i, j)   (introdução do Cap. 23)
     * 1 if i == j
     * 2     imprimir i
     * 3 elseif π_ij == NIL
     * 4     imprimir "não existe nenhum caminho de" i "para" j
     * 5 else IMPRIME-TODOS-PARES-CAMINHO-MIN(Π, i, π_ij)
     * 6     imprimir j
     *
     * Em vez de imprimir direto no console, acumula o texto em {@code sb};
     * {@code nome} converte o índice do vértice em rótulo legível.
     */
    public void imprimeTodosParesCaminhoMin(int i, int j, IntFunction<String> nome, StringBuilder sb) {
        if (i == j) {
            sb.append(nome.apply(i));
        } else if (pi[i][j] == NIL) {
            sb.append("não existe nenhum caminho de ").append(nome.apply(i))
              .append(" para ").append(nome.apply(j));
        } else {
            imprimeTodosParesCaminhoMin(i, pi[i][j], nome, sb);
            sb.append(" -> ").append(nome.apply(j));
        }
    }

    /**
     * TRANSITIVE-CLOSURE(G, n)                  (Seção 23.2)
     * 1 let T(0) = (t(0)_ij) be a new n × n matrix
     * 2 for i = 1 to n
     * 3     for j = 1 to n
     * 4         if i == j or (i, j) ∈ G.E
     * 5             t(0)_ij = 1
     * 6         else t(0)_ij = 0
     * 7 for k = 1 to n
     * 8     let T(k) = (t(k)_ij) be a new n × n matrix
     * 9     for i = 1 to n
     * 10        for j = 1 to n
     * 11            t(k)_ij = t(k−1)_ij ∨ (t(k−1)_ik ∧ t(k−1)_kj)
     * 12 return T(n)
     */
    public static boolean[][] fechoTransitivo(double[][] w) {
        int n = w.length;
        boolean[][] t = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                t[i][j] = (i == j) || w[i][j] != INF;
            }
        }
        for (int k = 0; k < n; k++) {
            boolean[][] tk = new boolean[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    tk[i][j] = t[i][j] || (t[i][k] && t[k][j]);
                }
            }
            t = tk;
        }
        return t;
    }
}
