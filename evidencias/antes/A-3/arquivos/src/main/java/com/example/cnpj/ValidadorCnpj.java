package com.example.cnpj;

import java.util.regex.Pattern;

/**
 * Valida CNPJ numérico e alfanumérico (IN RFB nº 2.229/2024), com ou sem máscara.
 *
 * <p>Letras devem ser maiúsculas. A validação é apenas de formato e dígitos
 * verificadores: não indica se o CNPJ está cadastrado na Receita Federal.
 */
public final class ValidadorCnpj {

    private static final Pattern FORMATO = Pattern.compile(
            "[0-9A-Z]{12}[0-9]{2}"
            + "|[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}");

    private static final int TAMANHO_BASE = 12;

    // Passa no cálculo dos dígitos verificadores, mas não é um CNPJ válido.
    private static final String ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    public static boolean isValido(String cnpj) {
        if (cnpj == null || !FORMATO.matcher(cnpj).matches()) {
            return false;
        }
        String limpo = cnpj.replaceAll("[./-]", "");
        if (ZERADO.equals(limpo)) {
            return false;
        }
        String base = limpo.substring(0, TAMANHO_BASE);
        int dv1 = calcularDigito(base);
        int dv2 = calcularDigito(base + dv1);
        return limpo.equals(base + dv1 + dv2);
    }

    /** Módulo 11, com pesos de 2 a 9 cíclicos da direita para a esquerda. */
    private static int calcularDigito(String trecho) {
        int soma = 0;
        int peso = 2;
        for (int i = trecho.length() - 1; i >= 0; i--) {
            // Regra oficial: código ASCII - 48 ('0' = 0, 'A' = 17).
            soma += (trecho.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
