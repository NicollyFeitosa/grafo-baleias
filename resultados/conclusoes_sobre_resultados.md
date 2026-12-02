# Conclusões sobre os resultados

Interpretação dos dados de `saida_execucao.txt` (resolução de 0,15°). Os termos técnicos estão explicados em [`glossario.md`](../glossario.md).

## 1. Conclusão sobre a construção do grafo oceânico

- A grade de 2400 x 1200 células (2.880.000) gerou **1.899.435 vértices** (células de mar) e **15.081.118 arestas**; as 980.565 células de terra ficaram fora.
- Cerca de 66% das células da grade são mar.
- O requisito mínimo (1 milhão de vértices e 500 mil arestas) foi atendido com folga: 1,9x em vértices e 30x em arestas.
- A construção leva menos de 3 s, o que mostra que a representação compacta (CSR) é adequada para um grafo desse porte.

## 2. Conclusão sobre a análise dos graus dos vértices

- O grau médio é **15,88**, muito perto do máximo possível (16). **97,36%** dos vértices têm grau 16: são células de mar aberto, cercadas de água em todas as direções.
- Apenas **2,64%** (50.084 vértices) têm grau menor que 16: são as células de costa, ilhas e estreitos, onde a terra bloqueia parte das ligações.
- A soma dos graus é exatamente 2|E| (lema do aperto de mãos), confirmando que a lista de adjacências foi montada sem erros.
- Existe 1 vértice de grau 0, um pedaço de mar sem nenhum vizinho de água (ver tópico 3).
- Conclusão: o grafo é **quase regular e esparso** (16 vizinhos em quase 2 milhões de vértices), o que justifica o uso de listas de adjacências em vez de matriz.

## 3. Conclusão sobre as componentes conexas (BFS)

- O grafo tem **4 componentes**. A principal contém **99,79%** dos vértices: é o oceano global, todo interligado.
- As outras três são águas que, na grade simplificada, não se comunicam com o oceano:
  - #2 (2.055 vértices, ~46°N 31°E): **Mar Negro**, separado porque o estreito de Bósforo é estreito demais para a resolução;
  - #3 (1.902 vértices, ~47°N 51°E): **Mar Cáspio**, que é de fato fechado;
  - #4 (1 vértice, ~29,6°N 32,6°E): célula isolada próxima ao Golfo de Suez.
- Todos os 22 sítios migratórios estão na componente principal, então **existe rota por mar entre quaisquer dois sítios**.
- O vértice mais distante da raiz está a 806 saltos, um indicativo do "tamanho" do oceano em número de arestas.

## 4. Conclusão sobre a existência de ciclos (DFS)

- A DFS encontrou **13.181.687 arestas de retorno**, exatamente o número ciclomático |E| − |V| + c. Os dois métodos concordam, o que valida a implementação.
- O grafo é **fortemente cíclico**: quase todo o mar aberto forma pequenos ciclos entre vizinhos. Na prática isso significa que há muitas rotas alternativas entre dois pontos, por isso a busca de rotas de menor risco (tópico 8) é possível.
- O ciclo de exemplo (2400 vértices) dá a volta completa na Terra perto do Polo Norte, graças à ligação entre as longitudes −180° e +180°.
- A profundidade da árvore DFS (974.808) mostra por que a DFS foi feita de forma iterativa: uma recursão com essa profundidade estouraria a pilha.

## 5. Conclusão sobre os sítios migratórios

- Foram usados **22 sítios**: 10 de reprodução (águas tropicais) e 12 de alimentação (águas frias, perto dos polos).
- Cada sítio foi associado à célula de mar mais próxima com deslocamento de **3 a 11,5 km**, pequeno diante de rotas de milhares de quilômetros. Ou seja, o arredondamento para a grade não distorce os resultados.

## 6. Conclusão sobre os caminhos mínimos (Dijkstra)

- Foram 22 execuções de Dijkstra, uma por sítio; cada uma alcança os 1.895.477 vértices da componente principal em ~0,8 s.
- Essa etapa consome **~17 s dos ~28 s** totais, sendo a parte mais cara do programa. Rodar uma vez por sítio (e não uma vez por par) foi o que manteve o tempo baixo.

## 7. Conclusão sobre a menor rota de cada corredor (Resposta 1)

- Nos 17 corredores, a rota por mar é só **0,2% a 6,7% maior** que a linha reta. As jubartes cruzam oceano aberto quase em linha reta; os desvios maiores aparecem quando é preciso contornar terra:
  - ABR – MAD (6,7%): contorna o sul da África;
  - OKI – KAM (4,7%) e FIL – KAM (3,9%): contornam o Japão e as ilhas Curilas;
  - CRI – CAL (4,3%): segue a costa da América Central e do México.
- As distâncias batem com a literatura:
  - PAN – CRI: 8.331 km no grafo contra ~8.300 km publicados (RAS07);
  - ABR – MAD: 9.963 km, coerente com o mínimo de 9.800 km publicado (STE11);
  - ABR – SSA: 4.599 km, que em 40 a 60 dias de viagem dá **77 a 115 km/dia**, um ritmo plausível para uma travessia oceânica.
- Nem sempre a baleia vai para a área de alimentação mais próxima. Havaí (HAV) e Revillagigedo (REV) têm a Califórnia como área mais próxima, mas suas populações migram para o Alasca. Madagascar tem as Ilhas Sandwich do Sul como área mais próxima, sem corredor documentado. Isso mostra que **a rota real depende de fatores como fidelidade ao local e oferta de alimento, não só da distância**.

## 8. Conclusão sobre os corredores que passam por zonas de risco (Resposta 2)

- **9 dos 17 corredores** atravessam pelo menos uma zona de risco pela rota mínima.
- Os mais expostos:
  - PRA – GMA: **28%** da rota (695 km) na costa leste dos EUA (colisão com navios e redes);
  - REV – GAK: 16,8% (905 km) na costa da Califórnia;
  - CRI – CAL: 12,7% (664 km) também na Califórnia.
- A rota de menor risco reduz bastante a exposição com pouco custo extra:
  - REV – GAK **zera** o risco andando apenas **62 km** a mais (+1,1%), afastando-se da costa;
  - PRA – GMA cai de 695 para 246 km em risco com 305 km extras;
  - CRI – CAL é o desvio mais caro: 521 km a mais para cair de 664 para 201 km em risco.
- Quando o próprio sítio está dentro de uma zona (Abrolhos/Z7, Golfo do Maine/Z2, Península Antártica/Z6), parte do risco é **inevitável**: a alternativa só diminui o trecho exposto, não o elimina.
- Os corredores do Atlântico Norte para Islândia, Noruega e Groenlândia e os do Pacífico Oeste e Sudoeste não cruzam nenhuma zona mapeada.

## 9. Conclusão sobre a rede de corredores (Floyd-Warshall, fecho transitivo e Bellman-Ford)

- Considerando só os corredores documentados, os sítios formam **6 grupos isolados**, que correspondem às grandes populações de jubartes do mundo (Atlântico Sul, Pacífico Sudeste, Atlântico Norte, Pacífico Norte Central, Pacífico Noroeste e Austrália/Antártica).
- O fecho transitivo mostra que **não há caminho documentado entre populações** diferentes (ex.: ABR → HAV = ∞): cada população tem seus próprios corredores.
- O diâmetro da rede é de 20.820 km (EQU → PAN → CRI → CAL). Pela rede de corredores a viagem é muito mais longa que os 6.110 km diretos pelo mar, porque não existe corredor documentado ligando EQU a CAL.
- Bellman-Ford, executado a partir dos 22 sítios, chegou às **mesmas distâncias** do Floyd-Warshall (diferença 0) e não encontrou ciclo negativo, como esperado para pesos que são distâncias.

## 10. Conclusão sobre os arquivos gerados

- `mapa_rotas.png` mostra visualmente as rotas mínimas (vermelho), as de menor risco (verde) e as zonas de risco (laranja).
- `rotas_corredores.csv` e `distancias_maritimas_km.csv` guardam os dados brutos para análises em outras ferramentas.
- O programa completo roda em **~28 s**, o que mostra que os algoritmos clássicos, bem implementados, resolvem problemas reais em grafos com milhões de vértices.

## Conclusão geral

O oceano pode ser modelado como um grafo de quase 2 milhões de vértices, e os algoritmos clássicos resolvem o problema em segundos. As menores rotas calculadas ficam próximas das distâncias medidas por cientistas, o que valida o modelo. Mais da metade dos corredores cruza áreas perigosas, mas em vários casos um pequeno desvio já reduz muito a exposição das baleias.
