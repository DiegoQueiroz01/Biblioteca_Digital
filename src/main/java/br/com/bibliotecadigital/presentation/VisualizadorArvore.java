package br.com.bibliotecadigital.presentation;

import java.nio.charset.Charset;

/** Desenha a árvore recursivamente (pré-ordem). */
public class VisualizadorArvore {
    private final boolean unicode;

    public VisualizadorArvore() {
        String cs = System.getProperty("stdout.encoding", Charset.defaultCharset().name());
        unicode = Charset.forName(cs).newEncoder().canEncode("├└│─");
    }

    public void exibir(No raiz) {
        System.out.println();
        System.out.println(raiz.nome + " [0]");
        filhos(raiz, "");
        if (raiz.filhos.isEmpty()) System.out.println("(biblioteca vazia)");
    }

    private void filhos(No no, String prefixo) {
        for (int i = 0; i < no.filhos.size(); i++) {
            No f = no.filhos.get(i);
            boolean ultimo = i == no.filhos.size() - 1;
            String ramo = ultimo ? (unicode ? "└── " : "\\-- ") : (unicode ? "├── " : "|-- ");
            String recuo = ultimo ? "    " : (unicode ? "│   " : "|   ");
            System.out.println(prefixo + ramo + rotulo(f));
            filhos(f, prefixo + recuo);
        }
    }

    public String rotulo(No n) {
        if (n.material) return "* " + n.nome + " - " + n.autor + " (" + n.tipo + ") [" + n.id + "]";
        return n.nome + " [" + n.id + "]";
    }
}
