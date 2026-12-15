package br.com.bibliotecadigital.domain.arvore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ArvoreTest {

    @Test
    void arvoreNovaTemApenasARaiz() {
        Arvore<String> arvore = new Arvore<>("raiz");

        assertTrue(arvore.getRaiz().ehRaiz());
        assertTrue(arvore.getRaiz().ehFolha());
        assertNull(arvore.getRaiz().getPai());
    }

    @Test
    void ligaPaiEFilhosNosDoisSentidos() {
        Arvore<String> arvore = new Arvore<>("raiz");
        NoArvore<String> a = arvore.adicionar(arvore.getRaiz(), "a");
        NoArvore<String> b = arvore.adicionar(a, "b");

        assertSame(arvore.getRaiz(), a.getPai());
        assertSame(a, b.getPai());
        assertEquals(List.of(a), arvore.getRaiz().getFilhos());
        assertEquals(List.of(b), a.getFilhos());
        assertFalse(a.ehFolha());
        assertTrue(b.ehFolha());
        assertFalse(b.ehRaiz());
    }

    @Test
    void noPodeTerQuantosFilhosQuiser() {
        Arvore<String> arvore = new Arvore<>("raiz");
        for (int i = 0; i < 50; i++) {
            arvore.adicionar(arvore.getRaiz(), "filho" + i);
        }

        assertEquals(50, arvore.getRaiz().getFilhos().size());
    }

    @Test
    void permiteProfundidadeSemLimite() {
        Arvore<Integer> arvore = new Arvore<>(0);
        NoArvore<Integer> atual = arvore.getRaiz();
        for (int i = 1; i <= 5000; i++) {
            atual = arvore.adicionar(atual, i);
        }

        int niveis = 0;
        for (NoArvore<Integer> no = atual; no.getPai() != null; no = no.getPai()) {
            niveis++;
        }
        assertEquals(5000, niveis);
    }

    @Test
    void listaDeFilhosNaoPodeSerAlteradaDeFora() {
        Arvore<String> arvore = new Arvore<>("raiz");
        arvore.adicionar(arvore.getRaiz(), "a");

        assertThrows(UnsupportedOperationException.class,
                () -> arvore.getRaiz().getFilhos().clear());
    }

    @Test
    void aplicaARegraDeLigacao() {
        Arvore<String> arvore = new Arvore<>("raiz", (pai, filho) -> {
            if (filho.startsWith("x")) {
                throw new IllegalArgumentException("proibido");
            }
        });

        assertThrows(IllegalArgumentException.class,
                () -> arvore.adicionar(arvore.getRaiz(), "x1"));
        assertTrue(arvore.getRaiz().ehFolha());
    }

    @Test
    void rejeitaValorNuloEPaiNulo() {
        Arvore<String> arvore = new Arvore<>("raiz");

        assertThrows(NullPointerException.class, () -> arvore.adicionar(arvore.getRaiz(), null));
        assertThrows(NullPointerException.class, () -> arvore.adicionar(null, "a"));
    }
}