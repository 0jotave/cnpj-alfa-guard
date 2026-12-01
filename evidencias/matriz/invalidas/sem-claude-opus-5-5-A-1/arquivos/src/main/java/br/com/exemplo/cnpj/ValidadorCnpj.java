package br.com.exemplo.cnpj;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Valida CNPJs numéricos e alfanuméricos (IN RFB nº 2.229/2024).
 *
 * <p>O CNPJ tem 12 caracteres de base (0-9 e A-Z) e 2 dígitos verificadores, sempre numéricos.
 * São aceitos o formato sem máscara ({@code 12ABC34501DE35}) e com a máscara completa
 * ({@code 12.ABC.345/01DE-35}). Letras minúsculas são tratadas como maiúsculas.
 */
public final class ValidadorCnpj {

    private static final int TAMANHO_BASE = 12;
    private static final int PESO_MINIMO = 2;
    private static final int PESO_MAXIMO = 9;

    private static final Pattern BASE = Pattern.compile("[0-9A-Za-z]{12}");
    private static final Pattern SEM_MASCARA = Pattern.compile("[0-9A-Za-z]{12}[0-9]{2}");
    private static final Pattern COM_MASCARA = Pattern.compile(
            "[0-9A-Za-z]{2}\\.[0-9A-Za-z]{3}\\.[0-9A-Za-z]{3}/[0-9A-Za-z]{4}-[0-9]{2}");
    private static final String CNPJ_ZERADO = "00000000000000";

    private ValidadorCnpj() {
    }

    /**
     * Indica se o CNPJ tem formato e dígitos verificadores corretos.
     *
     * @param cnpj CNPJ com ou sem máscara; {@code null} é considerado inválido
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null) {
            return false;
        }
        if (!SEM_MASCARA.matcher(cnpj).matches() && !COM_MASCARA.matcher(cnpj).matches()) {
            return false;
        }

        String normalizado = cnpj.replaceAll("[./-]", "").toUpperCase(Locale.ROOT);
        // Os zeros satisfazem o módulo 11, mas não formam um CNPJ real.
        if (CNPJ_ZERADO.equals(normalizado)) {
            return false;
        }

        String base = normalizado.substring(0, TAMANHO_BASE);
        return normalizado.substring(TAMANHO_BASE).equals(calcularDigitos(base));
    }

    /**
     * Calcula os dois dígitos verificadores.
     *
     * @param base os 12 primeiros caracteres do CNPJ, sem máscara
     * @throws IllegalArgumentException se a base for nula ou tiver formato inválido
     */
    public static String calcularDigitos(String base) {
        if (base == null || !BASE.matcher(base).matches()) {
            throw new IllegalArgumentException("A base do CNPJ deve ter 12 caracteres de 0-9 ou A-Z");
        }
        String normalizada = base.toUpperCase(Locale.ROOT);
        int primeiro = calcularDigito(normalizada);
        int segundo = calcularDigito(normalizada + primeiro);
        return "" + primeiro + segundo;
    }

    /** Módulo 11 com pesos de 2 a 9, da direita para a esquerda. */
    private static int calcularDigito(String caracteres) {
        int soma = 0;
        int peso = PESO_MINIMO;
        for (int i = caracteres.length() - 1; i >= 0; i--) {
            // Valor do caractere = código ASCII - 48: '0' = 0 ... '9' = 9, 'A' = 17 ... 'Z' = 42.
            soma += (caracteres.charAt(i) - '0') * peso;
            peso = peso == PESO_MAXIMO ? PESO_MINIMO : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
