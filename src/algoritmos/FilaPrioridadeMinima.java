package algoritmos;

/**
 * Fila de prioridade mínima implementada com heap binário mínimo, seguindo o
 * Capítulo 6 do Cormen (HEAP-MINIMUM, MIN-HEAPIFY, HEAP-EXTRACT-MIN,
 * HEAP-DECREASE-KEY e MIN-HEAP-INSERT).
 *
 * Os elementos são vértices 0..n-1 e a chave de cada vértice fica no vetor
 * {@code chave}, compartilhado com o algoritmo que usa a fila (no Dijkstra,
 * chave = v.d). O vetor {@code posicao} guarda o índice de cada vértice dentro
 * do heap, o que permite o DECREASE-KEY em O(lg n), como pede o livro
 * ("cada elemento do heap guarda um identificador para o objeto da aplicação").
 *
 * O heap usa índices de 1 a tamanho, como no livro:
 * PARENT(i) = i/2, LEFT(i) = 2i, RIGHT(i) = 2i + 1.
 */
public final class FilaPrioridadeMinima {

    private final int[] heap;      // heap[1..tamanho] = vértices
    private final int[] posicao;   // posicao[v] = índice de v no heap (0 se fora)
    private final double[] chave;
    private int tamanho;

    public FilaPrioridadeMinima(int capacidade, double[] chave) {
        this.heap = new int[capacidade + 1];
        this.posicao = new int[capacidade];
        this.chave = chave;
        this.tamanho = 0;
    }

    public boolean vazia() {
        return tamanho == 0;
    }

    public boolean contem(int v) {
        return posicao[v] != 0;
    }

    private static int pai(int i) {
        return i >> 1;
    }

    private static int esquerdo(int i) {
        return i << 1;
    }

    private static int direito(int i) {
        return (i << 1) + 1;
    }

    private void troca(int i, int j) {
        int a = heap[i];
        int b = heap[j];
        heap[i] = b;
        heap[j] = a;
        posicao[b] = i;
        posicao[a] = j;
    }

    /** MIN-HEAPIFY(A, i) — versão iterativa da recursão de cauda do livro. */
    private void minHeapify(int i) {
        while (true) {
            int l = esquerdo(i);
            int r = direito(i);
            int menor = i;
            if (l <= tamanho && chave[heap[l]] < chave[heap[menor]]) {
                menor = l;
            }
            if (r <= tamanho && chave[heap[r]] < chave[heap[menor]]) {
                menor = r;
            }
            if (menor == i) {
                return;
            }
            troca(i, menor);
            i = menor;
        }
    }

    /** HEAP-EXTRACT-MIN(A). */
    public int extrairMinimo() {
        if (tamanho < 1) {
            throw new IllegalStateException("heap underflow");
        }
        int min = heap[1];
        heap[1] = heap[tamanho];
        posicao[heap[1]] = 1;
        tamanho--;
        posicao[min] = 0;
        if (tamanho > 0) {
            minHeapify(1);
        }
        return min;
    }

    /**
     * HEAP-DECREASE-KEY(A, x, k): a nova chave já foi gravada em chave[v]
     * pelo chamador (RELAX); aqui o vértice sobe até a posição correta.
     */
    public void diminuirChave(int v) {
        int i = posicao[v];
        while (i > 1 && chave[heap[pai(i)]] > chave[heap[i]]) {
            troca(i, pai(i));
            i = pai(i);
        }
    }

    /** MIN-HEAP-INSERT(A, x, n): insere v com a chave chave[v]. */
    public void inserir(int v) {
        tamanho++;
        heap[tamanho] = v;
        posicao[v] = tamanho;
        diminuirChave(v);
    }
}
