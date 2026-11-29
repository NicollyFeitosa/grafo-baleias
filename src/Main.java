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
 * entre suas áreas de reprodução e de alimentação, e quais dessas rotas
 * passam por zonas de risco (pesca, colisão com navios, poluição)?
 *
 * Uso: java -Xmx4g -cp out Main [resolucao_em_graus] [pasta_de_saida]
 */
public final class Main {

    private static final String LINHA = "=".repeat(78);
    private static final float PENALIDADE_RISCO = 10f;

    private static final Sitio[] SITIOS = SitiosMigratorios.SITIOS;
    private static final Corredor[] CORREDORES = SitiosMigratorios.CORREDORES;

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        double resolucao = args.length > 0 ? Double.parseDouble(args[0]) : 0.15;
        File pastaSaida = new File(args.length > 1 ? args[1] : "resultados");
        pastaSaida.mkdirs();
        long inicio = System.nanoTime();

        GrafoOceanico g = construirGrafo(resolucao);
        analisarGraus(g);
        BuscaEmLargura bfs = analisarComponentes(g);
        analisarCiclos(g, bfs);
        int[] vertSitio = localizarSitios(g, bfs);
        double[][] distMar = new double[SITIOS.length][SITIOS.length];
        Dijkstra[] arvores = calcularCaminhosMinimos(g, vertSitio, distMar);
        salvarMatriz(new File(pastaSaida, "distancias_maritimas_km.csv"), distMar);
        List<int[]> rotas = responderMenorRota(g, vertSitio, distMar, arvores, pastaSaida);
        List<int[]> rotasSeguras = responderZonasDeRisco(g, vertSitio, rotas);
        analisarRedeDeCorredores(distMar);
        salvarMapa(g, vertSitio, rotas, rotasSeguras, pastaSaida);

        System.out.printf("%nTempo total: %.1f s%n", (System.nanoTime() - inicio) / 1e9);
    }

    private static GrafoOceanico construirGrafo(double resolucao) {
        secao("1. CONSTRUÇÃO DO GRAFO OCEÂNICO");
        long t = System.nanoTime();
        GrafoOceanico g = new GrafoOceanico(resolucao);
        System.out.printf("Grade: %d x %d células de %.2f° (%,d células)%n",
                g.nx, g.ny, resolucao, (long) g.nx * g.ny);
        System.out.printf("Células de terra (fora do grafo): %,d%n", g.celulasTerra);
        System.out.printf("|V| = %,d vértices (células de oceano)%n", g.n);
        System.out.printf("|E| = %,d arestas não orientadas (%,d entradas nas listas de adjacências)%n",
                g.arestas(), g.arestasOrientadas());
        System.out.printf("Requisito mínimo (1.000.000 de vértices e 500.000 arestas): %s%n",
                g.n >= 1_000_000 && g.arestas() >= 500_000 ? "ATENDIDO" : "NÃO atendido");
        tempo(t);
        return g;
    }

    private static void analisarGraus(GrafoOceanico g) {
        secao("2. ANÁLISE DOS GRAUS DOS VÉRTICES");
        long t = System.nanoTime();
        int[] histograma = new int[17];
        long soma = 0;
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (int u = 0; u < g.n; u++) {
            int grau = g.grau(u);
            histograma[grau]++;
            soma += grau;
            min = Math.min(min, grau);
            max = Math.max(max, grau);
        }
        System.out.printf("Grau mínimo = %d, grau máximo = %d, grau médio = %.3f%n",
                min, max, (double) soma / g.n);
        System.out.printf("Soma dos graus = %,d = 2|E| (lema do aperto de mãos): %s%n",
                soma, soma == 2 * g.arestas() ? "confere" : "NÃO confere");
        System.out.println("Distribuição dos graus:");
        for (int grau = 0; grau <= 16; grau++) {
            if (histograma[grau] > 0) {
                double pct = 100.0 * histograma[grau] / g.n;
                System.out.printf("  grau %2d: %,10d vértices (%6.2f%%) %s%n", grau, histograma[grau], pct,
                        "#".repeat((int) Math.round(pct / 2)));
            }
        }
        int costa = g.n - histograma[16];
        System.out.printf("Vértices de mar aberto (grau 16): %,d; vértices próximos à costa ou ao gelo (grau < 16): %,d (%.2f%%)%n",
                histograma[16], costa, 100.0 * costa / g.n);
        tempo(t);
    }

    private static BuscaEmLargura analisarComponentes(GrafoOceanico g) {
        secao("3. COMPONENTES CONEXAS (BFS)");
        long t = System.nanoTime();
        BuscaEmLargura bfs = new BuscaEmLargura(g);
        int c = bfs.numComponentes;

        Integer[] porTamanho = new Integer[c];
        for (int i = 0; i < c; i++) {
            porTamanho[i] = i;
        }
        Arrays.sort(porTamanho, (a, b) -> Integer.compare(bfs.tamanhoComponente[b], bfs.tamanhoComponente[a]));

        int[] representante = new int[c];
        Arrays.fill(representante, -1);
        for (int u = 0; u < g.n; u++) {
            if (representante[bfs.componente[u]] < 0) {
                representante[bfs.componente[u]] = u;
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
            int comp = porTamanho[i];
            int u = representante[comp];
            System.out.printf("  #%d: %,10d vértices (%6.2f%%), exemplo em (%.2f, %.2f)%n",
                    i + 1, bfs.tamanhoComponente[comp], 100.0 * bfs.tamanhoComponente[comp] / g.n,
                    g.lat(u), g.lon(u));
        }

        int maiorSalto = 0;
        for (int u = 0; u < g.n; u++) {
            if (bfs.componente[u] == porTamanho[0]) {
                maiorSalto = Math.max(maiorSalto, bfs.d[u]);
            }
        }
        System.out.printf("Maior distância em saltos (BFS) a partir da raiz da componente principal: %,d arestas%n",
                maiorSalto);
        tempo(t);
        return bfs;
    }

    private static void analisarCiclos(GrafoOceanico g, BuscaEmLargura bfs) {
        secao("4. EXISTÊNCIA DE CICLOS (DFS)");
        long t = System.nanoTime();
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
    }

    /** Associa cada sítio migratório ao vértice de oceano mais próximo. */
    private static int[] localizarSitios(GrafoOceanico g, BuscaEmLargura bfs) {
        secao("5. SÍTIOS MIGRATÓRIOS DA BALEIA-JUBARTE");
        int[] vert = new int[SITIOS.length];
        System.out.printf("%-4s %-36s %-11s %16s %9s%n", "Sigla", "Local", "Tipo", "Vértice (lat,lon)", "Desloc.");
        for (int i = 0; i < SITIOS.length; i++) {
            Sitio s = SITIOS[i];
            vert[i] = g.verticeMaisProximo(s.lat, s.lon);
            double desloc = Geo.haversineKm(s.lat, s.lon, g.lat(vert[i]), g.lon(vert[i]));
            System.out.printf("%-5s %-36s %-11s %7.2f,%8.2f %6.1f km%n", s.sigla, s.nome,
                    s.reproducao ? "reprodução" : "alimentação",
                    g.lat(vert[i]), g.lon(vert[i]), desloc);
        }
        boolean todosNaMesma = true;
        for (int v : vert) {
            todosNaMesma &= bfs.componente[v] == bfs.componente[vert[0]];
        }
        System.out.println("Todos os sítios estão na mesma componente (oceano global conectado): "
                + (todosNaMesma ? "sim" : "não"));
        return vert;
    }

    /**
     * Roda Dijkstra a partir de cada sítio e preenche distMar[i][j].
     * Só mantém em memória as árvores usadas depois para desenhar as rotas.
     */
    private static Dijkstra[] calcularCaminhosMinimos(GrafoOceanico g, int[] vert, double[][] distMar) {
        secao("6. CAMINHOS MÍNIMOS NO GRAFO GRANDE (DIJKSTRA, UMA VEZ POR SÍTIO)");
        long t = System.nanoTime();
        int k = SITIOS.length;
        Dijkstra[] arvores = new Dijkstra[k];
        for (int i = 0; i < k; i++) {
            long ti = System.nanoTime();
            Dijkstra dijkstra = new Dijkstra(g, vert[i]);
            for (int j = 0; j < k; j++) {
                distMar[i][j] = dijkstra.d[vert[j]];
            }
            System.out.printf("  Dijkstra a partir de %s: %,d vértices alcançados em %.2f s%n",
                    SITIOS[i].sigla, dijkstra.extraidos, (System.nanoTime() - ti) / 1e9);
            if (i == k - 1 || ehOrigemDeCorredor(i)) {
                arvores[i] = dijkstra;
            }
        }
        tempo(t);
        return arvores;
    }

    private static List<int[]> responderMenorRota(GrafoOceanico g, int[] vert, double[][] distMar,
                                                  Dijkstra[] arvores, File pastaSaida) throws IOException {
        secao("7. RESPOSTA AO PROBLEMA: MENOR ROTA MARÍTIMA DE CADA CORREDOR DOCUMENTADO");
        System.out.printf("%-11s %12s %12s %8s   %s%n", "Corredor", "Mar (km)", "Reta (km)", "Desvio", "Fonte");
        List<int[]> rotas = new ArrayList<>();
        try (PrintWriter csv = new PrintWriter(new File(pastaSaida, "rotas_corredores.csv"), StandardCharsets.UTF_8)) {
            csv.println("corredor,ordem,lat,lon,km_acumulado");
            for (Corredor c : CORREDORES) {
                double reta = Geo.haversineKm(g.lat(vert[c.a]), g.lon(vert[c.a]),
                        g.lat(vert[c.b]), g.lon(vert[c.b]));
                double mar = distMar[c.a][c.b];
                System.out.printf("%-3s – %-5s %,12.0f %,12.0f %7.1f%%   %s%n",
                        SITIOS[c.a].sigla, SITIOS[c.b].sigla, mar, reta, 100 * (mar / reta - 1), c.fonte);

                boolean usaOrigemA = arvores[c.a] != null;
                Dijkstra arvore = usaOrigemA ? arvores[c.a] : arvores[c.b];
                int origem = usaOrigemA ? vert[c.a] : vert[c.b];
                int destino = usaOrigemA ? vert[c.b] : vert[c.a];
                int[] rota = arvore.caminho(origem, destino);
                rotas.add(rota);

                String nome = SITIOS[c.a].sigla + "-" + SITIOS[c.b].sigla;
                for (int i = 0; i < rota.length; i++) {
                    csv.printf(Locale.ROOT, "%s,%d,%.3f,%.3f,%.1f%n", nome, i,
                            g.lat(rota[i]), g.lon(rota[i]), arvore.d[rota[i]]);
                }
            }
        }

        System.out.println();
        System.out.println("Comparação com distâncias publicadas:");
        for (Referencia r : SitiosMigratorios.REFERENCIAS) {
            System.out.printf("  %s – %s: rota mínima no grafo = %,.0f km | %s%n",
                    SITIOS[r.a].sigla, SITIOS[r.b].sigla, distMar[r.a][r.b], r.descricao);
        }
        double abrSsa = distMar[indiceDaSigla("ABR")][indiceDaSigla("SSA")];
        System.out.printf("  Velocidade média implícita ABR -> SSA em 40–60 dias: %.0f a %.0f km/dia%n",
                abrSsa / 60, abrSsa / 40);

        System.out.println();
        System.out.println("Área de alimentação mais próxima por mar de cada área de reprodução:");
        for (int i = 0; i < SITIOS.length; i++) {
            if (!SITIOS[i].reproducao) {
                continue;
            }
            int maisProxima = -1;
            for (int j = 0; j < SITIOS.length; j++) {
                if (!SITIOS[j].reproducao && (maisProxima < 0 || distMar[i][j] < distMar[i][maisProxima])) {
                    maisProxima = j;
                }
            }
            StringBuilder documentadas = new StringBuilder();
            for (Corredor c : CORREDORES) {
                int outro = c.a == i ? c.b : (c.b == i ? c.a : -1);
                if (outro >= 0 && !SITIOS[outro].reproducao) {
                    documentadas.append(documentadas.length() > 0 ? ", " : "").append(SITIOS[outro].sigla);
                }
            }
            System.out.printf("  %-4s mais próxima: %-4s (%,6.0f km)   documentada(s): %s%n",
                    SITIOS[i].sigla, SITIOS[maisProxima].sigla, distMar[i][maisProxima],
                    documentadas.length() > 0 ? documentadas : "-");
        }
        return rotas;
    }

    /**
     * Compara a rota mínima de cada corredor com a rota de menor risco, obtida
     * por Dijkstra com o peso das arestas multiplicado dentro das zonas de risco.
     */
    private static List<int[]> responderZonasDeRisco(GrafoOceanico g, int[] vert, List<int[]> rotas) {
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
        Dijkstra[] arvoresSeguras = new Dijkstra[SITIOS.length];
        int corredoresEmRisco = 0;
        for (int ci = 0; ci < CORREDORES.length; ci++) {
            Corredor c = CORREDORES[ci];
            Exposicao rotaMinima = exposicao(g, rotas.get(ci));
            if (arvoresSeguras[c.a] == null) {
                arvoresSeguras[c.a] = new Dijkstra(g, vert[c.a], fator);
            }
            int[] segura = arvoresSeguras[c.a].caminho(vert[c.a], vert[c.b]);
            rotasSeguras.add(segura);
            Exposicao rotaSegura = exposicao(g, segura);

            StringBuilder zonasAtravessadas = new StringBuilder();
            for (int z = 0; z < zonas.length; z++) {
                if (rotaMinima.kmPorZona[z] > 0) {
                    zonasAtravessadas.append(zonasAtravessadas.length() > 0 ? "," : "").append(zonas[z].sigla);
                }
            }
            if (rotaMinima.kmEmRisco > 0) {
                corredoresEmRisco++;
            }
            System.out.printf("%-3s – %-5s %,9.0f %,9.0f %6.1f%%  %-9s | %,9.0f %,9.0f %,8.0f%n",
                    SITIOS[c.a].sigla, SITIOS[c.b].sigla,
                    rotaMinima.kmTotal, rotaMinima.kmEmRisco, 100 * rotaMinima.kmEmRisco / rotaMinima.kmTotal,
                    zonasAtravessadas.length() > 0 ? zonasAtravessadas : "-",
                    rotaSegura.kmTotal, rotaSegura.kmEmRisco, rotaSegura.kmTotal - rotaMinima.kmTotal);
        }
        System.out.printf("%d de %d corredores atravessam pelo menos uma zona de risco.%n",
                corredoresEmRisco, CORREDORES.length);
        System.out.println("Obs.: quando o próprio sítio fica dentro de uma zona, parte do risco é inevitável.");
        return rotasSeguras;
    }

    /** Rede pequena: um vértice por sítio e uma aresta por corredor documentado. */
    private static void analisarRedeDeCorredores(double[][] distMar) {
        secao("9. REDE DE CORREDORES: FLOYD-WARSHALL E FECHO TRANSITIVO");
        int k = SITIOS.length;
        double[][] w = new double[k][k];
        for (int i = 0; i < k; i++) {
            Arrays.fill(w[i], FloydWarshall.INF);
            w[i][i] = 0;
        }
        for (Corredor c : CORREDORES) {
            w[c.a][c.b] = distMar[c.a][c.b];
            w[c.b][c.a] = distMar[c.b][c.a];
        }
        FloydWarshall fw = new FloydWarshall(w);
        boolean[][] fecho = FloydWarshall.fechoTransitivo(w);

        int[] grupo = new int[k];
        Arrays.fill(grupo, -1);
        int numGrupos = 0;
        for (int i = 0; i < k; i++) {
            if (grupo[i] >= 0) {
                continue;
            }
            StringBuilder membros = new StringBuilder();
            for (int j = 0; j < k; j++) {
                if (fecho[i][j]) {
                    grupo[j] = numGrupos;
                    membros.append(membros.length() > 0 ? ", " : "").append(SITIOS[j].sigla);
                }
            }
            System.out.printf("  Grupo %d: %s%n", numGrupos + 1, membros);
            numGrupos++;
        }
        System.out.printf("A rede de corredores forma %d grupos de sítios mutuamente alcançáveis.%n", numGrupos);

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
        System.out.printf("Diâmetro da rede (maior caminho mínimo): %,.0f km%n  %s%n",
                fw.dist[di][dj], caminhoNaRede(fw, di, dj));

        System.out.println("Exemplos de IMPRIME-TODOS-PARES-CAMINHO-MIN:");
        String[][] exemplos = {{"EQU", "CAL"}, {"GSU", "MAD"}, {"SAK", "REV"}, {"ABR", "HAV"}};
        for (String[] ex : exemplos) {
            int a = indiceDaSigla(ex[0]);
            int b = indiceDaSigla(ex[1]);
            String km = fw.dist[a][b] == FloydWarshall.INF ? "∞" : String.format("%,.0f km", fw.dist[a][b]);
            System.out.printf("  %s -> %s (%s): %s%n", ex[0], ex[1], km, caminhoNaRede(fw, a, b));
        }

        // Bellman-Ford a partir de cada sítio deve chegar às mesmas distâncias do Floyd-Warshall.
        double maxDif = 0;
        boolean semCicloNegativo = true;
        for (int s = 0; s < k; s++) {
            BellmanFord bf = new BellmanFord(w, s);
            semCicloNegativo &= bf.semCicloNegativo;
            for (int j = 0; j < k; j++) {
                if (bf.d[j] != fw.dist[s][j]) {
                    maxDif = Math.max(maxDif, Math.abs(bf.d[j] - fw.dist[s][j]));
                }
            }
        }
        System.out.printf("Verificação com Bellman-Ford (%d execuções): diferença máxima = %s; ciclo negativo: %s%n",
                k, Double.isNaN(maxDif) || Double.isInfinite(maxDif) ? "∞" : String.format("%.6f km", maxDif),
                semCicloNegativo ? "não" : "sim");
    }

    private static void salvarMapa(GrafoOceanico g, int[] vert, List<int[]> rotas, List<int[]> rotasSeguras,
                                   File pastaSaida) throws IOException {
        secao("10. ARQUIVOS GERADOS");
        String[] rotulos = new String[SITIOS.length];
        boolean[] reproducao = new boolean[SITIOS.length];
        for (int i = 0; i < SITIOS.length; i++) {
            rotulos[i] = SITIOS[i].sigla;
            reproducao[i] = SITIOS[i].reproducao;
        }
        File png = new File(pastaSaida, "mapa_rotas.png");
        MapaRotas.salvar(g, rotas, rotasSeguras, ZonasDeRisco.ZONAS, vert, rotulos, reproducao, 2400, png);
        System.out.println("  " + png.getPath() + "  (mapa das rotas mínimas, rotas de menor risco e zonas de risco)");
        System.out.println("  " + new File(pastaSaida, "rotas_corredores.csv").getPath()
                + "  (coordenadas de cada rota)");
        System.out.println("  " + new File(pastaSaida, "distancias_maritimas_km.csv").getPath()
                + "  (matriz de distâncias por mar entre os sítios)");
    }

    /** Quilometragem de uma rota: total, dentro de zonas de risco e por zona. */
    private static final class Exposicao {
        double kmTotal;
        double kmEmRisco;
        final double[] kmPorZona = new double[ZonasDeRisco.ZONAS.length];
    }

    /** Cada aresta da rota conta para a zona do vértice em que ela chega. */
    private static Exposicao exposicao(GrafoOceanico g, int[] rota) {
        Exposicao e = new Exposicao();
        for (int i = 0; i + 1 < rota.length; i++) {
            int u = rota[i];
            int v = rota[i + 1];
            double km = Geo.haversineKm(g.lat(u), g.lon(u), g.lat(v), g.lon(v));
            e.kmTotal += km;
            int z = ZonasDeRisco.zonaDe(g.lat(v), g.lon(v));
            if (z >= 0) {
                e.kmEmRisco += km;
                e.kmPorZona[z] += km;
            }
        }
        return e;
    }

    private static String caminhoNaRede(FloydWarshall fw, int i, int j) {
        StringBuilder sb = new StringBuilder();
        fw.imprimeTodosParesCaminhoMin(i, j, x -> SITIOS[x].sigla, sb);
        return sb.toString();
    }

    private static boolean ehOrigemDeCorredor(int i) {
        for (Corredor c : CORREDORES) {
            if (c.a == i) {
                return true;
            }
        }
        return false;
    }

    private static int indiceDaSigla(String sigla) {
        for (int i = 0; i < SITIOS.length; i++) {
            if (SITIOS[i].sigla.equals(sigla)) {
                return i;
            }
        }
        throw new IllegalArgumentException(sigla);
    }

    private static void salvarMatriz(File arquivo, double[][] m) throws IOException {
        try (PrintWriter pw = new PrintWriter(arquivo, StandardCharsets.UTF_8)) {
            pw.print("sitio");
            for (Sitio s : SITIOS) {
                pw.print("," + s.sigla);
            }
            pw.println();
            for (int i = 0; i < SITIOS.length; i++) {
                pw.print(SITIOS[i].sigla);
                for (int j = 0; j < SITIOS.length; j++) {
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
