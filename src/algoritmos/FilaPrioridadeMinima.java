package algoritmos;

public final class FilaPrioridadeMinima {
    private final int[] heap;
    private final int[] posicao;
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

    private static int pai(int i) {
        return i / 2;
    }

    private static int esquerdo(int i) {
        return 2 * i;
    }

    private static int direito(int i) {
        return 2 * i + 1;
    }

    private void troca(int i, int j) {
        int a = heap[i];
        int b = heap[j];
        heap[i] = b;
        heap[j] = a;
        posicao[b] = i;
        posicao[a] = j;
    }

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

    public int extrairMinimo() {
        if (tamanho < 1) {
            throw new IllegalStateException("heap vazio");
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

    public void diminuirChave(int v) {
        int i = posicao[v];
        while (i > 1 && chave[heap[pai(i)]] > chave[heap[i]]) {
            troca(i, pai(i));
            i = pai(i);
        }
    }

    public void inserir(int v) {
        tamanho++;
        heap[tamanho] = v;
        posicao[v] = tamanho;
        diminuirChave(v);
    }
}
