package br.com.exemplo.cnpj;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Valida CNPJ (Cadastro Nacional da Pessoa Jurídica).
 *
 * <p>Aceita o formato numérico tradicional e o formato alfanumérico
 * (12 caracteres em {@code 0-9} e {@code A-Z} seguidos de 2 dígitos verificadores).
 * A entrada pode vir com ou sem máscara ({@code 11.222.333/0001-81} ou {@code 11222333000181}).
 *
 * <p>Os dígitos verificadores são calculados pelo módulo 11 com pesos fixos;
 * para caracteres alfanuméricos, o valor é {@code codigoASCII - 48}
 * (ou seja, {@code '0'..'9'} valem 0..9 e {@code 'A'..'Z'} valem 17..42).
 */
public final class ValidadorCnpj {

    private static final int[] PESOS_PRIMEIRO_DIGITO = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO_DIGITO = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private static final int TAMANHO_BASE = 12;
    private static final Pattern FORMATO = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");
    private static final Pattern MASCARA = Pattern.compile("[./-]");

    private ValidadorCnpj() {
    }

    /**
     * Indica se o CNPJ informado é válido.
     *
     * @param cnpj CNPJ com ou sem máscara; pode ser {@code null}
     * @return {@code true} se o formato e os dígitos verificadores estiverem corretos
     */
    public static boolean isValido(String cnpj) {
        String limpo = normalizar(cnpj);
        if (limpo == null || todosCaracteresIguais(limpo)) {
            return false;
        }

        String base = limpo.substring(0, TAMANHO_BASE);
        int primeiro = calcularDigito(base, PESOS_PRIMEIRO_DIGITO);
        int segundo = calcularDigito(base + primeiro, PESOS_SEGUNDO_DIGITO);

        return limpo.charAt(TAMANHO_BASE) == '0' + primeiro
                && limpo.charAt(TAMANHO_BASE + 1) == '0' + segundo;
    }

    /**
     * Remove a máscara, aplica espaços nas bordas e converte para maiúsculas.
     *
     * @return CNPJ normalizado (14 caracteres) ou {@code null} se o formato for inválido
     */
    private static String normalizar(String cnpj) {
        if (cnpj == null) {
            return null;
        }
        String semMascara = MASCARA.matcher(cnpj.trim()).replaceAll("")
                .toUpperCase(Locale.ROOT);
        return FORMATO.matcher(semMascara).matches() ? semMascara : null;
    }

    private static boolean todosCaracteresIguais(String valor) {
        return valor.chars().distinct().count() == 1;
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
