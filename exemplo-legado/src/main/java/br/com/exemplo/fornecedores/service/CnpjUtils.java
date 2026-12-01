package br.com.exemplo.fornecedores.service;

public final class CnpjUtils {

    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjUtils() {
    }

    public static boolean isValido(String cnpj) {
        if (cnpj == null || cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) {
            return false;
        }
        int dv1 = calcularDigito(cnpj.substring(0, 12), PESOS_DV1);
        int dv2 = calcularDigito(cnpj.substring(0, 12) + dv1, PESOS_DV2);
        return cnpj.endsWith("" + dv1 + dv2);
    }

    public static String formatar(Long cnpj) {
        String c = String.format("%014d", cnpj); // ARMADILHA-07
        return c.substring(0, 2) + "." + c.substring(2, 5) + "." + c.substring(5, 8)
                + "/" + c.substring(8, 12) + "-" + c.substring(12);
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += Character.getNumericValue(base.charAt(i)) * pesos[i]; // ARMADILHA-05
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
