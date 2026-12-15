package br.com.bibliotecadigital.domain;

/**
 * Regra que decide se um valor pode ficar abaixo de outro na árvore.
 * A árvore não conhece o domínio: quem a cria informa a regra.
 */
@FunctionalInterface
public interface RegraLigacao<T> {

    /** @throws IllegalArgumentException se {@code filho} não puder ficar abaixo de {@code pai}. */
    void validar(T pai, T filho);
}
