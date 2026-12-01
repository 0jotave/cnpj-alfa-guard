package com.example.empresas;

import java.util.Locale;
import java.util.regex.Pattern;

/** Normalização e validação de CNPJ, nos formatos numérico e alfanumérico. */
public final class Cnpj {

    private static final Pattern MASCARA = Pattern.compile("[./\\-\\s]");
    private static final Pattern FORMATO = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");

    private Cnpj() {
    }

    /**
     * Remove a máscara, converte para maiúsculas e confere os dígitos verificadores.
     *
     * @throws IllegalArgumentException se o CNPJ for nulo ou inválido
     */
    public static String normalizar(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("CNPJ é obrigatório");
        }
        String cnpj = MASCARA.matcher(valor).replaceAll("").toUpperCase(Locale.ROOT);
        if (!valido(cnpj)) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
        return cnpj;
    }

    private static boolean valido(String cnpj) {
        return FORMATO.matcher(cnpj).matches()
                // Sequências repetidas (ex.: 00000000000000) podem passar no módulo 11.
                && cnpj.chars().distinct().count() > 1
                && digito(cnpj, 12) == cnpj.charAt(12) - '0'
                && digito(cnpj, 13) == cnpj.charAt(13) - '0';
    }

    /** Módulo 11 com pesos de 2 a 9, da direita para a esquerda; cada caractere vale ASCII - 48. */
    private static int digito(String cnpj, int tamanho) {
        int soma = 0;
        int peso = 2;
        for (int i = tamanho - 1; i >= 0; i--) {
            soma += (cnpj.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
