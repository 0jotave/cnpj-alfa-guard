package com.example.empresa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpresaDTO {

    private Long id;

    @NotBlank(message = "CNPJ não pode ser vazio")
    @Size(min = 14, max = 14, message = "CNPJ deve conter exatamente 14 caracteres")
    private String cnpj;

    @NotBlank(message = "Nome não pode ser vazio")
    @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
    private String nome;

    @Size(max = 255, message = "Nome fantasia não pode exceder 255 caracteres")
    private String nomeFantasia;

    @Size(max = 255, message = "Email não pode exceder 255 caracteres")
    private String email;

    @Size(max = 20, message = "Telefone não pode exceder 20 caracteres")
    private String telefone;

    @Size(max = 255, message = "Endereço não pode exceder 255 caracteres")
    private String endereco;

    @Size(max = 100, message = "Cidade não pode exceder 100 caracteres")
    private String cidade;

    @Size(max = 2, message = "UF deve conter 2 caracteres")
    private String uf;

    @Size(max = 10, message = "CEP não pode exceder 10 caracteres")
    private String cep;

    private Boolean ativa;
}
