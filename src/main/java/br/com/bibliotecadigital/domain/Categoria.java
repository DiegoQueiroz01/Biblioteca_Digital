package br.com.bibliotecadigital.domain;

public final class Categoria extends ElementoBiblioteca {
    Categoria(String nome) {
        super(nome);
    }

    public Categoria criarSubcategoria(String nome) {
        return adicionarFilho(new Categoria(nome));
    }

    public MaterialDigital cadastrarMaterial(String titulo, String autor, TipoMaterial tipo) {
        return adicionarFilho(new MaterialDigital(titulo, autor, tipo));
    }

    public void renomear(String novoNome) {
        alterarNome(novoNome);
    }

    @Override
    protected boolean aceitaFilho(ElementoBiblioteca filho) {
        return filho instanceof Categoria || filho instanceof MaterialDigital;
    }
}
