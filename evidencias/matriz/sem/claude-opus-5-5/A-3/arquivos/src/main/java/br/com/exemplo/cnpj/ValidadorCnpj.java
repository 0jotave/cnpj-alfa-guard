package br.com.exemplo.cnpj;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Valida CNPJs numéricos e alfanuméricos (12 caracteres alfanuméricos seguidos
 * de 2 dígitos verificadores numéricos), com ou sem máscara.
 *
 * <p>Letras minúsculas são aceitas e tratadas como maiúsculas. A validação é
 * apenas sintática: não verifica se o CNPJ existe na Receita Federal.
 */
public final class ValidadorCnpj {

    private static final Pattern SEM_MASCARA = Pattern.compile("[0-9A-Za-z]{12}[0-9]{2}");
    private static final Pattern COM_MASCARA = Pattern.compile(
            "[0-9A-Za-z]{2}\\.[0-9A-Za-z]{3}\\.[0-9A-Za-z]{3}/[0-9A-Za-z]{4}-[0-9]{2}");

    private static final int TAMANHO_BASE = 12;
    // Único CNPJ de caracteres repetidos que passaria no cálculo dos dígitos.
    private static final String ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * @param cnpj CNPJ no formato {@code XXXXXXXXXXXXNN} ou {@code XX.XXX.XXX/XXXX-NN}
     * @return {@code true} se o formato e os dígitos verificadores estiverem corretos;
     *         {@code false} caso contrário, inclusive para {@code null}
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null
                || !(SEM_MASCARA.matcher(cnpj).matches() || COM_MASCARA.matcher(cnpj).matches())) {
            return false;
        }

        String limpo = cnpj.replaceAll("[./-]", "").toUpperCase(Locale.ROOT);
        if (limpo.equals(ZERADO)) {
            return false;
        }

        // O segundo dígito é calculado sobre a base mais o primeiro dígito.
        return calcularDigito(limpo, TAMANHO_BASE) == valor(limpo.charAt(TAMANHO_BASE))
                && calcularDigito(limpo, TAMANHO_BASE + 1) == valor(limpo.charAt(TAMANHO_BASE + 1));
    }

    /** Módulo 11 sobre os primeiros {@code tamanho} caracteres, pesos de 2 a 9 da direita para a esquerda. */
    private static int calcularDigito(String cnpj, int tamanho) {
        int soma = 0;
        int peso = 2;
        for (int i = tamanho - 1; i >= 0; i--) {
            soma += valor(cnpj.charAt(i)) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /** Valor definido pela Receita Federal: código ASCII menos 48 ('0' = 0, 'A' = 17). */
    private static int valor(char c) {
        return c - '0';
    }
}
