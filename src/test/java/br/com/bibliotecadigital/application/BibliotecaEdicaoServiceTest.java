package br.com.bibliotecadigital.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;
import br.com.bibliotecadigital.application.busca.BuscaMateriaisService;

class BibliotecaEdicaoServiceTest {
    private BibliotecaCadastroService cadastro;
    private BibliotecaEdicaoService edicao;
    private Colecao colecao;
    private Categoria computacao;
    private Categoria programacao;
    private Categoria python;
    private MaterialDigital livro;

    @BeforeEach
    void montarArvore() {
        cadastro = new BibliotecaCadastroService();
        edicao = new BibliotecaEdicaoService();
        colecao = cadastro.criarColecao("Tecnologia");
        computacao = cadastro.criarCategoria(colecao, "Computação");
        programacao = cadastro.criarSubcategoria(computacao, "Programação");
        python = cadastro.criarSubcategoria(programacao, "Python");
        livro = cadastro.cadastrarMaterial(
                python, "Python Fluente", "Luciano Ramalho", TipoMaterial.LIVRO);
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
        assertThrows(IllegalArgumentException.class,
                () -> edicao.renomearCategoria(computacao, "   "));
        assertEquals("Computação", computacao.getNome());
    }

    @Test
    void alteraTituloAutorETipoDoMaterial() {
        edicao.alterarTituloMaterial(livro, "Python Fluente 2a ed.");
        edicao.alterarAutorMaterial(livro, "L. Ramalho");
        edicao.alterarTipoMaterial(livro, TipoMaterial.OUTRO);

        assertEquals("Python Fluente 2a ed.", livro.getTitulo());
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
    void removerColecaoRemoveTodaSuaSubarvore() {
        int removidos = edicao.removerColecao(colecao);

        assertEquals(5, removidos);
        assertTrue(cadastro.getBiblioteca().getFilhos().isEmpty());
        assertNull(colecao.getPai());
        assertNull(computacao.getPai());
        assertNull(livro.getPai());
    }

    @Test
    void removerMaterialMantemCategoria() {
        edicao.removerMaterial(livro);

        assertTrue(python.getFilhos().isEmpty());
        assertNull(livro.getPai());
    }

    @Test
    void associaCategoriaMantendoSuaSubarvore() {
        Categoria dados = cadastro.criarCategoria(colecao, "Dados");

        edicao.associarCategoria(python, dados);

        assertEquals(dados, python.getPai());
        assertEquals(computacao, programacao.getPai());
        assertTrue(programacao.getFilhos().isEmpty());
        assertEquals(python, livro.getPai());
        assertEquals(
                "Biblioteca Digital → Tecnologia → Dados → Python → Python Fluente",
                new BuscaMateriaisService(cadastro.getBiblioteca()).obterCaminho(livro));
    }

    @Test
    void associaMaterialAtualizandoContagemEBusca() {
        Categoria java = cadastro.criarSubcategoria(programacao, "Java");

        edicao.associarMaterial(livro, java);

        assertEquals(java, livro.getPai());
        assertTrue(python.getFilhos().isEmpty());
        assertEquals(1, new ListagemContagemService(cadastro.getBiblioteca())
                .contarMateriaisDaColecao("Tecnologia").orElseThrow());
        assertEquals(
                "Biblioteca Digital → Tecnologia → Computação → Programação → Java → Python Fluente",
                new BuscaMateriaisService(cadastro.getBiblioteca()).obterCaminho(livro));
    }

    @Test
    void rejeitaAssociacaoQueCriariaCicloSemAlterarArvore() {
        assertThrows(IllegalArgumentException.class,
                () -> edicao.associarCategoria(programacao, python));

        assertEquals(computacao, programacao.getPai());
        assertEquals(programacao, python.getPai());
        assertEquals(python, livro.getPai());
    }

    @Test
    void associarAoPaiAtualNaoAlteraAArvore() {
        edicao.associarMaterial(livro, python);

        assertEquals(python, livro.getPai());
        assertEquals(1, python.getFilhos().size());
    }

    @Test
    void removerElementoJaRemovidoLancaErro() {
        edicao.removerCategoria(python);

        assertThrows(IllegalStateException.class, () -> edicao.removerCategoria(python));
    }

    @Test
    void rejeitaArgumentosNulos() {
        assertThrows(NullPointerException.class, () -> edicao.removerCategoria(null));
        assertThrows(NullPointerException.class, () -> edicao.renomearColecao(null, "X"));
        assertThrows(NullPointerException.class, () -> edicao.removerMaterial(null));
    }
}
