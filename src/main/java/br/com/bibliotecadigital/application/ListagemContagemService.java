/*
 * ============================================================================
 * ATENÇÃO: DEPENDÊNCIA PENDENTE DA PESSOA 1 (Construção da árvore)
 * ============================================================================
 * Este serviço (Pessoa 5 - Listagem e contagem) ainda NÃO compila, porque
 * depende das classes do pacote "domain" que a Pessoa 1 ainda não entregou:
 *
 *   - No        -> getNome(), getTipo(), getPai(), getFilhos() (List<No>)
 *   - TipoNo    -> enum com BIBLIOTECA, COLECAO, CATEGORIA, MATERIAL
 *   - Material  -> extends No, com getTitulo(), getAutor(), getTipoMaterial()
 *
 * Os nomes acima foram ASSUMIDOS. Quando a Pessoa 1 subir o domínio na
 * develop, ajustar imports e nomes de métodos conforme o código real.
 *
 * NÃO fazer merge desta branch na develop antes do domínio existir.
 * ============================================================================
 */
package br.com.bibliotecadigital.application;

import br.com.bibliotecadigital.domain.Material;
import br.com.bibliotecadigital.domain.No;
import br.com.bibliotecadigital.domain.TipoNo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Pessoa 5 - Listagem e contagem.
 * Todas as operações percorrem a árvore inteira (DFS em pré-ordem),
 * em qualquer profundidade, e não apenas os filhos diretos da raiz.
 */
public class ListagemContagemService {

    private final No raiz;

    public ListagemContagemService(No raiz) {
        if (raiz == null) {
            throw new IllegalArgumentException("A raiz da biblioteca não pode ser nula.");
        }
        this.raiz = raiz;
    }

    // ---------- Percurso genérico (recursivo) ----------

    private void percorrer(No no, Consumer<No> acao) {
        acao.accept(no);
        for (No filho : no.getFilhos()) {
            percorrer(filho, acao);
        }
    }

    // ---------- 1) Listar todos os materiais digitais ----------

    public List<Material> listarTodosMateriais() {
        List<Material> materiais = new ArrayList<>();
        percorrer(raiz, no -> {
            if (no.getTipo() == TipoNo.MATERIAL) {
                materiais.add((Material) no);
            }
        });
        return materiais;
    }

    // ---------- 2) Contar materiais por coleção ----------

    /** Conta apenas materiais (ignora categorias) dentro do nó informado. */
    public int contarMateriais(No no) {
        if (no.getTipo() == TipoNo.MATERIAL) {
            return 1;
        }
        int total = 0;
        for (No filho : no.getFilhos()) {
            total += contarMateriais(filho);
        }
        return total;
    }

    /** Retorna nome da coleção -> quantidade de materiais. */
    public Map<String, Integer> contarMateriaisPorColecao() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        percorrer(raiz, no -> {
            if (no.getTipo() == TipoNo.COLECAO) {
                resultado.put(no.getNome(), contarMateriais(no));
            }
        });
        return resultado;
    }

    /** Conta os materiais de uma coleção específica, buscando pelo nome. */
    public Optional<Integer> contarMateriaisDaColecao(String nomeColecao) {
        if (nomeColecao == null || nomeColecao.isBlank()) {
            return Optional.empty();
        }
        List<No> encontrada = new ArrayList<>();
        percorrer(raiz, no -> {
            if (no.getTipo() == TipoNo.COLECAO
                    && no.getNome().equalsIgnoreCase(nomeColecao.trim())) {
                encontrada.add(no);
            }
        });
        if (encontrada.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(contarMateriais(encontrada.get(0)));
    }

    // ---------- 3) Listar categorias vazias ----------

    /** Categorias sem subcategorias e sem materiais. */
    public List<No> listarCategoriasVazias() {
        List<No> vazias = new ArrayList<>();
        percorrer(raiz, no -> {
            if (no.getTipo() == TipoNo.CATEGORIA && no.getFilhos().isEmpty()) {
                vazias.add(no);
            }
        });
        return vazias;
    }

    // ---------- 4) Materiais que são folhas da árvore ----------

    /** Nós sem filhos cujo tipo é MATERIAL. */
    public List<Material> listarMateriaisFolha() {
        List<Material> folhas = new ArrayList<>();
        percorrer(raiz, no -> {
            if (no.getTipo() == TipoNo.MATERIAL && no.getFilhos().isEmpty()) {
                folhas.add((Material) no);
            }
        });
        return folhas;
    }
}