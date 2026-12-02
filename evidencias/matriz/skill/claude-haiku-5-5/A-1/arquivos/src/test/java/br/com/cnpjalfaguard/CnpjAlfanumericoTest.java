package br.com.cnpjalfaguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjAlfanumericoTest {

    // Casos da tabela de referencias/REGRAS.md (Manual do DV e exemplos do Serpro)

    @ParameterizedTest
    @ValueSource(strings = {
            "12ABC34501DE35",
            "00.000.000/E08G-12",
            "1345C3A5000106",
            "90.021.382/0001-22",
            "90.024.778/000123",
            "12.345.678/000A-08"
    })
    void aceitaCnpjValidosNumericosEAlfanumericos(String cnpj) {
        assertTrue(CnpjAlfanumerico.isValido(cnpj), cnpj);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "R55231B3000700",       // DV errado
            "1345c3A5000106",       // minúscula, recusada
            "90.024.420/0001A2",    // letra no DV
            "90.025.255/0001",      // tamanho errado
            "00000000000000",       // zerado
            "",                     // vazio
            "1234567800019",        // 13 posições
            "123456780001955",      // 15 posições
            "12.ABC.345/01DE-36",   // DV do exemplo oficial alterado
            "12ABC345/01DE35!"      // caractere inválido
    })
    void recusaCnpjInvalidos(String cnpj) {
        assertFalse(CnpjAlfanumerico.isValido(cnpj), cnpj);
    }

    @Test
    void recusaNull() {
        assertFalse(CnpjAlfanumerico.isValido(null));
    }

    @Test
    void validaCnpjNumericoConhecido() {
        // 11.222.333/0001-81 é o exemplo clássico de CNPJ numérico válido
        assertTrue(CnpjAlfanumerico.isValido("11.222.333/0001-81"));
        assertTrue(CnpjAlfanumerico.isValido("11222333000181"));
        assertFalse(CnpjAlfanumerico.isValido("11222333000182"));
    }

    @Test
    void ignoraEspacosNasPontas() {
        assertTrue(CnpjAlfanumerico.isValido("  12ABC34501DE35  "));
    }

    @Test
    void calculaDvDoExemploOficial() {
        assertEquals("35", CnpjAlfanumerico.calcularDv("12ABC34501DE"));
        assertEquals("35", CnpjAlfanumerico.calcularDv("12.ABC.345/01DE"));
        assertEquals("81", CnpjAlfanumerico.calcularDv("112223330001"));
    }

    @Test
    void calcularDvRecusaBaseInvalida() {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv("12ABC34501D"));
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv("12abc34501de"));
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv("000000000000"));
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv(null));
    }

    @Test
    void normalizaRemovendoMascaraEConvertendoParaMaiusculas() {
        assertEquals("12ABC34501DE35", CnpjAlfanumerico.normalizar("12.abc.345/01de-35"));
        assertEquals("1345C3A5000106", CnpjAlfanumerico.normalizar("1345c3a5000106"));
        assertNull(CnpjAlfanumerico.normalizar(null));
    }

    @Test
    void formataComMascara() {
        assertEquals("12.ABC.345/01DE-35", CnpjAlfanumerico.formatar("12ABC34501DE35"));
        assertEquals("11.222.333/0001-81", CnpjAlfanumerico.formatar("11222333000181"));
    }

    @Test
    void formatarRecusaTamanhoErrado() {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.formatar("12ABC345"));
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.formatar(null));
    }
}
