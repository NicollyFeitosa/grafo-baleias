package algoritmos;

import java.util.function.IntFunction;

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
