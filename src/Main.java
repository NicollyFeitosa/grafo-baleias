import algoritmos.BellmanFord;
import algoritmos.BuscaEmLargura;
import algoritmos.BuscaEmProfundidade;
import algoritmos.Dijkstra;
import algoritmos.FloydWarshall;
import dados.SitiosMigratorios;
import dados.SitiosMigratorios.Corredor;
import dados.SitiosMigratorios.Referencia;
import dados.SitiosMigratorios.Sitio;
import dados.ZonasDeRisco;
import dados.ZonasDeRisco.Zona;
import grafo.Geo;
import grafo.GrafoOceanico;
import saida.MapaRotas;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Projeto AV3 — Grafos.
 *
 * Problema: qual é a menor rota marítima que uma baleia-jubarte pode fazer
 * entre suas áreas de reprodução e de alimentação documentadas, quanto ela é
 * maior que a linha reta (círculo máximo), e como as populações se ligam numa
 * rede de corredores migratórios?
 *
 * Uso: java -Xmx4g -cp out Main [resolucao_em_graus] [pasta_de_saida]
 *      (padrões: 0.15 e "resultados")
 */
public final class Main {

    private static final String LINHA = "=".repeat(78);
    /** Multiplicador do custo de navegar dentro de uma zona de risco. */
    private static final float PENALIDADE_RISCO = 10f;

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        double res = args.length > 0 ? Double.parseDouble(args[0]) : 0.15;
        File pastaSaida = new File(args.length > 1 ? args[1] : "resultados");
        pastaSaida.mkdirs();

        long t0 = System.nanoTime();

        // ------------------------------------------------------------------
        secao("1. CONSTRUÇÃO DO GRAFO OCEÂNICO");
        long t = System.nanoTime();
        GrafoOceanico g = new GrafoOceanico(res);
        System.out.printf("Grade: %d x %d células de %.2f° (%,d células)%n",
                g.nx, g.ny, res, (long) g.nx * g.ny);
        System.out.printf("Células de terra (fora do grafo): %,d%n", g.celulasTerra);
        System.out.printf("|V| = %,d vértices (células de oceano)%n", g.n);
        System.out.printf("|E| = %,d arestas não orientadas (%,d entradas nas listas de adjacências)%n",
                g.arestas(), g.arestasOrientadas());
        System.out.printf("Requisito mínimo (1.000.000 de vértices e 500.000 arestas): %s%n",
                g.n >= 1_000_000 && g.arestas() >= 500_000 ? "ATENDIDO" : "NÃO atendido");
        tempo(t);

        // ------------------------------------------------------------------
        secao("2. ANÁLISE DOS GRAUS DOS VÉRTICES");
        t = System.nanoTime();
        analiseGraus(g);
        tempo(t);

        // ------------------------------------------------------------------
        secao("3. COMPONENTES CONEXAS (BFS)");
        t = System.nanoTime();
        BuscaEmLargura bfs = new BuscaEmLargura(g);
        analiseComponentes(g, bfs);
        tempo(t);

        // ------------------------------------------------------------------
        secao("4. EXISTÊNCIA DE CICLOS (DFS)");
        t = System.nanoTime();
        BuscaEmProfundidade dfs = new BuscaEmProfundidade(g);
        long esperado = g.arestas() - g.n + bfs.numComponentes;
        System.out.printf("Arestas de retorno encontradas pela DFS: %,d%n", dfs.arestasDeRetorno);
        System.out.printf("Número ciclomático |E| − |V| + c = %,d − %,d + %d = %,d  -> %s%n",
                g.arestas(), g.n, bfs.numComponentes, esperado,
                esperado == dfs.arestasDeRetorno ? "confere" : "NÃO confere");
        System.out.printf("O grafo %s ciclos.%n", dfs.arestasDeRetorno > 0 ? "POSSUI" : "não possui");
        int[] ciclo = dfs.cicloExemplo();
        if (ciclo != null) {
            System.out.printf("Exemplo: ciclo com %d vértices fechado pela aresta de retorno (%.2f, %.2f) -> (%.2f, %.2f)%n",
                    ciclo.length, g.lat(dfs.exemploU), g.lon(dfs.exemploU),
                    g.lat(dfs.exemploV), g.lon(dfs.exemploV));
        }
        System.out.printf("Profundidade máxima da árvore de busca em profundidade: %,d vértices%n",
                dfs.profundidadeMaxima);
        tempo(t);

        // ------------------------------------------------------------------
        secao("5. SÍTIOS MIGRATÓRIOS DA BALEIA-JUBARTE");
        Sitio[] sitios = SitiosMigratorios.SITIOS;
        int k = sitios.length;
        int[] vert = new int[k];
        System.out.printf("%-4s %-36s %-11s %16s %9s%n", "Sigla", "Local", "Tipo", "Vértice (lat,lon)", "Desloc.");
        for (int i = 0; i < k; i++) {
            Sitio s = sitios[i];
            vert[i] = g.verticeMaisProximo(s.lat, s.lon);
            double desloc = Geo.haversineKm(s.lat, s.lon, g.lat(vert[i]), g.lon(vert[i]));
            System.out.printf("%-5s %-36s %-11s %7.2f,%8.2f %6.1f km%n", s.sigla, s.nome,
                    s.reproducao ? "reprodução" : "alimentação",
                    g.lat(vert[i]), g.lon(vert[i]), desloc);
        }
        int compPrincipal = bfs.componente[vert[0]];
        boolean todosNaMesma = true;
        for (int v : vert) {
            todosNaMesma &= bfs.componente[v] == compPrincipal;
        }
        System.out.println("Todos os sítios estão na mesma componente (oceano global conectado): "
                + (todosNaMesma ? "sim" : "não"));

        // ------------------------------------------------------------------
        secao("6. CAMINHOS MÍNIMOS NO GRAFO GRANDE (DIJKSTRA, UMA VEZ POR SÍTIO)");
        t = System.nanoTime();
        double[][] mar = new double[k][k];
        Dijkstra[] arvores = new Dijkstra[k];
        for (int i = 0; i < k; i++) {
            long ti = System.nanoTime();
            arvores[i] = new Dijkstra(g, vert[i]);
            for (int j = 0; j < k; j++) {
                mar[i][j] = arvores[i].d[vert[j]];
            }
            System.out.printf("  Dijkstra a partir de %s: %,d vértices alcançados em %.2f s%n",
                    sitios[i].sigla, arvores[i].extraidos, (System.nanoTime() - ti) / 1e9);
            if (i < k - 1) {
                // libera a memória das árvores que não serão usadas nas rotas
                arvores[i] = precisaArvore(i) ? arvores[i] : null;
            }
        }
        tempo(t);
        salvarMatriz(new File(pastaSaida, "distancias_maritimas_km.csv"), sitios, mar);

        // ------------------------------------------------------------------
        secao("7. RESPOSTA AO PROBLEMA: MENOR ROTA MARÍTIMA DE CADA CORREDOR DOCUMENTADO");
        System.out.printf("%-11s %12s %12s %8s   %s%n", "Corredor", "Mar (km)", "Reta (km)", "Desvio", "Fonte");
        List<int[]> rotas = new ArrayList<>();
        try (PrintWriter pw = new PrintWriter(new File(pastaSaida, "rotas_corredores.csv"), StandardCharsets.UTF_8)) {
            pw.println("corredor,ordem,lat,lon,km_acumulado");
            for (Corredor c : SitiosMigratorios.CORREDORES) {
                double reta = Geo.haversineKm(g.lat(vert[c.a]), g.lon(vert[c.a]),
                        g.lat(vert[c.b]), g.lon(vert[c.b]));
                double dm = mar[c.a][c.b];
                System.out.printf("%-3s – %-5s %,12.0f %,12.0f %7.1f%%   %s%n",
                        sitios[c.a].sigla, sitios[c.b].sigla, dm, reta, 100 * (dm / reta - 1), c.fonte);
                Dijkstra arv = arvores[c.a] != null ? arvores[c.a] : arvores[c.b];
                int origem = arvores[c.a] != null ? vert[c.a] : vert[c.b];
                int destino = arvores[c.a] != null ? vert[c.b] : vert[c.a];
                int[] rota = arv.caminho(origem, destino);
                rotas.add(rota);
                String nome = sitios[c.a].sigla + "-" + sitios[c.b].sigla;
                for (int i = 0; i < rota.length; i++) {
                    pw.printf(Locale.ROOT, "%s,%d,%.3f,%.3f,%.1f%n", nome, i,
                            g.lat(rota[i]), g.lon(rota[i]), arv.d[rota[i]]);
                }
            }
        }
        System.out.println();
        System.out.println("Comparação com distâncias publicadas:");
        for (Referencia r : SitiosMigratorios.REFERENCIAS) {
            System.out.printf("  %s – %s: rota mínima no grafo = %,.0f km | %s%n",
                    sitios[r.a].sigla, sitios[r.b].sigla, mar[r.a][r.b], r.descricao);
        }
        double absa = mar[idxSigla("ABR")][idxSigla("SSA")];
        System.out.printf("  Velocidade média implícita ABR -> SSA em 40–60 dias: %.0f a %.0f km/dia%n",
                absa / 60, absa / 40);

        System.out.println();
        System.out.println("Área de alimentação mais próxima por mar de cada área de reprodução:");
        for (int i = 0; i < k; i++) {
            if (!sitios[i].reproducao) {
                continue;
            }
            int melhor = -1;
            for (int j = 0; j < k; j++) {
                if (!sitios[j].reproducao && (melhor < 0 || mar[i][j] < mar[i][melhor])) {
                    melhor = j;
                }
            }
            StringBuilder doc = new StringBuilder();
            for (Corredor c : SitiosMigratorios.CORREDORES) {
                int outro = c.a == i ? c.b : (c.b == i ? c.a : -1);
                if (outro >= 0 && !sitios[outro].reproducao) {
                    doc.append(doc.length() > 0 ? ", " : "").append(sitios[outro].sigla);
                }
            }
            System.out.printf("  %-4s mais próxima: %-4s (%,6.0f km)   documentada(s): %s%n",
                    sitios[i].sigla, sitios[melhor].sigla, mar[i][melhor],
                    doc.length() > 0 ? doc : "-");
        }

        // ------------------------------------------------------------------
        secao("8. RESPOSTA AO PROBLEMA: CORREDORES QUE PASSAM POR ZONAS DE RISCO");
        Zona[] zonas = ZonasDeRisco.ZONAS;
        int[] verticesNaZona = new int[zonas.length];
        float[] fator = new float[g.n];
        for (int v = 0; v < g.n; v++) {
            int z = ZonasDeRisco.zonaDe(g.lat(v), g.lon(v));
            fator[v] = z >= 0 ? PENALIDADE_RISCO : 1f;
            if (z >= 0) {
                verticesNaZona[z]++;
            }
        }
        System.out.println("Zonas de risco documentado (vértices do grafo dentro de cada uma):");
        for (int z = 0; z < zonas.length; z++) {
            System.out.printf("  %s %-48s %-45s %,7d vért.  [%s]%n", zonas[z].sigla, zonas[z].nome,
                    zonas[z].ameaca, verticesNaZona[z], zonas[z].fonte);
        }
        System.out.println();
        System.out.printf("Rota mínima x rota de menor risco (Dijkstra com peso x%.0f dentro das zonas):%n",
                (double) PENALIDADE_RISCO);
        System.out.printf("%-11s %9s %9s %7s  %-9s | %9s %9s %8s%n", "Corredor", "Rota km", "Risco km", "Risco%",
                "Zonas", "Alt. km", "Risco km", "Extra km");
        List<int[]> rotasSeguras = new ArrayList<>();
        Dijkstra[] arvoresSeguras = new Dijkstra[k];
        int corredoresEmRisco = 0;
        for (int ci = 0; ci < SitiosMigratorios.CORREDORES.length; ci++) {
            Corredor c = SitiosMigratorios.CORREDORES[ci];
            int[] rota = rotas.get(ci);
            double[] r1 = exposicao(g, rota);
            if (arvoresSeguras[c.a] == null) {
                arvoresSeguras[c.a] = new Dijkstra(g, vert[c.a], fator);
            }
            int[] segura = arvoresSeguras[c.a].caminho(vert[c.a], vert[c.b]);
            rotasSeguras.add(segura);
            double[] r2 = exposicao(g, segura);
            StringBuilder zs = new StringBuilder();
            for (int z = 0; z < zonas.length; z++) {
                if (r1[2 + z] > 0) {
                    zs.append(zs.length() > 0 ? "," : "").append(zonas[z].sigla);
                }
            }
            if (r1[1] > 0) {
                corredoresEmRisco++;
            }
            System.out.printf("%-3s – %-5s %,9.0f %,9.0f %6.1f%%  %-9s | %,9.0f %,9.0f %,8.0f%n",
                    sitios[c.a].sigla, sitios[c.b].sigla, r1[0], r1[1], 100 * r1[1] / r1[0],
                    zs.length() > 0 ? zs : "-", r2[0], r2[1], r2[0] - r1[0]);
        }
        System.out.printf("%d de %d corredores atravessam pelo menos uma zona de risco.%n",
                corredoresEmRisco, SitiosMigratorios.CORREDORES.length);
        System.out.println("Obs.: quando o próprio sítio fica dentro de uma zona, parte do risco é inevitável.");

        // ------------------------------------------------------------------
        secao("9. REDE DE CORREDORES: FLOYD-WARSHALL E FECHO TRANSITIVO");
        double[][] w = new double[k][k];
        for (double[] linha : w) {
            Arrays.fill(linha, FloydWarshall.INF);
        }
        for (int i = 0; i < k; i++) {
            w[i][i] = 0;
        }
        for (Corredor c : SitiosMigratorios.CORREDORES) {
            w[c.a][c.b] = mar[c.a][c.b];
            w[c.b][c.a] = mar[c.b][c.a];
        }
        FloydWarshall fw = new FloydWarshall(w);
        boolean[][] fecho = FloydWarshall.fechoTransitivo(w);

        // Grupos (populações conectadas) a partir do fecho transitivo
        int[] grupo = new int[k];
        Arrays.fill(grupo, -1);
        int numGrupos = 0;
        for (int i = 0; i < k; i++) {
            if (grupo[i] >= 0) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < k; j++) {
                if (fecho[i][j]) {
                    grupo[j] = numGrupos;
                    sb.append(sb.length() > 0 ? ", " : "").append(sitios[j].sigla);
                }
            }
            System.out.printf("  Grupo %d: %s%n", numGrupos + 1, sb);
            numGrupos++;
        }
        System.out.printf("A rede de corredores forma %d grupos de sítios mutuamente alcançáveis.%n", numGrupos);

        // Diâmetro: maior caminho mínimo finito
        int di = 0;
        int dj = 0;
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (fw.dist[i][j] != FloydWarshall.INF && fw.dist[i][j] > fw.dist[di][dj]) {
                    di = i;
                    dj = j;
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        fw.imprimeTodosParesCaminhoMin(di, dj, x -> sitios[x].sigla, sb);
        System.out.printf("Diâmetro da rede (maior caminho mínimo): %,.0f km%n  %s%n", fw.dist[di][dj], sb);

        System.out.println("Exemplos de IMPRIME-TODOS-PARES-CAMINHO-MIN:");
        String[][] exemplos = {{"EQU", "CAL"}, {"GSU", "MAD"}, {"SAK", "REV"}, {"ABR", "HAV"}};
        for (String[] ex : exemplos) {
            int a = idxSigla(ex[0]);
            int b = idxSigla(ex[1]);
            sb = new StringBuilder();
            fw.imprimeTodosParesCaminhoMin(a, b, x -> sitios[x].sigla, sb);
            String km = fw.dist[a][b] == FloydWarshall.INF ? "∞" : String.format("%,.0f km", fw.dist[a][b]);
            System.out.printf("  %s -> %s (%s): %s%n", ex[0], ex[1], km, sb);
        }

        // Verificação: Bellman-Ford a partir de cada sítio deve dar o mesmo que o Floyd-Warshall
        double maxDif = 0;
        boolean semNeg = true;
        for (int s = 0; s < k; s++) {
            BellmanFord bf = new BellmanFord(w, s);
            semNeg &= bf.semCicloNegativo;
            for (int j = 0; j < k; j++) {
                if (bf.d[j] != fw.dist[s][j]) {
                    maxDif = Math.max(maxDif, Math.abs(bf.d[j] - fw.dist[s][j]));
                }
            }
        }
        System.out.printf("Verificação com Bellman-Ford (%d execuções): diferença máxima = %s; ciclo negativo: %s%n",
                k, Double.isNaN(maxDif) || Double.isInfinite(maxDif) ? "∞" : String.format("%.6f km", maxDif),
                semNeg ? "não" : "sim");

        // ------------------------------------------------------------------
        secao("10. ARQUIVOS GERADOS");
        String[] rotulos = new String[k];
        boolean[] rep = new boolean[k];
        for (int i = 0; i < k; i++) {
            rotulos[i] = sitios[i].sigla;
            rep[i] = sitios[i].reproducao;
        }
        File png = new File(pastaSaida, "mapa_rotas.png");
        MapaRotas.salvar(g, rotas, rotasSeguras, zonas, vert, rotulos, rep, 2400, png);
        System.out.println("  " + png.getPath() + "  (mapa das rotas mínimas, rotas de menor risco e zonas de risco)");
        System.out.println("  " + new File(pastaSaida, "rotas_corredores.csv").getPath()
                + "  (coordenadas de cada rota)");
        System.out.println("  " + new File(pastaSaida, "distancias_maritimas_km.csv").getPath()
                + "  (matriz de distâncias por mar entre os sítios)");
        System.out.printf("%nTempo total: %.1f s%n", (System.nanoTime() - t0) / 1e9);
    }

    /**
     * Comprimento real da rota e quanto dela está dentro de zonas de risco.
     * Devolve {total km, km em risco, km na zona 0, km na zona 1, ...};
     * cada aresta conta para a zona do vértice em que ela chega.
     */
    private static double[] exposicao(GrafoOceanico g, int[] rota) {
        double[] r = new double[2 + ZonasDeRisco.ZONAS.length];
        for (int i = 0; i + 1 < rota.length; i++) {
            int u = rota[i];
            int v = rota[i + 1];
            double km = Geo.haversineKm(g.lat(u), g.lon(u), g.lat(v), g.lon(v));
            r[0] += km;
            int z = ZonasDeRisco.zonaDe(g.lat(v), g.lon(v));
            if (z >= 0) {
                r[1] += km;
                r[2 + z] += km;
            }
        }
        return r;
    }

    /** Guarda a árvore de caminhos mínimos de i se ela for usada para desenhar alguma rota. */
    private static boolean precisaArvore(int i) {
        for (Corredor c : SitiosMigratorios.CORREDORES) {
            if (c.a == i) {
                return true;
            }
        }
        return false;
    }

    private static int idxSigla(String sigla) {
        for (int i = 0; i < SitiosMigratorios.SITIOS.length; i++) {
            if (SitiosMigratorios.SITIOS[i].sigla.equals(sigla)) {
                return i;
            }
        }
        throw new IllegalArgumentException(sigla);
    }

    private static void analiseGraus(GrafoOceanico g) {
        int[] hist = new int[17];
        long soma = 0;
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (int u = 0; u < g.n; u++) {
            int gr = g.grau(u);
            hist[gr]++;
            soma += gr;
            min = Math.min(min, gr);
            max = Math.max(max, gr);
        }
        System.out.printf("Grau mínimo = %d, grau máximo = %d, grau médio = %.3f%n",
                min, max, (double) soma / g.n);
        System.out.printf("Soma dos graus = %,d = 2|E| (lema do aperto de mãos): %s%n",
                soma, soma == 2 * g.arestas() ? "confere" : "NÃO confere");
        System.out.println("Distribuição dos graus:");
        for (int i = 0; i <= 16; i++) {
            if (hist[i] > 0) {
                double pct = 100.0 * hist[i] / g.n;
                System.out.printf("  grau %2d: %,10d vértices (%6.2f%%) %s%n", i, hist[i], pct,
                        "#".repeat((int) Math.round(pct / 2)));
            }
        }
        int costa = g.n - hist[16];
        System.out.printf("Vértices de mar aberto (grau 16): %,d; vértices próximos à costa ou ao gelo (grau < 16): %,d (%.2f%%)%n",
                hist[16], costa, 100.0 * costa / g.n);
    }

    private static void analiseComponentes(GrafoOceanico g, BuscaEmLargura bfs) {
        int c = bfs.numComponentes;
        Integer[] ordem = new Integer[c];
        for (int i = 0; i < c; i++) {
            ordem[i] = i;
        }
        Arrays.sort(ordem, (a, b) -> Integer.compare(bfs.tamanhoComponente[b], bfs.tamanhoComponente[a]));
        // um vértice representante de cada componente (o primeiro encontrado)
        int[] repr = new int[c];
        Arrays.fill(repr, -1);
        for (int u = 0; u < g.n; u++) {
            if (repr[bfs.componente[u]] < 0) {
                repr[bfs.componente[u]] = u;
            }
        }
        int isolados = 0;
        for (int i = 0; i < c; i++) {
            if (bfs.tamanhoComponente[i] == 1) {
                isolados++;
            }
        }
        System.out.printf("Número de componentes conexas: %,d (das quais %,d são vértices isolados)%n", c, isolados);
        System.out.println("Maiores componentes:");
        for (int i = 0; i < Math.min(8, c); i++) {
            int comp = ordem[i];
            int u = repr[comp];
            System.out.printf("  #%d: %,10d vértices (%6.2f%%), exemplo em (%.2f, %.2f)%n",
                    i + 1, bfs.tamanhoComponente[comp], 100.0 * bfs.tamanhoComponente[comp] / g.n,
                    g.lat(u), g.lon(u));
        }
        int maiorSalto = 0;
        int comp0 = ordem[0];
        for (int u = 0; u < g.n; u++) {
            if (bfs.componente[u] == comp0) {
                maiorSalto = Math.max(maiorSalto, bfs.d[u]);
            }
        }
        System.out.printf("Maior distância em saltos (BFS) a partir da raiz da componente principal: %,d arestas%n",
                maiorSalto);
    }

    private static void salvarMatriz(File f, Sitio[] sitios, double[][] m) throws IOException {
        try (PrintWriter pw = new PrintWriter(f, StandardCharsets.UTF_8)) {
            pw.print("sitio");
            for (Sitio s : sitios) {
                pw.print("," + s.sigla);
            }
            pw.println();
            for (int i = 0; i < sitios.length; i++) {
                pw.print(sitios[i].sigla);
                for (int j = 0; j < sitios.length; j++) {
                    pw.printf(Locale.ROOT, ",%.1f", m[i][j]);
                }
                pw.println();
            }
        }
    }

    private static void secao(String titulo) {
        System.out.println();
        System.out.println(LINHA);
        System.out.println(titulo);
        System.out.println(LINHA);
    }

    private static void tempo(long t) {
        System.out.printf("(tempo: %.2f s)%n", (System.nanoTime() - t) / 1e9);
    }
}
