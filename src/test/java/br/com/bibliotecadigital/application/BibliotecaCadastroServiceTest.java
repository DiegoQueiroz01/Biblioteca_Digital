package br.com.bibliotecadigital.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;
import org.junit.jupiter.api.Test;

class BibliotecaCadastroServiceTest {
    @Test
    void cadastraElementosEAssociaCadaUmAoSeuPai() {
        BibliotecaCadastroService service = new BibliotecaCadastroService();

        Colecao colecao = service.criarColecao("Tecnologia");
        Categoria categoria = service.criarCategoria(colecao, "Computação");
        Categoria subcategoria = service.criarSubcategoria(categoria, "Programação");
        MaterialDigital material = service.cadastrarMaterial(
                subcategoria, "Java para iniciantes", "Maria Souza", TipoMaterial.LIVRO);

        assertNotNull(service.getBiblioteca());
        assertEquals(service.getBiblioteca(), colecao.getPai());
        assertEquals(colecao, categoria.getPai());
        assertEquals(categoria, subcategoria.getPai());
        assertEquals(subcategoria, material.getPai());
    }

    @Test
    void permiteCadastrarMaterialEmCategoriaSemSubcategoria() {
        BibliotecaCadastroService service = new BibliotecaCadastroService();
        Categoria categoria = service.criarCategoria(
                service.criarColecao("Artes"), "Cinema");

        MaterialDigital material = service.cadastrarMaterial(
                categoria, "Documentário", "João Lima", TipoMaterial.VIDEO);

        assertEquals(categoria, material.getPai());
        assertEquals(1, categoria.getFilhos().size());
    }

    @Test
    void rejeitaPaisNulos() {
        BibliotecaCadastroService service = new BibliotecaCadastroService();

        assertThrows(NullPointerException.class, () -> service.criarCategoria(null, "Ciência"));
        assertThrows(NullPointerException.class,
                () -> service.criarSubcategoria(null, "Biologia"));
        assertThrows(NullPointerException.class,
                () -> service.cadastrarMaterial(null, "Artigo", "Autor", TipoMaterial.ARTIGO));
        assertThrows(NullPointerException.class,
                () -> new BibliotecaCadastroService(null));
    }
}
