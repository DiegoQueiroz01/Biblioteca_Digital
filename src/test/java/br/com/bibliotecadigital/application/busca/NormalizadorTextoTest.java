package br.com.bibliotecadigital.application.busca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NormalizadorTextoTest {
    @Test
    void removeAcentosConverteParaMinusculasEAparaEspacos() {
        assertEquals("algebra linear", NormalizadorTexto.normalizar("  Álgebra LINEAR "));
        assertEquals("jose de alencar", NormalizadorTexto.normalizar("José de Alencar"));
        assertEquals("computacao", NormalizadorTexto.normalizar("Computação"));
    }

    @Test
    void nuloViraTextoVazio() {
        assertEquals("", NormalizadorTexto.normalizar(null));
        assertEquals("", NormalizadorTexto.normalizar("   "));
    }
}
