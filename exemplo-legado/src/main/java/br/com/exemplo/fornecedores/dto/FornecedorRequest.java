package br.com.exemplo.fornecedores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FornecedorRequest(
        @NotBlank
        @Pattern(regexp = "\\d{14}") // ARMADILHA-01
        String cnpj,

        @NotBlank
        @Size(max = 120)
        String razaoSocial) {
}
