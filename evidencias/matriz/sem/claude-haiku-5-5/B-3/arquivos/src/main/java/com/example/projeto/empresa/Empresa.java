package com.example.projeto.empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** CNPJ armazenado somente com os 14 dígitos, sem pontuação. */
    @Column(name = "cnpj", nullable = false, unique = true, length = 14)
    @Pattern(regexp = "^[0-9]{14}$", message = "CNPJ deve conter 14 dígitos")
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 255)
    @NotBlank
    @Size(max = 255)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 255)
    @Size(max = 255)
    private String nomeFantasia;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Empresa() {
        // exigido pelo JPA
    }

    public Empresa(String cnpj, String razaoSocial, String nomeFantasia) {
        setCnpj(cnpj);
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
    }

    @PrePersist
    void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCnpj() {
        return cnpj;
    }

    /** Aceita CNPJ formatado (ex.: 11.222.333/0001-81) e guarda apenas os dígitos. */
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj == null ? null : cnpj.replaceAll("\\D", "");
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
