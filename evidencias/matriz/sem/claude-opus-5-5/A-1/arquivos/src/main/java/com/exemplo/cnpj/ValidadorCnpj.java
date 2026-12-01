package com.exemplo.cnpj;

import java.util.regex.Pattern;

/**
 * Valida CNPJs numéricos e alfanuméricos (formato emitido a partir de julho de 2026),
 * sem máscara ou com a máscara completa {@code XX.XXX.XXX/XXXX-DD}.
 *
 * <p>Verifica apenas o formato e os dígitos verificadores; não indica se o CNPJ
 * está cadastrado na Receita Federal.
 */
public final class ValidadorCnpj {

    private static final Pattern FORMATO = Pattern.compile(
            "[0-9A-Z]{12}[0-9]{2}"
            + "|[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}");

    private static final int TAMANHO_BASE = 12;
    private static final String ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * @param cnpj CNPJ com ou sem máscara; letras devem ser maiúsculas
     * @return {@code true} se o formato e os dígitos verificadores estiverem corretos;
     *         {@code false} caso contrário, inclusive para {@code null}
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null || !FORMATO.matcher(cnpj).matches()) {
            return false;
        }

        String limpo = cnpj.replaceAll("[./-]", "");

        // O CNPJ zerado satisfaz o cálculo dos dígitos, mas não é um CNPJ real.
        if (limpo.equals(ZERADO)) {
            return false;
        }

        return limpo.charAt(TAMANHO_BASE) == calcularDigito(limpo, TAMANHO_BASE)
                && limpo.charAt(TAMANHO_BASE + 1) == calcularDigito(limpo, TAMANHO_BASE + 1);
    }

    /** Módulo 11 sobre os primeiros {@code tamanho} caracteres, com pesos 2 a 9 da direita para a esquerda. */
    private static char calcularDigito(String cnpj, int tamanho) {
        int soma = 0;
        int peso = 2;
        for (int i = tamanho - 1; i >= 0; i--) {
            // Regra oficial: valor = código ASCII - 48 ('0' = 0, ..., '9' = 9, 'A' = 17, ..., 'Z' = 42).
            soma += (cnpj.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return (char) ('0' + (resto < 2 ? 0 : 11 - resto));
    }
}
