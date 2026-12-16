package br.com.bibliotecadigital.application;

import java.util.Objects;

import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;

public final class BibliotecaEdicaoService {
    public void renomearColecao(Colecao colecao, String novoNome) {
        Objects.requireNonNull(colecao, "coleção não pode ser nula").renomear(novoNome);
    }

    public void renomearCategoria(Categoria categoria, String novoNome) {
        Objects.requireNonNull(categoria, "categoria não pode ser nula").renomear(novoNome);
    }

    public void alterarTituloMaterial(MaterialDigital material, String novoTitulo) {
        Objects.requireNonNull(material, "material não pode ser nulo").alterarTitulo(novoTitulo);
    }

    public void alterarAutorMaterial(MaterialDigital material, String novoAutor) {
        Objects.requireNonNull(material, "material não pode ser nulo").alterarAutor(novoAutor);
    }

    public void alterarTipoMaterial(MaterialDigital material, TipoMaterial novoTipo) {
        Objects.requireNonNull(material, "material não pode ser nulo").alterarTipo(novoTipo);
    }

    public void alterarMaterial(
            MaterialDigital material, String novoTitulo, String novoAutor, TipoMaterial novoTipo) {
        Objects.requireNonNull(material, "material não pode ser nulo")
                .alterarDados(novoTitulo, novoAutor, novoTipo);
    }

    public void associarCategoria(Categoria categoria, Categoria novaCategoriaPai) {
        Objects.requireNonNull(categoria, "categoria não pode ser nula")
                .associarA(Objects.requireNonNull(
                        novaCategoriaPai, "nova categoria-pai não pode ser nula"));
    }

    public void associarMaterial(MaterialDigital material, Categoria categoriaPai) {
        Objects.requireNonNull(material, "material não pode ser nulo")
                .associarA(Objects.requireNonNull(
                        categoriaPai, "categoria-pai não pode ser nula"));
    }

    public int removerCategoria(Categoria categoria) {
        return remover(Objects.requireNonNull(categoria, "categoria não pode ser nula"));
    }

    public int removerColecao(Colecao colecao) {
        return remover(Objects.requireNonNull(colecao, "coleção não pode ser nula"));
    }

    public void removerMaterial(MaterialDigital material) {
        Objects.requireNonNull(material, "material não pode ser nulo").removerDaArvore();
    }

    private int remover(ElementoBiblioteca elemento) {
        int quantidade = contarDescendentes(elemento);
        elemento.removerDaArvore();
        return quantidade;
    }

    private int contarDescendentes(ElementoBiblioteca elemento) {
        int quantidade = 1;
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            quantidade += contarDescendentes(filho);
        }
        return quantidade;
    }
}
