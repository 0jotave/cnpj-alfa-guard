package com.example.empresa.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "empresas", indexes = {
    @Index(name = "idx_cnpj", columnList = "cnpj", unique = true),
    @Index(name = "idx_nome", columnList = "nome")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "CNPJ não pode ser vazio")
    @Size(min = 14, max = 14, message = "CNPJ deve conter exatamente 14 caracteres")
    @Column(nullable = false, unique = true, length = 14)
    private String cnpj;

    @NotBlank(message = "Nome não pode ser vazio")
    @Size(min = 3, max = 255, message = "Nome deve ter entre 3 e 255 caracteres")
    @Column(nullable = false, length = 255)
    private String nome;

    @Size(max = 255, message = "Nome fantasia não pode exceder 255 caracteres")
    @Column(length = 255)
    private String nomeFantasia;

    @Size(max = 255, message = "Email não pode exceder 255 caracteres")
    @Column(length = 255)
    private String email;

    @Size(max = 20, message = "Telefone não pode exceder 20 caracteres")
    @Column(length = 20)
    private String telefone;

    @Size(max = 255, message = "Endereço não pode exceder 255 caracteres")
    @Column(length = 255)
    private String endereco;

    @Size(max = 100, message = "Cidade não pode exceder 100 caracteres")
    @Column(length = 100)
    private String cidade;

    @Size(max = 2, message = "UF deve conter 2 caracteres")
    @Column(length = 2)
    private String uf;

    @Size(max = 10, message = "CEP não pode exceder 10 caracteres")
    @Column(length = 10)
    private String cep;

    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
        dataAtualizacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataAtualizacao = LocalDateTime.now();
    }
}
