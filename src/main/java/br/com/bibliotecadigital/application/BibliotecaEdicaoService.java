package br.com.bibliotecadigital.application;

import java.util.Objects;

import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;

/**
 * Parte 3 do sistema: edição e remoção de elementos da biblioteca.
 */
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

    /**
     * Remove a categoria e todos os seus descendentes (subcategorias e materiais).
     *
     * @return quantidade total de elementos removidos, incluindo a própria categoria
     */
    public int removerCategoria(Categoria categoria) {
        Objects.requireNonNull(categoria, "categoria não pode ser nula");
        int removidos = contarComDescendentes(categoria);
        categoria.removerDaArvore();
        return removidos;
    }

    private int contarComDescendentes(ElementoBiblioteca elemento) {
        int total = 1;
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            total += contarComDescendentes(filho);
        }
        return total;
    }
}
