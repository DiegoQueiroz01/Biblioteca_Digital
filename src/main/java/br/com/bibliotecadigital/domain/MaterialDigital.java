package br.com.bibliotecadigital.domain;

import java.util.Objects;

public final class MaterialDigital extends ElementoBiblioteca {
    private String autor;
    private TipoMaterial tipo;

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

    public void alterarTitulo(String novoTitulo) {
        alterarNome(novoTitulo);
    }

    public void alterarAutor(String novoAutor) {
        autor = validarTexto(novoAutor, "autor");
    }

    public void alterarTipo(TipoMaterial novoTipo) {
        tipo = Objects.requireNonNull(novoTipo, "tipo não pode ser nulo");
    }

    public void alterarDados(String novoTitulo, String novoAutor, TipoMaterial novoTipo) {
        String tituloValidado = validarTexto(novoTitulo, "nome");
        String autorValidado = validarTexto(novoAutor, "autor");
        TipoMaterial tipoValidado = Objects.requireNonNull(novoTipo, "tipo não pode ser nulo");

        alterarNome(tituloValidado);
        autor = autorValidado;
        tipo = tipoValidado;
    }

    @Override
    protected boolean aceitaFilho(ElementoBiblioteca filho) {
        return false;
    }
}
