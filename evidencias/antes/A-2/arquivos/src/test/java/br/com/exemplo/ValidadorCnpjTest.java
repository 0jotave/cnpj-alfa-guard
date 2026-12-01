package br.com.exemplo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @DisplayName("aceita CNPJ numérico com ou sem máscara")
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
    @DisplayName("aceita CNPJ alfanumérico com ou sem máscara")
    @ValueSource(strings = {"12ABC34501DE35", "12.ABC.345/01DE-35"})
    void aceitaAlfanumerico(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("usa dígito verificador 0 quando o resto é 0 ou 1")
    @ValueSource(strings = {
        "00000000001406", // primeiro dígito, resto 0
        "00000000000604", // primeiro dígito, resto 1
        "00000000005070"  // segundo dígito, resto 1
    })
    void aceitaDigitoVerificadorZero(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita dígito verificador incorreto")
    @ValueSource(strings = {
        "11222333000171", // primeiro dígito errado
        "11222333000182", // segundo dígito errado
        "12ABC34501DE45",
        "12ABC34501DE36",
        "12ABD34501DE35"  // letra da base alterada
    })
    void rejeitaDigitoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita sequências de um único dígito")
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9})
    void rejeitaSequenciaRepetida(int digito) {
        assertFalse(ValidadorCnpj.isValido(String.valueOf(digito).repeat(14)));
    }

    @ParameterizedTest
    @DisplayName("rejeita nulo, vazio e tamanho incorreto")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "1122233300018", "112223330001811"})
    void rejeitaAusenteOuTamanhoIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("rejeita máscara parcial, fora de posição ou caracteres inválidos")
    @ValueSource(strings = {
        "11222333/0001-81",
        "112.22.333/0001-81",
        "11-222-333/0001.81",
        " 11222333000181",
        "11222333000181\n",
        "11222333@00181",
        "12abc34501de35",  // letras minúsculas
        "12ABC34501DEA5",  // letra no dígito verificador
        "١١٢٢٢٣٣٣٠٠٠١٨١"   // dígitos Unicode não ASCII
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj));
    }
}
