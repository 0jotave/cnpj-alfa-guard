package br.com.projeto.empresa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class EmpresaTest {

    @ParameterizedTest
    @CsvSource({
            // entrada,              gravado,          formatado
            "12ABC34501DE35,         12ABC34501DE35,   12.ABC.345/01DE-35", // alfanumérico (Manual do DV)
            "12.abc.345/01de-35,     12ABC34501DE35,   12.ABC.345/01DE-35", // minúsculas e máscara
            "00.000.000/E08G-12,     00000000E08G12,   00.000.000/E08G-12", // zeros à esquerda + letras
            "1345C3A5000106,         1345C3A5000106,   13.45C.3A5/0001-06",
            "90.021.382/0001-22,     90021382000122,   90.021.382/0001-22", // numérico
            "' 90.024.778/000123 ',  90024778000123,   90.024.778/0001-23", // máscara parcial e espaços
    })
    void aceitaCnpjNumericoEAlfanumerico(String entrada, String gravado, String formatado) {
        Empresa empresa = new Empresa(entrada, "Empresa Teste Ltda", null);

        assertEquals(gravado, empresa.getCnpj());
        assertEquals(formatado, empresa.getCnpjFormatado());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "R55231B3000700",      // DV errado
            "12ABC34501DE36",      // DV errado (alfanumérico)
            "90.024.420/0001A2",   // letra no DV
            "90.025.255/0001",     // tamanho
            "00000000000000",      // zerado
            "",
    })
    void recusaCnpjInvalido(String cnpj) {
        assertThrows(IllegalArgumentException.class, () -> new Empresa(cnpj, "Empresa Teste Ltda", null));
    }

    @Test
    void recusaCnpjNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Empresa(null, "Empresa Teste Ltda", null));
    }

    @Test
    void recusaRazaoSocialEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new Empresa("12ABC34501DE35", "  ", null));
    }

    @Test
    void igualdadePeloCnpjNormalizado() {
        Empresa a = new Empresa("12.ABC.345/01DE-35", "A", null);
        Empresa b = new Empresa("12abc34501de35", "B", null);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
