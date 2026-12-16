package br.com.bibliotecadigital.app;

import br.com.bibliotecadigital.application.BibliotecaCadastroService;
import br.com.bibliotecadigital.application.BibliotecaEdicaoService;
import br.com.bibliotecadigital.application.ListagemContagemService;
import br.com.bibliotecadigital.application.busca.BuscaMateriaisService;
import br.com.bibliotecadigital.presentation.Menu;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        BibliotecaCadastroService cadastro = new BibliotecaCadastroService();
        BibliotecaEdicaoService edicao = new BibliotecaEdicaoService();
        BuscaMateriaisService busca = new BuscaMateriaisService(cadastro.getBiblioteca());
        ListagemContagemService listagem = new ListagemContagemService(cadastro.getBiblioteca());
        new Menu(cadastro, edicao, busca, listagem).iniciar();
    }
}
