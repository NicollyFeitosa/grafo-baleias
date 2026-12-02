# Glossário para melhor entendimento do projeto

## Baleias e migração

- **Baleia-jubarte**: espécie de baleia que viaja milhares de quilômetros por ano entre águas quentes e frias.
- **Migração**: viagem anual que a baleia faz entre a área onde se reproduz e a área onde se alimenta.
- **Sítio migratório**: local que a baleia visita todo ano. No projeto, cada sítio tem uma sigla (ex.: ABR = Abrolhos).
- **Área (sítio) de reprodução**: águas quentes e tropicais onde as baleias acasalam e têm filhotes, no inverno.
- **Área (sítio) de alimentação**: águas frias, perto dos polos, onde as baleias comem krill e peixes, no verão.
- **Corredor migratório**: ligação entre uma área de reprodução e uma de alimentação que cientistas comprovaram (por marcação por satélite ou foto-identificação).
- **População**: grupo de baleias que usa sempre os mesmos sítios e quase não se mistura com outros grupos.
- **Krill**: pequeno crustáceo, principal alimento das jubartes nas águas frias.

## Geografia e mapa

- **Latitude / longitude**: coordenadas de um ponto na Terra. Latitude vai de −90° (polo sul) a +90° (polo norte); longitude, de −180° a +180°.
- **Grade / célula**: o mapa é dividido em quadradinhos de 0,15° (cerca de 16 km no equador). Cada quadradinho é uma célula.
- **Resolução**: tamanho de cada célula. Quanto menor, mais detalhado o mapa e maior o grafo.
- **Máscara terrestre**: contorno simplificado dos continentes que diz se cada célula é terra ou mar.
- **Distância em linha reta (haversine)**: menor distância entre dois pontos na superfície da Terra, ignorando os continentes.
- **Distância marítima**: menor distância entre dois pontos **andando só pelo mar**, contornando continentes e ilhas. É o que a baleia realmente percorre.
- **Desvio**: quanto a rota pelo mar é maior que a linha reta, em porcentagem.
- **Deslocamento do sítio**: distância entre a coordenada real do sítio e a célula de mar escolhida para representá-lo.

## Riscos

- **Zona de risco**: região onde as baleias estão comprovadamente ameaçadas por atividade humana.
- **Colisão com navios**: baleias atingidas por embarcações em rotas de navegação intensa.
- **Emaranhamento**: baleia presa em redes ou cabos de pesca.
- **Ruído sísmico**: barulho de pesquisas de petróleo e gás que atrapalha a comunicação e a orientação das baleias.
- **Rota de menor risco**: rota que evita as zonas de risco, mesmo que fique um pouco mais longa. No projeto, cada km dentro de uma zona "custa" 10 km.
- **Risco km**: quantos quilômetros da rota ficam dentro de zonas de risco.

## Grafos

- **Grafo**: conjunto de pontos (vértices) ligados por linhas (arestas).
- **Vértice**: cada ponto do grafo. Aqui, cada célula de mar.
- **Aresta**: ligação entre dois vértices vizinhos. Aqui, a passagem de uma célula de mar para outra.
- **Peso**: valor associado a uma aresta. Aqui, a distância em km entre as células.
- **Grau**: número de vizinhos de um vértice. No mar aberto é 16; perto da costa é menor.
- **Vizinhança de 16 direções**: cada célula se liga a 4 vizinhos laterais, 4 diagonais e 8 em "salto de cavalo" (como no xadrez), para as rotas ficarem mais retas.
- **Lema do aperto de mãos**: a soma dos graus de todos os vértices é sempre o dobro do número de arestas. Serve para conferir o grafo.
- **Componente conexa**: grupo de vértices em que dá para ir de qualquer um a qualquer outro. Mares fechados viram componentes separadas.
- **Vértice isolado**: vértice sem nenhum vizinho (grau 0).
- **Ciclo**: caminho que sai de um vértice e volta a ele sem repetir arestas.
- **Aresta de retorno**: aresta que, durante a DFS, aponta para um vértice já visitado, indicando um ciclo.
- **Número ciclomático**: quantidade de ciclos independentes do grafo (|E| − |V| + componentes).
- **Caminho mínimo**: caminho de menor peso total entre dois vértices; aqui, a menor rota pelo mar.
- **Diâmetro**: o maior entre todos os caminhos mínimos de uma rede.
- **Fecho transitivo**: tabela que diz se existe algum caminho entre cada par de vértices.
- **Ciclo negativo**: ciclo cuja soma dos pesos é negativa. Não existe com distâncias, mas o Bellman-Ford verifica.
- **Rede de corredores**: grafo pequeno com um vértice por sítio e uma aresta por corredor documentado.
- **Lista de adjacências / CSR**: forma compacta de guardar, para cada vértice, a lista de seus vizinhos.

## Algoritmos

- **BFS (busca em largura)**: explora o grafo em "ondas" a partir de um ponto. Usada para achar as componentes conexas.
- **DFS (busca em profundidade)**: explora seguindo um caminho até o fim antes de voltar. Usada para detectar ciclos.
- **Dijkstra**: encontra os caminhos mínimos de um ponto para todos os outros. Usado para calcular as rotas.
- **Floyd-Warshall**: calcula os caminhos mínimos entre todos os pares de vértices de uma vez. Usado na rede de corredores.
- **Bellman-Ford**: outro algoritmo de caminho mínimo, que também detecta ciclos negativos. Usado para conferir o Floyd-Warshall.
- **Fila de prioridade (heap)**: estrutura que entrega sempre o menor elemento primeiro; deixa o Dijkstra rápido.
