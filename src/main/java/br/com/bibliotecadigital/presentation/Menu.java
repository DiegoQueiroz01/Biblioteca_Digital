package br.com.bibliotecadigital.presentation;

import java.nio.charset.Charset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Menu {
    private final BibliotecaService bib;
    private final VisualizadorArvore visual = new VisualizadorArvore();
    private final Scanner in = new Scanner(System.in, Charset.forName(System.getProperty("stdin.encoding",
            System.getProperty("native.encoding", Charset.defaultCharset().name())))
            .name());

    public Menu(BibliotecaService bib) { this.bib = bib; }

    public void iniciar() {
        try {
            while (true) {
                mostrarOpcoes();
                String opcao = in.nextLine().trim();
                if (opcao.equals("0")) break;
                try {
                    executar(opcao);
                } catch (IllegalArgumentException e) {
                    Mensagens.erro(e.getMessage(), dica(e.getMessage()));
                }
            }
        } catch (NoSuchElementException e) {
            // entrada encerrada (Ctrl+D / Ctrl+Z)
        }
        System.out.println("Programa encerrado.");
    }

    private void mostrarOpcoes() {
        System.out.println("\n========== BIBLIOTECA DIGITAL ==========");
        System.out.println(" 1. Criar coleção");
        System.out.println(" 2. Criar categoria/subcategoria");
        System.out.println(" 3. Criar material digital");
        System.out.println(" 4. Associar item a outra categoria-pai");
        System.out.println(" 5. Editar material ou categoria");
        System.out.println(" 6. Remover categoria ou material");
        System.out.println(" 7. Buscar por título ou autor");
        System.out.println(" 8. Exibir caminho de um material");
        System.out.println(" 9. Listar materiais (folhas)");
        System.out.println("10. Contar materiais de uma coleção");
        System.out.println("11. Listar categorias vazias");
        System.out.println("12. Exibir árvore da biblioteca");
        System.out.println("13. Carregar exemplo");
        System.out.println(" 0. Sair");
        System.out.print("Opção: ");
    }

    private void executar(String opcao) {
        switch (opcao) {
            case "1": {
                No c = bib.criarCategoria(bib.raiz(), ler("Nome da coleção"));
                Mensagens.sucesso("Coleção \"" + c.nome + "\" criada com sucesso (ID " + c.id + ").");
                break;
            }
            case "2": {
                No pai = escolher("ID da categoria-pai");
                if (pai == bib.raiz()) throw new IllegalArgumentException("A raiz só recebe coleções. Use a opção 1 para criá-las.");
                No c = bib.criarCategoria(pai, ler("Nome"));
                Mensagens.sucesso("Categoria \"" + c.nome + "\" criada dentro de \"" + pai.nome + "\" (ID " + c.id + ").");
                break;
            }
            case "3": {
                No pai = escolher("ID da categoria-pai");
                No m = bib.criarMaterial(pai, ler("Título"), ler("Autor"), ler("Tipo (livro, artigo, vídeo...)"));
                Mensagens.sucesso("Material \"" + m.nome + "\" cadastrado em \"" + pai.nome + "\" (ID " + m.id + ").");
                break;
            }
            case "4": {
                No no = escolher("ID do item a mover");
                bib.mover(no, bib.buscarPorId(lerId("ID da nova categoria-pai")));
                Mensagens.sucesso("\"" + no.nome + "\" agora está em: " + bib.caminho(no));
                break;
            }
            case "5": {
                No no = escolher("ID do item a editar");
                if (no.material) {
                    bib.editarMaterial(no, ler("Novo título"), ler("Novo autor"), ler("Novo tipo"));
                } else {
                    bib.renomearCategoria(no, ler("Novo nome"));
                }
                Mensagens.sucesso("\"" + no.nome + "\" atualizado com sucesso.");
                break;
            }
            case "6": {
                No no = escolher("ID do item a remover");
                if (no == bib.raiz()) throw new IllegalArgumentException("A raiz não pode ser removida.");
                if (ler("Remover \"" + no.nome + "\" e todos os descendentes? (s/n)").equalsIgnoreCase("s")) {
                    String nome = no.nome;
                    bib.remover(no);
                    Mensagens.sucesso("\"" + nome + "\" e todos os seus descendentes foram removidos.");
                } else {
                    Mensagens.info("Remoção cancelada. Nada foi alterado.");
                }
                break;
            }
            case "7":
                listar(bib.buscar(ler("Título ou autor")));
                break;
            case "8": {
                No no = escolher("ID do material");
                if (!no.material) throw new IllegalArgumentException("O ID informado não é de um material.");
                Mensagens.info("Caminho de \"" + no.nome + "\": " + bib.caminho(no));
                break;
            }
            case "9":
                listar(bib.materiaisFolha());
                break;
            case "10": {
                No c = escolher("ID da coleção");
                int total = bib.contarMateriais(c);
                Mensagens.info("A coleção \"" + c.nome + "\" tem " + total + (total == 1 ? " material." : " materiais."));
                break;
            }
            case "11":
                listar(bib.categoriasVazias());
                break;
            case "12":
                visual.exibir(bib.raiz());
                break;
            case "13":
                carregarExemplo();
                break;
            default:
                Mensagens.erro("Opção inválida: \"" + opcao + "\".", "digite um número de 0 a 13.");
        }
    }

    /** Mostra a árvore (para o usuário ver os IDs) e lê um item. */
    private No escolher(String pergunta) {
        visual.exibir(bib.raiz());
        return bib.buscarPorId(lerId(pergunta));
    }

    /** Sugestão de correção, escolhida pelo conteúdo do erro. */
    private String dica(String erro) {
        if (erro.startsWith("Não existe item")) return "use o número que aparece entre colchetes na árvore, como [3].";
        if (erro.contains("precisa ser um número")) return "digite apenas dígitos, sem letras ou espaços.";
        if (erro.contains("não pode ficar vazio")) return "digite um texto antes de apertar Enter.";
        if (erro.startsWith("Já existe")) return "escolha outro nome ou outro local.";
        return "use a opção 12 para ver a árvore e conferir os IDs.";
    }

    private String ler(String pergunta) {
        System.out.print(pergunta + ": ");
        String texto = in.nextLine().trim();
        if (texto.isEmpty()) throw new IllegalArgumentException("O campo \"" + pergunta + "\" não pode ficar vazio.");
        return texto;
    }

    private int lerId(String pergunta) {
        try {
            return Integer.parseInt(ler(pergunta));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + pergunta + "\" precisa ser um número inteiro.");
        }
    }

    private void listar(List<No> itens) {
        if (itens.isEmpty()) {
            Mensagens.info("Nenhum resultado encontrado.");
            return;
        }
        System.out.println();
        for (No n : itens) System.out.println("- " + visual.rotulo(n) + "\n    " + bib.caminho(n));
    }

    private void carregarExemplo() {
        if (!bib.raiz().filhos.isEmpty())
            throw new IllegalArgumentException("O exemplo só pode ser carregado com a biblioteca vazia.");
        No comp = bib.criarCategoria(bib.raiz(), "Computação");
        No ed = bib.criarCategoria(comp, "Estruturas de Dados");
        No arvores = bib.criarCategoria(ed, "Árvores");
        bib.criarCategoria(ed, "Grafos");
        No prog = bib.criarCategoria(comp, "Programação");
        No java = bib.criarCategoria(prog, "Java");
        bib.criarCategoria(prog, "Python");
        No mat = bib.criarCategoria(bib.raiz(), "Matemática");
        bib.criarCategoria(mat, "Álgebra");
        bib.criarCategoria(mat, "Cálculo");
        No lit = bib.criarCategoria(bib.raiz(), "Literatura");
        No ficcao = bib.criarCategoria(lit, "Ficção");
        bib.criarMaterial(arvores, "Introduction to Algorithms", "Cormen", "Livro");
        bib.criarMaterial(java, "Effective Java", "Joshua Bloch", "Livro");
        bib.criarMaterial(ficcao, "Dom Casmurro", "Machado de Assis", "Livro");
        Mensagens.sucesso("Exemplo carregado.");
    }
}