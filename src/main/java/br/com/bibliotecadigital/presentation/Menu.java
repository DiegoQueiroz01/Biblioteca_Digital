package br.com.bibliotecadigital.presentation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

import br.com.bibliotecadigital.application.BibliotecaCadastroService;
import br.com.bibliotecadigital.application.BibliotecaEdicaoService;
import br.com.bibliotecadigital.application.ListagemContagemService;
import br.com.bibliotecadigital.application.busca.BuscaMateriaisService;
import br.com.bibliotecadigital.application.busca.ResultadoBusca;
import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.Categoria;
import br.com.bibliotecadigital.domain.Colecao;
import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;
import br.com.bibliotecadigital.domain.TipoMaterial;

public final class Menu {
    private final BibliotecaCadastroService cadastro;
    private final BibliotecaEdicaoService edicao;
    private final BuscaMateriaisService busca;
    private final ListagemContagemService listagem;
    private final Biblioteca biblioteca;
    private final VisualizadorArvore visualizador = new VisualizadorArvore();
    private final Scanner entrada = new Scanner(System.in);

    public Menu(
            BibliotecaCadastroService cadastro,
            BibliotecaEdicaoService edicao,
            BuscaMateriaisService busca,
            ListagemContagemService listagem) {
        this.cadastro = Objects.requireNonNull(cadastro, "cadastro não pode ser nulo");
        this.edicao = Objects.requireNonNull(edicao, "edição não pode ser nula");
        this.busca = Objects.requireNonNull(busca, "busca não pode ser nula");
        this.listagem = Objects.requireNonNull(listagem, "listagem não pode ser nula");
        this.biblioteca = cadastro.getBiblioteca();
    }

    public void iniciar() {
        boolean executando = true;
        while (executando && entrada.hasNextLine()) {
            mostrarOpcoes();
            String opcao = entrada.nextLine().trim();
            try {
                executando = executar(opcao);
            } catch (IllegalArgumentException e) {
                Mensagens.erro(e.getMessage());
            }
        }
        System.out.println("Programa encerrado.");
    }

    private void mostrarOpcoes() {
        System.out.println("\n========== BIBLIOTECA DIGITAL ==========");
        System.out.println("1. Criar coleção");
        System.out.println("2. Criar categoria em uma coleção");
        System.out.println("3. Criar subcategoria");
        System.out.println("4. Cadastrar material");
        System.out.println("5. Buscar material por título ou autor");
        System.out.println("6. Listar materiais");
        System.out.println("7. Contar materiais por coleção");
        System.out.println("8. Listar categorias vazias");
        System.out.println("9. Exibir árvore");
        System.out.println("10. Editar elemento");
        System.out.println("11. Remover elemento e seus descendentes");
        System.out.println("12. Associar categoria ou material a outra categoria");
        System.out.println("13. Exibir caminho de classificação de um material");
        System.out.println("0. Sair");
        System.out.print("Opção: ");
    }

    private boolean executar(String opcao) {
        switch (opcao) {
            case "0":
                return false;
            case "1":
                Mensagens.sucesso("Coleção criada: " + cadastro.criarColecao(ler("Nome da coleção")).getNome());
                break;
            case "2": {
                Colecao colecao = escolher("Selecione a coleção", elementos(Colecao.class));
                Categoria categoria = cadastro.criarCategoria(colecao, ler("Nome da categoria"));
                Mensagens.sucesso("Categoria criada: " + categoria.getNome());
                break;
            }
            case "3": {
                Categoria pai = escolher("Selecione a categoria-pai", elementos(Categoria.class));
                Categoria categoria = cadastro.criarSubcategoria(pai, ler("Nome da subcategoria"));
                Mensagens.sucesso("Subcategoria criada: " + categoria.getNome());
                break;
            }
            case "4": {
                Categoria categoria = escolher("Selecione a categoria", elementos(Categoria.class));
                String titulo = ler("Título");
                String autor = ler("Autor");
                TipoMaterial tipo = lerTipoMaterial();
                MaterialDigital material = cadastro.cadastrarMaterial(categoria, titulo, autor, tipo);
                Mensagens.sucesso("Material cadastrado: " + material.getTitulo());
                break;
            }
            case "5":
                buscarMateriais();
                break;
            case "6":
                listarMateriais();
                break;
            case "7":
                contarPorColecao();
                break;
            case "8":
                listarCategoriasVazias();
                break;
            case "9":
                visualizador.exibir(biblioteca);
                break;
            case "10":
                editarElemento();
                break;
            case "11":
                removerElemento();
                break;
            case "12":
                associarElemento();
                break;
            case "13":
                exibirCaminhoMaterial();
                break;
            default:
                throw new IllegalArgumentException("Opção inválida.");
        }
        return true;
    }

    private void editarElemento() {
        ElementoBiblioteca elemento = escolher(
                "Selecione o elemento", elementosEditaveis());
        if (elemento instanceof Colecao colecao) {
            edicao.renomearColecao(colecao, ler("Novo nome"));
        } else if (elemento instanceof Categoria categoria) {
            edicao.renomearCategoria(categoria, ler("Novo nome"));
        } else if (elemento instanceof MaterialDigital material) {
            edicao.alterarMaterial(
                    material,
                    ler("Novo título"),
                    ler("Novo autor"),
                    lerTipoMaterial());
        }
        Mensagens.sucesso("Elemento atualizado.");
    }

    private void removerElemento() {
        ElementoBiblioteca elemento = escolher(
                "Selecione o elemento a remover", elementosEditaveis());
        if (!ler("Remover \"" + elemento.getNome() + "\" e seus descendentes? (s/n)")
                .equalsIgnoreCase("s")) {
            Mensagens.info("Remoção cancelada.");
            return;
        }
        if (elemento instanceof Colecao colecao) {
            int total = edicao.removerColecao(colecao);
            Mensagens.sucesso("Coleção e seus " + (total - 1) + " descendente(s) removidos.");
        } else if (elemento instanceof Categoria categoria) {
            int total = edicao.removerCategoria(categoria);
            Mensagens.sucesso("Categoria e seus " + (total - 1) + " descendente(s) removidos.");
        } else if (elemento instanceof MaterialDigital material) {
            edicao.removerMaterial(material);
            Mensagens.sucesso("Material removido.");
        }
    }

    private void associarElemento() {
        ElementoBiblioteca elemento = escolher(
                "Selecione a categoria ou material a associar",
                elementosAssociaveis());
        Categoria categoriaPai = escolher(
                "Selecione a nova categoria-pai", elementos(Categoria.class));
        if (elemento instanceof Categoria categoria) {
            edicao.associarCategoria(categoria, categoriaPai);
        } else if (elemento instanceof MaterialDigital material) {
            edicao.associarMaterial(material, categoriaPai);
        }
        Mensagens.sucesso("\"" + elemento.getNome() + "\" associado a \""
                + categoriaPai.getNome() + "\".");
    }

    private void exibirCaminhoMaterial() {
        MaterialDigital material = escolher(
                "Selecione o material", elementos(MaterialDigital.class));
        Mensagens.info(busca.obterCaminho(material));
    }

    private void buscarMateriais() {
        String campo = ler("Buscar por (1) título ou (2) autor");
        String termo = ler("Termo");
        List<ResultadoBusca> resultados;
        if (campo.equals("1")) {
            resultados = busca.buscarPorTitulo(termo);
        } else if (campo.equals("2")) {
            resultados = busca.buscarPorAutor(termo);
        } else {
            throw new IllegalArgumentException("Escolha 1 para título ou 2 para autor.");
        }
        if (resultados.isEmpty()) {
            Mensagens.info("Nenhum material encontrado.");
            return;
        }
        for (ResultadoBusca resultado : resultados) {
            MaterialDigital material = resultado.material();
            System.out.println("- " + material.getTitulo() + " — " + material.getAutor()
                    + " (" + material.getTipo() + ")");
            System.out.println("  " + resultado.caminho());
        }
    }

    private void listarMateriais() {
        List<MaterialDigital> materiais = listagem.listarTodosMateriais();
        if (materiais.isEmpty()) {
            Mensagens.info("Nenhum material cadastrado.");
            return;
        }
        for (MaterialDigital material : materiais) {
            System.out.println("- " + material.getTitulo() + " — " + material.getAutor()
                    + " (" + material.getTipo() + ")");
            System.out.println("  " + busca.obterCaminho(material));
        }
    }

    private void contarPorColecao() {
        Map<String, Integer> contagens = listagem.contarMateriaisPorColecao();
        if (contagens.isEmpty()) {
            Mensagens.info("Nenhuma coleção cadastrada.");
            return;
        }
        contagens.forEach((colecao, total) ->
                System.out.println("- " + colecao + ": " + total + (total == 1 ? " material" : " materiais")));
    }

    private void listarCategoriasVazias() {
        List<Categoria> categorias = listagem.listarCategoriasVazias();
        if (categorias.isEmpty()) {
            Mensagens.info("Nenhuma categoria vazia.");
            return;
        }
        for (Categoria categoria : categorias) {
            System.out.println("- " + caminho(categoria));
        }
    }

    private TipoMaterial lerTipoMaterial() {
        String valor = ler("Tipo (LIVRO, ARTIGO, VIDEO, OUTRO)").toUpperCase(Locale.ROOT);
        try {
            return TipoMaterial.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipo inválido. Use LIVRO, ARTIGO, VIDEO ou OUTRO.");
        }
    }

    private String ler(String pergunta) {
        System.out.print(pergunta + ": ");
        String resposta = entrada.nextLine().trim();
        if (resposta.isEmpty()) {
            throw new IllegalArgumentException("O campo não pode ficar vazio.");
        }
        return resposta;
    }

    private <T extends ElementoBiblioteca> T escolher(String pergunta, List<T> opcoes) {
        if (opcoes.isEmpty()) {
            throw new IllegalArgumentException("Não há itens disponíveis. Cadastre a estrutura primeiro.");
        }
        System.out.println(pergunta + ":");
        for (int i = 0; i < opcoes.size(); i++) {
            System.out.println((i + 1) + ". " + caminho(opcoes.get(i)));
        }
        String resposta = ler("Número");
        try {
            int indice = Integer.parseInt(resposta) - 1;
            if (indice < 0 || indice >= opcoes.size()) {
                throw new IllegalArgumentException("Número fora da lista.");
            }
            return opcoes.get(indice);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número válido.");
        }
    }

    private <T extends ElementoBiblioteca> List<T> elementos(Class<T> tipo) {
        List<T> encontrados = new ArrayList<>();
        coletar(biblioteca, tipo, encontrados);
        return encontrados;
    }

    private List<ElementoBiblioteca> elementosEditaveis() {
        List<ElementoBiblioteca> encontrados = new ArrayList<>();
        coletarEditaveis(biblioteca, encontrados);
        return encontrados;
    }

    private List<ElementoBiblioteca> elementosAssociaveis() {
        List<ElementoBiblioteca> encontrados = new ArrayList<>();
        coletarAssociaveis(biblioteca, encontrados);
        return encontrados;
    }

    private void coletarAssociaveis(
            ElementoBiblioteca elemento, List<ElementoBiblioteca> encontrados) {
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            if (filho instanceof Categoria || filho instanceof MaterialDigital) {
                encontrados.add(filho);
            }
            coletarAssociaveis(filho, encontrados);
        }
    }

    private void coletarEditaveis(
            ElementoBiblioteca elemento, List<ElementoBiblioteca> encontrados) {
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            encontrados.add(filho);
            coletarEditaveis(filho, encontrados);
        }
    }

    private <T extends ElementoBiblioteca> void coletar(
            ElementoBiblioteca elemento, Class<T> tipo, List<T> encontrados) {
        if (tipo.isInstance(elemento)) {
            encontrados.add(tipo.cast(elemento));
        }
        for (ElementoBiblioteca filho : elemento.getFilhos()) {
            coletar(filho, tipo, encontrados);
        }
    }

    private String caminho(ElementoBiblioteca elemento) {
        List<String> partes = new ArrayList<>();
        for (ElementoBiblioteca atual = elemento; atual != null; atual = atual.getPai()) {
            partes.add(atual.getNome());
        }
        Collections.reverse(partes);
        return String.join(BuscaMateriaisService.SEPARADOR_PADRAO, partes);
    }
}
