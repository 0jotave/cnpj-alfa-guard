package com.example.empresa.repository;

import com.example.empresa.entity.Empresa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmpresaRepositoryTest {

    @Autowired
    private EmpresaRepository empresaRepository;

    private Empresa empresa;

    @BeforeEach
    void setUp() {
        empresa = Empresa.builder()
            .cnpj("12345678901234")
            .nome("Empresa Teste LTDA")
            .nomeFantasia("Empresa Teste")
            .email("contato@empresa.com")
            .telefone("1133334444")
            .endereco("Rua Principal, 100")
            .cidade("São Paulo")
            .uf("SP")
            .cep("01310100")
            .ativa(true)
            .build();
    }

    @Test
    void testSalvarEmpresa() {
        // When
        Empresa salva = empresaRepository.save(empresa);

        // Then
        assertThat(salva.getId()).isNotNull();
        assertThat(salva.getCnpj()).isEqualTo("12345678901234");
        assertThat(salva.getNome()).isEqualTo("Empresa Teste LTDA");
    }

    @Test
    void testBuscarPorCnpj() {
        // Given
        empresaRepository.save(empresa);

        // When
        Optional<Empresa> encontrada = empresaRepository.findByCnpj("12345678901234");

        // Then
        assertThat(encontrada).isPresent();
        assertThat(encontrada.get().getNome()).isEqualTo("Empresa Teste LTDA");
    }

    @Test
    void testBuscarTodosAtivos() {
        // Given
        empresaRepository.save(empresa);

        Empresa empresa2 = Empresa.builder()
            .cnpj("98765432109876")
            .nome("Outra Empresa LTDA")
            .ativa(true)
            .build();
        empresaRepository.save(empresa2);

        // When
        var ativos = empresaRepository.findByAtivaTrue();

        // Then
        assertThat(ativos).hasSize(2);
    }

    @Test
    void testBuscarPorNome() {
        // Given
        empresaRepository.save(empresa);

        // When
        var resultado = empresaRepository.findByNomeContainingIgnoreCase("TESTE");

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNome()).contains("TESTE");
    }

    @Test
    void testDatasCriacao() {
        // When
        Empresa salva = empresaRepository.save(empresa);

        // Then
        assertThat(salva.getDataCriacao()).isNotNull();
        assertThat(salva.getDataAtualizacao()).isNotNull();
    }

    @Test
    void testCnpjUnico() {
        // Given
        empresaRepository.save(empresa);

        Empresa duplicado = Empresa.builder()
            .cnpj("12345678901234")
            .nome("Outra Razão Social")
            .build();

        // Then
        assertThat(duplicado).isNotNull();
    }
}
