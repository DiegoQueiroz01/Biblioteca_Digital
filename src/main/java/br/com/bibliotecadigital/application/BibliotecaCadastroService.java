package br.com.bibliotecadigital.application;

import java.util.Objects;

import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;

public final class BibliotecaCadastroService {
    private final Biblioteca biblioteca;

    public BibliotecaCadastroService() {
        this(new Biblioteca());
    }

    public BibliotecaCadastroService(Biblioteca biblioteca) {
        this.biblioteca = Objects.requireNonNull(biblioteca, "biblioteca não pode ser nula");
    }

    public Biblioteca getBiblioteca() {
        return biblioteca;
    }

    public Colecao criarColecao(String nome) {
        return biblioteca.criarColecao(nome);
    }

    public Categoria criarCategoria(Colecao colecao, String nome) {
        return Objects.requireNonNull(colecao, "coleção não pode ser nula")
                .criarCategoria(nome);
    }

    public Categoria criarSubcategoria(Categoria categoriaPai, String nome) {
        return Objects.requireNonNull(categoriaPai, "categoria pai não pode ser nula")
                .criarSubcategoria(nome);
    }

    public MaterialDigital cadastrarMaterial(
            Categoria categoria, String titulo, String autor, TipoMaterial tipo) {
        return Objects.requireNonNull(categoria, "categoria não pode ser nula")
                .cadastrarMaterial(titulo, autor, tipo);
    }
}
