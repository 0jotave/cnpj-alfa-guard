package br.com.empresa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class EmpresaTest {

    @ParameterizedTest
    @CsvSource({
        "12ABC34501DE35,     12ABC34501DE35",
        "12.abc.345/01de-35, 12ABC34501DE35",
        "00.000.000/E08G-12, 00000000E08G12",
        "90.021.382/0001-22, 90021382000122"
    })
    void aceitaENormalizaCnpj(String entrada, String esperado) {
        assertEquals(esperado, new Empresa(entrada, "Razão", null).getCnpj());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "R55231B3000700",    // DV errado
        "90.024.420/0001A2", // letra no DV
        "90.025.255/0001",   // tamanho
        "00000000000000"     // zerado
    })
    void recusaCnpjInvalido(String entrada) {
        assertThrows(IllegalArgumentException.class, () -> new Empresa(entrada, "Razão", null));
    }
}
