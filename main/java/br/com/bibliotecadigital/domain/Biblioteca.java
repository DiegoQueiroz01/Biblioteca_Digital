package br.com.bibliotecadigital.domain;

import java.util.Objects;

import br.com.bibliotecadigital.domain.arvore.Arvore;
import br.com.bibliotecadigital.domain.arvore.NoArvore;

/**
 * Biblioteca digital: uma {@link Arvore} n-ária de {@link ElementoBiblioteca}
 * com as regras do domínio. A raiz é a própria biblioteca.
 */
public final class Biblioteca {
    public static final String NOME_PADRAO = "Biblioteca Digital";

    private final Arvore<ElementoBiblioteca> arvore;

    public Biblioteca() {
        this(NOME_PADRAO);
    }

    public Biblioteca(String nome) {
        ElementoBiblioteca raiz = new ElementoBiblioteca(TipoNo.BIBLIOTECA, nome);
        this.arvore = new Arvore<>(raiz, Biblioteca::validarLigacao);
    }

    public Arvore<ElementoBiblioteca> getArvore() {
        return arvore;
    }

    public NoArvore<ElementoBiblioteca> getRaiz() {
        return arvore.getRaiz();
    }

    /** Cria uma coleção diretamente na biblioteca. */
    public NoArvore<ElementoBiblioteca> criarColecao(String nome) {
        return arvore.adicionar(getRaiz(), new ElementoBiblioteca(TipoNo.COLECAO, nome));
    }

    /**
     * Cria uma categoria. Se {@code pai} for uma coleção, é uma categoria; se
     * for outra categoria, é uma subcategoria (em qualquer profundidade).
     */
    public NoArvore<ElementoBiblioteca> criarCategoria(NoArvore<ElementoBiblioteca> pai, String nome) {
        return arvore.adicionar(pai, new ElementoBiblioteca(TipoNo.CATEGORIA, nome));
    }

    /** Cadastra um material digital dentro de uma categoria. */
    public NoArvore<ElementoBiblioteca> criarMaterial(
            NoArvore<ElementoBiblioteca> categoria, String titulo, String autor, TipoMaterial tipo) {
        return arvore.adicionar(categoria, new MaterialDigital(titulo, autor, tipo));
    }

    private static void validarLigacao(ElementoBiblioteca pai, ElementoBiblioteca filho) {
        Objects.requireNonNull(pai, "pai não pode ser nulo");
        Objects.requireNonNull(filho, "filho não pode ser nulo");
        if (!pai.getTipo().podeConter(filho.getTipo())) {
            throw new IllegalArgumentException(
                    pai.getTipo().getDescricao() + " não pode conter "
                            + filho.getTipo().getDescricao());
        }
    }
}