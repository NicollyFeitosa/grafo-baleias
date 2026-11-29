package grafo;

/**
 * Grafo oceânico global G = (V, E).
 *
 * - A Terra é dividida numa grade de res x res graus; cada célula de oceano
 *   é um vértice (células de terra ficam fora do grafo).
 * - Cada vértice liga-se aos vizinhos de oceano em 16 direções: 4 ortogonais,
 *   4 diagonais e 8 "saltos de cavalo" (2x1), que deixam as rotas mais
 *   próximas de uma linha reta. Um salto só vale se não atravessar terra.
 * - A longitude -180 é vizinha da +180.
 * - O peso de cada aresta é a distância em km entre os centros das células.
 *
 * Listas de adjacências em vetores compactos (CSR): os vizinhos de u são
 * adj[inicio[u]] ... adj[inicio[u + 1] - 1], com pesos em peso[...].
 */
public final class GrafoOceanico {

    /** Deslocamentos (dx, dy) da vizinhança de 16 direções. */
    private static final int[][] DESLOCAMENTOS = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1},
        {1, 1}, {1, -1}, {-1, 1}, {-1, -1},
        {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
        {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
    };

    public final double res;
    public final int nx;
    public final int ny;
    /** Número de vértices |V|. */
    public final int n;
    /** Célula -> vértice (-1 para terra). */
    public final int[] verticeDaCelula;
    /** Vértice -> célula (iy * nx + ix). */
    public final int[] celulaDoVertice;
    public final int[] inicio;
    public final int[] adj;
    public final float[] peso;
    /** Número de células de terra. */
    public final int celulasTerra;

    public GrafoOceanico(double res) {
        this.res = res;
        this.nx = (int) Math.round(360.0 / res);
        this.ny = (int) Math.round(180.0 / res);
        boolean[] terra = MascaraTerrestre.gerar(nx, ny, res);

        // Numera as células de oceano como vértices.
        verticeDaCelula = new int[nx * ny];
        int cont = 0;
        int ct = 0;
        for (int c = 0; c < nx * ny; c++) {
            if (terra[c]) {
                verticeDaCelula[c] = -1;
                ct++;
            } else {
                verticeDaCelula[c] = cont++;
            }
        }
        n = cont;
        celulasTerra = ct;
        celulaDoVertice = new int[n];
        for (int c = 0; c < nx * ny; c++) {
            if (verticeDaCelula[c] >= 0) {
                celulaDoVertice[verticeDaCelula[c]] = c;
            }
        }

        // Conta os graus para dimensionar os vetores.
        inicio = new int[n + 1];
        for (int u = 0; u < n; u++) {
            int c = celulaDoVertice[u];
            int ix = c % nx;
            int iy = c / nx;
            int grau = 0;
            for (int[] d : DESLOCAMENTOS) {
                if (vizinho(terra, ix, iy, d[0], d[1]) >= 0) {
                    grau++;
                }
            }
            inicio[u + 1] = inicio[u] + grau;
        }

        // Preenche as listas de adjacências e os pesos.
        adj = new int[inicio[n]];
        peso = new float[inicio[n]];
        for (int u = 0; u < n; u++) {
            int c = celulaDoVertice[u];
            int ix = c % nx;
            int iy = c / nx;
            int pos = inicio[u];
            double latU = lat(u);
            double lonU = lon(u);
            for (int[] d : DESLOCAMENTOS) {
                int cv = vizinho(terra, ix, iy, d[0], d[1]);
                if (cv >= 0) {
                    int v = verticeDaCelula[cv];
                    adj[pos] = v;
                    peso[pos] = (float) Geo.haversineKm(latU, lonU, lat(v), lon(v));
                    pos++;
                }
            }
        }
    }

    /** Célula de oceano vizinha pelo deslocamento (dx, dy), ou -1. */
    private int vizinho(boolean[] terra, int ix, int iy, int dx, int dy) {
        if (oceano(terra, ix + dx, iy + dy) < 0) {
            return -1;
        }
        int sx = Integer.signum(dx);
        int sy = Integer.signum(dy);
        if (Math.abs(dx) == 1 && Math.abs(dy) == 1) {
            // diagonal: as duas células ortogonais devem ser oceano
            if (oceano(terra, ix + dx, iy) < 0 || oceano(terra, ix, iy + dy) < 0) {
                return -1;
            }
        } else if (Math.abs(dx) == 2) {
            if (oceano(terra, ix + sx, iy) < 0 || oceano(terra, ix + sx, iy + sy) < 0) {
                return -1;
            }
        } else if (Math.abs(dy) == 2) {
            if (oceano(terra, ix, iy + sy) < 0 || oceano(terra, ix + sx, iy + sy) < 0) {
                return -1;
            }
        }
        return oceano(terra, ix + dx, iy + dy);
    }

    /** Índice da célula se for oceano (com volta na longitude), senão -1. */
    private int oceano(boolean[] terra, int ix, int iy) {
        if (iy < 0 || iy >= ny) {
            return -1;
        }
        ix = ((ix % nx) + nx) % nx;
        int c = iy * nx + ix;
        return terra[c] ? -1 : c;
    }

    /** Número de arestas orientadas (soma das listas de adjacências). */
    public long arestasOrientadas() {
        return inicio[n];
    }

    /** Número de arestas não orientadas |E|. */
    public long arestas() {
        return inicio[n] / 2;
    }

    public int grau(int u) {
        return inicio[u + 1] - inicio[u];
    }

    public double lat(int u) {
        return 90 - (celulaDoVertice[u] / nx + 0.5) * res;
    }

    public double lon(int u) {
        return -180 + (celulaDoVertice[u] % nx + 0.5) * res;
    }

    public boolean ehTerra(int ix, int iy) {
        return verticeDaCelula[iy * nx + ix] < 0;
    }

    /**
     * Vértice de oceano mais próximo de (lat, lon): procura em anéis
     * quadrados crescentes ao redor da célula do ponto.
     */
    public int verticeMaisProximo(double lat, double lon) {
        int ix0 = (int) Math.floor((lon + 180) / res);
        int iy0 = (int) Math.floor((90 - lat) / res);
        for (int r = 0; r < Math.max(nx, ny); r++) {
            int melhor = -1;
            double melhorDist = Double.MAX_VALUE;
            for (int dy = -r; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != r) {
                        continue;
                    }
                    int iy = iy0 + dy;
                    if (iy < 0 || iy >= ny) {
                        continue;
                    }
                    int ix = ((ix0 + dx) % nx + nx) % nx;
                    int v = verticeDaCelula[iy * nx + ix];
                    if (v >= 0) {
                        double d = Geo.haversineKm(lat, lon, lat(v), lon(v));
                        if (d < melhorDist) {
                            melhorDist = d;
                            melhor = v;
                        }
                    }
                }
            }
            if (melhor >= 0) {
                return melhor;
            }
        }
        throw new IllegalStateException("grade sem oceano");
    }
}
