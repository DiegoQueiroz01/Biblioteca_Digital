package br.com.bibliotecadigital.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BibliotecaTest {
    @Test
    void associaCadaElementoAoPaiEPermiteSubcategoriasAninhadas() {
        Biblioteca biblioteca = new Biblioteca();
        Colecao colecao = biblioteca.criarColecao(" Computação ");
        Categoria categoria = colecao.criarCategoria("Programação");
        Categoria subcategoria = categoria.criarSubcategoria("Java");
        MaterialDigital material = subcategoria.cadastrarMaterial(
                "Introdução ao Java", "Ana Silva", TipoMaterial.LIVRO);

        assertEquals("Computação", colecao.getNome());
        assertEquals(biblioteca, colecao.getPai());
        assertEquals(colecao, categoria.getPai());
        assertEquals(categoria, subcategoria.getPai());
        assertEquals(subcategoria, material.getPai());
        assertEquals("Introdução ao Java", material.getTitulo());
        assertEquals("Ana Silva", material.getAutor());
        assertEquals(TipoMaterial.LIVRO, material.getTipo());
        assertEquals(1, subcategoria.getFilhos().size());
    }

    @Test
    void expõeFilhosSemPermitirAlteracaoExterna() {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.criarColecao("Literatura");

        assertThrows(UnsupportedOperationException.class,
                () -> biblioteca.getFilhos().clear());
    }

    @Test
    void rejeitaNomesEmBranco() {
        Biblioteca biblioteca = new Biblioteca();

        assertThrows(IllegalArgumentException.class, () -> biblioteca.criarColecao("  "));
    }

    @Test
    void validaDadosObrigatoriosDoMaterial() {
        Categoria categoria = new Biblioteca()
                .criarColecao("Ciência")
                .criarCategoria("Física");

        assertThrows(IllegalArgumentException.class,
                () -> categoria.cadastrarMaterial("   ", "Autor", TipoMaterial.ARTIGO));
        assertThrows(IllegalArgumentException.class,
                () -> categoria.cadastrarMaterial("Título", "  ", TipoMaterial.ARTIGO));
        assertThrows(NullPointerException.class,
                () -> categoria.cadastrarMaterial("Título", "Autor", null));
        assertTrue(categoria.getFilhos().isEmpty());
    }

    @Test
    void materialNaoPodeConterFilhos() {
        Categoria categoria = new Biblioteca()
                .criarColecao("Ciência")
                .criarCategoria("Física");
        MaterialDigital material = categoria.cadastrarMaterial(
                "Artigo", "Autor", TipoMaterial.ARTIGO);

        assertFalse(material.getFilhos().iterator().hasNext());
    }
}
