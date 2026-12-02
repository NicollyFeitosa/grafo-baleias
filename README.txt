PROJETO AV3 - RESOLUÇÃO DE PROBLEMAS EM GRAFOS
Rotas migratórias da baleia-jubarte
==============================================


O QUE O PROJETO FAZ
-------------------
As baleias-jubarte viajam milhares de quilômetros todo ano entre as áreas
onde se reproduzem (águas quentes) e as áreas onde se alimentam (águas frias).
O programa responde a duas perguntas:

  1. Qual é a menor rota pelo mar entre essas áreas?
  2. Quais dessas rotas passam por zonas perigosas para as baleias
     (pesca, colisão com navios, exploração de petróleo) e existe um
     caminho alternativo mais seguro?

Para isso, o oceano do planeta inteiro é transformado em um grafo:
  - o mapa é dividido em quadradinhos de 0,15 grau;
  - cada quadradinho de mar vira um vértice (os de terra ficam de fora);
  - cada vértice se liga aos vizinhos de mar, e o peso da aresta é a
    distância em km entre eles.

Resultado: 1.899.435 vértices e 15.081.118 arestas. O grafo é gerado pelo
próprio programa, não é preciso baixar nenhum arquivo.

Todos os algoritmos foram implementados do zero, sem bibliotecas de grafos:
  - BFS            -> componentes conexas
  - DFS            -> detecção de ciclos
  - Dijkstra       -> menor rota entre as áreas (e rota de menor risco)
  - Floyd-Warshall -> distâncias entre todos os pares de áreas
  - Bellman-Ford   -> conferência dos resultados do Floyd-Warshall


O QUE PRECISA TER INSTALADO
---------------------------
  - Java 17 ou mais recente (JDK, que inclui o "javac").
  - Cerca de 4 GB de memória RAM livre.


COMO EXECUTAR
-------------
Abra o terminal na pasta do projeto (a mesma deste README).

Linux / macOS (jeito mais fácil):

    ./executar.sh

Ou manualmente, em qualquer sistema:

    1) Compilar:
         javac -encoding UTF-8 -d out $(find src -name "*.java")

       No Windows (PowerShell):
         javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

    2) Executar:
         java -Xmx4g -cp out Main

A execução leva cerca de 30 segundos.

Opcionalmente, dá para mudar o tamanho dos quadradinhos (em graus) e a pasta
onde os arquivos são salvos:

    java -Xmx4g -cp out Main 0.15 resultados


O QUE APARECE NA TELA
---------------------
A saída é dividida em 10 seções:

   1. Construção do grafo (número de vértices e arestas)
   2. Graus dos vértices (mínimo, máximo, médio e distribuição)
   3. Componentes conexas (BFS)
   4. Existência de ciclos (DFS)
   5. Áreas de reprodução e alimentação usadas
   6. Caminhos mínimos (Dijkstra a partir de cada área)
   7. RESPOSTA 1: menor rota de cada corredor migratório, comparada com
      as distâncias publicadas em artigos científicos
   8. RESPOSTA 2: rotas que passam por zonas de risco e a rota alternativa
      de menor risco
   9. Rede de corredores (Floyd-Warshall, fecho transitivo e Bellman-Ford)
  10. Arquivos gerados


PRINCIPAIS CONCLUSÕES
---------------------
  - O oceano global vira um grafo quase regular: 97% dos vértices têm grau
    16 (mar aberto) e 99,8% estão numa única componente. Mar Negro e Mar
    Cáspio aparecem isolados.
  - As menores rotas pelo mar ficam só 0,2% a 6,7% maiores que a linha reta
    e batem com as distâncias publicadas (ex.: Península Antártica - Costa
    Rica: 8.331 km no grafo contra ~8.300 km medidos por cientistas).
  - A baleia nem sempre vai para a área de alimentação mais próxima
    (ex.: as do Havaí vão para o Alasca, não para a Califórnia).
  - 9 dos 17 corredores passam por zonas de risco. O pior é Banco da Prata -
    Golfo do Maine, com 28% da rota em área de risco.
  - Pequenos desvios já ajudam muito: a rota Revillagigedo - Golfo do Alasca
    elimina todo o trecho em risco andando só 62 km a mais.
  - Os corredores documentados formam 6 grupos separados, um por população
    de jubartes; não há rota documentada entre populações diferentes.

  Análise completa: resultados/conclusoes_sobre_resultados.md
  Glossário dos termos usados: glossario.md


ARQUIVOS GERADOS (pasta resultados/)
------------------------------------
  mapa_rotas.png               mapa com as rotas (vermelho = menor rota,
                               verde = rota de menor risco, laranja = zonas de risco)
  rotas_corredores.csv         coordenadas de cada rota
  distancias_maritimas_km.csv  distância pelo mar entre todas as áreas
  saida_execucao.txt           cópia do que aparece na tela (gerada pelo executar.sh)
  conclusoes_sobre_resultados.md  interpretação dos resultados, por seção


ORGANIZAÇÃO DO CÓDIGO
---------------------
  src/Main.java                            arquivo principal (roda tudo)

  src/grafo/GrafoOceanico.java             montagem do grafo
  src/grafo/MascaraTerrestre.java          contorno dos continentes
  src/grafo/Geo.java                       distância entre coordenadas

  src/algoritmos/BuscaEmLargura.java       BFS
  src/algoritmos/BuscaEmProfundidade.java  DFS
  src/algoritmos/Dijkstra.java             Dijkstra
  src/algoritmos/FilaPrioridadeMinima.java heap usado pelo Dijkstra
  src/algoritmos/FloydWarshall.java        Floyd-Warshall e fecho transitivo
  src/algoritmos/BellmanFord.java          Bellman-Ford

  src/dados/SitiosMigratorios.java         áreas de reprodução/alimentação e corredores
  src/dados/ZonasDeRisco.java              zonas de risco

  src/saida/MapaRotas.java                 desenho do mapa PNG

  relatorio/relatorio.pdf                  relatório do projeto


FONTES DOS DADOS
----------------
Rotas migratórias:
  [ZER06]  Zerbini et al. 2006. Marine Ecology Progress Series 313:295-304.
  [ZER11]  Zerbini et al. 2011. J. Cetacean Res. Manage., Special Issue 3 (IWC).
  [STE04]  Stevick et al. 2004. J. Cetacean Res. Manage. 6(2) (IWC).
  [STE03]  Stevick et al. 2003. Journal of Zoology 259:231-237.
  [STE11]  Stevick et al. 2011. Biology Letters 7(2):299-302.
  [RAS07]  Rasmussen et al. 2007. Biology Letters 3(3):302-305.
  [CAL00]  Calambokidis et al. 2000. Marine Ecology Progress Series 192:295-304.
  [CAL08]  Calambokidis et al. 2008. SPLASH, relatório final (Cascadia Research / NOAA).
  [AND18]  Andrews-Goff et al. 2018. Scientific Reports 8:12333.
  [NOAA16] NOAA/NMFS 2016. Federal Register 81 FR 62259.

Zonas de risco:
  [ROC17]    Rockwood, Calambokidis & Jahncke 2017. PLoS ONE 12(8):e0183052.
  [NOAA-UME] NOAA Fisheries. Humpback Whale Unusual Mortality Event, Atlantic Coast (2016-).
  [NEI09]    Neilson et al. 2009. Journal of Biogeography 36(3):452-464.
  [FEL11]    Félix et al. 2011. J. Cetacean Res. Manage. (IWC).
  [GUZ13]    Guzman et al. 2013. Marine Mammal Science 29(4):629-642.
  [WEI17]    Weinstein et al. 2017. Biological Conservation 210:184-191.
  [BOR17]    Bortolotto et al. 2017. Marine Ecology Progress Series 585:213-227.
