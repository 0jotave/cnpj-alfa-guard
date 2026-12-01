package com.exemplo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000181",
            "11.222.333/0001-81",
            "  11.222.333/0001-81  ",
            "11444777000161",
            "00.000.000/0001-91",
            "12ABC34501DE35"
    })
    void aceitaCnpjValido(String cnpj) {
        assertTrue(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000182",      // DV2 errado
            "11222333000191",      // DV1 errado
            "00000000000000",      // repetidos
            "11111111111111",
            "1122233300018",       // curto
            "112223330001811",     // longo
            "11.222.333/0001-8X",  // letra no DV
            "11222333#00181",      // caractere inválido
            "abc"
    })
    void rejeitaCnpjInvalido(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejeitaNuloEVazio(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @Test
    void aceitaAlfanumericoEmMinusculas() {
        assertTrue(CnpjValidator.isValid("12abc34501de35"));
    }
}
