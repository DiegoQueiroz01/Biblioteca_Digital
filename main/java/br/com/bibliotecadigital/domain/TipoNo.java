package br.com.bibliotecadigital.domain;


/** Tipos de elemento da biblioteca e as regras de quem pode conter quem. */
public enum TipoNo {
    BIBLIOTECA("Biblioteca"),
    COLECAO("Coleção"),
    CATEGORIA("Categoria"),
    MATERIAL("Material");

    private final String descricao;

    TipoNo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * A biblioteca contém coleções; a coleção contém categorias; a categoria
     * contém outras categorias (subcategorias) ou materiais; o material é
     * sempre uma folha.
     */
    public boolean podeConter(TipoNo filho) {
        switch (this) {
            case BIBLIOTECA:
                return filho == COLECAO;
            case COLECAO:
                return filho == CATEGORIA;
            case CATEGORIA:
                return filho == CATEGORIA || filho == MATERIAL;
            default:
                return false;
        }
    }
}