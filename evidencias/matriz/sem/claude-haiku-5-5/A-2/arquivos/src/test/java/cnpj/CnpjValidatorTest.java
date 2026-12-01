package cnpj;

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
            "11444777000161",
            "  11.222.333/0001-81  ",
            "11.222.333/0001-81\t"
    })
    void aceitaCnpjNumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValid(cnpj), cnpj);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ABCDEFGHIJKL80",
            "ABC.DEF.GHI/JKL-80",
            "abcdefghijkl80"
    })
    void aceitaCnpjAlfanumericoValido(String cnpj) {
        assertTrue(CnpjValidator.isValid(cnpj), cnpj);
    }

    @Test
    void rejeitaDigitoVerificadorIncorreto() {
        assertFalse(CnpjValidator.isValid("11222333000182")); // DV2 errado
        assertFalse(CnpjValidator.isValid("11222333000171")); // DV1 errado
        assertFalse(CnpjValidator.isValid("11.444.777/0001-60"));
    }

    @Test
    void rejeitaAlfanumericoComDigitoVerificadorIncorreto() {
        assertFalse(CnpjValidator.isValid("ABCDEFGHIJKL81"));
        assertFalse(CnpjValidator.isValid("ABCDEFGHIJKL70"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "1122233300018",        // 13 dígitos
            "112223330001811",      // 15 dígitos
            "1122233300018112",     // 16 dígitos
            "11.222.333/0001-8"     // formatado, mas curto
    })
    void rejeitaTamanhoInvalidoOuVazio(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj), String.valueOf(cnpj));
    }

    @Test
    void rejeitaNull() {
        assertFalse(CnpjValidator.isValid(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000000",
            "11111111111111",
            "99999999999999",
            "AAAAAAAAAAAAAA"
    })
    void rejeitaSequenciaDeCaracteresIguais(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj), cnpj);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11.222.333/0001-8X",   // letra nos dígitos verificadores
            "1122233300018#",       // caractere especial
            "11 222 333/0001-81",   // espaço no meio
            "11.222.333/0001-81 x", // lixo após o CNPJ
            "ABCDEFGHIJKL8O",       // letra O no lugar de zero
            "ABCDEFGHIJKL8_"
    })
    void rejeitaCaracteresInvalidos(String cnpj) {
        assertFalse(CnpjValidator.isValid(cnpj), cnpj);
    }
}
