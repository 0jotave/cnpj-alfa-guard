package cnpj;

import java.util.Locale;

/**
 * Validador de CNPJ (Cadastro Nacional da Pessoa Jurídica).
 *
 * <p>Aceita tanto o formato numérico tradicional quanto o formato alfanumérico
 * adotado pela Receita Federal (a partir de julho de 2026). No formato alfanumérico,
 * os 12 primeiros caracteres podem ser letras maiúsculas (A-Z) ou dígitos (0-9),
 * e os 2 últimos são sempre dígitos verificadores.
 *
 * <p>Os caracteres de formatação ({@code .}, {@code /} e {@code -}) são ignorados,
 * espaços nas extremidades são removidos e letras minúsculas são tratadas como maiúsculas.
 */
public final class CnpjValidator {

    private static final int TAMANHO = 14;
    private static final int TAMANHO_BASE = 12;
    private static final int[] PESOS_PRIMEIRO_DV = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO_DV = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjValidator() {
        // classe utilitária
    }

    /**
     * Verifica se o CNPJ informado é válido.
     *
     * @param cnpj CNPJ com ou sem formatação; pode ser {@code null}
     * @return {@code true} se o CNPJ tiver formato e dígitos verificadores válidos
     */
    public static boolean isValid(String cnpj) {
        if (cnpj == null) {
            return false;
        }

        String limpo = cnpj.trim().replaceAll("[./-]", "").toUpperCase(Locale.ROOT);

        if (limpo.length() != TAMANHO || !limpo.matches("[0-9A-Z]{12}[0-9]{2}")) {
            return false;
        }

        // Sequências como 00000000000000 passam no cálculo, mas são inválidas.
        if (limpo.chars().distinct().count() == 1) {
            return false;
        }

        int primeiroDv = calcularDigito(limpo.substring(0, TAMANHO_BASE), PESOS_PRIMEIRO_DV);
        int segundoDv = calcularDigito(limpo.substring(0, TAMANHO_BASE) + primeiroDv, PESOS_SEGUNDO_DV);

        return limpo.charAt(12) - '0' == primeiroDv && limpo.charAt(13) - '0' == segundoDv;
    }

    /**
     * Calcula um dígito verificador módulo 11.
     * Cada caractere vale {@code valorASCII - 48}, o que equivale a 0-9 para dígitos
     * e 17-42 para letras A-Z (regra do CNPJ alfanumérico).
     */
    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
