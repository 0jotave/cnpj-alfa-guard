package com.exemplo;

/**
 * Validador de CNPJ. Aceita formato numérico (com ou sem máscara) e
 * também o novo CNPJ alfanumérico (a partir de 2026), cujo cálculo dos
 * dígitos verificadores usa o valor ASCII do caractere menos 48.
 */
public final class CnpjValidator {

    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjValidator() {
    }

    public static boolean isValid(String cnpj) {
        if (cnpj == null) {
            return false;
        }
        String limpo = cnpj.trim().replaceAll("[./-]", "").toUpperCase();

        if (!limpo.matches("[0-9A-Z]{12}[0-9]{2}")) {
            return false;
        }
        // Rejeita sequências repetidas (ex.: 00000000000000)
        if (limpo.chars().distinct().count() == 1) {
            return false;
        }

        int dv1 = calcularDigito(limpo.substring(0, 12), PESOS_DV1);
        int dv2 = calcularDigito(limpo.substring(0, 12) + dv1, PESOS_DV2);

        return limpo.charAt(12) - '0' == dv1 && limpo.charAt(13) - '0' == dv2;
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
