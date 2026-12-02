package br.com.exemplo.cnpj;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorCnpjTest {

    @Nested
    class IsValido {

        @ParameterizedTest(name = "válido: {0}")
        @ValueSource(strings = {
                "12ABC34501DE35",       // exemplo oficial do manual do DV
                "12.ABC.345/01DE-35",   // mesmo, com máscara
                "00.000.000/E08G-12",   // primeiro alfanumérico emitido (zeros à esquerda)
                "1345C3A5000106",       // alfanumérico sem máscara
                "12.345.678/000A-08",   // raiz numérica, ordem da filial com letra
                "90.021.382/0001-22",   // numérico com máscara
                "90021382000122",       // numérico sem máscara
                "90.024.778/000123",    // máscara parcial
                "  12ABC34501DE35  "    // espaços nas pontas
        })
        void aceitaCnpjValido(String cnpj) {
            assertTrue(ValidadorCnpj.isValido(cnpj));
        }

        @ParameterizedTest(name = "inválido: [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {
                "R55231B3000700",       // DV errado
                "12ABC34501DE36",       // segundo DV errado
                "12ABC34501DE45",       // primeiro DV errado
                "90.021.382/0001-23",   // numérico com DV errado
                "1345c3A5000106",       // minúscula (sem normalizar)
                "90.024.420/0001A2",    // letra no DV
                "90.025.255/0001",      // tamanho curto
                "12ABC34501DE355",      // tamanho longo
                "00000000000000",       // zerado
                "000000000000",         // base zerada sem DV
                "12ABC345@1DE35",       // caractere inválido
                "12ÁBC34501DE35",       // letra acentuada
                "12 ABC34501DE35"       // espaço no meio
        })
        void recusaCnpjInvalido(String cnpj) {
            assertFalse(ValidadorCnpj.isValido(cnpj));
        }

        @Test
        void aceitaMinusculasDepoisDeNormalizar() {
            assertTrue(ValidadorCnpj.isValido(ValidadorCnpj.normalizar("12.abc.345/01de-35")));
        }
    }

    @Nested
    class CalcularDv {

        @Test
        void calculaDvDoExemploOficial() {
            assertEquals("35", ValidadorCnpj.calcularDv("12ABC34501DE"));
        }

        @Test
        void calculaDvComMascara() {
            assertEquals("35", ValidadorCnpj.calcularDv("12.ABC.345/01DE"));
        }

        @Test
        void calculaDvNumerico() {
            assertEquals("22", ValidadorCnpj.calcularDv("900213820001"));
        }

        @Test
        void calculaDvZeroQuandoRestoMenorQueDois() {
            // 1º DV: 4 x peso 3 = 12, resto 1 -> 0. 2º DV: 4 x peso 4 = 16, resto 5 -> 6.
            assertEquals("06", ValidadorCnpj.calcularDv("000000000040"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"000000000000", "12ABC34501D", "12ABC34501DEF", "12abc34501de", "12ABC345@1DE"})
        void recusaBaseInvalida(String base) {
            assertThrows(IllegalArgumentException.class, () -> ValidadorCnpj.calcularDv(base));
        }
    }

    @Nested
    class Normalizar {

        @Test
        void removeMascaraEConverteParaMaiusculas() {
            assertEquals("12ABC34501DE35", ValidadorCnpj.normalizar(" 12.abc.345/01de-35 "));
        }

        @Test
        void preservaZerosAEsquerda() {
            assertEquals("00000000E08G12", ValidadorCnpj.normalizar("00.000.000/E08G-12"));
        }

        @Test
        void mantemNull() {
            assertNull(ValidadorCnpj.normalizar(null));
        }
    }

    @Nested
    class Formatar {

        @Test
        void formataAlfanumerico() {
            assertEquals("12.ABC.345/01DE-35", ValidadorCnpj.formatar("12abc34501de35"));
        }

        @Test
        void formataNumericoComZerosAEsquerda() {
            assertEquals("00.000.000/0001-91", ValidadorCnpj.formatar("00000000000191"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"191", "90.024.420/0001A2", "12ABC34501DE355"})
        void recusaFormatoInvalido(String cnpj) {
            assertThrows(IllegalArgumentException.class, () -> ValidadorCnpj.formatar(cnpj));
        }
    }
}
