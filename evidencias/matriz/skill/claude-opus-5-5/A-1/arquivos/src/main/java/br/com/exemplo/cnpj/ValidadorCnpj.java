package br.com.exemplo.cnpj;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validação, normalização e formatação de CNPJ numérico e alfanumérico.
 *
 * <p>Desde julho/2026 a Receita Federal emite CNPJs com letras nas 12 primeiras posições; os
 * numéricos continuam válidos. Formato: {@code AA.AAA.AAA/AAAA-DD}, onde {@code A} é [0-9A-Z] e
 * {@code DD} são dois dígitos verificadores numéricos.
 *
 * <p>Cálculo do DV (Receita Federal/Serpro): cada caractere vale seu código ASCII menos 48
 * ({@code 0}..{@code 9} = 0..9, {@code A} = 17, {@code Z} = 42), pesos de 2 a 9 da direita para a
 * esquerda, módulo 11.
 */
public final class ValidadorCnpj {

    private static final int TAMANHO_BASE = 12;
    private static final int[] PESOS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final Pattern MASCARA = Pattern.compile("[./-]");
    private static final Pattern BASE = Pattern.compile("[0-9A-Z]{12}");
    private static final Pattern COMPLETO = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");
    private static final Pattern ZERADO = Pattern.compile("0+");

    private ValidadorCnpj() {
    }

    /**
     * Aceita o CNPJ com ou sem máscara. Letras minúsculas são recusadas, como no código do Serpro:
     * use {@link #normalizar(String)} antes quando a entrada vier de um usuário.
     */
    public static boolean isValido(String cnpj) {
        if (cnpj == null) {
            return false;
        }
        String limpo = removerMascara(cnpj);
        if (!COMPLETO.matcher(limpo).matches() || ZERADO.matcher(limpo).matches()) {
            return false;
        }
        String base = limpo.substring(0, TAMANHO_BASE);
        return !ZERADO.matcher(base).matches() && limpo.endsWith(dv(base));
    }

    /** Remove espaços nas pontas e máscara, mantém as letras e converte para maiúsculas. */
    public static String normalizar(String cnpj) {
        return cnpj == null ? null : removerMascara(cnpj).toUpperCase(Locale.ROOT);
    }

    /** Devolve {@code AA.AAA.AAA/AAAA-DD}. Confere o formato, mas não os dígitos verificadores. */
    public static String formatar(String cnpj) {
        String limpo = normalizar(cnpj);
        if (limpo == null || !COMPLETO.matcher(limpo).matches()) {
            throw new IllegalArgumentException("CNPJ fora do formato de 14 posições");
        }
        return limpo.substring(0, 2) + "." + limpo.substring(2, 5) + "." + limpo.substring(5, 8)
                + "/" + limpo.substring(8, 12) + "-" + limpo.substring(12);
    }

    /** Calcula os dois dígitos verificadores das 12 primeiras posições, com ou sem máscara. */
    public static String calcularDv(String base12) {
        String base = base12 == null ? "" : removerMascara(base12);
        if (!BASE.matcher(base).matches() || ZERADO.matcher(base).matches()) {
            throw new IllegalArgumentException("Base do CNPJ inválida para o cálculo do DV");
        }
        return dv(base);
    }

    private static String dv(String base) {
        int primeiro = digito(base);
        return "" + primeiro + digito(base + primeiro);
    }

    private static int digito(String valor) {
        int deslocamento = PESOS.length - valor.length();
        int soma = 0;
        for (int i = 0; i < valor.length(); i++) {
            soma += (valor.charAt(i) - '0') * PESOS[deslocamento + i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static String removerMascara(String cnpj) {
        return MASCARA.matcher(cnpj.trim()).replaceAll("");
    }
}
