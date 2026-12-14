package br.com.bibliotecadigital.domain;

import java.util.Objects;

public final class MaterialDigital extends ElementoBiblioteca {
    private final String autor;
    private final TipoMaterial tipo;

    MaterialDigital(String titulo, String autor, TipoMaterial tipo) {
        super(titulo);
        this.autor = validarTexto(autor, "autor");
        this.tipo = Objects.requireNonNull(tipo, "tipo não pode ser nulo");
    }

    public String getTitulo() {
        return getNome();
    }

    public String getAutor() {
        return autor;
    }

    public TipoMaterial getTipo() {
        return tipo;
    }

    @Override
    protected boolean aceitaFilho(ElementoBiblioteca filho) {
        return false;
    }
}
