# 🐋 PROJETO AV3 - RESOLUÇÃO DE PROBLEMAS EM GRAFOS
### Rotas migratórias da baleia-jubarte

---

## 📌 O QUE O PROJETO FAZ

As baleias-jubarte viajam milhares de quilômetros todo ano entre as áreas onde se reproduzem (águas quentes) e as áreas onde se alimentam (águas frias). O programa responde a duas perguntas:

1. **Qual é a menor rota pelo mar entre essas áreas?**
2. **Quais dessas rotas passam por zonas perigosas para as baleias** (pesca, colisão com navios, exploração de petróleo)?

Para isso, o oceano do planeta inteiro é transformado em um grafo:
* O mapa é dividido em quadradinhos de `0,15` grau;
* Cada quadradinho de mar vira um vértice (os de terra ficam de fora);
* Cada vértice se liga aos vizinhos de mar, e o peso da aresta é a distância em km entre eles.

> **Resultado:** `1.899.435` vértices e `15.081.118` arestas. O grafo é gerado pelo próprio programa, não é preciso baixar nenhum arquivo.

Todos os algoritmos foram implementados do zero, sem bibliotecas de grafos:

| Algoritmo | Finalidade |
| :--- | :--- |
| **BFS** | Componentes conexas |
| **DFS** | Detecção de ciclos |
| **Dijkstra** | Menor rota entre as áreas (e rota de menor risco) |
| **Floyd-Warshall** | Distâncias entre todos os pares de áreas |
| **Bellman-Ford** | Conferência dos resultados do Floyd-Warshall |

---

## ⚙️ O QUE PRECISA TER INSTALADO

* **Java 17** ou mais recente (JDK, que inclui o `javac`).
* Cerca de **4 GB** de memória RAM livre.

---

## 🚀 COMO EXECUTAR

Abra o terminal na pasta do projeto (a mesma deste README).

### Linux / macOS (jeito mais fácil)
```bash
./executar.sh
```

### Ou manualmente, em qualquer sistema

1. **Compilar:**
   ```bash
   javac -encoding UTF-8 -d out $(find src -name "*.java")
   ```
   *No Windows (PowerShell):*
   ```powershell
   javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
   ```

2. **Executar:**
   ```bash
   java -Xmx4g -cp out Main
   ```

> ⏱️ A execução leva cerca de **30 segundos**.

Opcionalmente, dá para mudar o tamanho dos quadradinhos (em graus) e a pasta onde os arquivos são salvos:
```bash
java -Xmx4g -cp out Main 0.15 resultados
```

---

## 🖥️ O QUE APARECE NA TELA

A saída é dividida em **10 seções**:

1. Construção do grafo (número de vértices e arestas)
2. Graus dos vértices (mínimo, máximo, médio e distribuição)
3. Componentes conexas (BFS)
4. Existência de ciclos (DFS)
5. Áreas de reprodução e alimentação usadas
6. Caminhos mínimos (Dijkstra a partir de cada área)
7. **RESPOSTA 1:** menor rota de cada corredor migratório, comparada com as distâncias publicadas em artigos científicos
8. **RESPOSTA 2:** rotas que passam por zonas de risco e a rota alternativa de menor risco
9. Rede de corredores (Floyd-Warshall, fecho transitivo e Bellman-Ford)
10. Arquivos gerados

---

## 📂 ARQUIVOS GERADOS (`pasta resultados/`)

| Arquivo | Descrição |
| :--- | :--- |
| `mapa_rotas.png` | Mapa com as rotas (**vermelho** = menor rota, **verde** = rota de menor risco, **laranja** = zonas de risco) |
| `rotas_corredores.csv` | Coordenadas de cada rota |
| `distancias_maritimas_km.csv` | Distância pelo mar entre todas as áreas |
| `saida_execucao.txt` | Cópia do que aparece na tela (gerada pelo `executar.sh`) |

---

## 🗂️ ORGANIZAÇÃO DO CÓDIGO

```text
├── src/
│   ├── Main.java                            # arquivo principal (roda tudo)
│   ├── grafo/
│   │   ├── GrafoOceanico.java               # montagem do grafo
│   │   ├── MascaraTerrestre.java            # contorno dos continentes
│   │   └── Geo.java                         # distância entre coordenadas
│   ├── algoritmos/
│   │   ├── BuscaEmLargura.java              # BFS
│   │   ├── BuscaEmProfundidade.java         # DFS
│   │   ├── Dijkstra.java                    # Dijkstra
│   │   ├── FilaPrioridadeMinima.java        # heap usado pelo Dijkstra
│   │   ├── FloydWarshall.java               # Floyd-Warshall e fecho transitivo
│   │   └── BellmanFord.java                 # Bellman-Ford
│   ├── dados/
│   │   ├── SitiosMigratorios.java           # áreas de reprodução/alimentação e corredores
│   │   └── ZonasDeRisco.java                # zonas de risco
│   └── saida/
│       └── MapaRotas.java                   # desenho do mapa PNG
└── relatorio/
    └── relatorio.pdf                        # relatório do projeto
```
## Conclusão geral

O oceano pode ser modelado como um grafo de quase 2 milhões de vértices, e os algoritmos clássicos de grafos resolvem o problema em segundos.

As menores rotas calculadas ficam muito próximas das distâncias medidas por cientistas, o que valida o modelo. A comparação também mostra que a distância sozinha não explica para onde as baleias vão: fidelidade ao local e alimento também pesam.

Mais da metade dos corredores cruza zonas de risco, principalmente perto da costa da América do Norte. As baleias não vão mudar suas rotas, então reduzir esse risco depende de ações humanas, como afastar rotas de navios, reduzir a velocidade das embarcações e controlar a pesca. A análise das rotas no grafo mostra em quais trechos essas ações teriam mais efeito.

---

## 📚 FONTES DOS DADOS

### Rotas migratórias
* **[ZER06]** Zerbini et al. 2006. *Marine Ecology Progress Series* 313:295-304.
* **[ZER11]** Zerbini et al. 2011. *J. Cetacean Res. Manage.*, Special Issue 3 (IWC).
* **[STE04]** Stevick et al. 2004. *J. Cetacean Res. Manage.* 6(2) (IWC).
* **[STE03]** Stevick et al. 2003. *Journal of Zoology* 259:231-237.
* **[STE11]** Stevick et al. 2011. *Biology Letters* 7(2):299-302.
* **[RAS07]** Rasmussen et al. 2007. *Biology Letters* 3(3):302-305.
* **[CAL00]** Calambokidis et al. 2000. *Marine Ecology Progress Series* 192:295-304.
* **[CAL08]** Calambokidis et al. 2008. *SPLASH*, relatório final (Cascadia Research / NOAA).
* **[AND18]** Andrews-Goff et al. 2018. *Scientific Reports* 8:12333.
* **[NOAA16]** NOAA/NMFS 2016. *Federal Register* 81 FR 62259.

### Zonas de risco
* **[ROC17]** Rockwood, Calambokidis & Jahncke 2017. *PLoS ONE* 12(8):e0183052.
* **[NOAA-UME]** NOAA Fisheries. *Humpback Whale Unusual Mortality Event, Atlantic Coast (2016-)*.
* **[NEI09]** Neilson et al. 2009. *Journal of Biogeography* 36(3):452-464.
* **[FEL11]** Félix et al. 2011. *J. Cetacean Res. Manage.* (IWC).
* **[GUZ13]** Guzman et al. 2013. *Marine Mammal Science* 29(4):629-642.
* **[WEI17]** Weinstein et al. 2017. *Biological Conservation* 210:184-191.
* **[BOR17]** Bortolotto et al. 2017. *Marine Ecology Progress Series* 585:213-227.
