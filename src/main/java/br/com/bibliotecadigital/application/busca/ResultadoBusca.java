package br.com.bibliotecadigital.application.busca;

import java.util.Objects;

import br.com.bibliotecadigital.domain.MaterialDigital;

/** Material encontrado pela busca, junto do seu caminho de classificação. */
public record ResultadoBusca(MaterialDigital material, String caminho) {
    public ResultadoBusca {
        Objects.requireNonNull(material, "material não pode ser nulo");
        Objects.requireNonNull(caminho, "caminho não pode ser nulo");
    }
}
