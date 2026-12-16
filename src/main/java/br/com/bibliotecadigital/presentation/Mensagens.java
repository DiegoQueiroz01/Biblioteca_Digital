package br.com.bibliotecadigital.presentation;

public final class Mensagens {
    private Mensagens() { }

    public static void sucesso(String texto) { System.out.println("\n[SUCESSO] " + texto); }
    public static void erro(String texto)    { System.out.println("\n[ERRO] " + texto); }

    public static void erro(String texto, String dica) {
        System.out.println("\n[ERRO] " + texto);
        System.out.println("       Dica: " + dica);
    }
    public static void info(String texto)    { System.out.println("\n[INFO] " + texto); }
}