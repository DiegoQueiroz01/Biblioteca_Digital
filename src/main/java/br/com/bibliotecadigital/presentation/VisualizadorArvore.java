package br.com.bibliotecadigital.presentation;

import java.nio.charset.Charset;

import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;

/** Desenha a árvore recursivamente (pré-ordem). */
public final class VisualizadorArvore {
    private final boolean unicode;

    public VisualizadorArvore() {
        String cs = System.getProperty("stdout.encoding", Charset.defaultCharset().name());
        unicode = Charset.forName(cs).newEncoder().canEncode("├└│─");
    }

    public void exibir(ElementoBiblioteca raiz) {
        System.out.println();
        System.out.println(raiz.getNome());
        filhos(raiz, "");
        if (raiz.getFilhos().isEmpty()) {
            System.out.println("(biblioteca vazia)");
        }
    }

    private void filhos(ElementoBiblioteca elemento, String prefixo) {
        for (int i = 0; i < elemento.getFilhos().size(); i++) {
            ElementoBiblioteca filho = elemento.getFilhos().get(i);
            boolean ultimo = i == elemento.getFilhos().size() - 1;
            String ramo = ultimo ? (unicode ? "└── " : "\\-- ") : (unicode ? "├── " : "|-- ");
            String recuo = ultimo ? "    " : (unicode ? "│   " : "|   ");
            System.out.println(prefixo + ramo + rotulo(filho));
            filhos(filho, prefixo + recuo);
        }
    }

    public String rotulo(ElementoBiblioteca elemento) {
        if (elemento instanceof MaterialDigital material) {
            return "* " + material.getTitulo() + " - " + material.getAutor()
                    + " (" + material.getTipo() + ")";
        }
        return elemento.getNome();
    }
}
