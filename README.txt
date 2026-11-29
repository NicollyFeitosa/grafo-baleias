PROJETO AV3 - RESOLUÇÃO DE PROBLEMAS EM GRAFOS
Rotas migratórias da baleia-jubarte em um grafo oceânico global
=================================================================

PROBLEMA
--------
Qual é a menor rota marítima que uma baleia-jubarte pode fazer entre as
suas áreas de reprodução e de alimentação documentadas, quanto ela é maior
que a linha reta, e como as populações se ligam numa rede de corredores
migratórios?

O oceano do planeta é modelado como um grafo em grade de 0,15 grau:
  |V| = 1.899.435 vértices (células de oceano)
  |E| = 15.081.118 arestas (vizinhança de 16 direções, peso = distância
        de círculo máximo em km)
O grafo é gerado pelo próprio programa (não há arquivo de entrada). A forma
de geração está descrita no relatório e em src/grafo/GrafoOceanico.java.

REQUISITOS
----------
- Java 17 ou mais recente (testado com OpenJDK 21).
- Cerca de 3 GB de memória livre para a JVM.
- Nenhuma biblioteca externa.

COMO COMPILAR E EXECUTAR
------------------------
Na pasta do projeto (a que contém este README):

  1) Compilar:
       javac -encoding UTF-8 -d out $(find src -name "*.java")

     No Windows (PowerShell):
       javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

  2) Executar:
       java -Xmx4g -cp out Main

     Parâmetros opcionais: resolução da grade em graus e pasta de saída.
       java -Xmx4g -cp out Main 0.15 resultados

  Ou simplesmente, no Linux/macOS:
       ./executar.sh

A execução completa leva cerca de 20 segundos e imprime, em seções:
  1. construção do grafo (|V|, |E|);
  2. análise dos graus (mínimo, máximo, médio e distribuição);
  3. componentes conexas (BFS);
  4. existência de ciclos (DFS e número ciclomático);
  5. sítios migratórios associados aos vértices do grafo;
  6. caminhos mínimos (Dijkstra a partir de cada sítio);
  7. resposta ao problema: rota mínima de cada corredor documentado e
     comparação com as distâncias publicadas;
  8. rede de corredores: Floyd-Warshall, fecho transitivo, diâmetro,
     IMPRIME-TODOS-PARES-CAMINHO-MIN e verificação com Bellman-Ford;
  9. arquivos gerados.

ARQUIVOS GERADOS (pasta resultados/)
------------------------------------
  mapa_rotas.png               mapa do grafo com as rotas mínimas
  rotas_corredores.csv         coordenadas de cada rota (lat, lon, km acumulado)
  distancias_maritimas_km.csv  distâncias por mar entre todos os sítios
  saida_execucao.txt           saída completa de uma execução

ORGANIZAÇÃO DO CÓDIGO
---------------------
  src/Main.java                           arquivo principal
  src/grafo/GrafoOceanico.java            modelagem do grafo (listas de adjacências CSR)
  src/grafo/MascaraTerrestre.java         polígonos de terra e rasterização
  src/grafo/Geo.java                      distância de haversine
  src/algoritmos/BuscaEmLargura.java      BFS (Cormen 20.2) e componentes conexas
  src/algoritmos/BuscaEmProfundidade.java DFS (Cormen 20.3) e detecção de ciclos
  src/algoritmos/FilaPrioridadeMinima.java heap binário mínimo (Cormen cap. 6)
  src/algoritmos/Dijkstra.java            Dijkstra (Cormen 22.3)
  src/algoritmos/BellmanFord.java         Bellman-Ford (Cormen 22.1)
  src/algoritmos/FloydWarshall.java       Floyd-Warshall, fecho transitivo e
                                          IMPRIME-TODOS-PARES-CAMINHO-MIN (Cormen cap. 23)
  src/dados/SitiosMigratorios.java        áreas de reprodução/alimentação e corredores
  src/saida/MapaRotas.java                geração do mapa PNG
  relatorio/relatorio.pdf                 relatório (3 páginas)

FONTES DOS DADOS DE MIGRAÇÃO
----------------------------
  [ZER06] Zerbini et al. 2006. Marine Ecology Progress Series 313:295-304.
  [ZER11] Zerbini et al. 2011. Journal of Cetacean Research and Management, Special Issue 3 (IWC).
  [STE04] Stevick et al. 2004. Journal of Cetacean Research and Management 6(2) (IWC).
  [STE03] Stevick et al. 2003. Journal of Zoology 259:231-237.
  [STE11] Stevick et al. 2011. Biology Letters 7(2):299-302.
  [RAS07] Rasmussen et al. 2007. Biology Letters 3(3):302-305.
  [CAL00] Calambokidis et al. 2000. Marine Ecology Progress Series 192:295-304.
  [CAL08] Calambokidis et al. 2008. SPLASH, relatório final (Cascadia Research / NOAA).
  [AND18] Andrews-Goff et al. 2018. Scientific Reports 8:12333.
  [NOAA16] NOAA/NMFS 2016. Federal Register 81 FR 62259 (14 populações distintas).
  [HOR11] Horton et al. 2011. Biology Letters 7:674-679.
Referências completas no relatório.
