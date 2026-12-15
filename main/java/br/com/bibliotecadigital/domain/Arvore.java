package br.com.bibliotecadigital.domain;


import java.util.Objects;

/**
 * Árvore geral (n-ária): uma raiz e, abaixo dela, nós com qualquer número de
 * filhos e qualquer profundidade. É feita de nós ligados entre si (pai e
 * filhos), sem lista plana.
 */
public final class Arvore<T> {
    private final NoArvore<T> raiz;
    private final RegraLigacao<T> regra;

    /** Árvore sem restrição sobre quem pode ficar abaixo de quem. */
    public Arvore(T valorRaiz) {
        this(valorRaiz, (pai, filho) -> { });
    }

    public Arvore(T valorRaiz, RegraLigacao<T> regra) {
        this.regra = Objects.requireNonNull(regra, "regra não pode ser nula");
        this.raiz = new NoArvore<>(valorRaiz);
    }

    public NoArvore<T> getRaiz() {
        return raiz;
    }

    /** Cria um nó com o valor informado e o liga como último filho de {@code pai}. */
    public NoArvore<T> adicionar(NoArvore<T> pai, T valor) {
        Objects.requireNonNull(pai, "pai não pode ser nulo");
        Objects.requireNonNull(valor, "valor não pode ser nulo");
        regra.validar(pai.getValor(), valor);

        NoArvore<T> novo = new NoArvore<>(valor);
        pai.ligar(novo);
        return novo;
    }
}