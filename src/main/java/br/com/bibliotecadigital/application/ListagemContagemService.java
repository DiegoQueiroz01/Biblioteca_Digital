package br.com.bibliotecadigital.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;

public final class ListagemContagemService {
    private final Biblioteca biblioteca;

    public ListagemContagemService(Biblioteca biblioteca) {
        if (biblioteca == null) {
            throw new IllegalArgumentException("A biblioteca não pode ser nula.");
        }
        this.biblioteca = biblioteca;
    }

    private void percorrer(ElementoBiblioteca elemento, Consumer<ElementoBiblioteca> acao) {
        acao.accept(elemento);
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            percorrer(filho, acao);
        }
    }

    public List<MaterialDigital> listarTodosMateriais() {
        List<MaterialDigital> materiais = new ArrayList<>();
        percorrer(biblioteca, elemento -> {
            if (elemento instanceof MaterialDigital material) {
                materiais.add(material);
            }
        });
        return materiais;
    }

    public int contarMateriais(ElementoBiblioteca elemento) {
        Objects.requireNonNull(elemento, "elemento não pode ser nulo");
        if (elemento instanceof MaterialDigital) {
            return 1;
        }
        int total = 0;
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            total += contarMateriais(filho);
        }
        return total;
    }

    public Map<String, Integer> contarMateriaisPorColecao() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        percorrer(biblioteca, elemento -> {
            if (elemento instanceof Colecao colecao) {
                resultado.put(colecao.getNome(), contarMateriais(colecao));
            }
        });
        return resultado;
    }

    public Optional<Integer> contarMateriaisDaColecao(String nomeColecao) {
        if (nomeColecao == null || nomeColecao.isBlank()) {
            return Optional.empty();
        }
        List<Colecao> encontradas = new ArrayList<>();
        percorrer(biblioteca, elemento -> {
            if (elemento instanceof Colecao colecao
                    && colecao.getNome().equalsIgnoreCase(nomeColecao.trim())) {
                encontradas.add(colecao);
            }
        });
        if (encontradas.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(contarMateriais(encontradas.get(0)));
    }

    public List<Categoria> listarCategoriasVazias() {
        List<Categoria> vazias = new ArrayList<>();
        percorrer(biblioteca, elemento -> {
            if (elemento instanceof Categoria categoria && categoria.getFilhos().isEmpty()) {
                vazias.add(categoria);
            }
        });
        return vazias;
    }

    public List<MaterialDigital> listarMateriaisFolha() {
        List<MaterialDigital> folhas = new ArrayList<>();
        percorrer(biblioteca, elemento -> {
            if (elemento instanceof MaterialDigital material && material.getFilhos().isEmpty()) {
                folhas.add(material);
            }
        });
        return folhas;
    }
}
