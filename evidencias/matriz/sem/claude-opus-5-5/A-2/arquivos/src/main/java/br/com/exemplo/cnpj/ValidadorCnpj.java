package br.com.exemplo.cnpj;

import java.util.regex.Pattern;

/**
 * Valida CNPJ nos formatos numérico e alfanumérico (IN RFB nº 2.229/2024).
 *
 * <p>Aceita 14 caracteres sem máscara ou a máscara completa
 * ({@code XX.XXX.XXX/XXXX-DD}). As letras devem ser maiúsculas e os dois
 * dígitos verificadores são sempre numéricos.
 */
public final class ValidadorCnpj {

    private static final Pattern FORMATO = Pattern.compile(
            "[0-9A-Z]{12}[0-9]{2}"
                    + "|[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}");

    private static final Pattern MASCARA = Pattern.compile("[./-]");

    private static final int TAMANHO_BASE = 12;
    private static final String CNPJ_ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * Verifica o formato e os dígitos verificadores; não consulta a Receita
     * Federal, portanto não garante que o CNPJ esteja cadastrado.
     *
     * @param cnpj CNPJ com ou sem máscara; pode ser {@code null}
     * @return {@code true} se o CNPJ for válido
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null || !FORMATO.matcher(cnpj).matches()) {
            return false;
        }

        String semMascara = MASCARA.matcher(cnpj).replaceAll("");
        // Único caso de caracteres repetidos cujos dígitos verificadores conferem.
        if (semMascara.equals(CNPJ_ZERADO)) {
            return false;
        }

        String base = semMascara.substring(0, TAMANHO_BASE);
        int primeiro = calcularDigito(base);
        int segundo = calcularDigito(base + primeiro);
        return semMascara.equals(base + primeiro + segundo);
    }

    /** Módulo 11, com pesos de 2 a 9 aplicados ciclicamente da direita para a esquerda. */
    private static int calcularDigito(String valor) {
        int soma = 0;
        int peso = 2;
        for (int i = valor.length() - 1; i >= 0; i--) {
            // Código ASCII menos 48: '0'-'9' valem 0-9 e 'A'-'Z' valem 17-42.
            soma += (valor.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
