package br.com.exemplo.fornecedores;

import br.com.exemplo.fornecedores.service.CnpjUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CnpjUtilsTest {

    @ParameterizedTest
    @ValueSource(strings = {CnpjFixtures.CNPJ_A, CnpjFixtures.CNPJ_B, CnpjFixtures.CNPJ_COM_ZEROS})
    void aceitaCnpjsValidos(String cnpj) {
        assertThat(CnpjUtils.isValido(cnpj)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {CnpjFixtures.CNPJ_DV_ERRADO, "00000000000000", "123", ""})
    void recusaCnpjsInvalidos(String cnpj) {
        assertThat(CnpjUtils.isValido(cnpj)).isFalse();
    }

    @Test
    void formataRecolocandoZerosAEsquerda() {
        assertThat(CnpjUtils.formatar(191L)).isEqualTo("00.000.000/0001-91");
    }
}
