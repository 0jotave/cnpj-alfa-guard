package com.exemplo.cnpj;

/**
 * Validador de CNPJ, numérico (formato tradicional) e alfanumérico (formato
 * adotado a partir de julho/2026).
 *
 * <p>Aceita com ou sem máscara ({@code 11.222.333/0001-81}). Os 12 primeiros
 * caracteres podem ser dígitos ou letras maiúsculas; os 2 últimos (dígitos
 * verificadores) são sempre numéricos. O valor de cada caractere é o código
 * ASCII menos 48, o que mantém o cálculo idêntico ao dos CNPJs numéricos.
 */
public final class CnpjValidator {

    private static final int TAMANHO = 14;
    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjValidator() {
    }

    public static boolean isValido(String cnpj) {
        if (cnpj == null) {
            return false;
        }
        String limpo = cnpj.trim().replaceAll("[.\\-/]", "");
        if (limpo.length() != TAMANHO || !limpo.matches("[0-9A-Z]{12}[0-9]{2}")) {
            return false;
        }
        // Rejeita sequências com todos os caracteres iguais (ex.: 00000000000000).
        if (limpo.chars().distinct().count() == 1) {
            return false;
        }

        int dv1 = calcularDigito(limpo, PESOS_DV1);
        int dv2 = calcularDigito(limpo, PESOS_DV2);
        return dv1 == limpo.charAt(12) - '0' && dv2 == limpo.charAt(13) - '0';
    }

    /** Calcula o dígito verificador usando os primeiros {@code pesos.length} caracteres. */
    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
