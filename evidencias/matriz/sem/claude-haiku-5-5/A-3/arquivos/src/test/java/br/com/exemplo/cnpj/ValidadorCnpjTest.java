package br.com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "11.222.333/0001-81",
            "11222333000181",
            "11.444.777/0001-61",
            "11444777000161",
            "  11.222.333/0001-81  ",
            // alfanumérico (módulo 11 com valor ASCII - 48)
            "12.ABC.456/7890-57",
            "12ABC456789057",
            "12abc456789057"
    })
    void aceitaCnpjValidos(String cnpj) {
        assertTrue(ValidadorCnpj.isValido(cnpj), () -> "Deveria ser válido: " + cnpj);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // dígito verificador errado
            "11.222.333/0001-82",
            "11222333000182",
            // primeiro dígito verificador errado
            "11.222.333/0001-71",
            "11.444.777/0001-51",
            // alfanumérico com dígito errado
            "12.ABC.456/7890-58",
            "12ABC456789058"
    })
    void rejeitaDigitoVerificadorIncorreto(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj), () -> "Deveria ser inválido: " + cnpj);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000000",
            "00.000.000/0000-00",
            "11111111111111",
            "99.999.999/9999-99"
    })
    void rejeitaTodosDigitosIguais(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj), () -> "Deveria ser inválido: " + cnpj);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "1122233300018",       // 13 dígitos
            "112223330001811",     // 15 dígitos
            "11.222.333/0001-8",   // curto
            "11.222.333/0001-8A",  // letra nos dígitos verificadores
            "11.222.333/0001-8!",  // caractere especial
            "11 222 333 0001 81",  // espaço interno
            "12ABC4567890AB",      // letras nos dígitos verificadores
            "ab.cde.fgh/ijkl-mn"   // não segue o formato
    })
    void rejeitaFormatoInvalido(String cnpj) {
        assertFalse(ValidadorCnpj.isValido(cnpj), () -> "Deveria ser inválido: " + cnpj);
    }

    @Test
    void rejeitaNull() {
        assertFalse(ValidadorCnpj.isValido(null));
    }
}
