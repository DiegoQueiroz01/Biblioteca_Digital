package br.com.bibliotecadigital.domain;

public final class Biblioteca extends ElementoBiblioteca {
    public Biblioteca() {
        super("Biblioteca Digital");
    }

    public Colecao criarColecao(String nome) {
        return adicionarFilho(new Colecao(nome));
    }

    @Override
    protected boolean aceitaFilho(ElementoBiblioteca filho) {
        return filho instanceof Colecao;
    }
}
