package br.com.bibliotecadigital.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BibliotecaEdicaoServiceTest {
    private BibliotecaCadastroService cadastro;
    private BibliotecaEdicaoService edicao;
    private Colecao colecao;
    private Categoria computacao;
    private Categoria programacao;
    private Categoria python;
    private MaterialDigital livro;

    @BeforeEach
    void montarArvoreComQuatroNiveis() {
        cadastro = new BibliotecaCadastroService();
        edicao = new BibliotecaEdicaoService();
        colecao = cadastro.criarColecao("Tecnologia");
        computacao = cadastro.criarCategoria(colecao, "Computação");
        programacao = cadastro.criarSubcategoria(computacao, "Programação");
        python = cadastro.criarSubcategoria(programacao, "Python");
        livro = cadastro.cadastrarMaterial(python, "Python Fluente", "Luciano Ramalho", TipoMaterial.LIVRO);
    }

    @Test
    void renomeiaColecaoECategoria() {
        edicao.renomearColecao(colecao, "  Tecnologia da Informação ");
        edicao.renomearCategoria(computacao, "Ciência da Computação");

        assertEquals("Tecnologia da Informação", colecao.getNome());
        assertEquals("Ciência da Computação", computacao.getNome());
    }

    @Test
    void rejeitaNomeVazioSemAlterarOriginal() {
        assertThrows(IllegalArgumentException.class, () -> edicao.renomearCategoria(computacao, "   "));
        assertEquals("Computação", computacao.getNome());
    }

    @Test
    void alteraTituloAutorETipoDoMaterial() {
        edicao.alterarTituloMaterial(livro, "Python Fluente 2ª ed.");
        edicao.alterarAutorMaterial(livro, "L. Ramalho");
        edicao.alterarTipoMaterial(livro, TipoMaterial.OUTRO);

        assertEquals("Python Fluente 2ª ed.", livro.getTitulo());
        assertEquals("L. Ramalho", livro.getAutor());
        assertEquals(TipoMaterial.OUTRO, livro.getTipo());
    }

    @Test
    void alteracaoCompletaInvalidaNaoMudaNada() {
        assertThrows(IllegalArgumentException.class,
                () -> edicao.alterarMaterial(livro, "Novo título", "", TipoMaterial.VIDEO));

        assertEquals("Python Fluente", livro.getTitulo());
        assertEquals("Luciano Ramalho", livro.getAutor());
        assertEquals(TipoMaterial.LIVRO, livro.getTipo());
    }

    @Test
    void removerCategoriaRemoveTodosOsDescendentes() {
        cadastro.cadastrarMaterial(programacao, "Clean Code", "Robert Martin", TipoMaterial.LIVRO);

        int removidos = edicao.removerCategoria(programacao);

        // Programação + Python + Python Fluente + Clean Code
        assertEquals(4, removidos);
        assertTrue(computacao.getFilhos().isEmpty());
        assertNull(programacao.getPai());
        assertNull(python.getPai());
        assertNull(livro.getPai());
        assertTrue(programacao.getFilhos().isEmpty());
    }

    @Test
    void removerSubcategoriaPreservaIrmaos() {
        Categoria web = cadastro.criarSubcategoria(computacao, "Web");

        edicao.removerCategoria(programacao);

        assertEquals(1, computacao.getFilhos().size());
        assertEquals(web, computacao.getFilhos().get(0));
    }

    @Test
    void removerCategoriaJaRemovidaLancaErro() {
        edicao.removerCategoria(python);

        assertThrows(IllegalStateException.class, () -> edicao.removerCategoria(python));
    }

    @Test
    void rejeitaArgumentosNulos() {
        assertThrows(NullPointerException.class, () -> edicao.removerCategoria(null));
        assertThrows(NullPointerException.class, () -> edicao.renomearColecao(null, "X"));
    }
}
