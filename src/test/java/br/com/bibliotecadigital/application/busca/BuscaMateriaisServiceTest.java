package br.com.bibliotecadigital.application.busca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import br.com.bibliotecadigital.application.BibliotecaCadastroService;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BuscaMateriaisServiceTest {
    private BibliotecaCadastroService cadastro;
    private BuscaMateriaisService busca;
    private MaterialDigital javaLivro;
    private MaterialDigital pythonLivro;
    private MaterialDigital algebra;
    private MaterialDigital materialLiteratura;

    @BeforeEach
    void montarArvore() {
        cadastro = new BibliotecaCadastroService();
        Colecao computacao = cadastro.criarColecao("Computação");
        Categoria programacao = cadastro.criarCategoria(computacao, "Programação");
        Categoria java = cadastro.criarSubcategoria(programacao, "Java");
        Categoria python = cadastro.criarSubcategoria(programacao, "Python");
        javaLivro = cadastro.cadastrarMaterial(
                java, "Java para Iniciantes", "Maria Souza", TipoMaterial.LIVRO);
        pythonLivro = cadastro.cadastrarMaterial(
                python, "Python Avançado", "José Maria", TipoMaterial.LIVRO);

        Colecao matematica = cadastro.criarColecao("Matemática");
        Categoria alg = cadastro.criarCategoria(matematica, "Álgebra");
        algebra = cadastro.cadastrarMaterial(
                alg, "Álgebra Linear", "Cormen, Leiserson", TipoMaterial.LIVRO);

        materialLiteratura = cadastro.cadastrarMaterial(
                cadastro.criarCategoria(cadastro.criarColecao("Literatura"), "Ficção"),
                "Python Avançado", "Outro Autor", TipoMaterial.ARTIGO);

        busca = new BuscaMateriaisService(cadastro.getBiblioteca());
    }

    @Test
    void buscaPorTituloIgnoraMaiusculasEAcentos() {
        assertEquals(List.of(algebra), materiais(busca.buscarPorTitulo("algebra")));
        assertEquals(List.of(algebra), materiais(busca.buscarPorTitulo("ÁLGEBRA")));
        assertEquals(List.of(javaLivro), materiais(busca.buscarPorTitulo("iniciantes")));
    }

    @Test
    void buscaPorTituloRetornaMateriaisDeRamosDistintosComSeusCaminhos() {
        List<ResultadoBusca> resultados = busca.buscarPorTitulo("python");

        assertEquals(2, resultados.size());
        assertEquals(
                "Biblioteca Digital → Computação → Programação → Python → Python Avançado",
                resultados.get(0).caminho());
        assertEquals(
                "Biblioteca Digital → Literatura → Ficção → Python Avançado",
                resultados.get(1).caminho());
    }

    @Test
    void buscaPorAutorAceitaSobrenomeEAcentoDiferente() {
        assertEquals(List.of(pythonLivro), materiais(busca.buscarPorAutor("jose")));
        assertEquals(List.of(algebra), materiais(busca.buscarPorAutor("leiserson")));
        assertEquals(2, busca.buscarPorAutor("maria").size());
    }

    @Test
    void naoRetornaCategoriasQueCasamComOTermo() {
        assertTrue(busca.buscarPorTitulo("programacao").isEmpty());
        assertTrue(busca.buscarPorTitulo("ficcao").isEmpty());
    }

    @Test
    void termoVazioNuloOuSemCorrespondenciaRetornaListaVazia() {
        assertTrue(busca.buscarPorTitulo(null).isEmpty());
        assertTrue(busca.buscarPorTitulo("   ").isEmpty());
        assertTrue(busca.buscarPorAutor("").isEmpty());
        assertTrue(busca.buscarPorTitulo("inexistente").isEmpty());
    }

    @Test
    void bibliotecaVaziaRetornaListaVazia() {
        BuscaMateriaisService vazia = new BuscaMateriaisService(
                new BibliotecaCadastroService().getBiblioteca());

        assertTrue(vazia.buscarPorTitulo("qualquer").isEmpty());
    }

    @Test
    void caminhoDeMaterialDiretamenteEmCategoria() {
        assertEquals(
                "Biblioteca Digital → Matemática → Álgebra → Álgebra Linear",
                busca.obterCaminho(algebra));
        assertEquals(
                "Biblioteca Digital/Matemática/Álgebra/Álgebra Linear",
                busca.obterCaminho(algebra, "/"));
    }

    @Test
    void resultadoNaoPodeSerModificado() {
        List<ResultadoBusca> resultados = busca.buscarPorTitulo("python");

        assertThrows(UnsupportedOperationException.class, resultados::clear);
    }

    @Test
    void rejeitaArgumentosNulos() {
        assertThrows(NullPointerException.class, () -> new BuscaMateriaisService(null));
        assertThrows(NullPointerException.class, () -> busca.obterCaminho(null));
    }

    @Test
    void buscaRefleteNovosCadastros() {
        assertTrue(busca.buscarPorTitulo("estruturas").isEmpty());

        Categoria nova = cadastro.criarCategoria(
                cadastro.criarColecao("Algoritmos"), "Estruturas de Dados");
        cadastro.cadastrarMaterial(nova, "Estruturas de Dados", "Wirth", TipoMaterial.LIVRO);

        assertEquals(1, busca.buscarPorTitulo("estruturas").size());
    }

    private static List<MaterialDigital> materiais(List<ResultadoBusca> resultados) {
        return resultados.stream().map(ResultadoBusca::material).toList();
    }
}
