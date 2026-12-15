package br.com.bibliotecadigital.domain;

import java.util.Objects;

/**
 * Valor guardado em cada nó da árvore: a biblioteca, uma coleção ou uma
 * categoria. Os materiais usam a subclasse {@link MaterialDigital}.
 */
public class ElementoBiblioteca {
    private final TipoNo tipo;
    private final String nome;

    ElementoBiblioteca(TipoNo tipo, String nome) {
        this.tipo = Objects.requireNonNull(tipo, "tipo não pode ser nulo");
        this.nome = validarTexto(nome, "nome");
    }

    public TipoNo getTipo() {
        return tipo;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome;
    }

    static String validarTexto(String valor, String campo) {
        Objects.requireNonNull(valor, campo + " não pode ser nulo");
        String normalizado = valor.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return normalizado;
    }
}