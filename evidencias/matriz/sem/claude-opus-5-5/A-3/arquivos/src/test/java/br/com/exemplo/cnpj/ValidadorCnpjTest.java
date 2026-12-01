package br.com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("aceita CNPJ numérico com e sem máscara")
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
    @DisplayName("aceita dígito verificador 0 quando o resto é 0 ou 1")
    @ValueSource(strings = {
            "33000167000101", // resto 0
            "00000000000604"  // resto 1
    })
    void aceitaDigitoZero(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("aceita CNPJ alfanumérico, em maiúsculas ou minúsculas")
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35", "12.abc.345/01de-35"})
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita nulo, vazio e espaços")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "              ", " 11222333000181", "11222333000181 ", "11222333000181\n"})
    void rejeitaVazioOuComEspacos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita dígitos verificadores incorretos")
    @ValueSource(strings = {
            "11222333000191", // primeiro dígito errado
            "11222333000182", // segundo dígito errado
            "11222334000181", // base alterada
            "12ABC34501DE45", // primeiro dígito errado
            "12ABC34501DE36", // segundo dígito errado
            "12ABD34501DE35"  // base alterada
    })
    void rejeitaDigitosIncorretos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita dígitos repetidos")
    @ValueSource(strings = {
            "00000000000000", "00.000.000/0000-00", "11111111111111", "22222222222222",
            "33333333333333", "44444444444444", "55555555555555", "66666666666666",
            "77777777777777", "88888888888888", "99999999999999"
    })
    void rejeitaRepetidos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita tamanho, máscara ou caracteres inválidos")
    @ValueSource(strings = {
            "1122233300018",       // curto
            "112223330001811",     // longo
            "11.222.333/000181",   // máscara incompleta
            "11-222-333/0001.81",  // separadores trocados
            "1.1222.333/0001-81",  // separadores fora de posição
            "11222333@00181",      // símbolo
            "12ABC34501DE3A",      // letra no dígito verificador
            "１1222333000181",     // dígito Unicode não ASCII
            "12ÁBC34501DE35"       // letra acentuada
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
