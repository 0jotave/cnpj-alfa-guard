package com.example.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("aceita CNPJ numérico")
    @ValueSource(strings = {
        "11222333000181",
        "11.222.333/0001-81",
        "00.000.000/0001-91", // zeros à esquerda
        "11222333000505",     // primeiro DV: resto 0 -> dígito 0
        "11222333001404"      // primeiro DV: resto 1 -> dígito 0
    })
    void aceitaNumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("aceita CNPJ alfanumérico (exemplo da Receita Federal)")
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35"})
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita nulo, vazio e em branco")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "              "})
    void rejeitaAusente(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita dígito verificador incorreto")
    @ValueSource(strings = {
        "11222333000191", // primeiro DV errado
        "11222333000182", // segundo DV errado
        "12ABC34501DE45",
        "12ABC34501DE36",
        "12ABD34501DE35"  // base alterada
    })
    void rejeitaDigitoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita sequência de dígitos iguais")
    @ValueSource(strings = {
        "00000000000000", "00.000.000/0000-00", "11111111111111", "22222222222222",
        "33333333333333", "44444444444444", "55555555555555", "66666666666666",
        "77777777777777", "88888888888888", "99999999999999"
    })
    void rejeitaDigitosIguais(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita formato inválido")
    @ValueSource(strings = {
        "1122233300018",        // 13 caracteres
        "112223330001810",      // 15 caracteres
        "11.222.333/000181",    // máscara incompleta
        "11-222-333/0001.81",   // separadores trocados
        " 11222333000181",
        "11222333000181\n",
        "11222333@00181",
        "12abc34501de35",       // minúsculas
        "12ABC34501DEA5",       // letra no DV
        "١١٢٢٢٣٣٣٠٠٠١٨١"         // dígitos Unicode não ASCII
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
