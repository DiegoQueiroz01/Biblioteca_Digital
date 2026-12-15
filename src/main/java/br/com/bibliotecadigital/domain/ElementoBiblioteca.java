package br.com.bibliotecadigital.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class ElementoBiblioteca {
    private String nome;
    private ElementoBiblioteca pai;
    private final List<ElementoBiblioteca> filhos = new ArrayList<>();

    protected ElementoBiblioteca(String nome) {
        this.nome = validarTexto(nome, "nome");
    }

    public String getNome() {
        return nome;
    }

    public ElementoBiblioteca getPai() {
        return pai;
    }

    public List<ElementoBiblioteca> getFilhos() {
        return Collections.unmodifiableList(filhos);
    }

    protected final <T extends ElementoBiblioteca> T adicionarFilho(T filho) {
        Objects.requireNonNull(filho, "filho não pode ser nulo");
        ElementoBiblioteca elemento = filho;
        if (!aceitaFilho(filho)) {
            throw new IllegalArgumentException(
                    getClass().getSimpleName() + " não aceita " + filho.getClass().getSimpleName());
        }
        if (elemento.pai != null) {
            throw new IllegalArgumentException("O elemento já está associado a um pai");
        }
        if (elemento == this || elemento.contem(this)) {
            throw new IllegalArgumentException("A associação criaria um ciclo na árvore");
        }

        filhos.add(elemento);
        elemento.pai = this;
        return filho;
    }

    protected abstract boolean aceitaFilho(ElementoBiblioteca filho);

    protected final void alterarNome(String novoNome) {
        this.nome = validarTexto(novoNome, "nome");
    }

    /**
     * Remove este elemento da árvore. Como os descendentes só são alcançáveis
     * a partir dele, todos saem junto (remoção em cascata).
     */
    public final void removerDaArvore() {
        if (pai == null) {
            throw new IllegalStateException("O elemento não está associado a um pai");
        }
        pai.filhos.remove(this);
        pai = null;
        desvincularDescendentes();
    }

    private void desvincularDescendentes() {
        for (ElementoBiblioteca filho : filhos) {
            filho.pai = null;
            filho.desvincularDescendentes();
        }
        filhos.clear();
    }

    private boolean contem(ElementoBiblioteca elemento) {
        if (this == elemento) {
            return true;
        }
        return filhos.stream().anyMatch(filho -> filho.contem(elemento));
    }

    protected static String validarTexto(String valor, String campo) {
        Objects.requireNonNull(valor, campo + " não pode ser nulo");
        String normalizado = valor.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
        return normalizado;
    }
}
