package br.com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000181", "11.222.333/0001-81",
            "00000000000191", "00.000.000/0001-91",
            "33000167000101"
    })
    @DisplayName("aceita CNPJ numérico com e sem máscara")
    void aceitaNumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35"})
    @DisplayName("aceita CNPJ alfanumérico com e sem máscara")
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "33000167000101", // resto 0 no primeiro dígito
            "00000000000604"  // resto 1 no primeiro dígito
    })
    @DisplayName("dígito verificador é 0 quando o resto é menor que 2")
    void digitoZeroQuandoRestoMenorQueDois(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    @DisplayName("rejeita nulo, vazio e em branco")
    void rejeitaNuloOuVazio(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000191", // primeiro dígito errado
            "11222333000182", // segundo dígito errado
            "12ABC34501DE45", // primeiro dígito errado
            "12ABC34501DE36", // segundo dígito errado
            "21222333000181", // base adulterada
            "12ABD34501DE35"  // base adulterada
    })
    @DisplayName("rejeita dígitos verificadores que não conferem")
    void rejeitaDigitosIncorretos(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9})
    @DisplayName("rejeita sequências de um único dígito")
    void rejeitaDigitosRepetidos(int digito) {
        assertFalse(ValidadorCnpj.isValido(String.valueOf(digito).repeat(14)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "1122233300018",       // 13 caracteres
            "112223330001811",     // 15 caracteres
            "11.222.333/000181",   // máscara incompleta
            "11-222-333/0001.81",  // separadores trocados
            " 11222333000181",     // espaço no início
            "11222333000181\n",    // quebra de linha no fim
            "12abc34501de35",      // letras minúsculas
            "12ABC34501DEA5",      // letra no dígito verificador
            "1122233300018@",      // símbolo
            "١١222333000181" // algarismos árabes
    })
    @DisplayName("rejeita formato inválido")
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
