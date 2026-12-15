package br.com.bibliotecadigital.domain;

import java.util.Objects;

/** Material digital: título (o nome do elemento), autor e tipo. Sempre uma folha. */
public final class MaterialDigital extends ElementoBiblioteca {
    private final String autor;
    private final TipoMaterial tipoMaterial;

    MaterialDigital(String titulo, String autor, TipoMaterial tipoMaterial) {
        super(TipoNo.MATERIAL, titulo);
        this.autor = validarTexto(autor, "autor");
        this.tipoMaterial = Objects.requireNonNull(tipoMaterial, "tipo do material não pode ser nulo");
    }

    public String getTitulo() {
        return getNome();
    }

    public String getAutor() {
        return autor;
    }

    public TipoMaterial getTipoMaterial() {
        return tipoMaterial;
    }
}