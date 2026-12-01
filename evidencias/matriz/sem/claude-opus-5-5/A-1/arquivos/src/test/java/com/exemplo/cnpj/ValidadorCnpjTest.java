package com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("Aceita CNPJ numérico com e sem máscara")
    @ValueSource(strings = {
            "11222333000181",
            "11.222.333/0001-81",
            "11444777000161",
            "00.000.000/0001-91"
    })
    void aceitaNumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Aceita CNPJ alfanumérico com e sem máscara")
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35"})
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Dígito verificador é 0 quando o resto é menor que 2")
    @ValueSource(strings = {
            "00000000000604", // primeiro dígito: resto 1
            "00000000005070"  // segundo dígito: resto 1
    })
    void aceitaDigitoVerificadorZero(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita dígitos verificadores incorretos")
    @ValueSource(strings = {
            "11222333000171", // primeiro dígito errado
            "11222333000182", // segundo dígito errado
            "12ABC34501DE45",
            "12ABC34501DE36",
            "12ABD34501DE35"  // base alterada
    })
    void rejeitaDigitoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita nulo, vazio e em branco")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejeitaAusente(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita sequências de um único dígito")
    @ValueSource(strings = {
            "00000000000000", "00.000.000/0000-00", "11111111111111", "22222222222222",
            "33333333333333", "44444444444444", "55555555555555", "66666666666666",
            "77777777777777", "88888888888888", "99999999999999"
    })
    void rejeitaRepetidos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("Rejeita formato inválido")
    @ValueSource(strings = {
            "1122233300018",       // curto
            "112223330001811",     // longo
            "11.222.333/000181",   // máscara incompleta
            "11-222-333/0001.81",  // separadores trocados
            " 11222333000181",     // espaço no início
            "11222333000181\n",    // quebra de linha no final
            "12abc34501de35",      // minúsculas
            "12ABC34501DE3A",      // letra no dígito verificador
            "11222333@00181",      // caractere especial
            "١١٢٢٢٣٣٣٠٠٠١٨١"       // dígitos Unicode não ASCII
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
