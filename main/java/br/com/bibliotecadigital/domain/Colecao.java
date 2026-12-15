package br.com.bibliotecadigital.domain;

public final class Colecao extends ElementoBiblioteca {
    Colecao(String nome) {
        super(nome);
    }

    public Categoria criarCategoria(String nome) {
        return adicionarFilho(new Categoria(nome));
    }

    @Override
    protected boolean aceitaFilho(ElementoBiblioteca filho) {
        return filho instanceof Categoria;
    }
}
