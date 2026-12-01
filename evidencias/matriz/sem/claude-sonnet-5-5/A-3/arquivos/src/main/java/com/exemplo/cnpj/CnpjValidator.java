package com.exemplo.cnpj;

/**
 * Validador de CNPJ, com suporte ao formato numérico tradicional e ao
 * formato alfanumérico (vigente a partir de julho/2026).
 *
 * <p>Estrutura: 12 caracteres base (letras A-Z e dígitos) + 2 dígitos
 * verificadores numéricos. Para o cálculo, cada caractere vale
 * {@code código ASCII - 48} (0-9 para dígitos, 17-42 para A-Z).
 */
public final class CnpjValidator {

    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjValidator() {
    }

    /** Retorna true se o CNPJ (com ou sem máscara) for válido. */
    public static boolean isValid(String cnpj) {
        if (cnpj == null) {
            return false;
        }
        String limpo = normalizar(cnpj);
        if (limpo.length() != 14 || !limpo.matches("[0-9A-Z]{12}[0-9]{2}")) {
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

    /** Remove máscara ('.', '/', '-') e espaços nas pontas, e converte para maiúsculas. */
    private static String normalizar(String cnpj) {
        return cnpj.trim().replaceAll("[./-]", "").toUpperCase();
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
