package br.com.cnpjalfaguard;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjAlfanumericoTest {

    @ParameterizedTest
    @DisplayName("calcula os DVs do TesterCalculo.java do Serpro")
    @CsvSource({
            "12ABC34501DE, 35",
            "1345C3A50001, 06",
            "R55231B30007, 57",
            "90.021.382/0001, 22",
            "90.024.778/0001, 23",
            "90.025.108/0001, 21",
            "90.025.255/0001, 00",
            "90.024.420/0001, 09"
    })
    void calculaDvsOficiais(String base, String dv) {
        assertEquals(dv, CnpjAlfanumerico.calcularDv(base));
    }

    @ParameterizedTest
    @DisplayName("repete os resultados do TesterValidacao.java do Serpro")
    @CsvSource({
            "12ABC34501DE35, true",
            "1345C3A5000106, true",
            "R55231B3000700, false",
            "1345c3A5000106, false",
            "90.021.382/0001-22, true",
            "90.024.778/000123, true",
            "90.025.108/000101, false",
            "90.025.255/0001, false",
            "90.024.420/0001A2, false"
    })
    void validaComoOSerpro(String cnpj, boolean esperado) {
        assertEquals(esperado, CnpjAlfanumerico.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("aceita o primeiro CNPJ alfanumérico emitido e os exemplos da Receita")
    @ValueSource(strings = {"00.000.000/E08G-12", "12.ABC.345/01DE-35", "AA.345.678/000A-29", "12.345.678/000A-08"})
    void aceitaExemplosDaReceita(String cnpj) {
        assertTrue(CnpjAlfanumerico.isValido(cnpj));
    }

    @Test
    @DisplayName("o Ex1 da pergunta 23 do FAQ tem DV incompatível com o algoritmo oficial")
    void exemploDoFaqComDvIncompativel() {
        assertFalse(CnpjAlfanumerico.isValido("AA345678000329"));
        assertEquals("86", CnpjAlfanumerico.calcularDv("AA3456780003"));
    }

    @ParameterizedTest
    @DisplayName("CNPJs numéricos continuam válidos")
    @ValueSource(strings = {"11222333000181", "11.222.333/0001-81", "11444777000161", "00000000000191", "33000167000101"})
    void aceitaNumericos(String cnpj) {
        assertTrue(CnpjAlfanumerico.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("recusa DV errado, tamanho errado, letra no DV e caractere proibido")
    @ValueSource(strings = {
            "12ABC34501DE36", "12ABC34501DE45", "11222333000182",
            "12ABC34501DE3", "12ABC34501DE355", "12ABC34501DEA5",
            "12ABC34501D@35", "12ABC34501DÉ35", "12ABC 34501DE35", "12ABC_34501DE35",
            "00000000000000", "١٢ABC34501DE35"
    })
    void recusaInvalidos(String cnpj) {
        assertFalse(CnpjAlfanumerico.isValido(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "./-"})
    void recusaVazios(String cnpj) {
        assertFalse(CnpjAlfanumerico.isValido(cnpj));
    }

    @ParameterizedTest
    @DisplayName("normalizar remove máscara, mantém letras e vira maiúscula")
    @CsvSource({
            "12.abc.345/01de-35, 12ABC34501DE35",
            "'  12.ABC.345/01DE-35 ', 12ABC34501DE35",
            "11.222.333/0001-81, 11222333000181"
    })
    void normaliza(String entrada, String esperado) {
        assertEquals(esperado, CnpjAlfanumerico.normalizar(entrada));
    }

    @Test
    @DisplayName("minúsculas são recusadas até serem normalizadas")
    void minusculasPrecisamDeNormalizacao() {
        assertFalse(CnpjAlfanumerico.isValido("12abc34501de35"));
        assertTrue(CnpjAlfanumerico.isValido(CnpjAlfanumerico.normalizar("12abc34501de35")));
    }

    @Test
    void normalizarNaoEscondeCaractereProibido() {
        assertEquals("12ABC@", CnpjAlfanumerico.normalizar("12abc@"));
        assertNull(CnpjAlfanumerico.normalizar(null));
    }

    @ParameterizedTest
    @CsvSource({
            "12abc34501de35, 12.ABC.345/01DE-35",
            "00000000000191, 00.000.000/0001-91",
            "12.ABC.345/01DE-35, 12.ABC.345/01DE-35"
    })
    void formata(String entrada, String esperado) {
        assertEquals(esperado, CnpjAlfanumerico.formatar(entrada));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"191", "12ABC34501DEA5", "12ABC34501DE355"})
    void formatarRecusaFormatoErrado(String entrada) {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.formatar(entrada));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12ABC34501D", "12ABC34501DE3", "12abc34501de", "12ABC34501D@", "000000000000"})
    void calcularDvRecusaBaseInvalida(String base) {
        assertThrows(IllegalArgumentException.class, () -> CnpjAlfanumerico.calcularDv(base));
    }
}
