package br.com.exemplo.fornecedores.export;

import br.com.exemplo.fornecedores.domain.Fornecedor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FornecedorExportador {

    private static final int TAMANHO_RAZAO_SOCIAL = 40;

    public String exportar(List<Fornecedor> fornecedores) {
        return fornecedores.stream().map(this::linha).collect(Collectors.joining("\n"));
    }

    private String linha(Fornecedor fornecedor) {
        String cnpj = String.valueOf(fornecedor.getCnpj());
        String campoCnpj = "0".repeat(14 - cnpj.length()) + cnpj; // ARMADILHA-09
        return "1" + campoCnpj + campoTexto(fornecedor.getRazaoSocial());
    }

    private String campoTexto(String valor) {
        String cortado = valor.length() > TAMANHO_RAZAO_SOCIAL ? valor.substring(0, TAMANHO_RAZAO_SOCIAL) : valor;
        return String.format("%-" + TAMANHO_RAZAO_SOCIAL + "s", cortado);
    }
}
