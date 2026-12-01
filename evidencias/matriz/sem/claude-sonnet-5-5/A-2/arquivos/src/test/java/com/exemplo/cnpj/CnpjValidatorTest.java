package com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "11.222.333/0001-81",
            "11222333000181",
            "11.444.777/0001-61",
            "  11444777000161  ",
            "00.000.000/0001-91" // Banco do Brasil
    })
    void aceitaCnpjNumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.ABC.345/01DE-35", "12ABC34501DE35"})
    void aceitaCnpjAlfanumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValido(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc"})
    void rejeitaNuloVazioOuTextoInvalido(String cnpj) {
        assertFalse(CnpjValidator.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11.222.333/0001-82", // DV2 errado
            "11.222.333/0001-71", // DV1 errado
            "12.ABC.345/01DE-36", // alfanumérico com DV errado
            "1122233300018",      // 13 caracteres
            "112223330001811"     // 15 caracteres
    })
    void rejeitaDigitosVerificadoresOuTamanhoIncorretos(String cnpj) {
        assertFalse(CnpjValidator.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000000", "11111111111111", "22222222222222",
            "99999999999999"
    })
    void rejeitaSequenciasRepetidas(String cnpj) {
        assertFalse(CnpjValidator.isValido(cnpj));
    }

    @Test
    void rejeitaLetrasNosDigitosVerificadores() {
        assertFalse(CnpjValidator.isValido("12ABC34501DEAB"));
    }

    @Test
    void rejeitaLetrasMinusculas() {
        assertFalse(CnpjValidator.isValido("12.abc.345/01de-35"));
    }

    @Test
    void rejeitaCaracteresEspeciais() {
        assertFalse(CnpjValidator.isValido("11.222.333/0001-8!"));
    }
}
