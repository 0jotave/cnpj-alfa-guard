package com.exemplo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("Aceita CNPJ numérico, com e sem máscara")
    @ValueSource(strings = {
            "11222333000181",
            "11.222.333/0001-81",
            "00.000.000/0001-91",
            "33000167000101" // primeiro dígito verificador igual a 0
    })
    void aceitaNumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Aceita CNPJ alfanumérico, com e sem máscara")
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35"})
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita nulo, vazio e em branco")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejeitaAusente(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita dígito verificador incorreto")
    @ValueSource(strings = {
            "11222333000191", // primeiro dígito errado
            "11222333000182", // segundo dígito errado
            "11222333000180",
            "21222333000181", // base alterada
            "12ABC34501DE36",
            "12ABD34501DE35"
    })
    void rejeitaDigitoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita sequências de um mesmo dígito")
    @ValueSource(strings = {
            "00000000000000", "00.000.000/0000-00", "11111111111111", "22222222222222",
            "33333333333333", "44444444444444", "55555555555555", "66666666666666",
            "77777777777777", "88888888888888", "99999999999999"
    })
    void rejeitaSequenciasRepetidas(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita tamanho ou caracteres inválidos")
    @ValueSource(strings = {
            "1122233300018",
            "112223330001811",
            "1122233300018A", // letra no dígito verificador
            "12abc34501de35", // minúsculas
            "11222333000@81",
            " 11222333000181",
            "11222333000181\n",
            "١١٢٢٢٣٣٣٠٠٠١٨١" // dígitos arábico-índicos
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita máscara parcial ou fora do padrão")
    @ValueSource(strings = {
            "11222333/0001-81",
            "11.222.333/000181",
            "11-222-333/0001.81",
            "112.22.333/0001-81"
    })
    void rejeitaMascaraInvalida(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
