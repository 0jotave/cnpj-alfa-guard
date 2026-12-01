package br.com.exemplo;

import java.util.regex.Pattern;

/**
 * Valida CNPJs numéricos e alfanuméricos, com ou sem máscara.
 *
 * <p>A validação cobre formato e dígitos verificadores; não consulta se o CNPJ
 * está de fato cadastrado na Receita Federal.
 */
public final class ValidadorCnpj {

    /** {@code XXXXXXXXXXXXDD} ou {@code XX.XXX.XXX/XXXX-DD}: máscara completa ou nenhuma. */
    private static final Pattern FORMATO = Pattern.compile(
            "[0-9A-Z]{12}[0-9]{2}"
            + "|[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}");

    private static final int TAMANHO_BASE = 12;

    /** Única sequência repetida cujos dígitos verificadores conferem. */
    private static final String ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * @param cnpj CNPJ com ou sem máscara; letras devem ser maiúsculas
     * @return {@code true} se o CNPJ for válido; {@code false} caso contrário, inclusive para {@code null}
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null || !FORMATO.matcher(cnpj).matches()) {
            return false;
        }

        String semMascara = cnpj.replaceAll("[./-]", "");
        if (semMascara.equals(ZERADO)) {
            return false;
        }

        String base = semMascara.substring(0, TAMANHO_BASE);
        int primeiro = calcularDigito(base);
        int segundo = calcularDigito(base + primeiro);
        return semMascara.equals(base + primeiro + segundo);
    }

    /** Módulo 11 com pesos de 2 a 9, aplicados ciclicamente da direita para a esquerda. */
    private static int calcularDigito(String texto) {
        int soma = 0;
        int peso = 2;
        for (int i = texto.length() - 1; i >= 0; i--) {
            // O valor de cada caractere é seu código ASCII menos 48: '0'-'9' = 0-9, 'A'-'Z' = 17-42.
            soma += (texto.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
