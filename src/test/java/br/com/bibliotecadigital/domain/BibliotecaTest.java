package br.com.bibliotecadigital.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecadigital.domain.arvore.NoArvore;

class BibliotecaTest {
    private Biblioteca biblioteca;

    @BeforeEach
    void criarBiblioteca() {
        biblioteca = new Biblioteca();
    }

    private static List<String> nomesDosFilhos(NoArvore<ElementoBiblioteca> no) {
        return no.getFilhos().stream().map(f -> f.getValor().getNome()).collect(Collectors.toList());
    }

    @Test
    void raizEhABibliotecaComONomePadrao() {
        ElementoBiblioteca raiz = biblioteca.getRaiz().getValor();

        assertEquals(TipoNo.BIBLIOTECA, raiz.getTipo());
        assertEquals("Biblioteca Digital", raiz.getNome());
    }

    @Test
    void montaAEstruturaDoExemploDoEnunciado() {
        NoArvore<ElementoBiblioteca> computacao = biblioteca.criarColecao("Computação");
        NoArvore<ElementoBiblioteca> matematica = biblioteca.criarColecao("Matemática");
        NoArvore<ElementoBiblioteca> literatura = biblioteca.criarColecao("Literatura");

        NoArvore<ElementoBiblioteca> estruturas = biblioteca.criarCategoria(computacao, "Estruturas de Dados");
        biblioteca.criarCategoria(estruturas, "Árvores");
        biblioteca.criarCategoria(estruturas, "Grafos");
        NoArvore<ElementoBiblioteca> programacao = biblioteca.criarCategoria(computacao, "Programação");
        biblioteca.criarCategoria(programacao, "Java");
        biblioteca.criarCategoria(programacao, "Python");
        biblioteca.criarCategoria(matematica, "Álgebra");
        biblioteca.criarCategoria(matematica, "Cálculo");
        biblioteca.criarCategoria(literatura, "Ficção");

        assertEquals(List.of("Computação", "Matemática", "Literatura"), nomesDosFilhos(biblioteca.getRaiz()));
        assertEquals(List.of("Estruturas de Dados", "Programação"), nomesDosFilhos(computacao));
        assertEquals(List.of("Árvores", "Grafos"), nomesDosFilhos(estruturas));
        assertEquals(List.of("Java", "Python"), nomesDosFilhos(programacao));
        assertEquals(List.of("Álgebra", "Cálculo"), nomesDosFilhos(matematica));
        assertEquals(List.of("Ficção"), nomesDosFilhos(literatura));
    }

    @Test
    void materialFicaNaCategoriaComSeusDados() {
        NoArvore<ElementoBiblioteca> colecao = biblioteca.criarColecao("Computação");
        NoArvore<ElementoBiblioteca> categoria = biblioteca.criarCategoria(colecao, "Java");

        NoArvore<ElementoBiblioteca> no = biblioteca.criarMaterial(
                categoria, "Java Efetivo", "Joshua Bloch", TipoMaterial.LIVRO);

        MaterialDigital material = (MaterialDigital) no.getValor();
        assertEquals(TipoNo.MATERIAL, material.getTipo());
        assertEquals("Java Efetivo", material.getTitulo());
        assertEquals("Joshua Bloch", material.getAutor());
        assertEquals(TipoMaterial.LIVRO, material.getTipoMaterial());
        assertSame(categoria, no.getPai());
        assertTrue(no.ehFolha());
    }

    @Test
    void subcategoriaPodeAninharEmQualquerProfundidade() {
        NoArvore<ElementoBiblioteca> atual = biblioteca.criarCategoria(
                biblioteca.criarColecao("C"), "nivel 1");
        for (int i = 2; i <= 20; i++) {
            atual = biblioteca.criarCategoria(atual, "nivel " + i);
        }
        NoArvore<ElementoBiblioteca> material = biblioteca.criarMaterial(
                atual, "Fundo", "Autor", TipoMaterial.ARTIGO);

        int niveis = 0;
        for (NoArvore<ElementoBiblioteca> no = material; no.getPai() != null; no = no.getPai()) {
            niveis++;
        }
        assertEquals(22, niveis);
    }

    @Test
    void respeitaAsRegrasDeQuemPodeConterQuem() {
        NoArvore<ElementoBiblioteca> raiz = biblioteca.getRaiz();
        NoArvore<ElementoBiblioteca> colecao = biblioteca.criarColecao("Col");
        NoArvore<ElementoBiblioteca> categoria = biblioteca.criarCategoria(colecao, "Cat");
        NoArvore<ElementoBiblioteca> material = biblioteca.criarMaterial(
                categoria, "Mat", "Autor", TipoMaterial.VIDEO);

        assertThrows(IllegalArgumentException.class, () -> biblioteca.criarCategoria(raiz, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> biblioteca.criarMaterial(raiz, "x", "a", TipoMaterial.LIVRO));
        assertThrows(IllegalArgumentException.class,
                () -> biblioteca.criarMaterial(colecao, "x", "a", TipoMaterial.LIVRO));
        assertThrows(IllegalArgumentException.class, () -> biblioteca.criarCategoria(material, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> biblioteca.getArvore().adicionar(categoria,
                        new ElementoBiblioteca(TipoNo.COLECAO, "x")));
    }

    @Test
    void validaCamposObrigatorios() {
        NoArvore<ElementoBiblioteca> colecao = biblioteca.criarColecao("Col");
        NoArvore<ElementoBiblioteca> categoria = biblioteca.criarCategoria(colecao, "Cat");

        assertThrows(IllegalArgumentException.class, () -> biblioteca.criarColecao("   "));
        assertThrows(NullPointerException.class, () -> biblioteca.criarColecao(null));
        assertThrows(IllegalArgumentException.class,
                () -> biblioteca.criarMaterial(categoria, "", "Autor", TipoMaterial.LIVRO));
        assertThrows(IllegalArgumentException.class,
                () -> biblioteca.criarMaterial(categoria, "Titulo", " ", TipoMaterial.LIVRO));
        assertThrows(NullPointerException.class,
                () -> biblioteca.criarMaterial(categoria, "Titulo", "Autor", null));
        assertTrue(categoria.ehFolha());
    }
}