package br.com.bibliotecadigital.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.TipoMaterial;

class ListagemContagemServiceTest {
    private BibliotecaCadastroService cadastro;
    private Biblioteca biblioteca;
    private ListagemContagemService service;
    private Colecao literatura;

    @BeforeEach
    void montarArvore() {
        cadastro = new BibliotecaCadastroService();
        biblioteca = cadastro.getBiblioteca();

        Colecao computacao = cadastro.criarColecao("Computação");
        Categoria estruturas = cadastro.criarCategoria(computacao, "Estruturas de Dados");
        cadastro.criarSubcategoria(estruturas, "Árvores");
        Categoria grafos = cadastro.criarSubcategoria(estruturas, "Grafos");
        Categoria programacao = cadastro.criarCategoria(computacao, "Programação");
        Categoria python = cadastro.criarSubcategoria(programacao, "Python");

        Colecao matematica = cadastro.criarColecao("Matemática");
        cadastro.criarCategoria(matematica, "Álgebra");
        Categoria calculo = cadastro.criarCategoria(matematica, "Cálculo");

        literatura = cadastro.criarColecao("Literatura");

        cadastro.cadastrarMaterial(grafos, "Grafos na Prática", "Ana Souza", TipoMaterial.LIVRO);
        cadastro.cadastrarMaterial(python, "Python Fluente", "Luciano Ramalho", TipoMaterial.LIVRO);
        cadastro.cadastrarMaterial(python, "Curso de Python", "Canal Dev", TipoMaterial.VIDEO);
        cadastro.cadastrarMaterial(calculo, "Cálculo Vol. 1", "James Stewart", TipoMaterial.LIVRO);

        service = new ListagemContagemService(biblioteca);
    }

    @Test
    void construtorDeveRejeitarBibliotecaNula() {
        assertThrows(IllegalArgumentException.class, () -> new ListagemContagemService(null));
    }

    @Test
    void listarTodosMateriaisDeveEncontrarMateriaisEmQualquerNivel() {
        List<String> titulos = service.listarTodosMateriais().stream()
                .map(material -> material.getTitulo())
                .collect(Collectors.toList());

        assertEquals(4, titulos.size());
        assertTrue(titulos.contains("Grafos na Prática"));
        assertTrue(titulos.contains("Python Fluente"));
        assertTrue(titulos.contains("Curso de Python"));
        assertTrue(titulos.contains("Cálculo Vol. 1"));
    }

    @Test
    void contarMateriaisPorColecaoDeveIgnorarCategorias() {
        Map<String, Integer> contagem = service.contarMateriaisPorColecao();

        assertEquals(3, contagem.size());
        assertEquals(3, contagem.get("Computação"));
        assertEquals(1, contagem.get("Matemática"));
        assertEquals(0, contagem.get("Literatura"));
    }

    @Test
    void contarMateriaisDaColecaoNaoDiferenciaMaiusculas() {
        assertEquals(Optional.of(3), service.contarMateriaisDaColecao("computação"));
        assertEquals(Optional.of(1), service.contarMateriaisDaColecao("  Matemática  "));
    }

    @Test
    void contarMateriaisDaColecaoRetornaVazioParaInexistente() {
        assertTrue(service.contarMateriaisDaColecao("Biologia").isEmpty());
        assertTrue(service.contarMateriaisDaColecao("").isEmpty());
        assertTrue(service.contarMateriaisDaColecao(null).isEmpty());
    }

    @Test
    void listarCategoriasVaziasRetornaApenasCategoriasSemFilhos() {
        List<String> nomes = service.listarCategoriasVazias().stream()
                .map(Categoria::getNome)
                .collect(Collectors.toList());

        assertEquals(2, nomes.size());
        assertTrue(nomes.contains("Árvores"));
        assertTrue(nomes.contains("Álgebra"));
        assertFalse(nomes.contains("Literatura"));
    }

    @Test
    void listarMateriaisFolhaRetornaMateriaisSemFilhos() {
        assertEquals(4, service.listarMateriaisFolha().size());
    }

    @Test
    void deveContarMateriaisAdicionadosEmTempoDeExecucao() {
        Categoria ficcao = cadastro.criarCategoria(literatura, "Ficção");
        cadastro.cadastrarMaterial(ficcao, "Dom Casmurro", "Machado de Assis", TipoMaterial.LIVRO);

        assertEquals(Optional.of(1), service.contarMateriaisDaColecao("Literatura"));
        assertEquals(5, service.listarTodosMateriais().size());
    }

    @Test
    void rejeitaElementoNuloAoContarMateriais() {
        assertThrows(NullPointerException.class, () -> service.contarMateriais((Biblioteca) null));
    }
}
