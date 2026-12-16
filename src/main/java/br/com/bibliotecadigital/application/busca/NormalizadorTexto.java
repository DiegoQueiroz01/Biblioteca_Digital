package br.com.bibliotecadigital.application.busca;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Normaliza textos para comparação: remove espaços nas pontas, converte para
 * minúsculas e retira acentos. Valores nulos viram texto vazio.
 */
public final class NormalizadorTexto {
    private NormalizadorTexto() {
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String decomposto = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return decomposto
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
    }
}
