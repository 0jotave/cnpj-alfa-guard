package com.exemplo;

import java.util.regex.Pattern;

/**
 * Valida CNPJ numérico e alfanumérico (formato emitido a partir de julho de 2026).
 *
 * <p>Aceita o valor sem máscara ({@code 11222333000181}) ou com a máscara completa
 * ({@code 11.222.333/0001-81}). Letras devem ser maiúsculas.
 */
public final class ValidadorCnpj {

    private static final Pattern SEM_MASCARA = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");
    private static final Pattern COM_MASCARA = Pattern.compile(
            "[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}");

    private static final int TAMANHO_BASE = 12;
    private static final int PESO_MAXIMO = 9;
    private static final String ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * @param cnpj CNPJ com ou sem máscara; pode ser {@code null}
     * @return {@code true} se o formato e os dígitos verificadores estiverem corretos
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null) {
            return false;
        }

        String valor = cnpj;
        if (COM_MASCARA.matcher(cnpj).matches()) {
            valor = cnpj.replaceAll("[./-]", "");
        } else if (!SEM_MASCARA.matcher(cnpj).matches()) {
            return false;
        }

        // É a única sequência repetida cujos dígitos verificadores conferem.
        if (valor.equals(ZERADO)) {
            return false;
        }

        String base = valor.substring(0, TAMANHO_BASE);
        int primeiro = calcularDigito(base);
        int segundo = calcularDigito(base + primeiro);
        return valor.equals(base + primeiro + segundo);
    }

    /** Módulo 11, com pesos de 2 a 9 aplicados ciclicamente da direita para a esquerda. */
    private static int calcularDigito(String valor) {
        int soma = 0;
        int peso = 2;
        for (int i = valor.length() - 1; i >= 0; i--) {
            // Código ASCII menos 48: '0'..'9' -> 0..9 e 'A'..'Z' -> 17..42.
            soma += (valor.charAt(i) - '0') * peso;
            peso = peso == PESO_MAXIMO ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
