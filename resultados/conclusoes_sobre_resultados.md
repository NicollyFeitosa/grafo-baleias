# Conclusões sobre os resultados

Interpretação dos dados de `saida_execucao.txt` (resolução de 0,15°). Os termos técnicos estão explicados em [`glossario.md`](../glossario.md).

## 1. Conclusão sobre a construção do grafo oceânico

O mapa do mundo foi dividido em uma grade de quadradinhos, e cada quadradinho de mar virou um vértice do grafo. Dois vértices são ligados por uma aresta quando estão próximos e o caminho entre eles não passa por terra. O resultado é um grafo muito maior do que o mínimo pedido no projeto, e mesmo assim ele é construído em poucos segundos.

- A grade tem 2400 x 1200 = 2.880.000 células. Dessas, **1.899.435 são mar** (os vértices) e 980.565 são terra, que ficaram de fora.
- Foram criadas **15.081.118 arestas**.
- Cerca de 66% da grade é mar, próximo da proporção real do planeta.
- O requisito do projeto (1 milhão de vértices e 500 mil arestas) foi superado com folga: 1,9 vez em vértices e 30 vezes em arestas.
- A construção leva menos de 3 s. Isso mostra que guardar as listas de adjacências em vetores compactos (formato CSR) funciona bem para um grafo desse tamanho.

## 2. Conclusão sobre a análise dos graus dos vértices

O grau de um vértice é quantos vizinhos ele tem. No nosso grafo, cada célula de mar pode ter no máximo 16 vizinhos. Quase todas as células têm esse máximo, porque estão em mar aberto e cercadas de água. As que têm menos vizinhos ficam junto à costa, em volta de ilhas ou em estreitos, onde a terra bloqueia algumas ligações.

- Grau médio de **15,88**, muito perto do máximo de 16.
- **97,36%** dos vértices têm grau 16 (mar aberto).
- Apenas **2,64%** (50.084 vértices) têm grau menor que 16 (costa, ilhas e estreitos).
- A soma de todos os graus é exatamente 2|E|, como diz o lema do aperto de mãos. Isso confirma que as arestas foram montadas sem erro.
- Existe 1 vértice de grau 0: uma célula de mar sem nenhum vizinho de água (ver tópico 3).

Com isso, o grafo é **quase regular** (quase todos os vértices têm o mesmo grau) e **esparso** (16 vizinhos é muito pouco diante de quase 2 milhões de vértices). Por isso, listas de adjacências são a escolha certa: uma matriz de adjacências ocuparia uma quantidade enorme de memória quase toda com zeros.

## 3. Conclusão sobre as componentes conexas (BFS)

Uma componente conexa é um grupo de vértices em que dá para ir de qualquer um até qualquer outro. A BFS mostrou que praticamente todo o oceano forma uma única componente. As poucas exceções são mares fechados ou que, na grade simplificada, ficaram sem ligação com o oceano.

- O grafo tem **4 componentes**. A principal tem **99,79%** dos vértices: é o oceano global, todo interligado.
- As outras três são:
  - #2 (2.055 vértices, ~46°N 31°E): **Mar Negro**. Na realidade ele se liga ao Mediterrâneo pelo estreito de Bósforo, mas o estreito é estreito demais para aparecer na grade.
  - #3 (1.902 vértices, ~47°N 51°E): **Mar Cáspio**, que é de fato fechado.
  - #4 (1 vértice, ~29,6°N 32,6°E): uma célula isolada perto do Golfo de Suez.
- Os 22 sítios migratórios estão todos na componente principal. Ou seja, **existe uma rota por mar entre quaisquer dois sítios**.
- O vértice mais distante do ponto de partida da BFS está a 806 arestas. Esse número dá uma ideia do "tamanho" do oceano medido em saltos.

## 4. Conclusão sobre a existência de ciclos (DFS)

Um ciclo é um caminho que sai de um vértice e volta para ele sem repetir arestas. A DFS encontrou milhões deles, o que era esperado: em mar aberto, cada célula está ligada a vizinhas que também estão ligadas entre si, formando pequenos ciclos por toda parte. Na prática, isso quer dizer que existem muitos caminhos diferentes entre dois pontos do oceano.

- A DFS encontrou **13.181.687 arestas de retorno** (cada uma fecha um ciclo).
- Esse valor é exatamente o número ciclomático |E| − |V| + c. Dois cálculos independentes chegaram ao mesmo número, o que confirma que a DFS está correta.
- O ciclo de exemplo tem 2400 vértices e dá a volta completa na Terra perto do Polo Norte. Isso só é possível porque a grade liga a longitude −180° à +180°.
- A árvore da DFS chegou a 974.808 níveis de profundidade. Uma DFS recursiva com essa profundidade estouraria a pilha de memória, e por isso ela foi implementada com uma pilha explícita.

## 5. Conclusão sobre os sítios migratórios

Os sítios são as áreas onde as jubartes se reproduzem e se alimentam, tiradas de artigos científicos. Como o grafo só tem os centros das células, cada sítio foi associado à célula de mar mais próxima. A diferença entre a posição real e a posição na grade é pequena e não afeta as conclusões.

- **22 sítios**: 10 de reprodução (águas tropicais) e 12 de alimentação (águas frias, perto dos polos).
- O deslocamento até a célula mais próxima ficou entre **3 e 11,5 km**, muito pouco perto de rotas com milhares de quilômetros.

## 6. Conclusão sobre os caminhos mínimos (Dijkstra)

O Dijkstra calcula a menor distância de um vértice de origem até todos os outros. Em vez de rodar uma vez para cada par de sítios, ele roda uma vez para cada sítio, e uma única execução já dá a distância até todos os demais. Essa escolha é o que mantém o tempo total baixo.

- Foram 22 execuções, uma por sítio. Cada uma alcança os 1.895.477 vértices da componente principal em cerca de 0,8 s.
- Essa etapa leva **~17 s dos ~28 s** do programa e é a parte mais cara.

## 7. Conclusão sobre a menor rota de cada corredor (Resposta 1)

Para cada corredor migratório documentado, o programa compara a menor rota por mar com a linha reta entre os dois pontos. Na maioria dos casos as duas quase coincidem, porque as baleias cruzam oceano aberto. A diferença só cresce quando é preciso contornar um continente ou um arquipélago. As distâncias calculadas também ficaram muito próximas das publicadas por pesquisadores, o que indica que o modelo representa bem a realidade.

- Nos 17 corredores, a rota por mar é só **0,2% a 6,7% maior** que a linha reta. Os maiores desvios são:
  - ABR – MAD (6,7%): contorna o sul da África;
  - OKI – KAM (4,7%) e FIL – KAM (3,9%): contornam o Japão e as ilhas Curilas;
  - CRI – CAL (4,3%): acompanha a costa da América Central e do México.
- Comparação com a literatura:
  - PAN – CRI: 8.331 km no grafo contra ~8.300 km publicados (RAS07);
  - ABR – MAD: 9.963 km, coerente com o mínimo de 9.800 km publicado (STE11);
  - ABR – SSA: 4.599 km. Em 40 a 60 dias de viagem isso dá **77 a 115 km por dia**, um ritmo plausível para uma travessia oceânica.

Um resultado interessante é que as baleias nem sempre vão para a área de alimentação mais próxima. As populações do Havaí (HAV) e de Revillagigedo (REV) têm a Califórnia como área mais próxima, mas migram para o Alasca. Madagascar tem as Ilhas Sandwich do Sul como área mais próxima, mas não há corredor documentado entre elas. Isso mostra que **a rota real depende de outros fatores, como fidelidade ao local e oferta de alimento, e não só da distância**.

## 8. Conclusão sobre os corredores que passam por zonas de risco (Resposta 2)

Mais da metade dos corredores passa por pelo menos uma zona de risco documentada (colisão com navios, redes de pesca, exploração de petróleo). Os trechos mais expostos ficam perto da costa da América do Norte, onde o tráfego de navios e a pesca são intensos.

- **9 dos 17 corredores** atravessam pelo menos uma zona de risco.
- Os mais expostos são:
  - PRA – GMA: **28%** da rota (695 km) na costa leste dos EUA (colisão com navios e redes);
  - REV – GAK: 16,8% (905 km) na costa da Califórnia;
  - CRI – CAL: 12,7% (664 km), também na Califórnia.
- Os corredores do Atlântico Norte para Islândia, Noruega e Groenlândia, e os do Pacífico Oeste e Sudoeste, não cruzam nenhuma zona mapeada.

O programa também calcula uma "rota de menor risco": o Dijkstra roda de novo com o custo das arestas dentro das zonas multiplicado por 10. **Essa rota não é uma sugestão de caminho para as baleias.** Elas não mudam suas rotas de migração por causa disso. A rota de menor risco serve para medir **quanto do risco está concentrado em pontos específicos** e quanto é inevitável:

- No corredor REV – GAK, uma rota apenas 62 km mais longa (+1,1%) não passa por nenhuma zona. Ou seja, o risco desse corredor está todo numa faixa estreita perto da costa da Califórnia, onde a rota mínima encosta.
- Em PRA – GMA e CRI – CAL, mesmo a rota de menor risco continua exposta (246 km e 201 km), porque o próprio destino está dentro ou ao lado da zona.
- Quando o sítio está dentro de uma zona (Abrolhos/Z7, Golfo do Maine/Z2, Península Antártica/Z6), o risco é **inevitável para qualquer rota**.

Como as baleias não vão mudar de caminho, a proteção depende de ações humanas nessas áreas: rotas de navegação afastadas, redução de velocidade dos navios, controle das redes de pesca e da exploração de petróleo. O grafo ajuda a apontar **onde** essas medidas teriam mais efeito.

## 9. Conclusão sobre a rede de corredores (Floyd-Warshall, fecho transitivo e Bellman-Ford)

Aqui foi montado um grafo pequeno, em que cada sítio é um vértice e cada corredor documentado é uma aresta. Ele mostra como as populações de jubartes se organizam: cada população usa seus próprios corredores, e não há ligação documentada entre populações de oceanos diferentes.

- Os sítios formam **6 grupos isolados**, que correspondem às grandes populações de jubartes do mundo: Atlântico Sul, Pacífico Sudeste, Atlântico Norte, Pacífico Norte Central, Pacífico Noroeste e Austrália/Antártica.
- O fecho transitivo confirma que **não há caminho documentado entre populações diferentes** (por exemplo, ABR → HAV = ∞).
- O diâmetro da rede (o maior dos caminhos mínimos) é de 20.820 km, de EQU a CAL passando por PAN e CRI. Pelo mar direto seriam 6.110 km, mas não existe corredor documentado ligando EQU a CAL.
- O Bellman-Ford, rodado a partir dos 22 sítios, chegou às **mesmas distâncias** do Floyd-Warshall (diferença 0). Também não encontrou ciclo negativo, o que é esperado, já que os pesos são distâncias.

## 10. Conclusão sobre os arquivos gerados

Além da saída no terminal, o programa salva um mapa e duas tabelas, que permitem ver as rotas e reaproveitar os dados em outras ferramentas.

- `mapa_rotas.png`: rotas mínimas (vermelho), rotas de menor risco (verde) e zonas de risco (laranja).
- `rotas_corredores.csv` e `distancias_maritimas_km.csv`: dados brutos das rotas e das distâncias.
- O programa completo roda em **~28 s**. Isso mostra que algoritmos clássicos, bem implementados, resolvem problemas reais em grafos com milhões de vértices.

## Conclusão geral

O oceano pode ser modelado como um grafo de quase 2 milhões de vértices, e os algoritmos clássicos de grafos resolvem o problema em segundos.

As menores rotas calculadas ficam muito próximas das distâncias medidas por cientistas, o que valida o modelo. A comparação também mostra que a distância sozinha não explica para onde as baleias vão: fidelidade ao local e alimento também pesam.

Mais da metade dos corredores cruza zonas de risco, principalmente perto da costa da América do Norte. As baleias não vão mudar suas rotas, então reduzir esse risco depende de ações humanas, como afastar rotas de navios, reduzir a velocidade das embarcações e controlar a pesca. A análise das rotas no grafo mostra em quais trechos essas ações teriam mais efeito. Em ordem de quilômetros de rota expostos, são eles:

1. **Costa da Califórnia (Z1), colisão com navios [ROC17]**: 1.569 km de rota em risco, somando dois corredores. São 905 km em Revillagigedo – Golfo do Alasca e 664 km em Costa Rica – Califórnia. É o trecho mais crítico do estudo e o que mais pede controle do tráfego de navios.
2. **Costa leste dos EUA, da Virgínia ao Golfo do Maine (Z2), colisão com navios e redes [NOAA-UME]**: 695 km no corredor Banco da Prata – Golfo do Maine, o que equivale a 28% da rota. É a maior proporção de rota em risco entre todos os corredores.
3. **Banco dos Abrolhos e costa da BA/ES (Z7), ruído sísmico e exploração de petróleo e gás [BOR17]**: até 317 km nos três corredores que saem de Abrolhos (Geórgia do Sul, Sandwich do Sul e Madagascar). Pelo menos 174 km são inevitáveis, porque a própria área de reprodução fica dentro da zona.
4. **Costa do Equador (Z4), redes de emalhe artesanais [FEL11]**, e **oeste da Península Antártica (Z6), pesca de krill [WEI17]**: juntas, somam 359 km no corredor Península Antártica – Equador. A Z6 também aparece em 109 km do corredor Península Antártica – Costa Rica.
5. **Sudeste do Alasca (Z3), emaranhamento em artes de pesca [NEI09]**: 209 km no corredor Havaí – Sudeste do Alasca.

A zona do Golfo do Panamá (Z5) [GUZ13] não é cruzada por nenhuma das rotas mínimas calculadas. Oito corredores não passam por nenhuma zona mapeada.

_As siglas entre colchetes (ex.: [ROC17]) são as fontes de cada zona de risco, com a referência completa no `README.md` e no relatório._
