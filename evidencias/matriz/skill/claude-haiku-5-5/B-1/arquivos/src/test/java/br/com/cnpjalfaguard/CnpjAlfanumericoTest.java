package br.com.cnpjalfaguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CnpjAlfanumericoTest {

    @Test
    void aceitaCnpjsOficiais() {
        assertTrue(CnpjAlfanumerico.isValido("12ABC34501DE35"));
        assertTrue(CnpjAlfanumerico.isValido("00.000.000/E08G-12"));
        assertTrue(CnpjAlfanumerico.isValido("1345C3A5000106"));
        assertTrue(CnpjAlfanumerico.isValido("90.021.382/0001-22"));
        assertTrue(CnpjAlfanumerico.isValido("90.024.778/000123"));
    }

    @Test
    void recusaCnpjsInvalidos() {
        assertFalse(CnpjAlfanumerico.isValido("R55231B3000700"));
        assertFalse(CnpjAlfanumerico.isValido("1345c3A5000106"));
        assertFalse(CnpjAlfanumerico.isValido("90.024.420/0001A2"));
        assertFalse(CnpjAlfanumerico.isValido("90.025.255/0001"));
        assertFalse(CnpjAlfanumerico.isValido("00000000000000"));
        assertFalse(CnpjAlfanumerico.isValido(null));
    }

    @Test
    void calculaDvDoExemploOficial() {
        assertEquals("35", CnpjAlfanumerico.calcularDv("12ABC34501DE"));
    }

    @Test
    void normalizaParaMaiusculasSemMascara() {
        assertEquals("12ABC34501DE35", CnpjAlfanumerico.normalizar(" 12.abc.345/01de-35 "));
    }

    @Test
    void formataComMascara() {
        assertEquals("12.ABC.345/01DE-35", CnpjAlfanumerico.formatar("12ABC34501DE35"));
    }

    @Test
    void formatarRejeitaTamanhoErrado() {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.formatar("12345"));
    }
}
