package br.com.cnpj;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjAlfanumericoTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "12ABC34501DE35",
        "12.ABC.345/01DE-35",
        "00.000.000/E08G-12",
        "12.345.678/000A-08",
        "1345C3A5000106",
        "90.021.382/0001-22",
        "90.024.778/000123",
        "00000000000191",
        "  12ABC34501DE35  "
    })
    void aceitaCnpjValido(String cnpj) {
        assertTrue(CnpjAlfanumerico.isValido(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        "R55231B3000700",      // DV errado
        "12ABC34501DE36",      // DV errado
        "1345c3A5000106",      // minúscula
        "90.024.420/0001A2",   // letra no DV
        "90.025.255/0001",     // curto
        "12ABC34501DE350",     // longo
        "12ABC34501DÉ35",      // letra acentuada
        "12 ABC 345 01DE 35",  // separador não previsto
        "00000000000000"       // zerado
    })
    void rejeitaCnpjInvalido(String cnpj) {
        assertFalse(CnpjAlfanumerico.isValido(cnpj));
    }

    @Test
    void normalizaMascaraEMinusculas() {
        String normalizado = CnpjAlfanumerico.normalizar(" 12.abc.345/01de-35 ");

        assertEquals("12ABC34501DE35", normalizado);
        assertTrue(CnpjAlfanumerico.isValido(normalizado));
        assertNull(CnpjAlfanumerico.normalizar(null));
    }

    @Test
    void formataComMascara() {
        assertEquals("12.ABC.345/01DE-35", CnpjAlfanumerico.formatar("12abc34501de35"));
        assertEquals("00.000.000/0001-91", CnpjAlfanumerico.formatar("00000000000191"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12ABC34501DE", "12ABC34501DEA5"})
    void naoFormataForaDoPadrao(String cnpj) {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.formatar(cnpj));
    }

    @Test
    void calculaDigitosVerificadores() {
        assertEquals("35", CnpjAlfanumerico.calcularDv("12ABC34501DE"));
        assertEquals("35", CnpjAlfanumerico.calcularDv("12.ABC.345/01DE"));
        assertEquals("91", CnpjAlfanumerico.calcularDv("000000000001"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"000000000000", "12ABC34501D", "12abc34501de"})
    void naoCalculaDvDeBaseInvalida(String base) {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv(base));
    }
}
