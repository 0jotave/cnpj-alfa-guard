package br.com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("aceita CNPJ numérico, com e sem máscara")
    @ValueSource(strings = {
            "11222333000181",
            "11.222.333/0001-81",
            "11444777000161",
            "00000000000191",
            "33.000.167/0001-01"
    })
    void aceitaNumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("aceita CNPJ alfanumérico, com e sem máscara")
    @ValueSource(strings = {
            "12ABC34501DE35", // exemplo oficial da Receita Federal
            "12.ABC.345/01DE-35",
            "AA345678000114",
            "12abc34501de35",
            "12.abc.345/01de-35"
    })
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita nulo, vazio e espaços")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "              "})
    void rejeitaAusente(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita dígito verificador incorreto")
    @ValueSource(strings = {
            "11222333000191", // primeiro DV
            "11222333000182", // segundo DV
            "12ABC34501DE45",
            "12ABC34501DE36",
            "12ABD34501DE35"  // base alterada
    })
    void rejeitaDigitoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita letra nos dígitos verificadores")
    @ValueSource(strings = {"12ABC34501DEA5", "12ABC34501DE3A", "12.ABC.345/01DE-AB"})
    void rejeitaLetraNosDigitos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita tamanho incorreto")
    @ValueSource(strings = {"1122233300018", "112223330001811", "12ABC34501DE3"})
    void rejeitaTamanhoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita máscara incorreta e caracteres não permitidos")
    @ValueSource(strings = {
            "11.222.333/000181",
            "112.22.333/0001-81",
            "11-222-333/0001-81",
            " 11222333000181",
            "11222333000181\n",
            "1122233300018١", // dígito árabe-índico
            "12ÁBC4501DE35",  // letra acentuada
            "12ABC345*1DE35"
    })
    void rejeitaFormatoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita todos os caracteres repetidos")
    @ValueSource(strings = {
            "00000000000000", "00.000.000/0000-00", "11111111111111", "22222222222222",
            "33333333333333", "44444444444444", "55555555555555", "66666666666666",
            "77777777777777", "88888888888888", "99999999999999", "AAAAAAAAAAAAAA"
    })
    void rejeitaRepetidos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("calcula os dígitos verificadores")
    @CsvSource({
            "112223330001, 81",
            "12ABC34501DE, 35",
            "12abc34501de, 35",
            "AA3456780001, 14",
            "330001670001, 01", // resto 0 no primeiro DV
            "000000000006, 04"  // resto 1 no primeiro DV
    })
    void calculaDigitos(String base, String esperado) {
        assertEquals(esperado, ValidadorCnpj.calcularDigitos(base));
    }

    @ParameterizedTest
    @DisplayName("calcularDigitos rejeita base inválida")
    @NullAndEmptySource
    @ValueSource(strings = {"12ABC34501D", "12ABC34501DE3", "12ABC34501D*"})
    void calcularDigitosRejeitaBaseInvalida(String base) {
        assertThrows(IllegalArgumentException.class, () -> ValidadorCnpj.calcularDigitos(base));
    }

    @Test
    @DisplayName("DV calculado produz um CNPJ válido")
    void calculoEValidacaoSaoConsistentes() {
        String base = "Z9Y8X7W60001";
        assertTrue(ValidadorCnpj.isValido(base + ValidadorCnpj.calcularDigitos(base)));
    }
}
