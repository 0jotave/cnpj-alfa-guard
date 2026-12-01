package br.com.validacao.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjValidatorTest {

    @Test
    void aceitaCnpjValidoMascarado() {
        assertTrue(CnpjValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    void aceitaCnpjValidoSemMascara() {
        assertTrue(CnpjValidator.isValid("11222333000181"));
    }

    @Test
    void aceitaOutroCnpjValido() {
        assertTrue(CnpjValidator.isValid("11.444.777/0001-61"));
        assertTrue(CnpjValidator.isValid("11444777000161"));
    }

    @Test
    void aceitaEspacosNasBordas() {
        assertTrue(CnpjValidator.isValid("  11.222.333/0001-81  "));
    }

    @Test
    void rejeitaDigitoVerificadorIncorreto() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-82"));
        assertFalse(CnpjValidator.isValid("11.222.333/0001-80"));
        assertFalse(CnpjValidator.isValid("11222333000182"));
    }

    @Test
    void rejeitaBaseAlterada() {
        assertFalse(CnpjValidator.isValid("11.222.334/0001-81"));
    }

    @Test
    void rejeitaTodosCaracteresIguais() {
        assertFalse(CnpjValidator.isValid("00000000000000"));
        assertFalse(CnpjValidator.isValid("00.000.000/0000-00"));
        assertFalse(CnpjValidator.isValid("11111111111111"));
        assertFalse(CnpjValidator.isValid("99.999.999/9999-99"));
    }

    @Test
    void rejeitaTamanhoIncorreto() {
        assertFalse(CnpjValidator.isValid("1122233300018"));
        assertFalse(CnpjValidator.isValid("112223330001811"));
    }

    @Test
    void rejeitaMascaraMalformada() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001181"));
        assertFalse(CnpjValidator.isValid("11-222-333/0001-81"));
        assertFalse(CnpjValidator.isValid("11222333/0001-81"));
    }

    @Test
    void rejeitaCaracteresInvalidos() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-8!"));
        assertFalse(CnpjValidator.isValid("11222333000 81"));
        assertFalse(CnpjValidator.isValid("1122233300018*"));
    }

    @Test
    void rejeitaDigitoVerificadorNaoNumerico() {
        assertFalse(CnpjValidator.isValid("1122233300018A"));
        assertFalse(CnpjValidator.isValid("11.222.333/0001-A1"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc", "123"})
    void rejeitaEntradasNulasVaziasOuCurtas(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @Test
    void aceitaFormatoAlfanumericoComLetras() {
        // No formato alfanumérico, letras valem (código ASCII - 48), ou seja A = 17 ... Z = 42.
        String base = "12ABC34501DE";
        String cnpj = base + calcularDvAlfanumerico(base);
        assertTrue(CnpjValidator.isValid(cnpj));
    }

    @Test
    void aceitaFormatoAlfanumericoEmMinusculas() {
        String base = "12ABC34501DE";
        String cnpj = base + calcularDvAlfanumerico(base);
        assertTrue(CnpjValidator.isValid(cnpj.toLowerCase()));
    }

    @Test
    void rejeitaFormatoAlfanumericoComDvErrado() {
        String base = "12ABC34501DE";
        int dv1 = Character.getNumericValue(calcularDvAlfanumerico(base).charAt(0));
        int dv1Errado = (dv1 + 1) % 10;
        assertFalse(CnpjValidator.isValid(base + dv1Errado + "0"));
    }

    /** Calcula DV1 e DV2 de forma independente, apenas para montar um caso alfanumérico de teste. */
    private static String calcularDvAlfanumerico(String base) {
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int dv1 = digitoVerificador(base, pesos1);
        int dv2 = digitoVerificador(base + dv1, pesos2);
        return "" + dv1 + dv2;
    }

    private static int digitoVerificador(String s, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (s.charAt(i) - 48) * pesos[i];
        }
        int d = 11 - (soma % 11);
        return d >= 10 ? 0 : d;
    }
}
