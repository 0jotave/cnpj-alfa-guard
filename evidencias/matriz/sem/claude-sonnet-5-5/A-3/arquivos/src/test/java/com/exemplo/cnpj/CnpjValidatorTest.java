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
            "11222333000181",
            "11.222.333/0001-81",
            "  11.222.333/0001-81  ",
            "00000000000191",      // Banco do Brasil
            "33000167000101"       // Petrobras
    })
    void aceitaCnpjNumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "12ABC34501DE35",
            "12.ABC.345/01DE-35",
            "12abc34501de35"
    })
    void aceitaCnpjAlfanumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000182",      // DV2 errado
            "11222333000171",      // DV1 errado
            "12ABC34501DE36",      // alfanumérico com DV errado
            "1122233300018",       // curto
            "112223330001811",     // longo
            "11.222.333/0001-8X",  // letra nos dígitos verificadores
            "11222333@00181",      // caractere inválido
            "abcdefghijklmn"
    })
    void rejeitaCnpjInvalido(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000000", "11111111111111", "22222222222222",
            "33333333333333", "44444444444444", "55555555555555",
            "66666666666666", "77777777777777", "88888888888888",
            "99999999999999"
    })
    void rejeitaSequenciasRepetidas(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "...///---"})
    void rejeitaNuloOuVazio(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj));
    }

    @Test
    void naoPodeSerInstanciada() throws Exception {
        var ctor = CnpjValidator.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
    }
}
