package br.com.validacao.cnpj;

import java.util.regex.Pattern;

/**
 * Validador de CNPJ (Cadastro Nacional da Pessoa Jurídica).
 *
 * <p>Aceita tanto o formato numérico tradicional quanto o formato alfanumérico
 * adotado pela Receita Federal a partir de 2026. Em ambos, os 12 primeiros
 * caracteres são a base (dígitos de 0 a 9 e, no formato novo, letras de A a Z)
 * e os 2 últimos são dígitos verificadores calculados por módulo 11.
 *
 * <p>Formatos aceitos:
 * <ul>
 *   <li>Mascarado: {@code XX.XXX.XXX/XXXX-DV}, ex.: {@code 11.222.333/0001-81}</li>
 *   <li>Sem máscara: 14 caracteres, ex.: {@code 11222333000181}</li>
 * </ul>
 *
 * <p>Letras minúsculas são aceitas e convertidas para maiúsculas.
 */
public final class CnpjValidator {

    private static final int TAMANHO = 14;
    private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private static final Pattern MASCARA = Pattern.compile(
            "^[0-9A-Z]{2}\\.[0-9A-Z]{3}\\.[0-9A-Z]{3}/[0-9A-Z]{4}-[0-9]{2}$");
    private static final Pattern SEM_MASCARA = Pattern.compile("^[0-9A-Z]{12}[0-9]{2}$");

    private CnpjValidator() {
        // classe utilitária
    }

    /**
     * Indica se o CNPJ informado é válido.
     *
     * @param cnpj CNPJ mascarado ou não; pode ser {@code null}
     * @return {@code true} se o formato e os dígitos verificadores estiverem corretos
     */
    public static boolean isValid(String cnpj) {
        if (cnpj == null) {
            return false;
        }

        String normalizado = cnpj.trim().toUpperCase();

        if (MASCARA.matcher(normalizado).matches()) {
            normalizado = normalizado.replace(".", "").replace("/", "").replace("-", "");
        } else if (!SEM_MASCARA.matcher(normalizado).matches()) {
            return false;
        }

        if (normalizado.length() != TAMANHO) {
            return false;
        }

        // CNPJs com todos os caracteres iguais passam no cálculo, mas são inválidos.
        if (todosIguais(normalizado)) {
            return false;
        }

        int dv1 = calcularDigito(normalizado, 12, PESOS_DV1);
        int dv2 = calcularDigito(normalizado, 13, PESOS_DV2);

        return normalizado.charAt(12) - '0' == dv1
                && normalizado.charAt(13) - '0' == dv2;
    }

    /**
     * Calcula um dígito verificador sobre os primeiros {@code tamanho} caracteres.
     * Cada caractere vale {@code codigo ASCII - 48}, ou seja, 0 a 9 para dígitos
     * e 17 a 42 para letras A a Z.
     */
    private static int calcularDigito(String cnpj, int tamanho, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cnpj.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        int digito = 11 - resto;
        return digito >= 10 ? 0 : digito;
    }

    private static boolean todosIguais(String valor) {
        char primeiro = valor.charAt(0);
        for (int i = 1; i < valor.length(); i++) {
            if (valor.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }
}
