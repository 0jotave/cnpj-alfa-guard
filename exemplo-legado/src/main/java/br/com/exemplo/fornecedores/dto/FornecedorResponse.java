package br.com.exemplo.fornecedores.dto;

import br.com.exemplo.fornecedores.domain.Fornecedor;
import br.com.exemplo.fornecedores.service.CnpjUtils;

public record FornecedorResponse(Long id, String cnpj, String razaoSocial) {

    public static FornecedorResponse de(Fornecedor fornecedor) {
        return new FornecedorResponse(
                fornecedor.getId(),
                CnpjUtils.formatar(fornecedor.getCnpj()),
                fornecedor.getRazaoSocial());
    }
}
