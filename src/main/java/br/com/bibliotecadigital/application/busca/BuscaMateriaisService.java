package br.com.bibliotecadigital.application.busca;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import br.com.bibliotecadigital.domain.Biblioteca;
import br.com.bibliotecadigital.domain.ElementoBiblioteca;
import br.com.bibliotecadigital.domain.MaterialDigital;

/**
 * Casos de uso de busca: materiais por título, por autor e localização de um
 * material na árvore da biblioteca.
 *
 * <p>A busca percorre a árvore a cada chamada (DFS), portanto sempre reflete o
 * estado atual, inclusive após mudanças na estrutura.
 */
public final class BuscaMateriaisService {
    public static final String SEPARADOR_PADRAO = " → ";

    private final Biblioteca biblioteca;

    public BuscaMateriaisService(Biblioteca biblioteca) {
        this.biblioteca = Objects.requireNonNull(biblioteca, "biblioteca não pode ser nula");
    }

    /** Busca por trecho do título, ignorando maiúsculas e acentos. */
    public List<ResultadoBusca> buscarPorTitulo(String termo) {
        return buscar(termo, MaterialDigital::getTitulo);
    }

    /** Busca por trecho do autor, ignorando maiúsculas e acentos. */
    public List<ResultadoBusca> buscarPorAutor(String termo) {
        return buscar(termo, MaterialDigital::getAutor);
    }

    /** Caminho da raiz até o material, incluindo o próprio título. */
    public String obterCaminho(MaterialDigital material) {
        return obterCaminho(material, SEPARADOR_PADRAO);
    }

    public String obterCaminho(MaterialDigital material, String separador) {
        Objects.requireNonNull(material, "material não pode ser nulo");
        Objects.requireNonNull(separador, "separador não pode ser nulo");
        List<String> partes = new ArrayList<>();
        for (ElementoBiblioteca atual = material; atual != null; atual = atual.getPai()) {
            partes.add(atual.getNome());
        }
        Collections.reverse(partes);
        return String.join(separador, partes);
    }

    private List<ResultadoBusca> buscar(
            String termo, Function<MaterialDigital, String> campo) {
        String termoNormalizado = NormalizadorTexto.normalizar(termo);
        if (termoNormalizado.isEmpty()) {
            return List.of();
        }
        Predicate<MaterialDigital> criterio =
                material -> NormalizadorTexto.normalizar(campo.apply(material))
                        .contains(termoNormalizado);
        List<ResultadoBusca> resultados = new ArrayList<>();
        percorrer(biblioteca, criterio, resultados);
        return Collections.unmodifiableList(resultados);
    }

    private void percorrer(
            ElementoBiblioteca no,
            Predicate<MaterialDigital> criterio,
            List<ResultadoBusca> resultados) {
        if (no instanceof MaterialDigital material) {
            if (criterio.test(material)) {
                resultados.add(new ResultadoBusca(material, obterCaminho(material)));
            }
            return;
        }
        for (ElementoBiblioteca filho : no.getFilhos()) {
            percorrer(filho, criterio, resultados);
        }
    }
}
