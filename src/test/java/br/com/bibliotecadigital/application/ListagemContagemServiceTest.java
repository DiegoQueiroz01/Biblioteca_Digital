/*
 * ATENÇÃO: usa nomes ASSUMIDOS do domínio (Pessoa 1):
 *   new No(String nome, TipoNo tipo), no.adicionarFilho(No),
 *   new Material(String titulo, String autor, String tipoMaterial).
 * Ajustar quando o domínio real for entregue.
 */
package br.com.bibliotecadigital.application;

import br.com.bibliotecadigital.domain.Material;
import br.com.bibliotecadigital.domain.No;
import br.com.bibliotecadigital.domain.TipoNo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ListagemContagemServiceTest {

    private No biblioteca;
    private ListagemContagemService service;

    @BeforeEach
    void montarArvore() {
        biblioteca = new No("Biblioteca Digital", TipoNo.BIBLIOTECA);

        No computacao = new No("Computação", TipoNo.COLECAO);
        No estruturas = new No("Estruturas de Dados", TipoNo.CATEGORIA);
        No arvores = new No("Árvores", TipoNo.CATEGORIA);
        No grafos = new No("Grafos", TipoNo.CATEGORIA);
        No programacao = new No("Programação", TipoNo.CATEGORIA);
        No python = new No("Python", TipoNo.CATEGORIA);

        No matematica = new No("Matemática", TipoNo.COLECAO);
        No algebra = new No("Álgebra", TipoNo.CATEGORIA);
        No calculo = new No("Cálculo", TipoNo.CATEGORIA);

        No literatura = new No("Literatura", TipoNo.COLECAO);

        biblioteca.adicionarFilho(computacao);
        biblioteca.adicionarFilho(matematica);
        biblioteca.adicionarFilho(literatura);

        computacao.adicionarFilho(estruturas);
        computacao.adicionarFilho(programacao);
        estruturas.adicionarFilho(arvores);
        estruturas.adicionarFilho(grafos);
        programacao.adicionarFilho(python);

        matematica.adicionarFilho(algebra);
        matematica.adicionarFilho(calculo);

        grafos.adicionarFilho(new Material("Grafos na Prática", "Ana Souza", "Livro"));
        python.adicionarFilho(new Material("Python Fluente", "Luciano Ramalho", "Livro"));
        python.adicionarFilho(new Material("Curso de Python", "Canal Dev", "Vídeo"));
        calculo.adicionarFilho(new Material("Cálculo Vol. 1", "James Stewart", "Livro"));

        service = new ListagemContagemService(biblioteca);
    }

    @Test
    void construtorDeveRejeitarRaizNula() {
        assertThrows(IllegalArgumentException.class, () -> new ListagemContagemService(null));
    }

    @Test
    void listarTodosMateriaisDeveEncontrarMateriaisEmQualquerNivel() {
        List<String> titulos = service.listarTodosMateriais().stream()
                .map(Material::getTitulo)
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
                .map(No::getNome)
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
        No literatura = biblioteca.getFilhos().get(2);
        No ficcao = new No("Ficção", TipoNo.CATEGORIA);
        literatura.adicionarFilho(ficcao);
        ficcao.adicionarFilho(new Material("Dom Casmurro", "Machado de Assis", "Livro"));

        assertEquals(Optional.of(1), service.contarMateriaisDaColecao("Literatura"));
        assertEquals(5, service.listarTodosMateriais().size());
    }
}